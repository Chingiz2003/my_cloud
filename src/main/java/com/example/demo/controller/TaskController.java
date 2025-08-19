package com.example.demo.controller;

import com.example.demo.entity.Task;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.service.EmployeeService;
import com.example.demo.service.ProjectService;
import com.example.demo.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final ProjectService projectService;
    private final EmployeeService employeeService;

    public TaskController(TaskService taskService,
                          ProjectService projectService,
                          EmployeeService employeeService) {
        this.taskService = taskService;
        this.projectService = projectService;
        this.employeeService = employeeService;
    }

    // список задач, простой фильтр по заголовку
    @GetMapping
    public String list(Model model,
                       @RequestParam(name = "q", required = false) String q) {
        var all = taskService.findAll();
        if (q != null && !q.isBlank()) {
            var qq = q.trim().toLowerCase();
            all = all.stream()
                    .filter(t -> t.getTitle() != null && t.getTitle().toLowerCase().contains(qq))
                    .toList();
            model.addAttribute("query", q);
        } else {
            model.addAttribute("query", "");
        }
        model.addAttribute("tasks", all);
        return "tasks/list";
    }

    // форма создания
    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("task")) {
            model.addAttribute("task", new Task());
        }
        model.addAttribute("mode", "create");
        model.addAttribute("projects", projectService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "tasks/form";
    }

    // создание
    @PostMapping
    public String create(@ModelAttribute("task") Task task,
                         @RequestParam(name = "projectId") Long projectId,
                         @RequestParam(name = "assigneeId", required = false) Long assigneeId,
                         Model model) {
        try {
            taskService.create(task, projectId, assigneeId);
            return "redirect:/tasks";
        } catch (BusinessException | NotFoundException ex) {
            model.addAttribute("mode", "create");
            model.addAttribute("projects", projectService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "tasks/form";
        }
    }

    // форма редактирования
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        try {
            model.addAttribute("task", taskService.getById(id));
            model.addAttribute("mode", "edit");
            model.addAttribute("projects", projectService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            return "tasks/form";
        } catch (NotFoundException ex) {
            model.addAttribute("error", ex.getMessage());
            return "tasks/list";
        }
    }

    // обновление (включая смену проекта/исполнителя)
    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id,
                         @ModelAttribute("task") Task task,
                         @RequestParam(name = "projectId") Long projectId,
                         @RequestParam(name = "assigneeId", required = false) Long assigneeId,
                         Model model) {
        try {
            taskService.update(id, task, projectId, assigneeId);
            return "redirect:/tasks";
        } catch (BusinessException | NotFoundException ex) {
            model.addAttribute("mode", "edit");
            model.addAttribute("projects", projectService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "tasks/form";
        }
    }

    // отметить выполненной/не выполненной
    @PostMapping("/{id}/complete")
    public String setCompleted(@PathVariable("id") Long id,
                               @RequestParam(name = "completed") boolean completed) {
        taskService.setCompleted(id, completed);
        return "redirect:/tasks";
    }

    // удаление
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        taskService.delete(id);
        return "redirect:/tasks";
    }
}
