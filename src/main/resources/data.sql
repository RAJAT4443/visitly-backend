-- Seed default roles (INSERT IGNORE = skip if already exists on re-run)
INSERT IGNORE INTO roles (name) VALUES ('USER');
INSERT IGNORE INTO roles (name) VALUES ('ADMIN');

-- Seed default admin user
-- Password: Admin@123 (BCrypt hash, strength 10)
INSERT IGNORE INTO users (username, email, password_hash, created_at, updated_at)
VALUES (
    'admin',
    'admin@visitly.io',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iyddB9ZMiIf0DyxAqDfJQMuOaYi6',
    NOW(),
    NOW()
);

-- Assign ADMIN role to admin user
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.email = 'admin@visitly.io'
  AND r.name = 'ADMIN';
