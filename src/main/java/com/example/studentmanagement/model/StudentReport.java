package com.example.studentmanagement.model;

import com.example.studentmanagement.entity.Student;

import java.math.BigDecimal;
import java.util.List;

public record StudentReport(
        Student student,
        List<MarkReportRow> markRows,
        BigDecimal totalObtained,
        BigDecimal totalMaximum,
        BigDecimal overallPercentage,
        String grade
) {
}

