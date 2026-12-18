-- Bus Ticket Reservation System (with Admin / User roles)
CREATE DATABASE IF NOT EXISTS bus_reservation;
USE bus_reservation;

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS buses;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id  INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(60)  NOT NULL,
    username VARCHAR(30)  NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,            -- SHA-256 hash, never plain text
    phone    VARCHAR(15),
    role     VARCHAR(10)  NOT NULL DEFAULT 'USER'   -- 'ADMIN' or 'USER'
);

CREATE TABLE buses (
    bus_id          INT AUTO_INCREMENT PRIMARY KEY,
    bus_name        VARCHAR(60)  NOT NULL,
    source          VARCHAR(40)  NOT NULL,
    destination     VARCHAR(40)  NOT NULL,
    travel_date     DATE         NOT NULL,
    departure_time  TIME         NOT NULL,
    total_seats     INT          NOT NULL,
    available_seats INT          NOT NULL,
    price           DECIMAL(8,2) NOT NULL
);

CREATE TABLE bookings (
    booking_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT          NOT NULL,
    bus_id         INT          NOT NULL,
    passenger_name VARCHAR(60)  NOT NULL,
    age            INT          NOT NULL,
    gender         VARCHAR(10)  NOT NULL,
    phone          VARCHAR(15)  NOT NULL,
    seats_booked   INT          NOT NULL,
    total_amount   DECIMAL(10,2) NOT NULL,
    status         VARCHAR(12)  NOT NULL DEFAULT 'CONFIRMED',
    booking_time   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (bus_id)  REFERENCES buses(bus_id)
);

-- Default accounts (passwords are stored hashed with SHA2)
--   Admin : username = admin  | password = admin123
--   User  : username = user1  | password = user123
INSERT INTO users (name, username, password, phone, role) VALUES
('Administrator', 'admin', SHA2('admin123', 256), '9000000000', 'ADMIN'),
('Test User',     'user1', SHA2('user123', 256),  '9111111111', 'USER');

-- Sample buses (change dates to future dates when you demo)
INSERT INTO buses (bus_name, source, destination, travel_date, departure_time, total_seats, available_seats, price) VALUES
('SRS Travels',     'Chennai',   'Bangalore', '2026-12-20', '21:30:00', 40, 40, 750.00),
('KPN Travels',     'Chennai',   'Coimbatore','2026-12-20', '22:00:00', 36, 36, 900.00),
('Parveen Travels', 'Chennai',   'Madurai',   '2026-12-21', '21:00:00', 40, 40, 850.00),
('VRL Travels',     'Bangalore', 'Hyderabad', '2026-12-22', '20:00:00', 30, 30, 1200.00);
