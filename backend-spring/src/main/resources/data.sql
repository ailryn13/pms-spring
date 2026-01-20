-- Initial College (H2 compatible - matches JPA College entity columns)
MERGE INTO colleges (id, code, name, address, city, state, pincode, contact_email, contact_phone, website, subscription_status, is_active, created_at)
KEY(id)
VALUES (1, 'COL001', 'Test College', '123 Test St', 'Test City', 'Test State', '123456', 'admin@testcollege.edu', '9876543210', 'https://testcollege.edu', 'ACTIVE', true, CURRENT_TIMESTAMP);

-- Initial Super Admin (H2 compatible - matches JPA User entity columns)
-- Email: superadmin@campus.com
-- Password: password123
MERGE INTO users (id, email, full_name, password_hash, role, is_active, is_locked, failed_login_attempts, created_at)
KEY(id)
VALUES (1, 'superadmin@campus.com', 'Super Administrator', 
        '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 
        'SUPER_ADMIN', true, false, 0, CURRENT_TIMESTAMP);

