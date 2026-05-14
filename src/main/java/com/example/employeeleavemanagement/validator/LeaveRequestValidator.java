package com.example.employeeleavemanagement.validator;

import com.example.employeeleavemanagement.dto.LeaveRequest;
import com.example.employeeleavemanagement.exception.BusinessLogicException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class LeaveRequestValidator {
    
    /**
     * Validates business rules for leave requests
     * 
     * @param leaveRequestDTO the leave request to validate
     * @throws BusinessLogicException if validation fails
     */
    public void validateLeaveRequest(LeaveRequest leaveRequestDTO) {
        // Validate that end date is after start date
        if (leaveRequestDTO.getEndDate().isBefore(leaveRequestDTO.getStartDate())) {
            throw new BusinessLogicException("End date must be after start date");
        }
        
        // Validate that dates are not in the past
        LocalDate today = LocalDate.now();
        if (leaveRequestDTO.getStartDate().isBefore(today)) {
            throw new BusinessLogicException("Start date cannot be in the past");
        }
    }
    
    /**
     * Validates that there are no overlapping leave requests
     * 
     * @param existingRequests list of existing leave requests for the employee
     * @param newStartDate start date of the new request
     * @param newEndDate end date of the new request
     * @throws BusinessLogicException if overlap detected
     */
    public void validateNoOverlap(java.util.List<com.example.employeeleavemanagement.entity.LeaveRequest> existingRequests, 
                                   LocalDate newStartDate, LocalDate newEndDate) {
        for (com.example.employeeleavemanagement.entity.LeaveRequest existing : existingRequests) {
            // Check if dates overlap
            if (!newStartDate.isAfter(existing.getEndDate()) && !newEndDate.isBefore(existing.getStartDate())) {
                throw new BusinessLogicException(
                    "Leave request overlaps with existing leave from " + 
                    existing.getStartDate() + " to " + existing.getEndDate()
                );
            }
        }
    }
}
