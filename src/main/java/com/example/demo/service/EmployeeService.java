package com.example.demo.service;

import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    // Конструктор через внедрение зависимости
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Получить всех сотрудников
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    // Найти сотрудника по ID
    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    // Сохранить или обновить сотрудника
    public Employee save(Employee employee) {
        return employeeRepository.save(employee);
    }

    // Удалить сотрудника по ID
    public void deleteById(Long id) {
        employeeRepository.deleteById(id);
    }

    // Пример: поиск по отделу
    public List<Employee> findByDepartmentId(Long departmentId) {
        return employeeRepository.findAll().stream()
                .filter(e -> e.getDepartment() != null && departmentId.equals(e.getDepartment().getId()))
                .toList();
    }
}
