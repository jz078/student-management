package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Mark;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.model.DashboardStats;
import com.example.studentmanagement.model.MarkReportRow;
import com.example.studentmanagement.model.StudentPerformanceRow;
import com.example.studentmanagement.model.StudentReport;
import com.example.studentmanagement.repository.MarkRepository;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final StudentRepository studentRepository;
    private final MarkRepository markRepository;
    private final StudentService studentService;
    private final MarkService markService;

    public ReportService(
            StudentRepository studentRepository,
            MarkRepository markRepository,
            StudentService studentService,
            MarkService markService
    ) {
        this.studentRepository = studentRepository;
        this.markRepository = markRepository;
        this.studentService = studentService;
        this.markService = markService;
    }

    public DashboardStats getDashboardStats() {
        List<Mark> allMarks = markRepository.findAll();
        BigDecimal totalObtained = allMarks.stream()
                .map(Mark::getMarksObtained)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalMaximum = allMarks.stream()
                .map(Mark::getMaxMarks)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = totalMaximum.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalObtained.multiply(BigDecimal.valueOf(100)).divide(totalMaximum, 2, RoundingMode.HALF_UP);

        return new DashboardStats(
                studentRepository.count(),
                allMarks.size(),
                average
        );
    }

    public List<StudentPerformanceRow> getTopPerformers(int limit) {
        return studentRepository.findAll().stream()
                .map(student -> {
                    StudentReport report = generateStudentReport(student.getId());
                    return new StudentPerformanceRow(
                            student.getId(),
                            student.getRegistrationNumber(),
                            student.getFullName(),
                            student.getDepartment(),
                            report.overallPercentage(),
                            report.grade()
                    );
                })
                .sorted(Comparator.comparing(StudentPerformanceRow::averagePercentage).reversed())
                .limit(limit)
                .toList();
    }

    public StudentReport generateStudentReport(Long studentId) {
        Student student = studentService.getById(studentId);
        List<MarkReportRow> markRows = markRepository.findByStudentIdOrderByExamDateDescSubjectNameAsc(studentId).stream()
                .map(mark -> new MarkReportRow(
                        mark.getId(),
                        mark.getSubjectName(),
                        mark.getAssessmentName(),
                        mark.getMarksObtained(),
                        mark.getMaxMarks(),
                        markService.calculatePercentage(mark.getMarksObtained(), mark.getMaxMarks()),
                        mark.getExamDate()
                ))
                .toList();

        BigDecimal totalObtained = markRows.stream()
                .map(MarkReportRow::marksObtained)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalMaximum = markRows.stream()
                .map(MarkReportRow::maxMarks)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal overallPercentage = totalMaximum.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalObtained.multiply(BigDecimal.valueOf(100)).divide(totalMaximum, 2, RoundingMode.HALF_UP);

        return new StudentReport(
                student,
                markRows,
                totalObtained,
                totalMaximum,
                overallPercentage,
                resolveGrade(overallPercentage)
        );
    }

    public byte[] generateCsvReport(Long studentId) {
        StudentReport report = generateStudentReport(studentId);
        StringBuilder builder = new StringBuilder();
        builder.append("Registration Number,Student Name,Department,Semester,Subject,Assessment,Marks Obtained,Max Marks,Percentage,Exam Date\n");

        for (MarkReportRow row : report.markRows()) {
            builder.append(csv(report.student().getRegistrationNumber())).append(',')
                    .append(csv(report.student().getFullName())).append(',')
                    .append(csv(report.student().getDepartment())).append(',')
                    .append(report.student().getSemester()).append(',')
                    .append(csv(row.subjectName())).append(',')
                    .append(csv(row.assessmentName())).append(',')
                    .append(row.marksObtained()).append(',')
                    .append(row.maxMarks()).append(',')
                    .append(row.percentage()).append(',')
                    .append(row.examDate()).append('\n');
        }

        builder.append('\n')
                .append("Overall Percentage,").append(report.overallPercentage()).append('\n')
                .append("Grade,").append(report.grade()).append('\n');
        return builder.toString().getBytes(StandardCharsets.UTF_8);
    }

    public String resolveGrade(BigDecimal percentage) {
        if (percentage.compareTo(BigDecimal.valueOf(90)) >= 0) {
            return "A+";
        }
        if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "A";
        }
        if (percentage.compareTo(BigDecimal.valueOf(70)) >= 0) {
            return "B";
        }
        if (percentage.compareTo(BigDecimal.valueOf(60)) >= 0) {
            return "C";
        }
        if (percentage.compareTo(BigDecimal.valueOf(50)) >= 0) {
            return "D";
        }
        return "F";
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}

