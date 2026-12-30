package com.betoch.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public final class VisitRequest {
    private Long requestId;
    private Long propertyId;
    private Long tenantId;
    private LocalDate preferredDate;
    private String message;
    private VisitRequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public VisitRequest() {
        this.message = "";
    }

    public VisitRequest(Long propertyId, Long tenantId, LocalDate preferredDate, String message) {
        this();
        setPropertyId(propertyId);
        setTenantId(tenantId);
        setPreferredDate(preferredDate);
        setMessage(message);
        this.status = VisitRequestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.reviewedAt = null;
    }

    public Long getRequestId() { return requestId; }
    public Long getPropertyId() { return propertyId; }
    public Long getTenantId() { return tenantId; }
    public LocalDate getPreferredDate() { return preferredDate; }
    public String getMessage() { return message; }
    public VisitRequestStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }

    public void setRequestId(Long requestId) {
        if (requestId != null && requestId <= 0) throw new IllegalArgumentException("Request ID must be positive.");
        this.requestId = requestId;
    }

    public void setPropertyId(Long propertyId) {
        if (propertyId == null || propertyId <= 0) throw new IllegalArgumentException("Property ID must be positive.");
        this.propertyId = propertyId;
    }

    public void setTenantId(Long tenantId) {
        if (tenantId == null || tenantId <= 0) throw new IllegalArgumentException("Tenant ID must be positive.");
        this.tenantId = tenantId;
    }

    public void setPreferredDate(LocalDate preferredDate) {
        this.preferredDate = Objects.requireNonNull(preferredDate, "Preferred date is required.");
    }

    public void setMessage(String message) {
        if (message == null) message = "";
        if (message.length() > 1000) throw new IllegalArgumentException("Message cannot exceed 1000 characters.");
        this.message = message;
    }

    public void setStatus(VisitRequestStatus status) {
        this.status = Objects.requireNonNull(status, "Status is required.");
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = Objects.requireNonNull(createdAt, "Creation date is required.");
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public void approve(LocalDateTime reviewedAt) {
        transitionTo(VisitRequestStatus.APPROVED, reviewedAt);
    }

    public void reject(LocalDateTime reviewedAt) {
        transitionTo(VisitRequestStatus.REJECTED, reviewedAt);
    }

    private void transitionTo(VisitRequestStatus nextStatus, LocalDateTime reviewedAt) {
        if (status != VisitRequestStatus.PENDING) {
            throw new IllegalStateException("A visit request can be reviewed only once.");
        }
        if (reviewedAt == null) throw new IllegalArgumentException("Reviewed date is required.");
        status = nextStatus;
        this.reviewedAt = reviewedAt;
    }
}
