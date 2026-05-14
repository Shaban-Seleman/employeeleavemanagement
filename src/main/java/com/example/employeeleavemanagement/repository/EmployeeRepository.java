package com.example.employeeleavemanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.employeeleavemanagement.entity.Employee;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    @Query("SELECT DISTINCT e FROM Employee e LEFT JOIN FETCH e.leaveRequests")
    List<Employee> findAllWithLeaveRequests();
    
    Page<Employee> findAll(Pageable pageable);
}
