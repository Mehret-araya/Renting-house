
package com.betoch.service;

import com.betoch.dao.ReportDAO;
import com.betoch.dao.UserDAO;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.AreaReport;
import com.betoch.model.User;
import com.betoch.model.UserRole;

import java.util.List;
import java.util.Objects;

/** The rules for reports. */
public class ReportService {
    private final ReportDAO reportDAO;
    private final UserDAO userDAO;
    private final User currentUser;

    public ReportService(ReportDAO reportDAO, UserDAO userDAO, User currentUser) {
        this.reportDAO = Objects.requireNonNull(reportDAO);
        this.userDAO = Objects.requireNonNull(userDAO);
        this.currentUser = currentUser;
    }

    public List<AreaReport> areaReports() {
        requireAdmin();
        return reportDAO.findAreaReports();
    }

    private void requireAdmin() {
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only an administrator can see this report.");
        }

        User latestUser = userDAO.findByEmail(currentUser.getEmail())
                .orElseThrow(() -> new UnauthorizedActionException(
                        "Your administrator account no longer exists."));

        if (latestUser.getUserId() != currentUser.getUserId()
                || latestUser.getRole() != UserRole.ADMIN
                || !latestUser.isActive()) {
            throw new UnauthorizedActionException(
                    "Your administrator account is inactive or no longer authorized.");
        }
    }
}