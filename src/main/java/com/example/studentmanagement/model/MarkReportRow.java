package com.example.studentmanagement.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MarkReportRow(
        Long id,
        String subjectName,
        String assessmentName,
        BigDecimal marksObtained,
        BigDecimal maxMarks,
        BigDecimal percentage,
        LocalDate examDate
) {
}

