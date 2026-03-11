USE smart_waste_db;

INSERT INTO Users (username, password_hash, full_name, email, role) VALUES
('admin1', 'admin123', 'Campus Admin', 'admin@college.edu', 'ADMIN'),
('staff1', 'staff123', 'Ravi Kumar', 'ravi@college.edu', 'STAFF'),
('staff2', 'staff123', 'Anita Das', 'anita@college.edu', 'STAFF');

INSERT INTO WasteBins (bin_code, location, category, capacity_kg, current_fill_percent, capacity_limit_percent, status) VALUES
('BIO-A1', 'Hostel Block A', 'BIO_DEGRADABLE', 120.00, 42.00, 85.00, 'NORMAL'),
('PLS-B2', 'Main Canteen', 'PLASTIC', 100.00, 70.00, 65.00, 'WARNING'),
('PPR-L1', 'Library Entrance', 'PAPER', 90.00, 36.00, 80.00, 'NORMAL'),
('MET-W1', 'Workshop Area', 'METAL', 150.00, 25.00, 85.00, 'NORMAL');

INSERT INTO WasteRecords (bin_id, staff_id, category, weight_kg, fill_percent_after_entry, notes, recorded_at) VALUES
(1, 2, 'BIO_DEGRADABLE', 18.50, 42.00, 'Mess kitchen waste', NOW() - INTERVAL 3 HOUR),
(2, 3, 'PLASTIC', 12.20, 70.00, 'Bottles from canteen', NOW() - INTERVAL 2 HOUR),
(3, 2, 'PAPER', 8.40, 36.00, 'Exam handouts and flyers', NOW() - INTERVAL 1 HOUR),
(4, 3, 'METAL', 5.10, 25.00, 'Scrap from lab maintenance', NOW() - INTERVAL 30 MINUTE);

INSERT INTO Alerts (bin_id, alert_type, message, severity, is_resolved, created_at) VALUES
(2, 'BIN_CAPACITY', 'Bin PLS-B2 crossed safe capacity (70.00% / limit 65.00%).', 'MEDIUM', 0, NOW() - INTERVAL 90 MINUTE),
(NULL, 'DAILY_THRESHOLD', 'Daily plastic waste threshold exceeded for today.', 'HIGH', 0, NOW() - INTERVAL 20 MINUTE);
