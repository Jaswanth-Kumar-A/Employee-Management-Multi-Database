package com.example.employeemanagement.repository.mysql;

import com.example.employeemanagement.model.Employee;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class EmployeeRowMapper implements RowMapper<Employee> {

    @Override
    public Employee mapRow(ResultSet rs, int rowNum) throws SQLException {
        Employee e = new Employee();
        e.setEmployeeId(rs.getLong("employee_id"));
        e.setFirstName(rs.getString("first_name"));
        e.setLastName(rs.getString("last_name"));
        e.setAddress(rs.getString("address"));
        e.setSalary(rs.getDouble("salary"));
        LocalDate date = rs.getDate("joining_date") != null ? rs.getDate("joining_date").toLocalDate() : null;
        e.setJoiningDate(date);
        return e;
    }
}
