package com.example.employeemanagement.repository.mongo;

import com.example.employeemanagement.model.EmployeeAudit;

import java.util.List;

public interface EmployeeAuditRepository {

    EmployeeAudit saveAudit(EmployeeAudit audit);

    List<EmployeeAudit> findAuditHistory(Long employeeId);
}
