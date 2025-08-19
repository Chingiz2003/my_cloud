package com.example.demo.controller;

import com.example.demo.entity.Employee;
import com.example.demo.service.DepartmentService;
import com.example.demo.service.EmployeeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    public EmployeeController(EmployeeService employeeService,
                              DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    // список сотрудников (с простым фильтром по ФИО)
    @GetMapping
    public String list(Model model, @RequestParam(name = "q", required = false) String q) {
        var all = employeeService.findAll();
        if (q != null && !q.isBlank()) {
            var qq = q.trim().toLowerCase();
            all = all.stream()
                     .filter(e -> e.getFullName() != null && e.getFullName().toLowerCase().contains(qq))
                     .toList();
            model.addAttribute("query", q);
        } else {
            model.addAttribute("query", "");
        }
        model.addAttribute("employees", all);
        return "employees/list";
    }

    // форма создания
    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("employee")) {
            model.addAttribute("employee", new Employee());
        }
        model.addAttribute("mode", "create");
        model.addAttribute("departments", departmentService.findAll());
        return "employees/form";
    }

    // создание
    @PostMapping
    public String create(@ModelAttribute("employee") Employee employee, Model model) {
        try {
            employeeService.save(employee);
            return "redirect:/employees";
        } catch (RuntimeException ex) { // при необходимости замените на ваши BusinessException
            model.addAttribute("mode", "create");
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "employees/form";
        }
    }

    // форма редактирования
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("employee", employeeService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Сотрудник не найден: id=" + id)));
        model.addAttribute("mode", "edit");
        model.addAttribute("departments", departmentService.findAll());
        return "employees/form";
    }

    // обновление
    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id,
                         @ModelAttribute("employee") Employee employee,
                         Model model) {
        try {
            employee.setId(id);
            employeeService.save(employee);
            return "redirect:/employees";
        } catch (RuntimeException ex) {
            model.addAttribute("mode", "edit");
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "employees/form";
        }
    }

    // удаление
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        employeeService.deleteById(id);
        return "redirect:/employees";
    }
}
