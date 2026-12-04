CREATE DATABASE IF NOT EXISTS railway_db;
USE railway_db;

CREATE TABLE IF NOT EXISTS trains (
    train_no       INT PRIMARY KEY,
    train_name     VARCHAR(80)   NOT NULL,
    source         VARCHAR(50)   NOT NULL,
    destination    VARCHAR(50)   NOT NULL,
    departure_time TIME          NOT NULL,
    total_seats    INT           NOT NULL CHECK (total_seats > 0),
    fare           DECIMAL(8,2)  NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tickets (
    pnr            BIGINT AUTO_INCREMENT PRIMARY KEY,
    train_no       INT          NOT NULL,
    passenger_name VARCHAR(80)  NOT NULL,
    age            INT          NOT NULL,
    gender         CHAR(1)      NOT NULL,
    travel_date    DATE         NOT NULL,
    status         VARCHAR(10)  NOT NULL,   -- CONFIRMED / WAITING / CANCELLED
    seat_no        INT          NULL,
    booked_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (train_no) REFERENCES trains(train_no),
    INDEX idx_train_date_status (train_no, travel_date, status)
) ENGINE=InnoDB AUTO_INCREMENT=1000100;

-- Sample data (DemoExpress has only 3 seats so you can test the waiting list quickly)
INSERT IGNORE INTO trains VALUES
 (12001, 'Chennai Express',  'Chennai',   'Bengaluru', '06:00:00', 72, 450.00),
 (12002, 'Pandian Express',  'Chennai',   'Madurai',   '21:30:00', 72, 620.00),
 (12003, 'Kovai Superfast',  'Chennai',   'Coimbatore','22:15:00', 72, 700.00),
 (12004, 'Demo Express',     'Chennai',   'Tirupati',  '08:00:00',  3, 300.00);
(12005, 'Bengaluru Express', 'Bengaluru', 'Hyderabad', '06:30:00', 72, 550.00),
(12006, 'Deccan Express', 'Mumbai', 'Pune', '07:15:00', 72, 250.00),
(12007, 'Rajdhani Express', 'Delhi', 'Mumbai', '16:00:00', 72, 1200.00),
(12008, 'Duronto Express', 'Kolkata', 'Delhi', '08:30:00', 72, 1100.00),
(12009, 'Charminar Express', 'Hyderabad', 'Chennai', '18:00:00', 72, 650.00),
(12010, 'Shatabdi Express', 'Delhi', 'Jaipur', '06:00:00', 72, 500.00),
(12011, 'Mysuru Express', 'Bengaluru', 'Mysuru', '09:00:00', 72, 180.00),
(12012, 'Ganga Express', 'Varanasi', 'Patna', '10:30:00', 72, 350.00),
(12013, 'Coastal Express', 'Kochi', 'Thiruvananthapuram', '07:45:00', 72, 300.00),
(12014, 'Goa Express', 'Mumbai', 'Goa', '19:30:00', 72, 750.00),
(12015, 'Punjab Mail', 'Mumbai', 'Amritsar', '21:00:00', 72, 950.00),
(12016, 'Coromandel Express', 'Chennai', 'Kolkata', '07:00:00', 72, 1000.00),
(12017, 'Himalayan Queen', 'Delhi', 'Shimla', '08:00:00', 72, 600.00),
(12018, 'Nizamuddin Express', 'Hyderabad', 'Delhi', '17:30:00', 72, 900.00),
(12019, 'Ahmedabad Express', 'Mumbai', 'Ahmedabad', '06:45:00', 72, 450.00),
(12020, 'Kaveri Express', 'Bengaluru', 'Chennai', '21:15:00', 72, 500.00),
(12021, 'Eastern Express', 'Kolkata', 'Bhubaneswar', '11:00:00', 72, 400.00),
(12022, 'Central Express', 'Nagpur', 'Bhopal', '14:00:00', 72, 380.00),
(12023, 'Desert Express', 'Jaipur', 'Jodhpur', '08:15:00', 72, 320.00),
(12024, 'Southern Express', 'Madurai', 'Coimbatore', '13:30:00', 72, 280.00);
