package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Mark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarkRepository extends JpaRepository<Mark, Long> {

    List<Mark> findByStudentIdOrderByExamDateDescSubjectNameAsc(Long studentId);
}

