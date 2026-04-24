-- Clients
INSERT INTO clients (full_name, email, phone, created_at, active) VALUES
('Carlos Ramirez', 'carlos.ramirez@email.com', '3001234567', NOW(), true),
('Maria Gonzalez', 'maria.gonzalez@email.com', '3109876543', NOW(), true),
('Luis Perez', 'luis.perez@email.com', '3205551234', NOW(), true);

-- Vehicles
INSERT INTO vehicles (license_plate, brand, model, vehicle_year, vehicle_type, client_id) VALUES
('ABC123', 'Toyota', 'Corolla', 2020, 'CAR', 1),
('XYZ789', 'Honda', 'Civic', 2019, 'CAR', 1),
('MOT456', 'Yamaha', 'FZ25', 2021, 'MOTORCYCLE', 2),
('TRK001', 'Ford', 'F-150', 2018, 'TRUCK', 2),
('VAN007', 'Chevrolet', 'Express', 2022, 'VAN', 3),
('CAR999', 'Mazda', 'CX-5', 2023, 'CAR', 3);

-- Service Catalog
INSERT INTO service_catalog (name, description, service_type, base_price, active) VALUES
('Basic Exterior Wash', 'Quick exterior rinse and dry', 'BASIC_WASH', 15000.00, true),
('Full Service Wash', 'Exterior wash + interior vacuuming', 'FULL_WASH', 35000.00, true),
('Interior Deep Clean', 'Full interior shampoo and conditioning', 'INTERIOR_CLEANING', 55000.00, true),
('Engine Degreasing', 'Engine bay cleaning and degreasing', 'ENGINE_CLEANING', 45000.00, true),
('Premium Polish', 'Wax and polish for paint protection', 'POLISHING', 80000.00, true);

-- Service Orders
INSERT INTO service_orders (vehicle_id, status, created_at, updated_at, notes) VALUES
(1, 'FINISHED', DATEADD('DAY', -2, NOW()), DATEADD('DAY', -1, NOW()), 'Customer requested special attention to tires'),
(3, 'REGISTERED', NOW(), NOW(), 'First visit');

-- Order Items for Order 1
INSERT INTO order_items (service_order_id, service_catalog_id, quantity, unit_price, discount) VALUES
(1, 2, 1, 35000.00, 0.00),
(1, 5, 1, 80000.00, 5000.00);

-- Order Items for Order 2
INSERT INTO order_items (service_order_id, service_catalog_id, quantity, unit_price, discount) VALUES
(2, 1, 1, 15000.00, 0.00);

-- Payments for Order 1 (total = 35000 + 80000 - 5000 = 110000, fully paid)
INSERT INTO payments (service_order_id, amount, payment_method, paid_at, reference) VALUES
(1, 60000.00, 'CASH', DATEADD('DAY', -1, NOW()), NULL),
(1, 50000.00, 'CARD', DATEADD('DAY', -1, NOW()), 'TXN-20240422-001');
