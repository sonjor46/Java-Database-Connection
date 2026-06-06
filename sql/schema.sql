-- Student Result System - database setup (H2 / MySQL compatible)
-- Run once before first program run, or let the Java app create the table.

CREATE TABLE IF NOT EXISTS student_results (
    student_id   INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    subject1     INT NOT NULL,
    subject2     INT NOT NULL,
    subject3     INT NOT NULL,
    total_marks  INT NOT NULL,
    grade        CHAR(1) NOT NULL
);
