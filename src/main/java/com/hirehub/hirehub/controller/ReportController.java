package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.dto.AdminReportDTO;
import com.hirehub.hirehub.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    // Admin only - detailed breakdown
    @GetMapping("/admin")
    public AdminReportDTO getAdminReport() {
        return reportService.getAdminReport();
    }

    // Public summary - visitor counters for landing page (no sensitive details)
    @GetMapping("/public")
    public Map<String, Object> getPublicReport() {
        AdminReportDTO report = reportService.getAdminReport();
        return Map.of(
                "totalUsers", report.getTotalUsers(),
                "totalJobs", report.getTotalJobs(),
                "selected", report.getSelected()
        );
    }
}
