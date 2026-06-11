CREATE TABLE IF NOT EXISTS employee (
  employee_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  address VARCHAR(255),
  salary DOUBLE NOT NULL,
  joining_date DATE NOT NULL
);
