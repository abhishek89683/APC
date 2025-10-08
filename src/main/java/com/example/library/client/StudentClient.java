package com.example.library.client;

import com.example.library.model.Student;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class StudentClient {

    private final RestTemplate restTemplate;
    private final String baseUrl = "http://localhost:8081/api/students";

    public StudentClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


    public Student[] getAllStudents() {
        return restTemplate.getForObject(baseUrl, Student[].class);
    }


    public Student getStudentById(Long id) {
        return restTemplate.getForObject(baseUrl + "/" + id, Student.class);
    }
}


