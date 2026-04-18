package com.example.studentmanagement.model;

import java.math.BigDecimal;

public record DashboardStats(
        long totalStudents,
        long totalMarksEntries,
        BigDecimal overallAveragePercentage
) {
}

