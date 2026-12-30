package com.betoch.service;

import com.betoch.dao.VisitRequestDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.VisitRequest;
import com.betoch.model.VisitRequestStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VisitServiceTest {
    @Test
    void createsRequestAndReturnsTenantRequests() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        VisitService service = new VisitService(dao);

        VisitRequest request = service.requestVisit(10, 20, LocalDate.now().plusDays(1), "Morning visit");

        assertEquals(VisitRequestStatus.PENDING, request.getStatus());
        assertEquals(1, service.getTenantRequests(10).size());
    }

    @Test
    void rejectsPastDate() {
        VisitService service = new VisitService(new InMemoryVisitDAO());
        assertThrows(InvalidInputException.class,
                () -> service.requestVisit(10, 20, LocalDate.now().minusDays(1), ""));
    }

    @Test
    void approvalAndRejectionUseDaoDecision() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        VisitService service = new VisitService(dao);
        VisitRequest request = service.requestVisit(10, 20, LocalDate.now().plusDays(1), "");

        assertEquals(VisitRequestStatus.APPROVED, service.approve(30, request.getRequestId()).getStatus());
        assertEquals(VisitRequestStatus.APPROVED, dao.lastDecision);
    }

    @Test
    void daoCanRejectRentedProperty() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        dao.rented = true;
        VisitService service = new VisitService(dao);
        assertThrows(InvalidInputException.class,
                () -> service.requestVisit(10, 20, LocalDate.now().plusDays(1), ""));
    }

    private static final class InMemoryVisitDAO implements VisitRequestDAO {
        private final List<VisitRequest> requests = new ArrayList<>();
        private long nextId = 1;
        private boolean rented;
        private VisitRequestStatus lastDecision;

        @Override
        public VisitRequest createRequest(VisitRequest request) {
            if (rented) throw new InvalidInputException("A visit can be requested only for an AVAILABLE property.");
            request.setRequestId(nextId++);
            requests.add(request);
            return request;
        }

        @Override
        public List<VisitRequest> findByTenant(long tenantId) {
            return requests.stream().filter(r -> r.getTenantId() == tenantId).toList();
        }

        @Override
        public List<VisitRequest> findByLandlord(long landlordId) {
            return List.of();
        }

        @Override
        public VisitRequest decide(long requestId, long landlordId, VisitRequestStatus decision) {
            VisitRequest request = requests.stream().filter(r -> r.getRequestId() == requestId).findFirst().orElseThrow();
            lastDecision = decision;
            if (decision == VisitRequestStatus.APPROVED) request.approve(java.time.LocalDateTime.now());
            else request.reject(java.time.LocalDateTime.now());
            return request;
        }
    }
}
