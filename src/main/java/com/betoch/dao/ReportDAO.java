package com.betoch.dao;

import com.betoch.model.AreaReport;
import java.util.List;

/** What the reports screen needs from the database. */
public interface ReportDAO {
    List<AreaReport> findAreaReports();
}