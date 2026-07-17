-- ==============================================================
--  Smart Finance Predictor — Sample Data (seed_data.sql)
--  Run this AFTER schema.sql to populate test data
-- ==============================================================

USE smart_finance;

-- ==============================================================
--  SAMPLE USER
--  username : john_doe
--  password : User@123 (BCrypt-encoded)
-- ==============================================================
INSERT IGNORE INTO users (username, email, password, first_name, last_name, currency, enabled)
VALUES (
    'john_doe',
    'john@example.com',
    '$2a$12$eO7PbzST7AeDqhVcbXwQIuIX9kxk6HZjvJhF3R/3QwT.cPWh1TmIy',
    'John',
    'Doe',
    'INR',
    1
);

-- Assign ROLE_USER to john_doe
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'john_doe' AND r.name = 'ROLE_USER';

-- ==============================================================
--  INCOME RECORDS — last 6 months
-- ==============================================================
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Monthly Salary',    75000.00, 'SALARY',     '2024-01-31', 'January salary' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Freelance Project', 15000.00, 'FREELANCE',  '2024-01-15', 'Web dev project' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Monthly Salary',    75000.00, 'SALARY',     '2024-02-29', 'February salary' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Dividend',          5000.00,  'INVESTMENT', '2024-02-10', 'Mutual fund dividend' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Monthly Salary',    75000.00, 'SALARY',     '2024-03-31', 'March salary' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Bonus',             20000.00, 'BONUS',      '2024-03-15', 'Q1 performance bonus' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Monthly Salary',    75000.00, 'SALARY',     '2024-04-30', 'April salary' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Freelance Project', 12000.00, 'FREELANCE',  '2024-04-20', 'Mobile app design' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Monthly Salary',    75000.00, 'SALARY',     '2024-05-31', 'May salary' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Rental Income',     18000.00, 'RENTAL',     '2024-05-01', 'Flat rental May' FROM users u WHERE u.username = 'john_doe';
INSERT INTO income (user_id, title, amount, category, income_date, description)
SELECT u.id, 'Monthly Salary',    75000.00, 'SALARY',     '2024-06-30', 'June salary' FROM users u WHERE u.username = 'john_doe';

-- ==============================================================
--  EXPENSE RECORDS — last 6 months
-- ==============================================================
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'House Rent',       20000.00, 'RENT',          '2024-01-01', 'Monthly rent payment' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Groceries',         8500.00, 'FOOD',          '2024-01-10', 'Supermarket shopping' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Electricity Bill',  3200.00, 'UTILITIES',     '2024-01-15', 'Jan electricity' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Cab & Metro',       4500.00, 'TRANSPORT',     '2024-01-31', 'Monthly commute' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'House Rent',       20000.00, 'RENT',          '2024-02-01', 'Monthly rent payment' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Dining Out',        6800.00, 'FOOD',          '2024-02-14', 'Restaurants & cafes' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Internet Bill',     1200.00, 'UTILITIES',     '2024-02-05', 'Broadband Feb' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Health Check-up',   5000.00, 'HEALTHCARE',    '2024-02-20', 'Annual health checkup' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'House Rent',       20000.00, 'RENT',          '2024-03-01', 'Monthly rent payment' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Groceries',         9200.00, 'FOOD',          '2024-03-12', 'Supermarket shopping' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Online Course',     4500.00, 'EDUCATION',     '2024-03-05', 'Udemy Spring Boot course' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'New Laptop',       55000.00, 'SHOPPING',      '2024-03-22', 'Dell Inspiron laptop' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'House Rent',       20000.00, 'RENT',          '2024-04-01', 'Monthly rent payment' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Car EMI',          12000.00, 'EMI',           '2024-04-05', 'Car loan EMI' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Movie & OTT',       2500.00, 'ENTERTAINMENT', '2024-04-30', 'Netflix, Prime, movies' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'House Rent',       20000.00, 'RENT',          '2024-05-01', 'Monthly rent payment' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Groceries',         7800.00, 'FOOD',          '2024-05-10', 'Supermarket May' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Insurance Premium', 8000.00, 'INSURANCE',     '2024-05-15', 'Life insurance premium' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'House Rent',       20000.00, 'RENT',          '2024-06-01', 'Monthly rent payment' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Dining Out',        5500.00, 'FOOD',          '2024-06-20', 'Friends gathering' FROM users u WHERE u.username = 'john_doe';
INSERT INTO expense (user_id, title, amount, category, expense_date, description)
SELECT u.id, 'Car EMI',          12000.00, 'EMI',           '2024-06-05', 'Car loan EMI' FROM users u WHERE u.username = 'john_doe';

-- ==============================================================
--  BUDGET RECORDS
-- ==============================================================
INSERT INTO budget (user_id, category, limit_amount, spent_amount, month, year, status)
SELECT u.id, 'FOOD',          12000.00, 8500.00,  6, 2024, 'ACTIVE'   FROM users u WHERE u.username = 'john_doe';
INSERT INTO budget (user_id, category, limit_amount, spent_amount, month, year, status)
SELECT u.id, 'RENT',          22000.00, 20000.00, 6, 2024, 'ACTIVE'   FROM users u WHERE u.username = 'john_doe';
INSERT INTO budget (user_id, category, limit_amount, spent_amount, month, year, status)
SELECT u.id, 'TRANSPORT',      5000.00,  4500.00, 6, 2024, 'WARNING'  FROM users u WHERE u.username = 'john_doe';
INSERT INTO budget (user_id, category, limit_amount, spent_amount, month, year, status)
SELECT u.id, 'ENTERTAINMENT',  3000.00,  2500.00, 6, 2024, 'ACTIVE'   FROM users u WHERE u.username = 'john_doe';
INSERT INTO budget (user_id, category, limit_amount, spent_amount, month, year, status)
SELECT u.id, 'HEALTHCARE',     5000.00,  5000.00, 6, 2024, 'EXCEEDED' FROM users u WHERE u.username = 'john_doe';
INSERT INTO budget (user_id, category, limit_amount, spent_amount, month, year, status)
SELECT u.id, 'EMI',           12000.00, 12000.00, 6, 2024, 'ACTIVE'   FROM users u WHERE u.username = 'john_doe';

-- ==============================================================
--  SAMPLE NOTIFICATION
-- ==============================================================
INSERT INTO notifications (user_id, title, message, type, is_read)
SELECT u.id,
       'Budget Warning: Transport',
       'You have used 90% of your Transport budget for June 2024. Remaining: ₹500',
       'BUDGET_LIMIT_WARNING',
       0
FROM users u WHERE u.username = 'john_doe';
