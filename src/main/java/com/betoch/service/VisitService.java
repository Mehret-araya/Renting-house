package com.betoch.service;

import com.betoch.dao.VisitRequestDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.Landlord;
import com.betoch.model.Tenant;
import com.betoch.model.VisitRequest;
import com.betoch.model.VisitRequestStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class VisitService {
    private final VisitRequestDAO dao;

    public VisitService(VisitRequestDAO dao) {
        this.dao = Objects.requireNonNull(dao, "VisitRequestDAO is required.");
    }

    public VisitRequest requestVisit(long tenantId, long propertyId, LocalDate preferredDate, String message) {
        validateId(tenantId, "Tenant ID");
        validateId(propertyId, "Property ID");
        if (preferredDate == null) throw new InvalidInputException("Preferred date is required.");
        if (preferredDate.isBefore(LocalDate.now())) {
            throw new InvalidInputException("Preferred date cannot be in the past.");
        }
        if (message == null) message = "";
        if (message.length() > 1000) throw new InvalidInputException("Message cannot exceed 1000 characters.");
        return dao.createRequest(new VisitRequest(propertyId, tenantId, preferredDate, message));
    }

    public VisitRequest requestVisit(Tenant tenant, long propertyId, LocalDate preferredDate, String message) {
        Objects.requireNonNull(tenant, "Tenant is required.");
        return requestVisit(tenant.getUserId(), propertyId, preferredDate, message);
    }

    public List<VisitRequest> getTenantRequests(long tenantId) {
        validateId(tenantId, "Tenant ID");
        return dao.findByTenant(tenantId);
    }

    public List<VisitRequest> getTenantRequests(Tenant tenant) {
        Objects.requireNonNull(tenant, "Tenant is required.");
        return getTenantRequests(tenant.getUserId());
    }

    public List<VisitRequest> getLandlordRequests(long landlordId) {
        validateId(landlordId, "Landlord ID");
        return dao.findByLandlord(landlordId);
    }

    public List<VisitRequest> getLandlordRequests(Landlord landlord) {
        Objects.requireNonNull(landlord, "Landlord is required.");
        return getLandlordRequests(landlord.getUserId());
    }

    public VisitRequest approve(long landlordId, long requestId) {
        return decide(landlordId, requestId, VisitRequestStatus.APPROVED);
    }

    public VisitRequest approve(Landlord landlord, long requestId) {
        Objects.requireNonNull(landlord, "Landlord is required.");
        return approve(landlord.getUserId(), requestId);
    }

    public VisitRequest reject(long landlordId, long requestId) {
        return decide(landlordId, requestId, VisitRequestStatus.REJECTED);
    }

    public VisitRequest reject(Landlord landlord, long requestId) {
        Objects.requireNonNull(landlord, "Landlord is required.");
        return reject(landlord.getUserId(), requestId);
    }

    private VisitRequest decide(long landlordId, long requestId, VisitRequestStatus decision) {
        validateId(landlordId, "Landlord ID");
        validateId(requestId, "Request ID");
        return dao.decide(requestId, landlordId, decision);
    }

    private static void validateId(long id, String label) {
        if (id <= 0) throw new InvalidInputException(label + " must be positive.");
    }
}
