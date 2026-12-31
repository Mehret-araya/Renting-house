package com.betoch.service;

import com.betoch.dao.ReportDAO;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.AreaReport;
import com.betoch.model.User;
import com.betoch.model.UserRole;

import java.util.List;
import java.util.Objects;

/** The rules for reports. */
public class ReportService {
    private final ReportDAO reportDAO;
    private final User currentUser;

    public ReportService(ReportDAO reportDAO, User currentUser) {
        this.reportDAO = Objects.requireNonNull(reportDAO);
        this.currentUser = currentUser;
    }

    public List<AreaReport> areaReports() {
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN || !currentUser.isActive()) {
            throw new UnauthorizedActionException("Only an administrator can see this report.");
        }
        return reportDAO.findAreaReports();
    }
}