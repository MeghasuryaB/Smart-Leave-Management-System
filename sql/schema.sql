-- ============================================================
--  Leave Management System - MySQL Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS leave_management;
USE leave_management;

-- -----------------------------------------------------------
-- ROLES
-- -----------------------------------------------------------
CREATE TABLE roles (
    role_id   INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL UNIQUE   -- EMPLOYEE, MANAGER, ADMIN, HR
);

-- -----------------------------------------------------------
-- DEPARTMENTS
-- -----------------------------------------------------------
CREATE TABLE departments (
    dept_id   INT PRIMARY KEY AUTO_INCREMENT,
    dept_name VARCHAR(100) NOT NULL UNIQUE
);

-- -----------------------------------------------------------
-- USERS
-- -----------------------------------------------------------
CREATE TABLE users (
    user_id     INT PRIMARY KEY AUTO_INCREMENT,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,          -- store hashed passwords
    role_id     INT NOT NULL,
    dept_id     INT,
    manager_id  INT,                            -- NULL for top-level managers
    is_active   TINYINT(1) DEFAULT 1,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id)    REFERENCES roles(role_id),
    FOREIGN KEY (dept_id)    REFERENCES departments(dept_id),
    FOREIGN KEY (manager_id) REFERENCES users(user_id)
);

-- -----------------------------------------------------------
-- LEAVE TYPES
-- -----------------------------------------------------------
CREATE TABLE leave_types (
    leave_type_id   INT PRIMARY KEY AUTO_INCREMENT,
    type_name       VARCHAR(50) NOT NULL UNIQUE,    -- Sick, Casual, Annual, Maternity …
    max_days_per_year INT NOT NULL DEFAULT 0
);

-- -----------------------------------------------------------
-- LEAVE BALANCE  (per user, per year)
-- -----------------------------------------------------------
CREATE TABLE leave_balance (
    balance_id    INT PRIMARY KEY AUTO_INCREMENT,
    user_id       INT NOT NULL,
    leave_type_id INT NOT NULL,
    year          YEAR NOT NULL,
    total_days    INT NOT NULL DEFAULT 0,
    used_days     INT NOT NULL DEFAULT 0,
    UNIQUE KEY uq_balance (user_id, leave_type_id, year),
    FOREIGN KEY (user_id)       REFERENCES users(user_id),
    FOREIGN KEY (leave_type_id) REFERENCES leave_types(leave_type_id)
);

-- -----------------------------------------------------------
-- LEAVE REQUESTS
-- -----------------------------------------------------------
CREATE TABLE leave_requests (
    request_id    INT PRIMARY KEY AUTO_INCREMENT,
    user_id       INT NOT NULL,
    leave_type_id INT NOT NULL,
    start_date    DATE NOT NULL,
    end_date      DATE NOT NULL,
    num_days      INT NOT NULL,
    reason        TEXT,
    status        ENUM('PENDING','APPROVED','REJECTED','CANCELLED') DEFAULT 'PENDING',
    applied_on    DATETIME DEFAULT CURRENT_TIMESTAMP,
    actioned_by   INT,                        -- manager / admin who acted
    actioned_on   DATETIME,
    remarks       TEXT,                       -- manager remarks
    FOREIGN KEY (user_id)       REFERENCES users(user_id),
    FOREIGN KEY (leave_type_id) REFERENCES leave_types(leave_type_id),
    FOREIGN KEY (actioned_by)   REFERENCES users(user_id)
);

-- -----------------------------------------------------------
-- SEED DATA
-- -----------------------------------------------------------

INSERT INTO roles (role_name) VALUES ('EMPLOYEE'), ('MANAGER'), ('ADMIN'), ('HR');

INSERT INTO departments (dept_name)
VALUES ('Engineering'), ('Human Resources'), ('Finance'), ('Marketing');

INSERT INTO leave_types (type_name, max_days_per_year)
VALUES ('Casual Leave', 12),
       ('Sick Leave',   12),
       ('Annual Leave', 18),
       ('Maternity Leave', 180),
       ('Paternity Leave', 15);

-- Passwords below are SHA-256 of 'password123'
-- In production use BCrypt via Java; these are for demo only.
-- Plain-text: password123  →  stored as hashed value via DBUtil

-- Admin user (id will be 1)
INSERT INTO users (full_name, email, password, role_id, dept_id, manager_id)
VALUES ('System Admin', 'admin@lms.com', SHA2('password123', 256), 3, NULL, NULL);

-- HR user (id will be 2)
INSERT INTO users (full_name, email, password, role_id, dept_id, manager_id)
VALUES ('Priya Sharma', 'hr@lms.com', SHA2('password123', 256), 4, 2, NULL);

-- Manager (id will be 3)
INSERT INTO users (full_name, email, password, role_id, dept_id, manager_id)
VALUES ('Rajan Mehta', 'manager@lms.com', SHA2('password123', 256), 2, 1, NULL);

-- Employees (ids 4, 5)
INSERT INTO users (full_name, email, password, role_id, dept_id, manager_id)
VALUES ('Ankit Verma',  'ankit@lms.com',  SHA2('password123', 256), 1, 1, 3),
       ('Sneha Patil',  'sneha@lms.com',  SHA2('password123', 256), 1, 1, 3);

-- Leave balances for current year
SET @yr = YEAR(CURDATE());
INSERT INTO leave_balance (user_id, leave_type_id, year, total_days, used_days)
VALUES
  (4, 1, @yr, 12, 0), (4, 2, @yr, 12, 0), (4, 3, @yr, 18, 0),
  (5, 1, @yr, 12, 0), (5, 2, @yr, 12, 0), (5, 3, @yr, 18, 0),
  (3, 1, @yr, 12, 0), (3, 2, @yr, 12, 0), (3, 3, @yr, 18, 0);
