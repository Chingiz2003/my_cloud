package com.example.demo.service;

import com.example.demo.entity.Employee;
import com.example.demo.entity.Project;
import com.example.demo.entity.Task;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    public TaskService(TaskRepository taskRepository,
                       ProjectRepository projectRepository,
                       EmployeeRepository employeeRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    public List<Task> findByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public Task getById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Задача не найдена: id=" + id));
    }

    @Transactional
    public Task create(Task dto, Long projectId, Long assigneeId) {
        validate(dto.getTitle(), dto.getDeadline());
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Проект не найден: id=" + projectId));

        Employee assignee = null;
        if (assigneeId != null) {
            assignee = employeeRepository.findById(assigneeId)
                    .orElseThrow(() -> new NotFoundException("Сотрудник не найден: id=" + assigneeId));
        }

        Task t = new Task();
        t.setTitle(dto.getTitle().trim());
        t.setDescription(dto.getDescription());
        t.setDeadline(dto.getDeadline());
        t.setCompleted(false);
        t.setProject(project);
        t.setAssignee(assignee);
        return taskRepository.save(t);
    }

    @Transactional
    public Task update(Long id, Task dto, Long projectId, Long assigneeId) {
        Task existing = getById(id);
        validate(dto.getTitle(), dto.getDeadline());

        if (projectId != null) {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new NotFoundException("Проект не найден: id=" + projectId));
            existing.setProject(project);
        }
        if (assigneeId != null) {
            Employee assignee = employeeRepository.findById(assigneeId)
                    .orElseThrow(() -> new NotFoundException("Сотрудник не найден: id=" + assigneeId));
            existing.setAssignee(assignee);
        }

        existing.setTitle(dto.getTitle().trim());
        existing.setDescription(dto.getDescription());
        existing.setDeadline(dto.getDeadline());
        // completed меняется отдельно
        return taskRepository.save(existing);
    }

    @Transactional
    public void setCompleted(Long id, boolean completed) {
        Task t = getById(id);
        t.setCompleted(completed);
        taskRepository.save(t);
    }

    @Transactional
    public void reassign(Long id, Long newAssigneeId) {
        Task t = getById(id);
        Employee assignee = employeeRepository.findById(newAssigneeId)
                .orElseThrow(() -> new NotFoundException("Сотрудник не найден: id=" + newAssigneeId));
        t.setAssignee(assignee);
        taskRepository.save(t);
    }

    @Transactional
    public void delete(Long id) {
        taskRepository.deleteById(id);
    }

    private void validate(String title, LocalDate deadline) {
        if (!StringUtils.hasText(title)) {
            throw new BusinessException("Заголовок задачи не может быть пустым");
        }
        // при необходимости: проверка на прошедшие сроки и т.п.
    }
}
