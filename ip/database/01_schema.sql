CREATE DATABASE IF NOT EXISTS smart_waste_db;
USE smart_waste_db;

CREATE TABLE Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE,
    role ENUM('ADMIN', 'STAFF') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE WasteBins (
    bin_id INT AUTO_INCREMENT PRIMARY KEY,
    bin_code VARCHAR(30) NOT NULL UNIQUE,
    location VARCHAR(150) NOT NULL,
    category ENUM('BIO_DEGRADABLE', 'PLASTIC', 'PAPER', 'METAL') NOT NULL,
    capacity_kg DECIMAL(10,2) NOT NULL,
    current_fill_percent DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    capacity_limit_percent DECIMAL(5,2) NOT NULL DEFAULT 85.00,
    status ENUM('NORMAL', 'WARNING', 'FULL') NOT NULL DEFAULT 'NORMAL',
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE WasteRecords (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bin_id INT NOT NULL,
    staff_id INT NOT NULL,
    category ENUM('BIO_DEGRADABLE', 'PLASTIC', 'PAPER', 'METAL') NOT NULL,
    weight_kg DECIMAL(10,2) NOT NULL,
    fill_percent_after_entry DECIMAL(5,2) NOT NULL,
    notes VARCHAR(255),
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_waste_record_bin FOREIGN KEY (bin_id) REFERENCES WasteBins(bin_id),
    CONSTRAINT fk_waste_record_staff FOREIGN KEY (staff_id) REFERENCES Users(user_id)
);

CREATE TABLE Alerts (
    alert_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bin_id INT NULL,
    alert_type ENUM('BIN_CAPACITY', 'DAILY_THRESHOLD') NOT NULL,
    message VARCHAR(255) NOT NULL,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL,
    is_resolved TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    resolved_by INT NULL,
    CONSTRAINT fk_alert_bin FOREIGN KEY (bin_id) REFERENCES WasteBins(bin_id),
    CONSTRAINT fk_alert_resolved_user FOREIGN KEY (resolved_by) REFERENCES Users(user_id)
);

CREATE INDEX idx_waste_records_date ON WasteRecords(recorded_at);
CREATE INDEX idx_waste_records_category ON WasteRecords(category);
CREATE INDEX idx_alerts_resolved_created ON Alerts(is_resolved, created_at);
