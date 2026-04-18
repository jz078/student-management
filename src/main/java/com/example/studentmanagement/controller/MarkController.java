package com.example.studentmanagement.controller;

import com.example.studentmanagement.form.MarkForm;
import com.example.studentmanagement.service.MarkService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/students/{studentId}/marks")
public class MarkController {

    private final MarkService markService;
    private final StudentService studentService;

    public MarkController(MarkService markService, StudentService studentService) {
        this.markService = markService;
        this.studentService = studentService;
    }

    @GetMapping("/new")
    public String newMark(@PathVariable Long studentId, Model model) {
        model.addAttribute("student", studentService.getById(studentId));
        model.addAttribute("markForm", new MarkForm());
        model.addAttribute("pageTitle", "Add Marks");
        model.addAttribute("formAction", "/students/" + studentId + "/marks");
        return "marks/form";
    }

    @PostMapping
    public String createMark(
            @PathVariable Long studentId,
            @Valid @ModelAttribute("markForm") MarkForm markForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        model.addAttribute("student", studentService.getById(studentId));
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Add Marks");
            model.addAttribute("formAction", "/students/" + studentId + "/marks");
            return "marks/form";
        }
        try {
            markService.create(studentId, markForm);
            redirectAttributes.addFlashAttribute("successMessage", "Marks added successfully.");
            return "redirect:/students/" + studentId;
        } catch (IllegalArgumentException exception) {
            model.addAttribute("pageTitle", "Add Marks");
            model.addAttribute("formAction", "/students/" + studentId + "/marks");
            model.addAttribute("errorMessage", exception.getMessage());
            return "marks/form";
        }
    }

    @GetMapping("/{markId}/edit")
    public String editMark(@PathVariable Long studentId, @PathVariable Long markId, Model model) {
        var mark = markService.getById(markId);
        if (!mark.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("Mark record does not belong to the selected student.");
        }
        model.addAttribute("student", studentService.getById(studentId));
        model.addAttribute("markForm", markService.toForm(mark));
        model.addAttribute("pageTitle", "Edit Marks");
        model.addAttribute("formAction", "/students/" + studentId + "/marks/" + markId);
        return "marks/form";
    }

    @PostMapping("/{markId}")
    public String updateMark(
            @PathVariable Long studentId,
            @PathVariable Long markId,
            @Valid @ModelAttribute("markForm") MarkForm markForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        model.addAttribute("student", studentService.getById(studentId));
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Marks");
            model.addAttribute("formAction", "/students/" + studentId + "/marks/" + markId);
            return "marks/form";
        }
        try {
            markService.update(studentId, markId, markForm);
            redirectAttributes.addFlashAttribute("successMessage", "Marks updated successfully.");
            return "redirect:/students/" + studentId;
        } catch (IllegalArgumentException exception) {
            model.addAttribute("pageTitle", "Edit Marks");
            model.addAttribute("formAction", "/students/" + studentId + "/marks/" + markId);
            model.addAttribute("errorMessage", exception.getMessage());
            return "marks/form";
        }
    }

    @PostMapping("/{markId}/delete")
    public String deleteMark(
            @PathVariable Long studentId,
            @PathVariable Long markId,
            RedirectAttributes redirectAttributes
    ) {
        markService.delete(studentId, markId);
        redirectAttributes.addFlashAttribute("successMessage", "Marks deleted successfully.");
        return "redirect:/students/" + studentId;
    }
}
