-- ============================================================
-- Travel Agency Management System - Database Script
-- Run this file ONCE in MySQL before starting the project.
-- ============================================================

-- 1. Create the database (only if it does not already exist)
CREATE DATABASE IF NOT EXISTS travel_agency;

-- 2. Tell MySQL we want to work inside this database
USE travel_agency;

-- ------------------------------------------------------------
-- TABLE 1: customers  (stores registered customers)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,  -- unique number, MySQL fills it automatically
    name        VARCHAR(100) NOT NULL,           -- customer name (cannot be empty)
    email       VARCHAR(100) NOT NULL UNIQUE,    -- UNIQUE = same email cannot register twice
    phone       VARCHAR(15)  NOT NULL,
    city        VARCHAR(50)
);

-- ------------------------------------------------------------
-- TABLE 2: packages  (stores the travel packages we sell)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS packages (
    package_id    INT AUTO_INCREMENT PRIMARY KEY,
    package_name  VARCHAR(100)  NOT NULL,
    destination   VARCHAR(100)  NOT NULL,
    duration_days INT           NOT NULL,        -- number of days of the trip
    price         DECIMAL(10,2) NOT NULL,        -- price per person (in rupees)
    description   VARCHAR(255)
);

-- ------------------------------------------------------------
-- TABLE 3: bookings  (which customer booked which package)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    booking_id   INT AUTO_INCREMENT PRIMARY KEY,
    customer_id  INT           NOT NULL,
    package_id   INT           NOT NULL,
    travel_date  DATE          NOT NULL,
    num_persons  INT           NOT NULL,
    total_price  DECIMAL(10,2) NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,  -- filled automatically with current time
    -- FOREIGN KEY links this table to the other two tables
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (package_id)  REFERENCES packages(package_id)
);

-- ------------------------------------------------------------
-- Sample data: a few packages so the "View Packages" page is not empty
-- ------------------------------------------------------------
INSERT INTO packages (package_name, destination, duration_days, price, description) VALUES
('Goa Beach Holiday',   'Goa',             5, 15000.00, 'Beaches, water sports and nightlife.'),
('Kerala Backwaters',   'Kerala',          6, 22000.00, 'Houseboat stay, tea gardens and Ayurveda.'),
('Manali Snow Trip',    'Manali',          5, 18000.00, 'Snow, mountains and adventure sports.'),
('Jaipur Heritage Tour','Jaipur',          4, 12000.00, 'Forts, palaces and Rajasthani food.'),
('Andaman Island Escape','Andaman',        6, 35000.00, 'Clear blue sea, scuba diving and islands.'),
('Puri and Konark Tour','Puri, Odisha',    3,  8000.00, 'Jagannath Temple, Konark Sun Temple and beach.');
