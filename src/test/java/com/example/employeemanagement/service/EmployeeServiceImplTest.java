package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.EmployeeRequestDTO;
import com.example.employeemanagement.dto.EmployeeResponseDTO;
import com.example.employeemanagement.exception.DatabaseOperationException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.model.EmployeeAudit;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.mongo.EmployeeAuditRepository;
import com.example.employeemanagement.service.impl.EmployeeServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeAuditRepository employeeAuditRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void registerEmployee_shouldSaveEmployeeAndAudit_andReturnResponse() {
        EmployeeRequestDTO request = buildRequest("Ravi", "Kumar", "Bengaluru", 45000.0, LocalDate.of(2022, 6, 1));
        Employee savedEmployee = buildEmployee(1L, "Ravi", "Kumar", "Bengaluru", 45000.0, LocalDate.of(2022, 6, 1));
        Map<String, Object> auditMap = new HashMap<>();

        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);
        when(objectMapper.convertValue(eq(savedEmployee), eq(Map.class))).thenReturn(auditMap);
        when(employeeAuditRepository.saveAudit(any(EmployeeAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponseDTO response = employeeService.registerEmployee(request);

        assertNotNull(response);
        assertEquals(1L, response.getEmployeeId());
        assertEquals("Ravi", response.getFirstName());
        verify(employeeRepository).save(any(Employee.class));
        verify(employeeAuditRepository).saveAudit(any(EmployeeAudit.class));
    }

    @Test
    void registerEmployee_shouldThrowDatabaseOperationException_whenDbFails() {
        EmployeeRequestDTO request = buildRequest("Asha", "Patel", "Ahmedabad", 52000.0, LocalDate.of(2021, 3, 10));
        when(employeeRepository.save(any(Employee.class))).thenThrow(new DataAccessResourceFailureException("db down"));

        assertThrows(DatabaseOperationException.class, () -> employeeService.registerEmployee(request));
        verify(employeeAuditRepository, never()).saveAudit(any(EmployeeAudit.class));
    }

    @Test
    void getEmployeeById_shouldReturnEmployee_whenFound() {
        Employee employee = buildEmployee(2L, "Asha", "Patel", "Ahmedabad", 52000.0, LocalDate.of(2021, 3, 10));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(employee));

        EmployeeResponseDTO response = employeeService.getEmployeeById(2L);

        assertEquals(2L, response.getEmployeeId());
        assertEquals("Asha", response.getFirstName());
        assertEquals("Patel", response.getLastName());
    }

    @Test
    void getEmployeeById_shouldThrowResourceNotFound_whenMissing() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void updateEmployee_shouldUpdateEmployeeAndAudit() {
        Employee existing = buildEmployee(3L, "Sanjay", "Sharma", "New Delhi", 60000.0, LocalDate.of(2020, 11, 20));
        EmployeeRequestDTO request = buildRequest("Sanjay", "Sharma", "Connaught Place, New Delhi", 65000.0, LocalDate.of(2020, 11, 20));
        Employee updated = buildEmployee(3L, "Sanjay", "Sharma", "Connaught Place, New Delhi", 65000.0, LocalDate.of(2020, 11, 20));
        Map<String, Object> auditMap = new HashMap<>();

        when(employeeRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(employeeRepository.update(any(Employee.class))).thenReturn(updated);
        when(objectMapper.convertValue(eq(updated), eq(Map.class))).thenReturn(auditMap);
        when(employeeAuditRepository.saveAudit(any(EmployeeAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponseDTO response = employeeService.updateEmployee(3L, request);

        assertEquals(3L, response.getEmployeeId());
        assertEquals("Connaught Place, New Delhi", response.getAddress());
        assertEquals(65000.0, response.getSalary());
        verify(employeeRepository).update(any(Employee.class));
        verify(employeeAuditRepository).saveAudit(any(EmployeeAudit.class));
    }

    @Test
    void deleteEmployee_shouldDeleteAndAudit() {
        Employee existing = buildEmployee(4L, "Priya", "Nair", "Kochi", 48000.0, LocalDate.of(2023, 2, 14));
        Map<String, Object> auditMap = new HashMap<>();

        when(employeeRepository.findById(4L)).thenReturn(Optional.of(existing));
        doNothing().when(employeeRepository).delete(4L);
        when(objectMapper.convertValue(eq(existing), eq(Map.class))).thenReturn(auditMap);
        when(employeeAuditRepository.saveAudit(any(EmployeeAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> employeeService.deleteEmployee(4L));
        verify(employeeRepository).delete(4L);
        verify(employeeAuditRepository).saveAudit(any(EmployeeAudit.class));
    }

    @Test
    void auditFailure_shouldNotBreakCreateFlow() {
        EmployeeRequestDTO request = buildRequest("Arjun", "Mehta", "Pune", 47000.0, LocalDate.of(2022, 8, 5));
        Employee savedEmployee = buildEmployee(5L, "Arjun", "Mehta", "Pune", 47000.0, LocalDate.of(2022, 8, 5));
        Map<String, Object> auditMap = Collections.singletonMap("employeeId", 5L);

        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);
        when(objectMapper.convertValue(eq(savedEmployee), eq(Map.class))).thenReturn(auditMap);
        doThrow(new DataAccessResourceFailureException("mongo down")).when(employeeAuditRepository).saveAudit(any(EmployeeAudit.class));

        EmployeeResponseDTO response = employeeService.registerEmployee(request);

        assertEquals(5L, response.getEmployeeId());
        verify(employeeRepository).save(any(Employee.class));
        verify(employeeAuditRepository).saveAudit(any(EmployeeAudit.class));
    }

    private EmployeeRequestDTO buildRequest(String firstName, String lastName, String address, Double salary, LocalDate joiningDate) {
        EmployeeRequestDTO request = new EmployeeRequestDTO();
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setAddress(address);
        request.setSalary(salary);
        request.setJoiningDate(joiningDate);
        return request;
    }

    private Employee buildEmployee(Long id, String firstName, String lastName, String address, Double salary, LocalDate joiningDate) {
        Employee employee = new Employee();
        employee.setEmployeeId(id);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setAddress(address);
        employee.setSalary(salary);
        employee.setJoiningDate(joiningDate);
        return employee;
    }
}
