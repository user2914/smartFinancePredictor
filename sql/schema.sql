-- ==============================================================
--  Smart Finance Predictor — Complete Database Schema
--  Database  : MySQL 8.0+
--  Charset   : utf8mb4 (full Unicode support)
--  Collation : utf8mb4_unicode_ci (case-insensitive)
-- ==============================================================

-- Create and select the database
CREATE DATABASE IF NOT EXISTS smart_finance
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_finance;

-- ==============================================================
--  TABLE 1: roles
--  Stores application roles (ROLE_USER, ROLE_ADMIN)
-- ==============================================================
CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50)   NOT NULL UNIQUE COMMENT 'Role name e.g. ROLE_USER, ROLE_ADMIN',
    description VARCHAR(200)  NULL     COMMENT 'Human-readable description of the role',

    PRIMARY KEY (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Application roles table';

-- ==============================================================
--  TABLE 2: users
--  Stores registered user accounts
-- ==============================================================
CREATE TABLE IF NOT EXISTS users (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    username     VARCHAR(50)   NOT NULL UNIQUE COMMENT 'Unique login username',
    email        VARCHAR(100)  NOT NULL UNIQUE COMMENT 'User email address',
    password     VARCHAR(255)  NOT NULL        COMMENT 'BCrypt-encoded password',
    first_name   VARCHAR(50)   NULL            COMMENT 'User first name',
    last_name    VARCHAR(50)   NULL            COMMENT 'User last name',
    phone        VARCHAR(20)   NULL            COMMENT 'Phone number (optional)',
    currency     VARCHAR(10)   NOT NULL DEFAULT 'INR' COMMENT 'Preferred currency code',
    enabled      TINYINT(1)    NOT NULL DEFAULT 1     COMMENT '1=Active, 0=Disabled',
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_users_email    (email),
    INDEX idx_users_username (username)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Registered user accounts';

-- ==============================================================
--  TABLE 3: user_roles (join table)
--  Many-to-many relationship between users and roles
-- ==============================================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id  BIGINT NOT NULL,
    role_id  BIGINT NOT NULL,

    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='User-to-Role many-to-many join table';

-- ==============================================================
--  TABLE 4: income
--  Records all income entries for a user
-- ==============================================================
CREATE TABLE IF NOT EXISTS income (
    id           BIGINT          NOT NULL AUTO_INCREMENT,
    user_id      BIGINT          NOT NULL,
    title        VARCHAR(100)    NOT NULL COMMENT 'Short income title',
    amount       DECIMAL(15, 2)  NOT NULL COMMENT 'Income amount (up to 999 billion)',
    category     VARCHAR(50)     NOT NULL COMMENT 'SALARY|FREELANCE|BUSINESS|INVESTMENT|RENTAL|GIFT|BONUS|OTHER',
    income_date  DATE            NOT NULL COMMENT 'Date the income was received',
    description  TEXT            NULL     COMMENT 'Optional additional notes',
    created_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    CONSTRAINT fk_income_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_income_user_id      (user_id),
    INDEX idx_income_date         (income_date),
    INDEX idx_income_category     (category),
    INDEX idx_income_user_date    (user_id, income_date),
    INDEX idx_income_user_cat     (user_id, category)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='User income records';

-- ==============================================================
--  TABLE 5: expense
--  Records all expense entries for a user
-- ==============================================================
CREATE TABLE IF NOT EXISTS expense (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    user_id       BIGINT          NOT NULL,
    title         VARCHAR(100)    NOT NULL COMMENT 'Short expense title',
    amount        DECIMAL(15, 2)  NOT NULL COMMENT 'Expense amount',
    category      VARCHAR(50)     NOT NULL COMMENT 'FOOD|TRANSPORT|UTILITIES|HEALTHCARE|EDUCATION|ENTERTAINMENT|SHOPPING|RENT|EMI|INSURANCE|OTHER',
    expense_date  DATE            NOT NULL COMMENT 'Date the expense was made',
    description   TEXT            NULL     COMMENT 'Optional additional notes',
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    CONSTRAINT fk_expense_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_expense_user_id      (user_id),
    INDEX idx_expense_date         (expense_date),
    INDEX idx_expense_category     (category),
    INDEX idx_expense_user_date    (user_id, expense_date),
    INDEX idx_expense_user_cat     (user_id, category)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='User expense records';

-- ==============================================================
--  TABLE 6: budget
--  Monthly budget limits per category per user
-- ==============================================================
CREATE TABLE IF NOT EXISTS budget (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    user_id       BIGINT          NOT NULL,
    category      VARCHAR(50)     NOT NULL COMMENT 'Expense category this budget applies to',
    limit_amount  DECIMAL(15, 2)  NOT NULL COMMENT 'Maximum allowed spending',
    spent_amount  DECIMAL(15, 2)  NOT NULL DEFAULT 0.00 COMMENT 'Amount spent so far this month',
    month         INT             NOT NULL COMMENT '1=January … 12=December',
    year          INT             NOT NULL COMMENT 'Four-digit year e.g. 2024',
    status        VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE|WARNING|EXCEEDED|CLOSED',
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    CONSTRAINT fk_budget_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    -- Each user can have only one budget per category per month/year
    UNIQUE KEY uq_budget_user_cat_month (user_id, category, month, year),
    INDEX idx_budget_user_id  (user_id),
    INDEX idx_budget_period   (user_id, month, year)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Monthly budget limits per category';

-- ==============================================================
--  TABLE 7: prediction
--  Financial predictions generated by algorithms
-- ==============================================================
CREATE TABLE IF NOT EXISTS prediction (
    id                 BIGINT          NOT NULL AUTO_INCREMENT,
    user_id            BIGINT          NOT NULL,
    target_month       INT             NOT NULL COMMENT 'Predicted month (1–12)',
    target_year        INT             NOT NULL COMMENT 'Predicted year',
    predicted_expense  DECIMAL(15, 2)  NOT NULL COMMENT 'Predicted total expense',
    predicted_savings  DECIMAL(15, 2)  NOT NULL COMMENT 'Predicted total savings',
    predicted_income   DECIMAL(15, 2)  NOT NULL COMMENT 'Predicted total income',
    algorithm_used     VARCHAR(50)     NOT NULL COMMENT 'MOVING_AVERAGE|LINEAR_REGRESSION',
    confidence_score   DECIMAL(5, 2)   NULL     COMMENT 'Prediction confidence 0.00-100.00',
    created_at         TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    CONSTRAINT fk_prediction_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_prediction_user_id (user_id),
    INDEX idx_prediction_period  (user_id, target_year, target_month)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='AI financial predictions';

-- ==============================================================
--  TABLE 8: reports
--  Tracks generated PDF and Excel reports
-- ==============================================================
CREATE TABLE IF NOT EXISTS reports (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    user_id       BIGINT        NOT NULL,
    report_name   VARCHAR(150)  NOT NULL COMMENT 'Human-readable report name',
    file_path     VARCHAR(500)  NOT NULL COMMENT 'Absolute server-side path to the file',
    report_type   VARCHAR(10)   NOT NULL COMMENT 'PDF|EXCEL',
    month         INT           NULL     COMMENT 'Report month (null = annual)',
    year          INT           NULL     COMMENT 'Report year',
    generated_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    CONSTRAINT fk_reports_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_reports_user_id (user_id),
    INDEX idx_reports_period  (user_id, year, month)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Generated financial report files';

-- ==============================================================
--  TABLE 9: notifications
--  In-app notifications for users
-- ==============================================================
CREATE TABLE IF NOT EXISTS notifications (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    user_id     BIGINT        NOT NULL,
    title       VARCHAR(150)  NOT NULL COMMENT 'Short notification title',
    message     VARCHAR(500)  NOT NULL COMMENT 'Full notification message',
    type        VARCHAR(50)   NOT NULL COMMENT 'BUDGET_LIMIT_WARNING|OVERSPENDING_ALERT|MONTHLY_REMINDER|PREDICTION_READY|REPORT_GENERATED',
    is_read     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '0=Unread, 1=Read',
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notif_user_id   (user_id),
    INDEX idx_notif_is_read   (user_id, is_read),
    INDEX idx_notif_type      (type)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='User in-app notifications';

-- ==============================================================
--  SEED DATA — Default Roles
-- ==============================================================
INSERT IGNORE INTO roles (name, description) VALUES
    ('ROLE_USER',  'Standard user — can manage own income, expenses, budgets, and reports'),
    ('ROLE_ADMIN', 'Administrator — full system access');

-- ==============================================================
--  SEED DATA — Default Admin User
--  Password: Admin@123 (BCrypt-encoded)
--  CHANGE THIS PASSWORD IMMEDIATELY in production!
-- ==============================================================
INSERT IGNORE INTO users (username, email, password, first_name, last_name, currency, enabled)
VALUES (
    'admin',
    'admin@smartfinance.com',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5H.g5F8yJ3Pu2',
    'Admin',
    'User',
    'INR',
    1
);

-- Assign ROLE_ADMIN to admin user
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';
