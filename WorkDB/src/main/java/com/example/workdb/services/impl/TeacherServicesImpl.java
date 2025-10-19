package com.example.workdb.services.impl;

import com.example.workdb.repositories.TeacherRepository;
import com.example.workdb.services.TeacherServices;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import com.example.workdb.entities.Teacher;

import java.util.List;

@Service
public class TeacherServicesImpl implements TeacherServices {
    private final TeacherRepository repo;

    public TeacherServicesImpl(TeacherRepository repo) { this.repo = repo; }

    @Override public List<Teacher> findAll(Sort sort) { return repo.findAll(sort); }
    @Override public Page<Teacher> findPage(Pageable pageable) { return repo.findAll(pageable); }
    @Override public List<Teacher> findAll() { return repo.findAll(); }
    @Override public void saveAll(List<Teacher> list) { repo.saveAll(list); }
    @Override public void deleteAll() { repo.deleteAll(); }
    @Override public void deleteById(Long id) { repo.deleteById(id); }
}
