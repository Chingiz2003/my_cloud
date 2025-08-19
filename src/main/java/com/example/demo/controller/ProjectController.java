package com.example.demo.controller;

import com.example.demo.entity.Project;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.service.ClientService;
import com.example.demo.service.EmployeeService;
import com.example.demo.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ClientService clientService;
    private final EmployeeService employeeService;

    public ProjectController(ProjectService projectService,
            ClientService clientService,
            EmployeeService employeeService) {
        this.projectService = projectService;
        this.clientService = clientService;
        this.employeeService = employeeService;
    }

    // список проектов + поиск по названию
    @GetMapping
    public String list(Model model, @RequestParam(name = "q", required = false) String q) {
        var all = projectService.findAll();
        if (q != null && !q.isBlank()) {
            var qq = q.trim().toLowerCase();
            all = all.stream()
                    .filter(p -> p.getName() != null && p.getName().toLowerCase().contains(qq))
                    .toList();
            model.addAttribute("query", q);
        } else {
            model.addAttribute("query", "");
        }
        model.addAttribute("projects", all);
        return "projects/list";
    }

    // форма создания
    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("project")) {
            model.addAttribute("project", new Project());
        }
        model.addAttribute("mode", "create");
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "projects/form";
    }

    // создание
    @PostMapping
    public String create(@ModelAttribute("project") Project project,
            @RequestParam(name = "clientId") Long clientId,
            @RequestParam(name = "employeeIds", required = false) java.util.List<Long> employeeIds,
            Model model) {
        try {
            projectService.create(project, clientId, employeeIds);
            return "redirect:/projects";
        } catch (BusinessException ex) {
            model.addAttribute("mode", "create");
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "projects/form";
        }
    }

    // обновление
    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id,
            @ModelAttribute("project") Project project,
            @RequestParam(name = "clientId") Long clientId,
            @RequestParam(name = "employeeIds", required = false) java.util.List<Long> employeeIds,
            Model model) {
        try {
            projectService.update(id, project, clientId, employeeIds);
            return "redirect:/projects";
        } catch (BusinessException ex) {
            model.addAttribute("mode", "edit");
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "projects/form";
        }
    }

    // форма редактирования
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        try {
            model.addAttribute("project", projectService.getById(id));
            model.addAttribute("mode", "edit");
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            return "projects/form";
        } catch (NotFoundException ex) {
            model.addAttribute("error", ex.getMessage());
            return "projects/list";
        }
    }

    
    // удаление
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        projectService.delete(id);
        return "redirect:/projects";
    }
}
