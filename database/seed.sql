-- database/seed.sql

INSERT INTO users (id, username, password, role) VALUES 
(1, 'admin', '$2a$10$vI8aWNnFlbAaMQJ1EcyGxcPryZkH.V1.LwJt4i.40bJ5p7b6W.W1G', 'ROLE_ADMIN'),
(2, 'user', '$2a$10$vI8aWNnFlbAaMQJ1EcyGxcPryZkH.V1.LwJt4i.40bJ5p7b6W.W1G', 'ROLE_USER');

INSERT INTO products (id, name, description, price, active) VALUES 
(1001, 'Limited Edition Smartphone', 'Flagship phone at 80% discount! Limited 1000 units.', 99.99, true);

INSERT INTO inventory (product_id, total_stock, available_stock, version) VALUES 
(1001, 1000, 1000, 0);

-- MySQL automatically calculates AUTO_INCREMENT jumps, no sequence resets needed!