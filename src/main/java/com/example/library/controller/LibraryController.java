package com.example.library.controller;

import com.example.library.client.StudentClient;
import com.example.library.model.Student;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LibraryController {

    private final StudentClient studentClient;

    public LibraryController(StudentClient studentClient) {
        this.studentClient = studentClient;
    }

    // Endpoint to fetch all students from student-service
    @GetMapping("/library/students")
    public Student[] getStudents() {
        return studentClient.getAllStudents();
    }
}
