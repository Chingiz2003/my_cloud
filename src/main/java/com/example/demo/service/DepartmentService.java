package com.example.demo.service;

import com.example.demo.entity.Department;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public Department getById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Отдел не найден: id=" + id));
    }

    public List<Department> searchByName(String query) {
        if (!StringUtils.hasText(query)) return findAll();
        final String q = query.trim();
        return departmentRepository.findAll().stream()
                .filter(d -> d.getName() != null && d.getName().toLowerCase().contains(q.toLowerCase()))
                .toList();
    }

    @Transactional
    public Department create(Department dto) {
        validateName(dto.getName());
        final String name = dto.getName().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Отдел с таким названием уже существует: " + name);
        }
        Department dep = new Department();
        dep.setName(name);
        dep.setDescription(dto.getDescription());
        return departmentRepository.save(dep);
    }

    @Transactional
    public Department update(Long id, Department dto) {
        Department existing = getById(id);
        validateName(dto.getName());
        final String name = dto.getName().trim();

        // проверка уникальности (исключая текущий отдел)
        departmentRepository.findByNameIgnoreCase(name).ifPresent(found -> {
            if (!found.getId().equals(id)) {
                throw new BusinessException("Отдел с таким названием уже существует: " + name);
            }
        });

        existing.setName(name);
        existing.setDescription(dto.getDescription());
        return departmentRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Department dep = getById(id);
        long employees = employeeRepository.countByDepartmentId(dep.getId());
        if (employees > 0) {
            throw new BusinessException(
                "Нельзя удалить отдел, к которому привязаны сотрудники: " + employees + " шт."
            );
        }
        departmentRepository.deleteById(id);
    }

    private void validateName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("Название отдела не может быть пустым");
        }
    }
}
