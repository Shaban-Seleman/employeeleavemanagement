package com.example.employeeleavemanagement.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.employeeleavemanagement.dto.EmployeeRequest;
import com.example.employeeleavemanagement.entity.Employee;
import com.example.employeeleavemanagement.exception.ResourceNotFoundException;
import com.example.employeeleavemanagement.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);
    private final EmployeeRepository employeeRepository;
    
    public Employee createEmployee(EmployeeRequest employeeRequest) {
        log.info("Creating new employee with email: {}", employeeRequest.getEmail());
        Employee employee = new Employee();
        employee.setName(employeeRequest.getName());
        employee.setEmail(employeeRequest.getEmail());
        employee.setDepartment(employeeRequest.getDepartment());
        Employee saved = employeeRepository.save(employee);
        log.info("Employee created successfully with id: {}", saved.getId());
        return saved;
    }

    public List<Employee> getAllEmployees() {
        log.debug("Fetching all employees");
        return employeeRepository.findAll();
    }
    
    public Page<Employee> getAllEmployeesPaginated(Pageable pageable) {
        log.debug("Fetching employees with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return employeeRepository.findAll(pageable);
    }
    
    public Employee getEmployeeById(Long id) {
        log.debug("Fetching employee by id: {}", id);
        return employeeRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Employee not found with id: {}", id);
                return new ResourceNotFoundException("Employee not found with id: " + id);
            });
    }

    public void deleteEmployee(Long id) {
        log.info("Deleting employee with id: {}", id);
        if(!employeeRepository.existsById(id)) {
            log.warn("Attempted to delete non-existent employee with id: {}", id);
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
        log.info("Employee deleted successfully with id: {}", id);
    }

    public void updateEmployee(Long id, EmployeeRequest employeeRequest) { 
        log.info("Updating employee with id: {}", id);
        Employee existingEmployee = employeeRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Employee not found for update with id: {}", id);
                return new ResourceNotFoundException("Employee not found with id: " + id);
            });
        existingEmployee.setName(employeeRequest.getName());
        existingEmployee.setEmail(employeeRequest.getEmail());
        existingEmployee.setDepartment(employeeRequest.getDepartment());
        employeeRepository.save(existingEmployee);
        log.info("Employee updated successfully with id: {}", id);
    }
}
