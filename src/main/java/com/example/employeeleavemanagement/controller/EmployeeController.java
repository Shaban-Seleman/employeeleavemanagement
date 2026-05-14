package com.example.employeeleavemanagement.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.employeeleavemanagement.dto.EmployeeRequest;
import com.example.employeeleavemanagement.dto.EmployeeResponse;
import com.example.employeeleavemanagement.dto.LeaveRequestResponse;
import com.example.employeeleavemanagement.dto.PagedResponse;
import com.example.employeeleavemanagement.entity.Employee;
import com.example.employeeleavemanagement.mapper.ResponseMapper;
import com.example.employeeleavemanagement.service.EmployeeService;
import com.example.employeeleavemanagement.service.LeaveRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing employee operations.
 * Provides endpoints for creating, retrieving employees,
 * and managing leave requests associated with employees.
 */
@RestController
@RequestMapping("/api/leave-management/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;
    private final LeaveRequestService leaveRequestService;
    private final ResponseMapper responseMapper;
    
    /**
     * Creates a new employee.
     * 
     * @param employeeRequest the employee data to create
     * @return ResponseEntity containing the created employee response
     */
    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeRequest employeeRequest) {
        Employee created = employeeService.createEmployee(employeeRequest);
        return ResponseEntity.ok(responseMapper.toEmployeeResponse(created));
    }
    
    /**
     * Retrieves all employees with pagination support.
     * 
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @param sortBy the field to sort by (default: id)
     * @param sortDir the sort direction - asc or desc (default: asc)
     * @return ResponseEntity containing paginated list of employee responses
     */
    @GetMapping
    public ResponseEntity<PagedResponse<EmployeeResponse>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Employee> employeePage = employeeService.getAllEmployeesPaginated(pageable);
        List<EmployeeResponse> content = responseMapper.toEmployeeResponseList(employeePage.getContent());
        PagedResponse<EmployeeResponse> pagedResponse = responseMapper.toPagedResponse(employeePage, content);
        
        return ResponseEntity.ok(pagedResponse);
    }
    
    /**
     * Retrieves an employee by their ID.
     * 
     * @param id the employee ID
     * @return ResponseEntity containing the employee response
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(responseMapper.toEmployeeResponse(employee));
    }
    
    /**
     * Retrieves all leave requests for a specific employee.
     * 
     * @param id the employee ID
     * @return ResponseEntity containing list of leave request responses
     */
    @GetMapping("/{id}/leave-requests") 
    public ResponseEntity<List<LeaveRequestResponse>> getLeaveRequestsByEmployeeId(@PathVariable Long id) {
        List<com.example.employeeleavemanagement.entity.LeaveRequest> requests = leaveRequestService.getLeaveRequestsByEmployeeId(id);
        return ResponseEntity.ok(responseMapper.toLeaveRequestResponseList(requests));
    }
    
    /**
     * Retrieves leave requests for an employee filtered by status.
     * 
     * @param id the employee ID
     * @param status the leave request status to filter by
     * @return ResponseEntity containing filtered list of leave request responses
     */
    @GetMapping("/{id}/leave-requests/{status}")
    public ResponseEntity<List<LeaveRequestResponse>> getLeaveRequestsByEmployeeIdAndStatus(
            @PathVariable Long id, @PathVariable String status) {
        List<com.example.employeeleavemanagement.entity.LeaveRequest> requests = leaveRequestService.getLeaveRequestsByEmployeeIdAndStatus(id, status);
        return ResponseEntity.ok(responseMapper.toLeaveRequestResponseList(requests));
    }
    
    /**
     * Retrieves leave requests for an employee within a date range.
     * 
     * @param id the employee ID
     * @param startDate the start date (inclusive) in YYYY-MM-DD format
     * @param endDate the end date (inclusive) in YYYY-MM-DD format
     * @return ResponseEntity containing filtered list of leave request responses
     */
    @GetMapping("/{id}/leave-requests/{startDate}/{endDate}")
    public ResponseEntity<List<LeaveRequestResponse>> getLeaveRequestsByEmployeeIdAndDateRange(
            @PathVariable Long id, @PathVariable String startDate, @PathVariable String endDate) {
        List<com.example.employeeleavemanagement.entity.LeaveRequest> requests = leaveRequestService.getLeaveRequestsByEmployeeIdAndDateRange(id, startDate, endDate);
        return ResponseEntity.ok(responseMapper.toLeaveRequestResponseList(requests));
    }
    
    /**
     * Approves a pending leave request.
     * 
     * @param id the leave request ID
     * @return ResponseEntity with no content
     */
    @PutMapping("/leave-requests/{id}/approve")
    public ResponseEntity<Void> approveLeaveRequest(@PathVariable Long id) {
        leaveRequestService.approveLeaveRequest(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Rejects a pending leave request.
     * 
     * @param id the leave request ID
     * @return ResponseEntity with no content
     */
    @PutMapping("/leave-requests/{id}/reject")
    public ResponseEntity<Void> rejectLeaveRequest(@PathVariable Long id) {
        leaveRequestService.rejectLeaveRequest(id);
        return ResponseEntity.ok().build();
    }
}
