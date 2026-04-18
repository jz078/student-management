package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Mark;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.form.MarkForm;
import com.example.studentmanagement.repository.MarkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class MarkService {

    private final MarkRepository markRepository;
    private final StudentService studentService;

    public MarkService(MarkRepository markRepository, StudentService studentService) {
        this.markRepository = markRepository;
        this.studentService = studentService;
    }

    @Transactional(readOnly = true)
    public List<Mark> findByStudent(Long studentId) {
        return markRepository.findByStudentIdOrderByExamDateDescSubjectNameAsc(studentId);
    }

    @Transactional(readOnly = true)
    public Mark getById(Long markId) {
        return markRepository.findById(markId)
                .orElseThrow(() -> new IllegalArgumentException("Mark record not found: " + markId));
    }

    public Mark create(Long studentId, MarkForm form) {
        validateScore(form);
        Student student = studentService.getById(studentId);
        Mark mark = new Mark();
        mark.setStudent(student);
        mapForm(form, mark);
        return markRepository.save(mark);
    }

    public Mark update(Long studentId, Long markId, MarkForm form) {
        validateScore(form);
        studentService.getById(studentId);
        Mark mark = getById(markId);
        if (!mark.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("Mark record does not belong to the selected student.");
        }
        mapForm(form, mark);
        return markRepository.save(mark);
    }

    public void delete(Long studentId, Long markId) {
        studentService.getById(studentId);
        Mark mark = getById(markId);
        if (!mark.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("Mark record does not belong to the selected student.");
        }
        markRepository.delete(mark);
    }

    public MarkForm toForm(Mark mark) {
        MarkForm form = new MarkForm();
        form.setSubjectName(mark.getSubjectName());
        form.setAssessmentName(mark.getAssessmentName());
        form.setMarksObtained(mark.getMarksObtained());
        form.setMaxMarks(mark.getMaxMarks());
        form.setExamDate(mark.getExamDate());
        return form;
    }

    public BigDecimal calculatePercentage(BigDecimal obtained, BigDecimal maxMarks) {
        if (maxMarks == null || BigDecimal.ZERO.compareTo(maxMarks) == 0) {
            return BigDecimal.ZERO;
        }
        return obtained.multiply(BigDecimal.valueOf(100))
                .divide(maxMarks, 2, RoundingMode.HALF_UP);
    }

    private void validateScore(MarkForm form) {
        if (form.getMarksObtained() != null && form.getMaxMarks() != null
                && form.getMarksObtained().compareTo(form.getMaxMarks()) > 0) {
            throw new IllegalArgumentException("Marks obtained cannot be greater than maximum marks.");
        }
    }

    private void mapForm(MarkForm form, Mark mark) {
        mark.setSubjectName(form.getSubjectName());
        mark.setAssessmentName(form.getAssessmentName());
        mark.setMarksObtained(form.getMarksObtained());
        mark.setMaxMarks(form.getMaxMarks());
        mark.setExamDate(form.getExamDate());
    }
}

