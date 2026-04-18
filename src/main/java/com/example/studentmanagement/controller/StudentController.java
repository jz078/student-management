package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.form.StudentForm;
import com.example.studentmanagement.service.MarkService;
import com.example.studentmanagement.service.ReportService;
import com.example.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final MarkService markService;
    private final ReportService reportService;

    public StudentController(StudentService studentService, MarkService markService, ReportService reportService) {
        this.studentService = studentService;
        this.markService = markService;
        this.reportService = reportService;
    }

    @GetMapping
    public String listStudents(@RequestParam(required = false) String query, Model model) {
        model.addAttribute("students", studentService.findAll(query));
        model.addAttribute("query", query == null ? "" : query);
        return "students/list";
    }

    @GetMapping("/new")
    public String newStudent(Model model) {
        model.addAttribute("studentForm", new StudentForm());
        model.addAttribute("pageTitle", "Add Student");
        model.addAttribute("formAction", "/students");
        return "students/form";
    }

    @PostMapping
    public String createStudent(
            @Valid @ModelAttribute("studentForm") StudentForm studentForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Add Student");
            model.addAttribute("formAction", "/students");
            return "students/form";
        }
        try {
            studentService.create(studentForm);
            redirectAttributes.addFlashAttribute("successMessage", "Student created successfully.");
            return "redirect:/students";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("pageTitle", "Add Student");
            model.addAttribute("formAction", "/students");
            model.addAttribute("errorMessage", exception.getMessage());
            return "students/form";
        }
    }

    @GetMapping("/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {
        Student student = studentService.getById(id);
        model.addAttribute("student", student);
        model.addAttribute("marks", markService.findByStudent(id));
        model.addAttribute("report", reportService.generateStudentReport(id));
        return "students/detail";
    }

    @GetMapping("/{id}/edit")
    public String editStudent(@PathVariable Long id, Model model) {
        model.addAttribute("studentForm", studentService.toForm(studentService.getById(id)));
        model.addAttribute("pageTitle", "Edit Student");
        model.addAttribute("formAction", "/students/" + id);
        return "students/form";
    }

    @PostMapping("/{id}")
    public String updateStudent(
            @PathVariable Long id,
            @Valid @ModelAttribute("studentForm") StudentForm studentForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Student");
            model.addAttribute("formAction", "/students/" + id);
            return "students/form";
        }
        try {
            studentService.update(id, studentForm);
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully.");
            return "redirect:/students/" + id;
        } catch (IllegalArgumentException exception) {
            model.addAttribute("pageTitle", "Edit Student");
            model.addAttribute("formAction", "/students/" + id);
            model.addAttribute("errorMessage", exception.getMessage());
            return "students/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Student deleted successfully.");
        return "redirect:/students";
    }
}

