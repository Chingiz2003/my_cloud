package com.example.demo.controller;

import com.example.demo.entity.Department;
import com.example.demo.service.DepartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    // список отделов
    @GetMapping
    public String list(Model model, @RequestParam(name = "q", required = false) String q) {
        model.addAttribute("departments",
                (q == null || q.isBlank()) ? service.findAll() : service.searchByName(q));
        model.addAttribute("query", q == null ? "" : q);
        return "departments/list";
    }

    // форма создания
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("department", new Department());
        model.addAttribute("mode", "create");
        return "departments/form";
    }

    // сохранение нового отдела
    @PostMapping
    public String create(@ModelAttribute("department") Department d) {
        service.create(d);
        return "redirect:/departments";
    }

    // форма редактирования
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("department", service.getById(id));
        model.addAttribute("mode", "edit");
        return "departments/form";
    }

    // обновление отдела
    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id, @ModelAttribute("department") Department d) {
        service.update(id, d);
        return "redirect:/departments";
    }

    // удаление отдела
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        service.delete(id);
        return "redirect:/departments";
    }
}
