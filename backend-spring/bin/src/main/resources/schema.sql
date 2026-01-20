-- CampusConnect Database Schema
-- PostgreSQL 15+ Compatible
-- Multi-tenant SaaS with college_id isolation

-- ============================================
-- COLLEGES TABLE (Tenants)
-- ============================================
CREATE TABLE IF NOT EXISTS colleges (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50) UNIQUE NOT NULL,
    domain VARCHAR(100),
    logo_url VARCHAR(500),
    subscription_plan VARCHAR(50) DEFAULT 'BASIC',
    subscription_expires_at TIMESTAMP,
    max_students INTEGER DEFAULT 1000,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- USERS TABLE (Authentication)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'STUDENT',
    college_id VARCHAR(50) NOT NULL REFERENCES colleges(id),
    is_active BOOLEAN DEFAULT TRUE,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(email, college_id)
);

CREATE INDEX idx_users_email_college ON users(email, college_id);
CREATE INDEX idx_users_college_id ON users(college_id);
CREATE INDEX idx_users_role ON users(role);

-- ============================================
-- STUDENTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS students (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    mobile_number VARCHAR(15),
    
    -- Academic Details (as per PRD)
    tenth_percentage DECIMAL(5,2),
    twelfth_percentage DECIMAL(5,2),
    current_cgpa DECIMAL(4,2),
    active_backlogs INTEGER DEFAULT 0,
    history_backlogs INTEGER DEFAULT 0,
    branch VARCHAR(100),
    
    -- Documents
    resume_url VARCHAR(500),
    profile_photo_url VARCHAR(500),
    
    -- Verification (Moderator workflow)
    is_verified BOOLEAN DEFAULT FALSE,
    verification_status VARCHAR(50) DEFAULT 'PENDING_VERIFICATION',
    verification_notes TEXT,
    verified_by BIGINT REFERENCES users(id),
    verified_at TIMESTAMP,
    
    -- Placement status
    is_placed BOOLEAN DEFAULT FALSE,
    
    -- Multi-tenancy
    college_id VARCHAR(50) NOT NULL REFERENCES colleges(id),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(email, college_id)
);

CREATE INDEX idx_students_college_id ON students(college_id);
CREATE INDEX idx_students_verification ON students(college_id, verification_status);
CREATE INDEX idx_students_branch ON students(college_id, branch);
CREATE INDEX idx_students_placed ON students(college_id, is_placed);

-- ============================================
-- JOB_DRIVES TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS job_drives (
    id BIGSERIAL PRIMARY KEY,
    company_name VARCHAR(200) NOT NULL,
    company_logo_url VARCHAR(500),
    company_website VARCHAR(500),
    job_title VARCHAR(200) NOT NULL,
    job_description TEXT,
    job_type VARCHAR(50) NOT NULL, -- FULL_TIME, INTERNSHIP, CONTRACT
    location VARCHAR(200),
    salary DECIMAL(15,2),
    currency VARCHAR(10) DEFAULT 'INR',
    
    -- Eligibility Criteria (as per PRD)
    criteria_10th DECIMAL(5,2),
    criteria_12th DECIMAL(5,2),
    criteria_cgpa DECIMAL(4,2),
    max_active_backlogs INTEGER,
    eligible_branches TEXT, -- Comma-separated
    
    -- Schedule
    registration_deadline TIMESTAMP,
    drive_date TIMESTAMP,
    drive_link VARCHAR(500),
    
    -- Status
    status VARCHAR(50) DEFAULT 'OPEN',
    application_count INTEGER DEFAULT 0,
    
    -- Audit
    created_by BIGINT REFERENCES users(id),
    college_id VARCHAR(50) NOT NULL REFERENCES colleges(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_job_drives_college_status ON job_drives(college_id, status);
CREATE INDEX idx_job_drives_deadline ON job_drives(registration_deadline);

-- ============================================
-- APPLICATIONS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS applications (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES students(id),
    job_drive_id BIGINT NOT NULL REFERENCES job_drives(id),
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Status tracking
    status VARCHAR(50) DEFAULT 'APPLIED',
    
    -- ATS Score (as per PRD)
    ats_score INTEGER,
    ats_keywords_matched TEXT,
    
    -- Snapshot of resume at application time
    resume_snapshot_url VARCHAR(500),
    
    -- Admin notes
    admin_notes TEXT,
    
    -- Multi-tenancy
    college_id VARCHAR(50) NOT NULL REFERENCES colleges(id),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(student_id, job_drive_id)
);

CREATE INDEX idx_applications_student ON applications(student_id, college_id);
CREATE INDEX idx_applications_job ON applications(job_drive_id, college_id);
CREATE INDEX idx_applications_status ON applications(college_id, status);

-- ============================================
-- TESTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS tests (
    id BIGSERIAL PRIMARY KEY,
    job_drive_id BIGINT REFERENCES job_drives(id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    duration_minutes INTEGER NOT NULL,
    total_marks INTEGER,
    passing_marks INTEGER,
    
    -- Proctoring settings (as per PRD)
    enable_proctoring BOOLEAN DEFAULT TRUE,
    max_tab_switches INTEGER DEFAULT 3,
    enable_clipboard_lock BOOLEAN DEFAULT TRUE,
    enable_right_click_lock BOOLEAN DEFAULT TRUE,
    
    -- Schedule
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    
    -- Multi-tenancy
    college_id VARCHAR(50) NOT NULL REFERENCES colleges(id),
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tests_job ON tests(job_drive_id);
CREATE INDEX idx_tests_college ON tests(college_id);

-- ============================================
-- TEST_ATTEMPTS TABLE (Proctoring)
-- ============================================
CREATE TABLE IF NOT EXISTS test_attempts (
    id BIGSERIAL PRIMARY KEY,
    test_id BIGINT NOT NULL REFERENCES tests(id),
    student_id BIGINT NOT NULL REFERENCES students(id),
    
    -- Timing
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    submitted_at TIMESTAMP,
    
    -- Proctoring metrics (as per PRD)
    tab_switch_count INTEGER DEFAULT 0,
    copy_paste_attempts INTEGER DEFAULT 0,
    right_click_attempts INTEGER DEFAULT 0,
    fullscreen_exits INTEGER DEFAULT 0,
    
    -- Disqualification
    is_disqualified BOOLEAN DEFAULT FALSE,
    disqualification_reason TEXT,
    
    -- Score
    score INTEGER,
    attempt_status VARCHAR(50) DEFAULT 'IN_PROGRESS',
    
    -- Multi-tenancy
    college_id VARCHAR(50) NOT NULL REFERENCES colleges(id),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(test_id, student_id)
);

CREATE INDEX idx_test_attempts_student ON test_attempts(student_id);
CREATE INDEX idx_test_attempts_test ON test_attempts(test_id);
CREATE INDEX idx_test_attempts_college ON test_attempts(college_id);

-- ============================================
-- Trigger for updated_at
-- ============================================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_colleges_updated_at BEFORE UPDATE ON colleges 
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users 
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_students_updated_at BEFORE UPDATE ON students 
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_job_drives_updated_at BEFORE UPDATE ON job_drives 
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_applications_updated_at BEFORE UPDATE ON applications 
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_tests_updated_at BEFORE UPDATE ON tests 
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_test_attempts_updated_at BEFORE UPDATE ON test_attempts 
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
