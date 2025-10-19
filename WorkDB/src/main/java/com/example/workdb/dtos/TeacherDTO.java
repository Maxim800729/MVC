package com.example.workdb.dtos;

import com.example.workdb.entities.Teacher;   // <-- ВАЖНО

public class TeacherDTO {
    private Long id;
    private String name;
    private String surname;

    public TeacherDTO() { }

    public TeacherDTO(Long id, String name, String surname) {
        this.id = id;
        this.name = name;
        this.surname = surname;
    }

    // Удобный фабричный метод
    public static TeacherDTO fromEntity(Teacher t) {
        return new TeacherDTO(
                t.getId(),
                t.getFirstName(),
                t.getLastName()
        );
    }

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
}
