-- Flyway Migration V1: Seed Initial Data
-- This migration creates essential seed data for the application
--
-- Super Admin Credentials:
--   Email: superadmin@campus.com
--   Password: SuperAdmin@123 (must change on first login in production)
--
-- BCrypt hash generated with strength 12 for "SuperAdmin@123"
-- You can generate a new hash using: new BCryptPasswordEncoder(12).encode("YourPassword")

-- Insert Test College (for development/testing)
INSERT INTO colleges (code, name, address, city, state, pincode, contact_email, contact_phone, website, subscription_status, is_active, created_at)
SELECT 'COL001', 'Test College', '123 Test St', 'Test City', 'Test State', '123456', 
       'admin@testcollege.edu', '9876543210', 'https://testcollege.edu', 'ACTIVE', true, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM colleges WHERE code = 'COL001');

-- Insert Super Admin User
-- Password: SuperAdmin@123
-- IMPORTANT: Change this password immediately after first login in production!
INSERT INTO users (email, full_name, password_hash, role, college_id, is_active, is_locked, failed_login_attempts, created_at)
SELECT 'superadmin@campus.com', 'Super Administrator',
       '$2a$12$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsS.hFOKnFtS',
       'SUPER_ADMIN', NULL, true, false, 0, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'superadmin@campus.com');
