package com.example.employeemanagement.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class AuditResponseDTO {

    private String id;
    private Long employeeId;
    private String operationType;
    private LocalDateTime operationDate;
    private Map<String, Object> employeeData;
    private String remarks;

    public AuditResponseDTO() {
    }

    // getters and setters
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
