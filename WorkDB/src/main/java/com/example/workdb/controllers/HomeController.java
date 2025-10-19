package com.example.workdb.controllers;

import com.example.workdb.entities.Teacher;
import com.example.workdb.services.TeacherServices;
import org.springframework.data.domain.*;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import com.example.workdb.entities.Teacher;

import java.util.*;

@Controller
@RequestMapping("/api/teacher")
public class HomeController {

    private final TeacherServices service;
    private final Random rnd = new Random();

    public HomeController(TeacherServices service) {
        this.service = service;
    }

    // Главная — сортировка в БД
    @GetMapping({ "", "/", "/list" })
    public String list(@RequestParam(defaultValue = "id") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        Map<String,String> allowed = Map.of("id","id","firstName","firstName","lastName","lastName","age","age");
        String prop = allowed.getOrDefault(sort, "id");
        Direction direction = "desc".equalsIgnoreCase(dir) ? Direction.DESC : Direction.ASC;

        model.addAttribute("title","Home Page");
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("teachers", service.findAll(Sort.by(direction, prop)));
        return "index";
    }

    // Сортировка Stream API (в памяти)
    @GetMapping("/list-stream")
    public String listStream(@RequestParam(defaultValue = "id") String sort,
                             @RequestParam(defaultValue = "asc") String dir,
                             Model model) {
        Comparator<Teacher> cmp = switch (sort) {
            case "firstName" -> Comparator.comparing(Teacher::getFirstName, String.CASE_INSENSITIVE_ORDER);
            case "lastName"  -> Comparator.comparing(Teacher::getLastName,  String.CASE_INSENSITIVE_ORDER);
            case "age"       -> Comparator.comparing(Teacher::getAge, Comparator.nullsLast(Integer::compareTo));
            default          -> Comparator.comparing(Teacher::getId, Comparator.nullsLast(Long::compareTo));
        };
        if ("desc".equalsIgnoreCase(dir)) cmp = cmp.reversed();

        model.addAttribute("title","Home Page (Stream sort)");
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("teachers", service.findAll().stream().sorted(cmp).toList());
        return "index";
    }

    // Пагинация в БД: /api/teacher/page?page=0&size=10&sort=age,desc
    @GetMapping("/page")
    public String page(@PageableDefault(size = 10, sort = "id", direction = Direction.ASC) Pageable pageable,
                       Model model) {
        Page<Teacher> page = service.findPage(pageable);
        Sort.Order o = page.getSort().stream().findFirst().orElse(Sort.Order.by("id"));

        model.addAttribute("title","Home Page (Page)");
        model.addAttribute("page", page);
        model.addAttribute("sort", o.getProperty());
        model.addAttribute("dir", o.getDirection().isAscending() ? "asc" : "desc");
        model.addAttribute("teachers", page.getContent());
        return "index";
    }

    // Добавить 20 случайных учителей
    @GetMapping("/addAuthor")
    public String addAuthor() {
        String[] names = {"John","Jane","Mike","Anna","Sara","Tom","Alex","Kate","Nick","Olga"};
        String[] surn  = {"Smith","Brown","Miller","Davis","Wilson","Taylor","Moore","Clark","Hall","Young"};
        List<Teacher> batch = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            String fn = names[rnd.nextInt(names.length)];
            String ln = surn[rnd.nextInt(surn.length)];
            int age = 20 + rnd.nextInt(41); // 20..60
            batch.add(new Teacher(fn, ln, age));
        }
        service.saveAll(batch);
        return "redirect:/api/teacher/list";
    }

    // Очистить таблицу
    @GetMapping("/clear")
    public String clear() {
        service.deleteAll();
        return "redirect:/api/teacher/list";
    }

    // Удалить одну запись (форма _method=DELETE)
    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteById(id);
        return "redirect:/api/teacher/list";
    }
}
