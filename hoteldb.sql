USE hoteldb;

INSERT INTO users (first_name, last_name, email, `password`, salary, username)
VALUE ('John', 'Doe', 'mail@mail.com', 'asd123', 99.99, 'john');

INSERT INTO user_roles (user_id, `role`)
VALUES (1, 'RECEPTIONIST');

UPDATE users
SET users.role = 'RECEPTIONIST'
WHERE users.id = 1;

ALTER TABLE rooms DROP COLUMN room_type;
ALTER TABLE rooms DROP COLUMN capacity;



INSERT INTO room_types (price, capacity, room_type, description) VALUES
(50.00,  1, 'SINGLE',    'Cozy and compact room designed perfectly for solo travelers.'),
(80.00,  2, 'DOUBLE',    'Comfortable room featuring a queen bed, ideal for couples or friends.'),
(110.00, 3, 'TRIPLE',    'Spacious layout equipped with three single beds, great for families.'),
(180.00, 2, 'SUITE',     'Premium VIP suite with private balcony, sauna, living area, and scenic views.'),
(250.00, 4, 'APARTMENT', 'Luxury full-sized luxury layout with a kitchen, jacuzzi, sauna, dining area, and multiple rooms.');

INSERT INTO rooms (room_number, room_type_id) VALUES
('101', (SELECT id FROM room_types WHERE room_type = 'SINGLE')),
('102', (SELECT id FROM room_types WHERE room_type = 'SINGLE')),
('103', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('104', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('105', (SELECT id FROM room_types WHERE room_type = 'DOUBLE'));

INSERT INTO rooms (room_number, room_type_id) VALUES
('201', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('202', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('203', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('204', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('205', (SELECT id FROM room_types WHERE room_type = 'DOUBLE'));

INSERT INTO rooms (room_number, room_type_id) VALUES
('301', (SELECT id FROM room_types WHERE room_type = 'TRIPLE')),
('302', (SELECT id FROM room_types WHERE room_type = 'TRIPLE')),
('303', (SELECT id FROM room_types WHERE room_type = 'TRIPLE')),
('304', (SELECT id FROM room_types WHERE room_type = 'TRIPLE')),
('305', (SELECT id FROM room_types WHERE room_type = 'TRIPLE'));

INSERT INTO rooms (room_number, room_type_id) VALUES
('401', (SELECT id FROM room_types WHERE room_type = 'SUITE')),
('402', (SELECT id FROM room_types WHERE room_type = 'APARTMENT')),
('403', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('404', (SELECT id FROM room_types WHERE room_type = 'DOUBLE')),
('405', (SELECT id FROM room_types WHERE room_type = 'DOUBLE'));

SELECT r.id AS room_id, r.room_number, rt.room_type, rt.price, rt.capacity
FROM rooms r
JOIN room_types rt ON r.room_type_id = rt.id
ORDER BY r.room_number ASC;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE reservations;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO reservations (reservation_name, start_date, end_date, status, room_id, created_by_user_id, created_at, modified_at) 
VALUES ('Liam Neeson', '2026-05-31', '2026-06-03', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '101'), 1, NOW(), NOW()),
('Emma Watson', '2026-05-31', '2026-06-02', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '102'), 1, NOW(), NOW()),
('Oliver Twist', '2026-05-31', '2026-06-05', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '103'), 1, NOW(), NOW()),
('Sophia Loren', '2026-05-31', '2026-06-04', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '201'), 1, NOW(), NOW()),
('Jackson Pollock', '2026-05-31', '2026-06-01', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '202'), 1, NOW(), NOW()),
('Mia Hamm', '2026-05-31', '2026-06-07', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '301'), 1, NOW(), NOW()),
('Lucas Film Ltd', '2026-05-31', '2026-06-03', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '302'), 1, NOW(), NOW()),
('Amelia Earhart', '2026-05-31', '2026-06-06', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '401'), 1, NOW(), NOW()),
('Microsoft Corp', '2026-05-31', '2026-06-05', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '402'), 1, NOW(), NOW()),
('David Beckham', '2026-05-31', '2026-06-02', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '403'), 1, NOW(), NOW());

INSERT INTO reservations (reservation_name, start_date, end_date, status, room_id, created_by_user_id, created_at, modified_at) VALUES
('John Doe', '2026-05-25', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '104'), 1, NOW(), NOW()),
('Jane Smith', '2026-05-28', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '105'), 1, NOW(), NOW()),
('Robert Downey', '2026-05-24', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '203'), 1, NOW(), NOW()),
('Scarlett J', '2026-05-27', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '204'), 1, NOW(), NOW()),
('Chris Evans', '2026-05-26', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '205'), 1, NOW(), NOW()),
('Mark Ruffalo', '2026-05-29', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '303'), 1, NOW(), NOW()),
('Tom Holland', '2026-05-28', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '304'), 1, NOW(), NOW()),
('Zendaya Coleman', '2026-05-25', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '305'), 1, NOW(), NOW()),
('Samuel Jackson', '2026-05-24', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '404'), 1, NOW(), NOW()),
('Brie Larson', '2026-05-27', '2026-05-31', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '405'), 1, NOW(), NOW());

INSERT INTO reservations (reservation_name, start_date, end_date, status, room_id, created_by_user_id, created_at, modified_at) VALUES
('Bruce Wayne', '2026-05-28', '2026-06-05', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '101'), 1, NOW(), NOW()),
('Clark Kent', '2026-05-29', '2026-06-04', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '102'), 1, NOW(), NOW()),
('Diana Prince', '2026-05-27', '2026-06-02', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '103'), 1, NOW(), NOW()),
('Barry Allen', '2026-05-30', '2026-06-06', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '201'), 1, NOW(), NOW()),
('Tony Stark', '2026-05-26', '2026-06-03', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '401'), 1, NOW(), NOW()),
('Peter Parker', '2026-05-29', '2026-06-02', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '402'), 1, NOW(), NOW()),
('Natasha Romanoff', '2026-05-28', '2026-06-04', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '202'), 1, NOW(), NOW()),
('Steve Rogers', '2026-05-25', '2026-06-02', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '301'), 1, NOW(), NOW()),
('Wanda Maximoff', '2026-05-29', '2026-06-05', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '302'), 1, NOW(), NOW()),
('Vision AI Inc', '2026-05-30', '2026-06-08', 'CHECKED_IN', (SELECT id FROM rooms WHERE room_number = '403'), 1, NOW(), NOW());

INSERT INTO reservations (reservation_name, start_date, end_date, status, room_id, created_by_user_id, created_at, modified_at) VALUES
('Leonardo DiCaprio', '2026-05-01', '2026-05-05', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '101'), 1, NOW(), NOW()),
('Brad Pitt', '2026-05-03', '2026-05-10', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '102'), 1, NOW(), NOW()),
('Angelina Jolie', '2026-05-05', '2026-05-12', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '103'), 1, NOW(), NOW()),
('Johnny Depp', '2026-05-10', '2026-05-15', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '201'), 1, NOW(), NOW()),
('Orlando Bloom', '2026-05-12', '2026-05-18', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '202'), 1, NOW(), NOW()),
('Keira Knightley', '2026-05-14', '2026-05-20', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '301'), 1, NOW(), NOW()),
('Morgan Freeman', '2026-05-15', '2026-05-22', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '302'), 1, NOW(), NOW()),
('Tom Hanks', '2026-05-18', '2026-05-25', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '401'), 1, NOW(), NOW()),
('Denzel Washington', '2026-05-20', '2026-05-27', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '402'), 1, NOW(), NOW()),
('Al Pacino', '2026-05-22', '2026-05-29', 'CHECKED_OUT', (SELECT id FROM rooms WHERE room_number = '403'), 1, NOW(), NOW());

INSERT INTO reservations (reservation_name, start_date, end_date, status, room_id, created_by_user_id, created_at, modified_at) VALUES
('Bad Luck Guest', '2026-05-28', '2026-06-01', 'CANCELLED', (SELECT id FROM rooms WHERE room_number = '104'), 1, NOW(), NOW()),
('Cancelled Event LLC', '2026-05-31', '2026-06-05', 'CANCELLED', (SELECT id FROM rooms WHERE room_number = '204'), 1, NOW(), NOW()),
('No Show Passenger', '2026-05-25', '2026-05-30', 'CANCELLED', (SELECT id FROM rooms WHERE room_number = '304'), 1, NOW(), NOW()),
('John Connor', '2026-06-01', '2026-06-10', 'CANCELLED', (SELECT id FROM rooms WHERE room_number = '404'), 1, NOW(), NOW()),
('Sarah Connor', '2026-06-15', '2026-06-20', 'CANCELLED', (SELECT id FROM rooms WHERE room_number = '405'), 1, NOW(), NOW());

INSERT INTO reservations (reservation_name, start_date, end_date, status, room_id, created_by_user_id, created_at, modified_at) VALUES
('Luke Skywalker', '2026-06-10', '2026-06-15', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '105'), 1, NOW(), NOW()),
('Han Solo', '2026-06-12', '2026-06-18', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '205'), 1, NOW(), NOW()),
('Princess Leia', '2026-06-20', '2026-06-25', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '305'), 1, NOW(), NOW()),
('Obi-Wan Kenobi', '2026-07-01', '2026-07-07', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '405'), 1, NOW(), NOW()),
('Darth Vader', '2026-07-15', '2026-07-20', 'ACTIVE', (SELECT id FROM rooms WHERE room_number = '401'), 1, NOW(), NOW());

UPDATE reservations 
SET start_date = '2026-06-01', status = 'ACTIVE' 
WHERE id = 1;

UPDATE reservations 
SET end_date = '2026-06-01', status = 'CHECKED_IN' 
WHERE id = 2;

ALTER TABLE users 
MODIFY COLUMN role ENUM(
    'RECEPTIONIST', 'MANAGER', 'SERVER', 'CHEF', 'HOUSEKEEPING', 
    'ROLE_RECEPTIONIST', 'ROLE_MANAGER', 'ROLE_SERVER', 'ROLE_CHEF', 'ROLE_HOUSEKEEPING'
);

UPDATE users
SET role = "ROLE_RECEPTIONIST"
WHERE id = 1;

ALTER TABLE users
MODIFY COLUMN role ENUM ('ROLE_RECEPTIONIST', 'ROLE_MANAGER', 'ROLE_WAITER');

SET SQL_SAFE_UPDATES = 0;

UPDATE reservations
SET status = 'CHECKED_OUT'
WHERE status = 'CHECKED_IN';

SET SQL_SAFE_UPDATES = 1;

ALTER TABLE reservations 
MODIFY COLUMN room_id BIGINT NULL;

DELETE FROM reservations
WHERE id = 61; 

DELETE FROM users
WHERE id=2;

INSERT INTO users (first_name, last_name, email, `password`, salary, username, `role`)
VALUE ('Bobi', 'Georgiev', 'boby@mail.com', '123', 100, 'bob', 'ROLE_MANAGER');

ALTER TABLE orders
DROP COLUMN status;

UPDATE drinks SET price = 2.50 WHERE id = 1; 
UPDATE drinks SET price = 2.50 WHERE id = 2; 
UPDATE drinks SET price = 2.00 WHERE id = 3; 
UPDATE drinks SET price = 3.50 WHERE id = 4; 
UPDATE drinks SET price = 6.00 WHERE id = 5; 
UPDATE drinks SET price = 11.00 WHERE id = 6; 
UPDATE drinks SET price = 70.00 WHERE id = 7; 
UPDATE drinks SET price = 95.00 WHERE id = 8;

ALTER TABLE drinks MODIFY COLUMN price DECIMAL(10,2);

ALTER TABLE reservations MODIFY COLUMN created_by_user_id BIGINT NULL;
ALTER TABLE users DROP INDEX UK6dotkott2kjsp8vw4d0m25fb7;
ALTER TABLE users DROP INDEX email;

UPDATE users
SET role = 'ROLE_WAITER'
WHERE id = 4;

UPDATE reservations
set status = 'CHECKED_OUT'
WHERE status = 'ACTIVE';

DELETE FROM reservations 
WHERE id IN (64, 65);