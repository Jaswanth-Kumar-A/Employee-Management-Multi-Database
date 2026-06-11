package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.AuditResponseDTO;
import com.example.employeemanagement.dto.EmployeeRequestDTO;
import com.example.employeemanagement.dto.EmployeeResponseDTO;

import java.util.List;

public interface EmployeeService {

    EmployeeResponseDTO registerEmployee(EmployeeRequestDTO request);

    EmployeeResponseDTO getEmployeeById(Long id);

    List<EmployeeResponseDTO> getAllEmployees();

    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request);

    void deleteEmployee(Long id);

    List<AuditResponseDTO> getEmployeeAuditHistory(Long employeeId);
}
