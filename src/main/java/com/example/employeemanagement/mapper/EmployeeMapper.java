package com.example.employeemanagement.mapper;

import com.example.employeemanagement.dto.EmployeeRequestDTO;
import com.example.employeemanagement.dto.EmployeeResponseDTO;
import com.example.employeemanagement.model.Employee;

public class EmployeeMapper {

    public static Employee toModel(EmployeeRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Employee e = new Employee();
        e.setFirstName(dto.getFirstName());
        e.setLastName(dto.getLastName());
        e.setAddress(dto.getAddress());
        e.setSalary(dto.getSalary());
        e.setJoiningDate(dto.getJoiningDate());
        return e;
    }

    public static EmployeeResponseDTO toDto(Employee e) {
        if (e == null) {
            return null;
        }
        EmployeeResponseDTO dto = new EmployeeResponseDTO();
        dto.setEmployeeId(e.getEmployeeId());
        dto.setFirstName(e.getFirstName());
        dto.setLastName(e.getLastName());
        dto.setAddress(e.getAddress());
        dto.setSalary(e.getSalary());
        dto.setJoiningDate(e.getJoiningDate());
        return dto;
    }
}
