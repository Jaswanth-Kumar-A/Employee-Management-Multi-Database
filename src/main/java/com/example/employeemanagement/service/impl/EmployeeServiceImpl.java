package com.example.employeemanagement.service.impl;

import com.example.employeemanagement.dto.AuditResponseDTO;
import com.example.employeemanagement.dto.EmployeeRequestDTO;
import com.example.employeemanagement.dto.EmployeeResponseDTO;
import com.example.employeemanagement.exception.DatabaseOperationException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.mapper.EmployeeMapper;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.model.EmployeeAudit;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.mongo.EmployeeAuditRepository;
import com.example.employeemanagement.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    private final EmployeeAuditRepository employeeAuditRepository;
    private final ObjectMapper objectMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeAuditRepository employeeAuditRepository, ObjectMapper objectMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeAuditRepository = employeeAuditRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public EmployeeResponseDTO registerEmployee(EmployeeRequestDTO request) {
        Employee model = EmployeeMapper.toModel(request);
        try {
            Employee saved = employeeRepository.save(model);

            saveAuditSafely(saved, "CREATED", "Employee created");

            logger.info("Employee Created: id={}", saved.getEmployeeId());
            return EmployeeMapper.toDto(saved);
        } catch (DataAccessException dae) {
            logger.error("DB error while creating employee", dae);
            throw new DatabaseOperationException("Failed to create employee");
        }
    }

    @Override
    public EmployeeResponseDTO getEmployeeById(Long id) {
        Employee e = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        logger.info("Employee Retrieved: id={}", id);
        return EmployeeMapper.toDto(e);
    }

    @Override
    public List<EmployeeResponseDTO> getAllEmployees() {
        List<Employee> list = employeeRepository.findAll();
        return list.stream().map(EmployeeMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request) {
        Employee existing = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        existing.setFirstName(request.getFirstName());
        existing.setLastName(request.getLastName());
        existing.setAddress(request.getAddress());
        existing.setSalary(request.getSalary());
        existing.setJoiningDate(request.getJoiningDate());
        try {
            Employee updated = employeeRepository.update(existing);
            if (updated == null) {
                throw new DatabaseOperationException("Failed to update employee");
            }

            saveAuditSafely(updated, "UPDATED", "Employee updated");

            logger.info("Employee Updated: id={}", id);
            return EmployeeMapper.toDto(updated);
        } catch (DataAccessException dae) {
            logger.error("DB error while updating employee", dae);
            throw new DatabaseOperationException("Failed to update employee");
        }
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee existing = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        try {
            employeeRepository.delete(id);

            saveAuditSafely(existing, "DELETED", "Employee deleted");
            logger.info("Employee Deleted: id={}", id);
        } catch (DataAccessException dae) {
            logger.error("DB error while deleting employee", dae);
            throw new DatabaseOperationException("Failed to delete employee");
        }
    }

    private void saveAuditSafely(Employee employee, String operationType, String remarks) {
        try {
            Map<String, Object> empMap = objectMapper.convertValue(employee, Map.class);
            EmployeeAudit audit = new EmployeeAudit(employee.getEmployeeId(), operationType, LocalDateTime.now(), empMap, remarks);
            employeeAuditRepository.saveAudit(audit);
        } catch (DataAccessException | IllegalArgumentException ex) {
            logger.warn("Mongo audit save failed for employeeId={} operation={}", employee.getEmployeeId(), operationType, ex);
        }
    }

    @Override
    public List<AuditResponseDTO> getEmployeeAuditHistory(Long employeeId) {
        List<EmployeeAudit> audits = employeeAuditRepository.findAuditHistory(employeeId);
        return audits.stream().map(a -> {
            AuditResponseDTO dto = new AuditResponseDTO();
            dto.setId(a.getId());
            dto.setEmployeeId(a.getEmployeeId());
            dto.setOperationType(a.getOperationType());
            dto.setOperationDate(a.getOperationDate());
            dto.setEmployeeData(a.getEmployeeData());
            dto.setRemarks(a.getRemarks());
            return dto;
        }).collect(Collectors.toList());
    }
}
