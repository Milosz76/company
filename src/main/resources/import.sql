-- =============================================
-- Company Management - Initial Data (Dev/Prod)
-- =============================================

INSERT INTO department (department_name, location, budget, created_at)
VALUES ('Engineering', 'Warsaw', 500000, NOW());

INSERT INTO department (department_name, location, budget, created_at)
VALUES ('Sales', 'Krakow', 300000, NOW());

INSERT INTO department (department_name, location, budget, created_at)
VALUES ('HR', 'Gdansk', 200000, NOW());

INSERT INTO manager (first_name, last_name, email, phone, hire_date, salary, department_id)
VALUES ('Alice', 'Smith', 'alice.smith@company.org', '+48100000001', NOW(), 15000, 1);

INSERT INTO manager (first_name, last_name, email, phone, hire_date, salary, department_id)
VALUES ('Bob', 'Jones', 'bob.jones@company.org', '+48100000002', NOW(), 14000, 2);

INSERT INTO employees (first_name, last_name, email, phone, hire_date, job_title, salary, is_active, department_id, manager_id)
VALUES ('Charlie', 'Brown', 'charlie.brown@company.org', '+48200000001', NOW(), 'Software Engineer', 10000, TRUE, 1, 1);

INSERT INTO employees (first_name, last_name, email, phone, hire_date, job_title, salary, is_active, department_id, manager_id)
VALUES ('Diana', 'Prince', 'diana.prince@company.org', '+48200000002', NOW(), 'Sales Representative', 8000, TRUE, 2, 2);

INSERT INTO items (item_name, description, category, unit_price, quantity_in_stock, reorder_level, supplier_name, department_id, created_at)
VALUES ('Laptop', 'Developer laptop 16GB RAM', 'Electronics', 5000, 10, 2, 'Dell', 1, NOW());

INSERT INTO items (item_name, description, category, unit_price, quantity_in_stock, reorder_level, supplier_name, department_id, created_at)
VALUES ('Office Chair', 'Ergonomic office chair', 'Furniture', 800, 20, 5, 'IKEA', 2, NOW());

INSERT INTO payable (invoice_number, vendor_name, due_date, payment_date, status, description, created_at, department_id)
VALUES ('INV-001', 'Dell Technologies', NOW() + INTERVAL '30 days', NOW() + INTERVAL '30 days', 'PENDING', 'Laptop purchase', NOW(), 1);

-- =============================================
-- Default users (BCrypt hash of "password")
-- ADMIN : admin / password
-- MANAGER: manager / password
-- VIEWER : viewer / password
-- =============================================
INSERT INTO app_user (username, password, roles, active, created_at)
VALUES ('admin',
        '$2a$10$Ow4OKs9MTe3lKb4Y6YwTyeB7sIM9EvEeQIlP1HTdnRhgI9YFtS2T6',
        'ADMIN', TRUE, NOW());

INSERT INTO app_user (username, password, roles, active, created_at)
VALUES ('manager',
        '$2a$10$Ow4OKs9MTe3lKb4Y6YwTyeB7sIM9EvEeQIlP1HTdnRhgI9YFtS2T6',
        'MANAGER', TRUE, NOW());

INSERT INTO app_user (username, password, roles, active, created_at)
VALUES ('viewer',
        '$2a$10$Ow4OKs9MTe3lKb4Y6YwTyeB7sIM9EvEeQIlP1HTdnRhgI9YFtS2T6',
        'VIEWER', TRUE, NOW());
