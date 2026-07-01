package com.kiran.onlineexamsystem.controller;

import com.kiran.onlineexamsystem.entity.Student;
import com.kiran.onlineexamsystem.exception.InvalidCredentialsException;
import com.kiran.onlineexamsystem.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @PostMapping
    public Student saveStudent(@RequestBody Student student) {
        checkOwnershipOrAdmin(student.getEmail());
        return studentService.saveStudent(student);
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @GetMapping("/{id}")
    public Optional<Student> getStudentById(@PathVariable Long id) {

        Optional<Student> student = studentService.getStudentById(id);

        if (student.isPresent()) {
            checkOwnershipOrAdmin(student.get().getEmail());
        }

        return student;
    }

    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id,
                                 @RequestBody Student student) {

        Student existingStudent = studentService.getStudentById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        checkOwnershipOrAdmin(existingStudent.getEmail());

        return studentService.updateStudent(id, student);
    }

    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return "Student deleted successfully!";
    }

    // Checks if the logged-in user matches the target email, or is an ADMIN
    private void checkOwnershipOrAdmin(String targetEmail) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String loggedInEmail = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isSelf = loggedInEmail.equals(targetEmail);

        if (!isAdmin && !isSelf) {
            throw new InvalidCredentialsException("You are not allowed to access this resource");
        }
    }
}