package com.example.employeeleavemanagement.mapper;

import com.example.employeeleavemanagement.dto.EmployeeResponse;
import com.example.employeeleavemanagement.dto.LeaveRequestResponse;
import com.example.employeeleavemanagement.dto.PagedResponse;
import com.example.employeeleavemanagement.entity.Employee;
import com.example.employeeleavemanagement.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ResponseMapper {
    
    public EmployeeResponse toEmployeeResponse(Employee employee) {
        if (employee == null) {
            return null;
        }
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());
        response.setDepartment(employee.getDepartment());
        response.setCreatedAt(employee.getCreatedAt());
        response.setUpdatedAt(employee.getUpdatedAt());
        return response;
    }
    
    public List<EmployeeResponse> toEmployeeResponseList(List<Employee> employees) {
        if (employees == null) {
            return List.of();
        }
        return employees.stream()
                .map(this::toEmployeeResponse)
                .collect(Collectors.toList());
    }
    
    public LeaveRequestResponse toLeaveRequestResponse(LeaveRequest leaveRequest) {
        if (leaveRequest == null) {
            return null;
        }
        LeaveRequestResponse response = new LeaveRequestResponse();
        response.setId(leaveRequest.getId());
        response.setReason(leaveRequest.getReason());
        response.setStartDate(leaveRequest.getStartDate());
        response.setEndDate(leaveRequest.getEndDate());
        response.setStatus(leaveRequest.getStatus());
        response.setCreatedAt(leaveRequest.getCreatedAt());
        response.setUpdatedAt(leaveRequest.getUpdatedAt());
        
        if (leaveRequest.getEmployee() != null) {
            response.setEmployeeId(leaveRequest.getEmployee().getId());
            response.setEmployeeName(leaveRequest.getEmployee().getName());
            response.setEmployeeDepartment(leaveRequest.getEmployee().getDepartment());
        }
        
        return response;
    }
    
    public List<LeaveRequestResponse> toLeaveRequestResponseList(List<LeaveRequest> leaveRequests) {
        if (leaveRequests == null) {
            return List.of();
        }
        return leaveRequests.stream()
                .map(this::toLeaveRequestResponse)
                .collect(Collectors.toList());
    }
    
    public <T, U> PagedResponse<U> toPagedResponse(Page<T> page, List<U> content) {
        PagedResponse<U> pagedResponse = new PagedResponse<>();
        pagedResponse.setContent(content);
        pagedResponse.setPage(page.getNumber());
        pagedResponse.setSize(page.getSize());
        pagedResponse.setTotalElements(page.getTotalElements());
        pagedResponse.setTotalPages(page.getTotalPages());
        pagedResponse.setLast(page.isLast());
        return pagedResponse;
    }
}
