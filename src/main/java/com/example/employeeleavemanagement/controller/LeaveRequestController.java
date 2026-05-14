package com.example.employeeleavemanagement.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.employeeleavemanagement.dto.LeaveRequestResponse;
import com.example.employeeleavemanagement.dto.PagedResponse;
import com.example.employeeleavemanagement.entity.LeaveRequest;
import com.example.employeeleavemanagement.mapper.ResponseMapper;
import com.example.employeeleavemanagement.service.LeaveRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing leave request operations.
 * Provides endpoints for creating, retrieving, updating, and deleting leave requests.
 */
@RestController
@RequestMapping("/api/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {
    private final LeaveRequestService leaveRequestService;
    private final ResponseMapper responseMapper;
    
    /**
     * Creates a new leave request for an employee.
     * 
     * @param employeeId the ID of the employee requesting leave
     * @param leaveRequestDTO the leave request data
     * @return ResponseEntity containing the created leave request response
     */
    @PostMapping("/employees/{employeeId}")
    public ResponseEntity<LeaveRequestResponse> createLeaveRequest(
            @PathVariable Long employeeId,
            @Valid @RequestBody com.example.employeeleavemanagement.dto.LeaveRequest leaveRequestDTO){
        LeaveRequest created = leaveRequestService.createLeaveRequest(employeeId, leaveRequestDTO);
        return ResponseEntity.ok(responseMapper.toLeaveRequestResponse(created));
    }
    
    /**
     * Retrieves all leave requests with pagination support.
     * 
     * @param page the page number (default: 0)
     * @param size the page size (default: 10)
     * @param sortBy the field to sort by (default: id)
     * @param sortDir the sort direction - asc or desc (default: asc)
     * @return ResponseEntity containing paginated list of leave request responses
     */
    @GetMapping
    public ResponseEntity<PagedResponse<LeaveRequestResponse>> getAllLeaveRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<LeaveRequest> requestPage = leaveRequestService.getAllLeaveRequestsPaginated(pageable);
        List<LeaveRequestResponse> content = responseMapper.toLeaveRequestResponseList(requestPage.getContent());
        PagedResponse<LeaveRequestResponse> pagedResponse = responseMapper.toPagedResponse(requestPage, content);
        
        return ResponseEntity.ok(pagedResponse);
    }
    
    /**
     * Retrieves a leave request by its ID.
     * 
     * @param id the leave request ID
     * @return ResponseEntity containing the leave request response
     */
    @GetMapping("/{id}")
    public ResponseEntity<LeaveRequestResponse> getLeaveRequestById(@PathVariable Long id){
        LeaveRequest request = leaveRequestService.getLeaveRequestById(id);
        return ResponseEntity.ok(responseMapper.toLeaveRequestResponse(request));
    }
    
    /**
     * Deletes a leave request by its ID.
     * 
     * @param id the leave request ID
     * @return ResponseEntity with no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeaveRequest(@PathVariable Long id){
        leaveRequestService.deleteLeaveRequest(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Updates an existing leave request.
     * 
     * @param id the leave request ID to update
     * @param leaveRequestDTO the updated leave request data
     * @return ResponseEntity containing the updated leave request response
     */
    @PutMapping("/{id}")
    public ResponseEntity<LeaveRequestResponse> updateLeaveRequest(
            @PathVariable Long id, 
            @Valid @RequestBody com.example.employeeleavemanagement.dto.LeaveRequest leaveRequestDTO){
        leaveRequestService.updateLeaveRequest(id, leaveRequestDTO);
        LeaveRequest updated = leaveRequestService.getLeaveRequestById(id);
        return ResponseEntity.ok(responseMapper.toLeaveRequestResponse(updated));
    }
    
    /**
     * Retrieves all leave requests for a specific employee.
     * 
     * @param employeeId the employee ID
     * @return ResponseEntity containing list of leave request responses
     */
    @GetMapping("/employees/{employeeId}")
    public ResponseEntity<List<LeaveRequestResponse>> getLeaveRequestsByEmployeeId(@PathVariable Long employeeId){
        List<LeaveRequest> requests = leaveRequestService.getLeaveRequestsByEmployeeId(employeeId);
        return ResponseEntity.ok(responseMapper.toLeaveRequestResponseList(requests));
    }
}
