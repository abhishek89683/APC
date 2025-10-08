package com.example.library.model;

public class Student {
    private Long id;
    private String name;
    private String gmail;

    public Student() {}

    public Student(String name, String gmail) {
        this.name = name;
        this.gmail = gmail;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getGmail() {
        return gmail;
    }
    public void setGmail(String gmail) {
        this.gmail = gmail;
    }
}
