package com.example.employeemanagement.repository.mysql;

import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class EmployeeRepositoryImpl implements EmployeeRepository {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeRepositoryImpl.class);

    private final JdbcTemplate jdbcTemplate;

    public EmployeeRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Employee save(Employee employee) {
        final String sql = "INSERT INTO employee (first_name, last_name, address, salary, joining_date) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        try {
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, employee.getFirstName());
                ps.setString(2, employee.getLastName());
                ps.setString(3, employee.getAddress());
                ps.setDouble(4, employee.getSalary());
                ps.setDate(5, Date.valueOf(employee.getJoiningDate()));
                return ps;
            }, keyHolder);

            Number key = keyHolder.getKey();
            if (key != null) {
                employee.setEmployeeId(key.longValue());
            }
            logger.info("Employee saved with id={}", employee.getEmployeeId());
            return employee;
        } catch (DataAccessException dae) {
            logger.error("Error saving employee", dae);
            throw dae;
        }
    }

    @Override
    public Optional<Employee> findById(Long id) {
        String sql = "SELECT * FROM employee WHERE employee_id = ?";
        try {
            Employee e = jdbcTemplate.queryForObject(sql, new EmployeeRowMapper(), id);
            return Optional.ofNullable(e);
        } catch (EmptyResultDataAccessException ex) {
            logger.debug("Employee not found with id={}", id);
            return Optional.empty();
        }
    }

    @Override
    public List<Employee> findAll() {
        String sql = "SELECT * FROM employee";
        return jdbcTemplate.query(sql, new EmployeeRowMapper());
    }

    @Override
    public Employee update(Employee employee) {
        String sql = "UPDATE employee SET first_name = ?, last_name = ?, address = ?, salary = ?, joining_date = ? WHERE employee_id = ?";
        int updated = jdbcTemplate.update(sql,
                employee.getFirstName(),
                employee.getLastName(),
                employee.getAddress(),
                employee.getSalary(),
                Date.valueOf(employee.getJoiningDate()),
                employee.getEmployeeId());
        if (updated <= 0) {
            return null;
        }
        return employee;
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM employee WHERE employee_id = ?";
        jdbcTemplate.update(sql, id);
    }
}
