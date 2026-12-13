-- Club Connect database schema (MySQL 8+)
-- Usage: mysql -u root -p < db/schema.sql

CREATE DATABASE IF NOT EXISTS club_connect1;
USE club_connect1;

CREATE TABLE IF NOT EXISTS users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(100),
    role       ENUM('student', 'club_admin', 'system_admin') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(100),
    department VARCHAR(100),
    semester   INT,
    FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS clubs (
    club_id     INT AUTO_INCREMENT PRIMARY KEY,
    club_name   VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_by  INT,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS club_admins (
    admin_id INT PRIMARY KEY,
    club_id  INT NOT NULL,
    FOREIGN KEY (admin_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (club_id)  REFERENCES clubs(club_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS club_admin_requests (
    request_id       INT AUTO_INCREMENT PRIMARY KEY,
    username         VARCHAR(50)  NOT NULL,
    password         VARCHAR(255) NOT NULL,
    full_name        VARCHAR(100),
    email            VARCHAR(100),
    club_name        VARCHAR(100) NOT NULL,
    club_description TEXT,
    status           VARCHAR(20) NOT NULL DEFAULT 'pending',
    requested_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS club_members (
    club_id    INT NOT NULL,
    student_id INT NOT NULL,
    joined_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (club_id, student_id),
    FOREIGN KEY (club_id)    REFERENCES clubs(club_id)       ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS club_join_requests (
    request_id   INT AUTO_INCREMENT PRIMARY KEY,
    club_id      INT NOT NULL,
    student_id   INT NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'pending',
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (club_id)    REFERENCES clubs(club_id)       ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS events (
    event_id    INT AUTO_INCREMENT PRIMARY KEY,
    event_name  VARCHAR(150) NOT NULL,
    description TEXT,
    event_date  DATE NOT NULL,
    start_time  DATETIME NOT NULL,
    end_time    DATETIME NOT NULL,
    venue       VARCHAR(100) NOT NULL,
    capacity    INT NOT NULL,
    club_id     INT NOT NULL,
    created_by  INT,
    FOREIGN KEY (club_id)    REFERENCES clubs(club_id)  ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS event_registrations (
    event_id      INT NOT NULL,
    student_id    INT NOT NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (event_id, student_id),
    FOREIGN KEY (event_id)   REFERENCES events(event_id)     ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS event_waitlist (
    event_id      INT NOT NULL,
    student_id    INT NOT NULL,
    waitlisted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (event_id, student_id),
    FOREIGN KEY (event_id)   REFERENCES events(event_id)     ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    message         TEXT NOT NULL,
    is_read         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Default system administrator (change the password after first login)
INSERT IGNORE INTO users (username, password, email, role)
VALUES ('admin', 'admin123', 'admin@clubconnect.local', 'system_admin');
