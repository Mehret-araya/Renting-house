package com.betoch.dao;

import com.betoch.model.VisitRequest;
import com.betoch.model.VisitRequestStatus;

import java.util.List;

public interface VisitRequestDAO {
    VisitRequest createRequest(VisitRequest request);
    List<VisitRequest> findByTenant(long tenantId);
    List<VisitRequest> findByLandlord(long landlordId);
    VisitRequest decide(long requestId, long landlordId, VisitRequestStatus decision);
}
