package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.DTO.FacilityReportDTO;
import com.SportsSpherePortal.Service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/facility/{facilityId}/weekly")
    public FacilityReportDTO weeklyReport(@PathVariable Long facilityId) {

        LocalDate now = LocalDate.now();
        LocalDate start = now.with(DayOfWeek.MONDAY);
        LocalDate end = now.with(DayOfWeek.SUNDAY);

        return reportService.generateReport(
                facilityId,
                java.sql.Date.valueOf(start),
                java.sql.Date.valueOf(end),
                "WEEK"
        );
    }

    @GetMapping("/facility/{facilityId}/monthly")
    public FacilityReportDTO monthlyReport(@PathVariable Long facilityId) {

        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());

        return reportService.generateReport(
                facilityId,
                java.sql.Date.valueOf(start),
                java.sql.Date.valueOf(end),
                "MONTH"
        );
    }

    @GetMapping("/facility/{facilityId}/yearly")
    public FacilityReportDTO yearlyReport(@PathVariable Long facilityId) {
        LocalDate now = LocalDate.now();
        // Start of the current year: Jan 1st
        LocalDate start = now.withDayOfYear(1);
        // End of the current year: Dec 31st
        LocalDate end = now.withDayOfYear(now.isLeapYear() ? 366 : 365);

        return reportService.generateReport(
                facilityId,
                java.sql.Date.valueOf(start),
                java.sql.Date.valueOf(end),
                "YEAR"
        );
    }
}
