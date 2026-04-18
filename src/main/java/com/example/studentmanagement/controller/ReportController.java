package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.StudentReport;
import com.example.studentmanagement.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/students/{studentId}/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String viewReport(@PathVariable Long studentId, Model model) {
        StudentReport report = reportService.generateStudentReport(studentId);
        model.addAttribute("report", report);
        return "reports/student-report";
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadCsv(@PathVariable Long studentId) {
        StudentReport report = reportService.generateStudentReport(studentId);
        String filename = report.student().getRegistrationNumber() + "-report.csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(reportService.generateCsvReport(studentId));
    }
}

