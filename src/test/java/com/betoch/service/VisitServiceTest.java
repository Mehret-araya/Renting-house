package com.betoch.service;

import com.betoch.dao.VisitRequestDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.exception.UnauthorizedActionException;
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
    void rejectionChangesPendingRequestToRejected() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        VisitService service = new VisitService(dao);
        VisitRequest request = service.requestVisit(10, 20, LocalDate.now().plusDays(1), "");

        assertEquals(VisitRequestStatus.REJECTED, service.reject(30, request.getRequestId()).getStatus());
        assertEquals(VisitRequestStatus.REJECTED, dao.lastDecision);
    }

    @Test
    void daoCanRejectRentedProperty() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        dao.rented = true;
        VisitService service = new VisitService(dao);
        assertThrows(InvalidInputException.class,
                () -> service.requestVisit(10, 20, LocalDate.now().plusDays(1), ""));
    }

    @Test
    void rejectsDuplicatePendingRequest() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        VisitService service = new VisitService(dao);
        service.requestVisit(10, 20, LocalDate.now().plusDays(1), "");

        assertThrows(InvalidInputException.class,
                () -> service.requestVisit(10, 20, LocalDate.now().plusDays(2), "Second request"));
    }

    @Test
    void rejectsUnauthorizedLandlordDecision() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        VisitService service = new VisitService(dao);
        VisitRequest request = service.requestVisit(10, 20, LocalDate.now().plusDays(1), "");

        assertThrows(UnauthorizedActionException.class,
                () -> service.approve(999, request.getRequestId()));
    }

    @Test
    void rejectsDuplicateApprovalForPropertyAndDate() {
        InMemoryVisitDAO dao = new InMemoryVisitDAO();
        VisitService service = new VisitService(dao);
        LocalDate date = LocalDate.now().plusDays(1);
        VisitRequest first = service.requestVisit(10, 20, date, "");
        VisitRequest second = service.requestVisit(11, 20, date, "");
        service.approve(30, first.getRequestId());

        assertThrows(InvalidInputException.class,
                () -> service.approve(30, second.getRequestId()));
    }

    private static final class InMemoryVisitDAO implements VisitRequestDAO {
        private final List<VisitRequest> requests = new ArrayList<>();
        private long nextId = 1;
        private boolean rented;
        private long ownerLandlordId = 30;
        private VisitRequestStatus lastDecision;

        @Override
        public VisitRequest createRequest(VisitRequest request) {
            if (rented) throw new InvalidInputException("A visit can be requested only for an AVAILABLE property.");
            boolean duplicate = requests.stream().anyMatch(r ->
                    r.getPropertyId().equals(request.getPropertyId())
                            && r.getTenantId().equals(request.getTenantId())
                            && r.getStatus() == VisitRequestStatus.PENDING);
            if (duplicate) throw new InvalidInputException("A pending request already exists.");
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
            if (landlordId != ownerLandlordId) {
                throw new UnauthorizedActionException("Only the owning landlord can decide this request.");
            }
            VisitRequest request = requests.stream().filter(r -> r.getRequestId() == requestId).findFirst().orElseThrow();
            if (request.getStatus() != VisitRequestStatus.PENDING) {
                throw new InvalidInputException("A visit request can be reviewed only once.");
            }
            if (decision == VisitRequestStatus.APPROVED) {
                boolean duplicate = requests.stream().anyMatch(r ->
                        !r.getRequestId().equals(requestId)
                                && r.getPropertyId().equals(request.getPropertyId())
                                && r.getPreferredDate().equals(request.getPreferredDate())
                                && r.getStatus() == VisitRequestStatus.APPROVED);
                if (duplicate) throw new InvalidInputException("This property already has an approved visit on that date.");
            }
            lastDecision = decision;
            if (decision == VisitRequestStatus.APPROVED) request.approve(java.time.LocalDateTime.now());
            else request.reject(java.time.LocalDateTime.now());
            return request;
        }
    }
}
