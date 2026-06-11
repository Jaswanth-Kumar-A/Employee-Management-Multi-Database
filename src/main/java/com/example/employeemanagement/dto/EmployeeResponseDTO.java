package com.example.employeemanagement.dto;

import java.time.LocalDate;

public class EmployeeResponseDTO {

    private Long employeeId;
    private String firstName;
    private String lastName;
    private String address;
    private Double salary;
    private LocalDate joiningDate;

    public EmployeeResponseDTO() {
    }

    public EmployeeResponseDTO(Long employeeId, String firstName, String lastName, String address, Double salary, LocalDate joiningDate) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }
}
