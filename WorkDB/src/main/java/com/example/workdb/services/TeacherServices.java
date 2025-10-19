package com.example.workdb.services;

import org.springframework.data.domain.*;
import com.example.workdb.entities.Teacher;

import java.util.List;

public interface TeacherServices {
    List<Teacher> findAll(Sort sort);
    Page<Teacher> findPage(Pageable pageable);
    List<Teacher> findAll();          // для Stream сортировки
    void saveAll(List<Teacher> list);
    void deleteAll();
    void deleteById(Long id);
}
