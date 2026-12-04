-- Database creation and selection
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

-- Drop existing table if re-running setup
DROP TABLE IF EXISTS students;

-- Create students table for Student Management System
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    age INT,
    course VARCHAR(50),
    marks DOUBLE
);

-- Sample seed records
INSERT INTO students (name, email, age, course, marks) VALUES
('Rahul', 'rahul@gmail.com', 20, 'Computer Science', 88.5),
('Priya', 'priya@gmail.com', 21, 'Information Tech', 92.0);