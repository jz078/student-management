package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.form.StudentForm;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<Student> findAll(String query) {
        if (!StringUtils.hasText(query)) {
            return studentRepository.findAll()
                    .stream()
                    .sorted((left, right) -> left.getFirstName().compareToIgnoreCase(right.getFirstName()))
                    .toList();
        }
        return studentRepository
                .findByRegistrationNumberContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByFirstNameAsc(
                        query, query, query, query
                );
    }

    @Transactional(readOnly = true)
    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
    }

    public Student create(StudentForm form) {
        validateUniqueness(form, null);
        Student student = new Student();
        mapForm(form, student);
        return studentRepository.save(student);
    }

    public Student update(Long id, StudentForm form) {
        Student student = getById(id);
        validateUniqueness(form, id);
        mapForm(form, student);
        return studentRepository.save(student);
    }

    public void delete(Long id) {
        Student student = getById(id);
        studentRepository.delete(student);
    }

    public StudentForm toForm(Student student) {
        StudentForm form = new StudentForm();
        form.setRegistrationNumber(student.getRegistrationNumber());
        form.setFirstName(student.getFirstName());
        form.setLastName(student.getLastName());
        form.setEmail(student.getEmail());
        form.setPhoneNumber(student.getPhoneNumber());
        form.setDateOfBirth(student.getDateOfBirth());
        form.setDepartment(student.getDepartment());
        form.setSemester(student.getSemester());
        form.setAddress(student.getAddress());
        return form;
    }

    private void validateUniqueness(StudentForm form, Long currentId) {
        boolean registrationExists = currentId == null
                ? studentRepository.existsByRegistrationNumberIgnoreCase(form.getRegistrationNumber())
                : studentRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(form.getRegistrationNumber(), currentId);
        if (registrationExists) {
            throw new IllegalArgumentException("Registration number already exists.");
        }

        boolean emailExists = currentId == null
                ? studentRepository.existsByEmailIgnoreCase(form.getEmail())
                : studentRepository.existsByEmailIgnoreCaseAndIdNot(form.getEmail(), currentId);
        if (emailExists) {
            throw new IllegalArgumentException("Email address already exists.");
        }
    }

    private void mapForm(StudentForm form, Student student) {
        student.setRegistrationNumber(form.getRegistrationNumber());
        student.setFirstName(form.getFirstName());
        student.setLastName(form.getLastName());
        student.setEmail(form.getEmail());
        student.setPhoneNumber(form.getPhoneNumber());
        student.setDateOfBirth(form.getDateOfBirth());
        student.setDepartment(form.getDepartment());
        student.setSemester(form.getSemester());
        student.setAddress(form.getAddress());
    }
}

