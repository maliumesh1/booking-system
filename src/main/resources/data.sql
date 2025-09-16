INSERT IGNORE INTO users (id, username, password, role, enabled) VALUES
(1, 'admin', '$2b$12$WY4OfijHVaaU3OqGQS0H8eesaePICn/rCkuXFfitvsjTlJRCmF3I2', 'ADMIN', true), -- password: admin123
(2, 'user', '$2a$10$X5wFBtLrUuWkdUGy5WD0xuwVu4RQJB5Q1ZJQ4jU0CYvw./4GQFz5u', 'USER', true);  -- password: user123
# (3, 'admin1', 'admin11', 'ADMIN', true); -- password: admin123


INSERT IGNORE INTO resources (id, name, type, description, capacity, active) VALUES
(1, 'Conference Room A', 'ROOM', 'Large conference room with projector', 12, true),
(2, 'Company Car #1', 'VEHICLE', 'Toyota Camry 2023', 5, true),
(3, 'Laptop Dell XPS 15', 'EQUIPMENT', 'High-performance laptop', 1, true),
(4, 'Meeting Room B', 'ROOM', 'Small meeting room', 6, true),
(5, 'Projector Sony', 'EQUIPMENT', 'HD Projector for presentations', 1, true);
