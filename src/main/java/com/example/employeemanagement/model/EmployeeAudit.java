package com.example.employeemanagement.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "employee_audit")
public class EmployeeAudit {

    @Id
    private String id;
    private Long employeeId;
    private String operationType; // CREATED, UPDATED, DELETED
    private LocalDateTime operationDate;
    private Map<String, Object> employeeData;
    private String remarks;

    public EmployeeAudit() {
    }

    public EmployeeAudit(Long employeeId, String operationType, LocalDateTime operationDate, Map<String, Object> employeeData, String remarks) {
        this.employeeId = employeeId;
        this.operationType = operationType;
        this.operationDate = operationDate;
        this.employeeData = employeeData;
        this.remarks = remarks;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public LocalDateTime getOperationDate() {
        return operationDate;
    }

    public void setOperationDate(LocalDateTime operationDate) {
        this.operationDate = operationDate;
    }

    public Map<String, Object> getEmployeeData() {
        return employeeData;
    }

    public void setEmployeeData(Map<String, Object> employeeData) {
        this.employeeData = employeeData;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
