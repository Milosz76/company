-- =============================================
-- Company Management - Test Data
-- =============================================

INSERT INTO department (department_name, location, budget, created_at)
VALUES ('Engineering', 'Warsaw', 500000, CURRENT_TIMESTAMP);

INSERT INTO department (department_name, location, budget, created_at)
VALUES ('Sales', 'Krakow', 300000, CURRENT_TIMESTAMP);

INSERT INTO department (department_name, location, budget, created_at)
VALUES ('HR', 'Gdansk', 200000, CURRENT_TIMESTAMP);

INSERT INTO manager (first_name, last_name, email, phone, hire_date, salary, department_id)
VALUES ('Alice', 'Smith', 'alice.smith@test.org', '+48100000001', CURRENT_TIMESTAMP, 15000, 1);

INSERT INTO employees (first_name, last_name, email, phone, hire_date, job_title, salary, is_active, department_id, manager_id)
VALUES ('Charlie', 'Brown', 'charlie.brown@test.org', '+48200000001', CURRENT_TIMESTAMP, 'Software Engineer', 10000, TRUE, 1, 1);

INSERT INTO items (item_name, description, category, unit_price, quantity_in_stock, reorder_level, supplier_name, department_id, created_at)
VALUES ('Laptop', 'Developer laptop', 'Electronics', 5000, 10, 2, 'Dell', 1, CURRENT_TIMESTAMP);

INSERT INTO payable (invoice_number, vendor_name, due_date, payment_date, status, description, created_at, department_id)
VALUES ('INV-TEST-001', 'TestVendor', '2099-12-31 00:00:00', '2099-12-31 00:00:00', 'PENDING', 'Test invoice', CURRENT_TIMESTAMP, 1);

-- Test users (BCrypt hash of "password")
INSERT INTO app_user (username, password, roles, active, created_at)
VALUES ('admin',   '$2a$10$Ow4OKs9MTe3lKb4Y6YwTyeB7sIM9EvEeQIlP1HTdnRhgI9YFtS2T6', 'ADMIN',   TRUE, CURRENT_TIMESTAMP);
INSERT INTO app_user (username, password, roles, active, created_at)
VALUES ('manager', '$2a$10$Ow4OKs9MTe3lKb4Y6YwTyeB7sIM9EvEeQIlP1HTdnRhgI9YFtS2T6', 'MANAGER', TRUE, CURRENT_TIMESTAMP);
INSERT INTO app_user (username, password, roles, active, created_at)
VALUES ('viewer',  '$2a$10$Ow4OKs9MTe3lKb4Y6YwTyeB7sIM9EvEeQIlP1HTdnRhgI9YFtS2T6', 'VIEWER',  TRUE, CURRENT_TIMESTAMP);
