-- ============================================================
-- Smart Campus Complaint & Service Management System
-- MySQL 8 schema + demo data
--
-- How to run:
--   mysql -u root -p < database/database.sql
-- ============================================================

DROP DATABASE IF EXISTS campus_complaints;
CREATE DATABASE campus_complaints CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_complaints;

-- ============================================================
-- ENUMS as native MySQL types are avoided on purpose so that
-- Hibernate (ddl-auto=update) stays compatible. ENUM-ish
-- values are stored as VARCHAR with application-level constants.
-- ============================================================

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(150)  NOT NULL,
    password_hash VARCHAR(255)  NOT NULL,
    name          VARCHAR(100)  NOT NULL,
    phone         VARCHAR(20),
    role          VARCHAR(20)   NOT NULL,      -- STUDENT | STAFF | ADMIN
    is_active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE departments (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_departments_name (name)
) ENGINE=InnoDB;

CREATE TABLE categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB;

CREATE TABLE staff (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT      NOT NULL,
    department_id BIGINT,
    designation   VARCHAR(100),
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_staff_user (user_id),
    KEY idx_staff_department (department_id),
    CONSTRAINT fk_staff_user       FOREIGN KEY (user_id)       REFERENCES users(id)       ON DELETE CASCADE,
    CONSTRAINT fk_staff_department FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE students (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT      NOT NULL,
    student_id     VARCHAR(30) NOT NULL,
    department     VARCHAR(100),
    academic_year  VARCHAR(20),
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_students_user (user_id),
    UNIQUE KEY uk_students_student_id (student_id),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE complaints (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_no       VARCHAR(20) NOT NULL,
    title              VARCHAR(200) NOT NULL,
    description        TEXT        NOT NULL,
    location           VARCHAR(200) NOT NULL,
    priority           VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',  -- LOW | MEDIUM | HIGH | URGENT
    status             VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED', -- SUBMITTED|ASSIGNED|IN_PROGRESS|RESOLVED|CLOSED
    category_id        BIGINT      NOT NULL,
    student_id         BIGINT      NOT NULL,
    department_id      BIGINT,
    assigned_staff_id  BIGINT,
    resolution_notes   TEXT,
    resolved_at        DATETIME,
    created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_complaints_no (complaint_no),
    KEY idx_complaints_student (student_id),
    KEY idx_complaints_staff (assigned_staff_id),
    KEY idx_complaints_department (department_id),
    KEY idx_complaints_status (status),
    KEY idx_complaints_priority (priority),
    CONSTRAINT fk_complaints_category      FOREIGN KEY (category_id)       REFERENCES categories(id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_student       FOREIGN KEY (student_id)        REFERENCES students(id)  ON DELETE CASCADE,
    CONSTRAINT fk_complaints_department    FOREIGN KEY (department_id)     REFERENCES departments(id) ON DELETE SET NULL,
    CONSTRAINT fk_complaints_staff         FOREIGN KEY (assigned_staff_id) REFERENCES staff(id)     ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE complaint_images (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id BIGINT       NOT NULL,
    file_name    VARCHAR(255) NOT NULL,
    file_path    VARCHAR(500) NOT NULL,
    content_type VARCHAR(100),
    file_size    BIGINT,
    uploaded_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_images_complaint (complaint_id),
    CONSTRAINT fk_images_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE complaint_comments (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id  BIGINT      NOT NULL,
    user_id       BIGINT      NOT NULL,
    comment       TEXT        NOT NULL,
    is_resolution BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_comments_complaint (complaint_id),
    KEY idx_comments_user (user_id),
    CONSTRAINT fk_comments_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_user      FOREIGN KEY (user_id)      REFERENCES users(id)      ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE complaint_status_history (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id BIGINT      NOT NULL,
    from_status  VARCHAR(20),
    to_status    VARCHAR(20) NOT NULL,
    changed_by   BIGINT      NOT NULL,
    comment      VARCHAR(500),
    changed_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_history_complaint (complaint_id),
    CONSTRAINT fk_history_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE,
    CONSTRAINT fk_history_user      FOREIGN KEY (changed_by)   REFERENCES users(id)      ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT      NOT NULL,
    title      VARCHAR(150) NOT NULL,
    message    VARCHAR(500) NOT NULL,
    is_read    BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_notifications_user (user_id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE feedback (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id BIGINT  NOT NULL,
    rating       INT     NOT NULL,   -- 1..5
    comment      TEXT,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_feedback_complaint (complaint_id),
    CONSTRAINT fk_feedback_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- DEMO DATA
-- Passwords below are DEMO ONLY (see README). BCrypt hashes.
--   admin@campus.edu    / Admin@123
--   staff.sharma@campus.edu / Staff@123
--   student.kumar@campus.edu / Student@123
-- ============================================================

INSERT INTO users (id, email, password_hash, name, phone, role, is_active) VALUES
(1, 'admin@campus.edu', '$2b$12$bfcfKtZ2o4W5iJpvLPEnjehNuqL0tPcMThASRL/OGV84JfIzpltj.', 'System Admin', '9876500001', 'ADMIN', TRUE),
(2, 'staff.sharma@campus.edu', '$2b$12$MgOJ5PH9nPngxHKed9nn0uUV97bAzgvn6i8aPGbUytaNurxOJyKHa', 'Ramesh Sharma', '9876500002', 'STAFF', TRUE),
(3, 'staff.priya@campus.edu', '$2b$12$MgOJ5PH9nPngxHKed9nn0uUV97bAzgvn6i8aPGbUytaNurxOJyKHa', 'Priya Nair', '9876500003', 'STAFF', TRUE),
(4, 'student.kumar@campus.edu', '$2b$12$y6y0meIUZfotrs2s3GzJqudOruWS.j0JTvluY2BKXkKT59ELbov76', 'Amit Kumar', '9876500004', 'STUDENT', TRUE);

INSERT INTO departments (id, name, description) VALUES
(1, 'Electrical', 'Handles electrical faults, wiring and power issues'),
(2, 'IT', 'Manages internet, computer labs and software issues'),
(3, 'Hostel', 'Hostel accommodation and facilities management'),
(4, 'Transport', 'College buses and transport services'),
(5, 'Maintenance', 'General building and infrastructure maintenance'),
(6, 'Library', 'Library services and reading hall'),
(7, 'Plumbing', 'Water and plumbing related issues'),
(8, 'Cleaning', 'Housekeeping and campus cleanliness');

INSERT INTO categories (id, name, description) VALUES
(1, 'Electrical', 'Power, wiring, fans, lights, sockets'),
(2, 'Plumbing', 'Leaks, taps, washrooms, water supply'),
(3, 'Internet', 'Wi-Fi, LAN, network connectivity'),
(4, 'Classroom', 'Benches, projectors, whiteboards, AC'),
(5, 'Hostel', 'Hostel room and facility issues'),
(6, 'Transport', 'Bus timing, route and vehicle issues'),
(7, 'Library', 'Books, seating, issue/return services'),
(8, 'Laboratory', 'Lab equipment and computers'),
(9, 'Cleaning', 'Housekeeping and sanitation'),
(10, 'Other', 'Anything else not covered above');

INSERT INTO staff (id, user_id, department_id, designation) VALUES
(1, 2, 2, 'Network Technician'),
(2, 3, 1, 'Maintenance Engineer');

INSERT INTO students (id, user_id, student_id, department, year) VALUES
(1, 4, 'CS2023012', 'Computer Science', '3rd Year');

INSERT INTO complaints (id, complaint_no, title, description, location, priority, status, category_id, student_id, department_id, assigned_staff_id, resolution_notes, resolved_at, created_at) VALUES
(1, 'CMP-2026-00001', 'Wi-Fi not working in Lab 3', 'Internet is very slow and frequently disconnects in Lab 3.', 'Lab 3, IT Block', 'HIGH', 'RESOLVED', 3, 1, 2, 1, 'Restarted access point and updated firmware.', '2026-07-02 11:30:00', '2026-06-29 10:15:00'),
(2, 'CMP-2026-00002', 'Tube light flickering in corridor', 'The tube light near Room 204 keeps flickering.', 'Corridor, 2nd Floor', 'MEDIUM', 'IN_PROGRESS', 1, 1, 1, 2, NULL, NULL, '2026-07-01 09:00:00'),
(3, 'CMP-2026-00003', 'Water leak in hostel washroom', 'Continuous water leak from the overhead tank pipe.', 'Hostel Block C, Floor 3', 'URGENT', 'ASSIGNED', 2, 1, 7, NULL, NULL, NULL, '2026-07-04 14:20:00'),
(4, 'CMP-2026-00004', 'Broken bench in classroom', 'A bench in Room 108 is broken and unsafe.', 'Room 108', 'LOW', 'SUBMITTED', 4, 1, NULL, NULL, NULL, NULL, '2026-07-05 08:45:00');

INSERT INTO complaint_images (id, complaint_id, file_name, file_path, content_type, file_size) VALUES
(1, 3, 'leak.jpg', 'uploads/CMP-2026-00003/leak.jpg', 'image/jpeg', 51200);

INSERT INTO complaint_comments (id, complaint_id, user_id, comment, is_resolution) VALUES
(1, 1, 1, 'Assigned to network technician.', FALSE),
(2, 1, 2, 'Replaced the faulty access point, please verify.', TRUE),
(3, 2, 2, 'Ordered replacement tube light, will install today.', FALSE);

INSERT INTO complaint_status_history (id, complaint_id, from_status, to_status, changed_by, comment) VALUES
(1, 1, 'SUBMITTED', 'ASSIGNED', 1, 'Assigned to IT department'),
(2, 1, 'ASSIGNED', 'IN_PROGRESS', 2, 'Work started'),
(3, 1, 'IN_PROGRESS', 'RESOLVED', 2, 'Issue fixed'),
(4, 1, 'RESOLVED', 'CLOSED', 1, 'Verified and closed'),
(5, 2, 'SUBMITTED', 'ASSIGNED', 1, 'Assigned to Electrical'),
(6, 2, 'ASSIGNED', 'IN_PROGRESS', 2, 'Working on it'),
(7, 3, 'SUBMITTED', 'ASSIGNED', 1, 'Assigned to Plumbing');

INSERT INTO notifications (id, user_id, title, message, is_read) VALUES
(1, 4, 'Complaint submitted', 'Your complaint CMP-2026-00001 was submitted successfully.', TRUE),
(2, 4, 'Complaint assigned', 'Complaint CMP-2026-00001 has been assigned to IT department.', TRUE),
(3, 4, 'Complaint resolved', 'Complaint CMP-2026-00001 has been resolved. Please provide feedback.', FALSE),
(4, 2, 'New complaint assigned', 'A new complaint CMP-2026-00002 has been assigned to you.', FALSE);

INSERT INTO feedback (id, complaint_id, rating, comment, created_at) VALUES
(1, 1, 5, 'Issue was fixed quickly and professionally. Thank you!', '2026-07-02 15:00:00');
