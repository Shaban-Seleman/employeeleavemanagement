package com.example.employeeleavemanagement.dto;

import com.example.employeeleavemanagement.entity.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequestResponse {
    private Long id;
    private String reason;
    private LocalDate startDate;
    private LocalDate endDate;
    private LeaveStatus status;
    private Long employeeId;
    private String employeeName;
    private String employeeDepartment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
