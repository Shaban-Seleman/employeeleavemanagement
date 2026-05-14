package com.example.employeeleavemanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.employeeleavemanagement.entity.LeaveRequest;
import com.example.employeeleavemanagement.entity.LeaveStatus;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status = :status")
    List<LeaveRequest> findByStatus(@Param("status") LeaveStatus status);
    
    Page<LeaveRequest> findByStatus(@Param("status") LeaveStatus status, Pageable pageable);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.id = :employeeId AND lr.status = :status")
    List<LeaveRequest> findByEmployeeIdAndStatus(@Param("employeeId") Long employeeId, @Param("status") LeaveStatus status);
    
    Page<LeaveRequest> findByEmployeeIdAndStatus(@Param("employeeId") Long employeeId, 
                                                  @Param("status") LeaveStatus status, 
                                                  Pageable pageable);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.id = :employeeId AND lr.startDate >= :startDate AND lr.endDate <= :endDate")
    List<LeaveRequest> findByEmployeeIdAndDateRange(@Param("employeeId") Long employeeId, 
                                                     @Param("startDate") LocalDate startDate, 
                                                     @Param("endDate") LocalDate endDate);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.startDate >= :startDate AND lr.endDate <= :endDate")
    List<LeaveRequest> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    Page<LeaveRequest> findAll(Pageable pageable);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.department = :department")
    List<LeaveRequest> findByEmployeeDepartment(@Param("department") String department);
}
