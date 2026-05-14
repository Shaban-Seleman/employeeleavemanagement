package com.example.employeeleavemanagement.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.employeeleavemanagement.entity.Employee;
import com.example.employeeleavemanagement.entity.LeaveRequest;
import com.example.employeeleavemanagement.entity.LeaveStatus;
import com.example.employeeleavemanagement.exception.ResourceNotFoundException;
import com.example.employeeleavemanagement.repository.LeaveRequestRepository;
import com.example.employeeleavemanagement.validator.LeaveRequestValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LeaveRequestService {
    private static final Logger log = LoggerFactory.getLogger(LeaveRequestService.class);
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeService employeeService;
    private final LeaveRequestValidator leaveRequestValidator;
    
    public LeaveRequest createLeaveRequest(Long employeeId, com.example.employeeleavemanagement.dto.LeaveRequest leaveRequestDTO) {
        log.info("Creating leave request for employee id: {}", employeeId);
        // Validate business rules
        leaveRequestValidator.validateLeaveRequest(leaveRequestDTO);
        
        Employee employee = employeeService.getEmployeeById(employeeId);
        
        // Check for overlapping leave requests
        List<LeaveRequest> existingRequests = employee.getLeaveRequests();
        if (existingRequests != null) {
            leaveRequestValidator.validateNoOverlap(existingRequests, 
                leaveRequestDTO.getStartDate(), leaveRequestDTO.getEndDate());
        }
        
        LeaveRequest newLeaveRequest = new LeaveRequest();
        newLeaveRequest.setEmployee(employee);
        newLeaveRequest.setReason(leaveRequestDTO.getReason());
        newLeaveRequest.setStartDate(leaveRequestDTO.getStartDate());
        newLeaveRequest.setEndDate(leaveRequestDTO.getEndDate());
        newLeaveRequest.setStatus(LeaveStatus.PENDING);
        LeaveRequest saved = leaveRequestRepository.save(newLeaveRequest);
        log.info("Leave request created successfully with id: {}", saved.getId());
        return saved;
    }
public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }
    
    public Page<LeaveRequest> getAllLeaveRequestsPaginated(Pageable pageable) {
        return leaveRequestRepository.findAll(pageable);
    }

    public LeaveRequest getLeaveRequestById(Long id) {
        return leaveRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
    }

    public void deleteLeaveRequest(Long id) {
        log.info("Deleting leave request with id: {}", id);
        if(!leaveRequestRepository.existsById(id)) {
            log.warn("Attempted to delete non-existent leave request with id: {}", id);
            throw new ResourceNotFoundException("Leave request not found with id: " + id);
        }
        leaveRequestRepository.deleteById(id);
        log.info("Leave request deleted successfully with id: {}", id);
    }

    public void updateLeaveRequest(Long id, com.example.employeeleavemanagement.dto.LeaveRequest leaveRequestDTO) { 
        log.info("Updating leave request with id: {}", id);
        LeaveRequest existingLeaveRequest = leaveRequestRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Leave request not found for update with id: {}", id);
                return new ResourceNotFoundException("Leave request not found with id: " + id);
            });
        existingLeaveRequest.setReason(leaveRequestDTO.getReason());
        existingLeaveRequest.setStartDate(leaveRequestDTO.getStartDate());
        existingLeaveRequest.setEndDate(leaveRequestDTO.getEndDate());
        leaveRequestRepository.save(existingLeaveRequest);
        log.info("Leave request updated successfully with id: {}", id);
    }
    public List<LeaveRequest> getLeaveRequestsByEmployeeId(Long employeeId) {
        log.debug("Fetching leave requests for employee id: {}", employeeId);
        Employee employee = employeeService.getEmployeeById(employeeId);
        return employee.getLeaveRequests();
    }
    public void approveLeaveRequest(Long id) {
        log.info("Approving leave request with id: {}", id);
        LeaveRequest leaveRequest = getLeaveRequestById(id);
        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequestRepository.save(leaveRequest);
        log.info("Leave request approved successfully with id: {}", id);
    }
    public void rejectLeaveRequest(Long id) {
        log.info("Rejecting leave request with id: {}", id);
        LeaveRequest leaveRequest = getLeaveRequestById(id);
        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequestRepository.save(leaveRequest);
        log.info("Leave request rejected successfully with id: {}", id);
    }
    public List<LeaveRequest> getLeaveRequestsByStatus(String status) {
        return leaveRequestRepository.findByStatus(LeaveStatus.valueOf(status.toUpperCase()));
    }
    public List<LeaveRequest> getLeaveRequestsByEmployeeIdAndStatus(Long employeeId, String status) {
        return leaveRequestRepository.findByEmployeeIdAndStatus(employeeId, LeaveStatus.valueOf(status.toUpperCase()));
    }
    public List<LeaveRequest> getLeaveRequestsByEmployeeIdAndDateRange(Long employeeId, String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        return leaveRequestRepository.findByEmployeeIdAndDateRange(employeeId, start, end);
    }
    public List<LeaveRequest> getLeaveRequestsByDateRange(String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        return leaveRequestRepository.findByDateRange(start, end);
    }
    public List<LeaveRequest> getLeaveRequestsByEmployeeDepartment(String department) {
        return leaveRequestRepository.findByEmployeeDepartment(department);
    }
    

}
