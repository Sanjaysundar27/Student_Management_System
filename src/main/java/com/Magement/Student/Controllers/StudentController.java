package com.Magement.Student.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.Magement.Student.Model.Student;
import com.Magement.Student.Model.StudentDto;
import com.Magement.Student.Repository.StudentRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/api")
public class StudentController {

    @Autowired
    private StudentRepository stdRepo;

    @GetMapping({ "", "/" })
    public String getStd(Model model) {
        var students = stdRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
        model.addAttribute("Student", students);
        return "list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("stdDto", new StudentDto());
        return "create";
    }

    @PostMapping("/createPage")
    public String createStd(@Valid @ModelAttribute("stdDto") StudentDto stdDto,
                            BindingResult result) {

        // ✅ Email uniqueness check
        if (stdRepo.findByEmail(stdDto.getEmail()) != null) {
            result.addError(new FieldError("stdDto", "email", stdDto.getEmail(),
                    false, null, null, "Email address is already exist"));
        }

        if (result.hasErrors()) {
            return "create";
        }

        Student std = new Student();
        std.setFirstName(stdDto.getFirstName());
        std.setLastName(stdDto.getLastName());
        std.setEmail(stdDto.getEmail());
        std.setPhone(stdDto.getPhone());
        std.setAddress(stdDto.getAddress());
        std.setStatus(stdDto.getStatus());

        // ❌ Don’t set createdAt here → handled by @PrePersist in Student

        stdRepo.save(std);
        return "redirect:/api";
    }
    
    @GetMapping("/edit/{id}")
    public String editStudent(@PathVariable Long id, Model model) {
        Student student = stdRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
        model.addAttribute("student", student); // important for Thymeleaf
        return "edit"; // your edit.html page
    }



    // Update Student (POST - save changes)
    @PostMapping("/edit/{id}")	
    public String updateStudent(@PathVariable("id") Long id,
                                @Valid @ModelAttribute("stdDto") StudentDto stdDto,
                                BindingResult result) {

        if (result.hasErrors()) {
            return "edit";
        }

        Student std = stdRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Student Id:" + id));

        std.setFirstName(stdDto.getFirstName());
        std.setLastName(stdDto.getLastName());
        std.setEmail(stdDto.getEmail());
        std.setPhone(stdDto.getPhone());
        std.setAddress(stdDto.getAddress());
        std.setStatus(stdDto.getStatus());

        stdRepo.save(std);
        return "redirect:/api";
    }

    // Delete Student
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable("id") Long id) {
        Student std = stdRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Student Id:" + id));

        stdRepo.delete(std);
        return "redirect:/api";
    }

}
