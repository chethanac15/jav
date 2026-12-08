CREATE DATABASE IF NOT EXISTS smart_campus CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE smart_campus;

CREATE TABLE IF NOT EXISTS campus_users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'FACULTY', 'STUDENT') NOT NULL,
    department VARCHAR(100),
    identifier VARCHAR(50),
    enabled BIT NOT NULL,
    created_at DATETIME(6) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS facilities (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    type ENUM('AUDITORIUM', 'CLASSROOM', 'LAB', 'SEMINAR_HALL', 'SPORTS') NOT NULL,
    capacity INT NOT NULL,
    location VARCHAR(120) NOT NULL,
    floor INT NOT NULL,
    description VARCHAR(2000),
    amenities VARCHAR(500),
    active BIT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS facility_allowed_roles (
    facility_id BIGINT NOT NULL,
    role ENUM('ADMIN', 'FACULTY', 'STUDENT') NOT NULL,
    PRIMARY KEY (facility_id, role),
    CONSTRAINT fk_allowed_role_facility FOREIGN KEY (facility_id) REFERENCES facilities (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    facility_id BIGINT NOT NULL,
    booking_date DATE NOT NULL,
    start_time TIME(6) NOT NULL,
    end_time TIME(6) NOT NULL,
    purpose VARCHAR(500) NOT NULL,
    expected_attendees INT NOT NULL,
    status ENUM('APPROVED', 'CANCELLED', 'PENDING', 'REJECTED') NOT NULL,
    rejection_reason VARCHAR(500),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    reviewed_by_id BIGINT,
    INDEX idx_booking_facility_date (facility_id, booking_date),
    CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES campus_users (id),
    CONSTRAINT fk_booking_facility FOREIGN KEY (facility_id) REFERENCES facilities (id),
    CONSTRAINT fk_booking_reviewer FOREIGN KEY (reviewed_by_id) REFERENCES campus_users (id)
) ENGINE=InnoDB;
