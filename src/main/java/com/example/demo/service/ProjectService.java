package com.example.demo.service;

import com.example.demo.entity.Client;
import com.example.demo.entity.Employee;
import com.example.demo.entity.Project;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.ClientRepository;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final TaskRepository taskRepository;
    private final DocumentRepository documentRepository;

    public ProjectService(ProjectRepository projectRepository,
                          ClientRepository clientRepository,
                          EmployeeRepository employeeRepository,
                          TaskRepository taskRepository,
                          DocumentRepository documentRepository) {
        this.projectRepository = projectRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.taskRepository = taskRepository;
        this.documentRepository = documentRepository;
    }

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public Project getById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Проект не найден: id=" + id));
    }

    @Transactional
    public Project create(Project dto, Long clientId, List<Long> employeeIds) {
        validateNameAndDates(dto.getName(), dto.getStartDate(), dto.getEndDate());

        if (projectRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new BusinessException("Проект с таким названием уже существует: " + dto.getName());
        }

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Клиент не найден: id=" + clientId));

        Project p = new Project();
        p.setName(dto.getName().trim());
        p.setStartDate(dto.getStartDate());
        p.setEndDate(dto.getEndDate());
        p.setClient(client);

        if (employeeIds != null && !employeeIds.isEmpty()) {
            Set<Employee> set = new HashSet<>();
            for (Long eid : employeeIds) {
                Employee e = employeeRepository.findById(eid)
                        .orElseThrow(() -> new NotFoundException("Сотрудник не найден: id=" + eid));
                set.add(e);
            }
            p.setEmployees(set.stream().toList());
        }

        return projectRepository.save(p);
    }

    @Transactional
    public Project update(Long id, Project dto, Long clientId, List<Long> employeeIds) {
        Project existing = getById(id);
        validateNameAndDates(dto.getName(), dto.getStartDate(), dto.getEndDate());

        projectRepository.findByNameIgnoreCase(dto.getName().trim()).ifPresent(found -> {
            if (!found.getId().equals(id)) {
                throw new BusinessException("Проект с таким названием уже существует: " + dto.getName());
            }
        });

        if (clientId != null) {
            Client client = clientRepository.findById(clientId)
                    .orElseThrow(() -> new NotFoundException("Клиент не найден: id=" + clientId));
            existing.setClient(client);
        }

        existing.setName(dto.getName().trim());
        existing.setStartDate(dto.getStartDate());
        existing.setEndDate(dto.getEndDate());

        if (employeeIds != null) {
            Set<Employee> set = new HashSet<>();
            for (Long eid : employeeIds) {
                Employee e = employeeRepository.findById(eid)
                        .orElseThrow(() -> new NotFoundException("Сотрудник не найден: id=" + eid));
                set.add(e);
            }
            existing.setEmployees(set.stream().toList());
        }

        return projectRepository.save(existing);
    }

    @Transactional
    public void addEmployee(Long projectId, Long employeeId) {
        Project p = getById(projectId);
        Employee e = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Сотрудник не найден: id=" + employeeId));
        Set<Employee> set = new HashSet<>(p.getEmployees() == null ? List.of() : p.getEmployees());
        set.add(e);
        p.setEmployees(set.stream().toList());
        projectRepository.save(p);
    }

    @Transactional
    public void removeEmployee(Long projectId, Long employeeId) {
        Project p = getById(projectId);
        if (p.getEmployees() == null || p.getEmployees().isEmpty()) return;
        p.setEmployees(p.getEmployees().stream()
                .filter(emp -> !emp.getId().equals(employeeId))
                .toList());
        projectRepository.save(p);
    }

    @Transactional
    public void delete(Long id) {
        Project p = getById(id);
        long tasks = taskRepository.countByProjectId(id);
        long docs = documentRepository.countByProjectId(id);
        if (tasks > 0 || docs > 0) {
            throw new BusinessException("Нельзя удалить проект: имеются связанные задачи (" + tasks +
                    ") и/или документы (" + docs + ")");
        }
        projectRepository.deleteById(id);
    }

    private void validateNameAndDates(String name, LocalDate start, LocalDate end) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("Наименование проекта не может быть пустым");
        }
        if (start != null && end != null && end.isBefore(start)) {
            throw new BusinessException("Дата завершения не может быть раньше даты начала");
        }
    }
}
