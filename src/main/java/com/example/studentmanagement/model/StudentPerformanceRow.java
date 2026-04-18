package com.example.studentmanagement.model;

import java.math.BigDecimal;

public record StudentPerformanceRow(
        Long studentId,
        String registrationNumber,
        String studentName,
        String department,
        BigDecimal averagePercentage,
        String grade
) {
}

