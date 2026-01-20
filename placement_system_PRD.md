Project Name: CampusConnect (Placement Management System)
1. Executive Summary
A multi-tenant SaaS platform designed to streamline campus placements for colleges. It replaces manual Google Forms with a centralized "One-Click Application" system, includes an automated Proctoring Assessment module, and a basic ATS (Applicant Tracking System) for resume filtering.

Target Scale: High concurrency (10,000+ simultaneous users during placement drives). Primary Constraint: Must be robust, secure, and support multi-tenancy (data isolation between colleges).

2. Technology Stack & Architecture
Backend (The Core)
Language: Java 21

Framework: Spring Boot 3.x

Build Tool: Maven/Gradle

Architecture: Layered (Controller -> Service -> Repository)

Concurrency: Multi-threaded handling for high-load endpoints.

Database (The Source of Truth)
Database: PostgreSQL 15+

ORM: Spring Data JPA (Hibernate)

Tenant Strategy: Column-based isolation. Every table MUST include a college_id column.

Frontend (User Interface)
Framework: Next.js (React)

Styling: Tailwind CSS

State Management: React Query / Context API

HTTP Client: Axios

Security & Compliance
Auth: JWT (JSON Web Tokens) with Role-Based Access Control (RBAC).

Proctoring: Browser Event Listeners (Page Visibility API, Clipboard Events) + Server-side timestamp validation.

3. User Roles & Hierarchy
Student:

Creates profile (Marks, Skills).

Applies to drives ("One Click").

Takes assessments.

Access Level: Read/Write Own Data Only.

Moderator (Department Coordinator / Class Rep):

Role: The bridge between Students and Admin.

Responsibilities: Verifies student data (e.g., checks if 10th/12th marks proofs are valid), approves student profiles for eligibility, unlocks blocked accounts.

Access Level: Read/Write Students in their assigned Dept; No access to create Job Drives.

Placement Officer (Admin):

Creates Job Drives & Criteria.

Manages Test Banks.

Views Analytics & Final Shortlists.

Access Level: Full Read/Write for their specific College.

Super Admin (SaaS Owner):

Onboards new colleges (Tenants).

Access Level: Global System Config.

4. Feature Specifications
Module A: The Placement Engine (Core)
Student Profile:

Standardized inputs for Academic History (10th, 12th, UG CGPA), Skills, and Contact Info.

Validation: Strict type checks (Double for marks, String for phone).

Profile Verification (Moderator Workflow):

Student submits profile -> Status: PENDING_VERIFICATION.

Moderator reviews -> Status: VERIFIED.

Note: Students cannot apply to drives until Status is VERIFIED.

One-Click Apply:

Logic: When a student clicks "Apply", the Backend Service checks Student.cgpa >= Job.criteria.

Success: Application saved.

Failure: Return error "Eligibility criteria not met."

Module B: Assessment & Proctoring (Mock Tests)
Test Environment:

Timed assessments (Server-side timer enforcement).

Anti-Cheat Measures:

Tab Switch Detection: Frontend listens to visibilitychange. On event, send alert to Backend.

Clipboard Lock: Disable Copy/Paste/Right-Click via CSS/JS.

Disqualification: If tab_switch_count >= 3, auto-submit and flag test.

Module C: ATS Lite (Resume Parser)
Upload: Students upload PDF resumes (Stored in AWS S3/Local Storage).

Scanning: Backend converts PDF to text and checks for presence of keywords defined in the Job Description.

5. Data Schema (Entity Definitions)
Note to Copilot: Use these field definitions to generate Java JPA Entities.

Entity: Student
id (Long, PK)

full_name (String)

email (String, Unique)

mobile_number (String, 10 digits)

tenth_percentage (Double)

twelfth_percentage (Double)

current_cgpa (Double)

active_backlogs (Integer)

history_backlogs (Integer)

is_verified (Boolean, Default False) - New field for Moderator

college_id (String, Tenant Key)

Entity: JobDrive
id (Long, PK)

company_name (String)

job_description (Text)

criteria_10th (Double)

criteria_12th (Double)

criteria_cgpa (Double)

eligible_branches (List<String>)

college_id (String)

Entity: Application
id (Long, PK)

student (ManyToOne)

job_drive (ManyToOne)

applied_at (Timestamp)

status (Enum: APPLIED, SHORTLISTED, REJECTED)

ats_score (Integer)

Entity: TestAttempt (Proctoring Logs)
id (Long, PK)

student (ManyToOne)

test_id (Long)

start_time (LocalDateTime)

end_time (LocalDateTime)

tab_switch_count (Integer, Default 0)

is_disqualified (Boolean)

6. API Requirements (Endpoints)
POST /api/auth/register - Student registration with profile data.

POST /api/moderator/verify/{studentId} - New Endpoint: Moderator approves a student profile.

POST /api/jobs/{id}/apply - The "One Click" endpoint. Contains logic to validate eligibility AND verification status.

POST /api/test/warning - Receives tab-switch alerts from frontend.

GET /api/student/dashboard - Fetches eligible jobs based on student profile.

Senior Mentor Note:
I added the is_verified boolean to the Student entity and a specific API endpoint (/api/moderator/verify). This is crucial. Now, your code logic for "One Click Apply" should look like this:

Java

if (!student.isVerified()) {
    throw new RuntimeException("Profile not verified by Moderator yet.");
}
// ... then check CGPA
This prevents students from faking their marks to bypass the filters. You are ready to build.

## 7. Extended Features (Implemented Beyond Core PRD)

### 7.1 Company Management
- Pre-register companies with details (website, industry, size)
- Company approval workflow (PENDING → APPROVED)
- Link companies to job drives

### 7.2 Announcements System
- Role-targeted announcements (ALL, STUDENTS, MODERATORS)
- Priority levels (LOW, MEDIUM, HIGH, URGENT)
- Pinned announcements

### 7.3 Events & Calendar
- Placement events with date/time/location
- Event types: PLACEMENT_DRIVE, WORKSHOP, WEBINAR, etc.

### 7.4 Audit Logging
- Track all sensitive operations
- Store actor, action, entity, timestamp
- IP address logging

### 7.5 Bulk Operations
- Excel import for student invitations
- Batch verification by moderators

### 7.6 Statistics & Analytics
- Placement rates by department
- Company-wise hiring trends
- Student application funnel

## 8. API Endpoints (Complete List)

### Authentication
- POST /api/auth/register
- POST /api/auth/login
- POST /api/auth/refresh

### Student APIs
- GET /api/student/dashboard
- GET /api/student/profile
- PUT /api/student/profile
- POST /api/student/resume/upload
- GET /api/student/applications

### Moderator APIs
- GET /api/moderator/pending-verifications
- POST /api/moderator/verify/{studentId}
- POST /api/moderator/reject/{studentId}

### Admin APIs
- CRUD /api/admin/jobs
- CRUD /api/admin/companies
- CRUD /api/admin/announcements
- GET /api/admin/statistics

### Proctoring APIs
- POST /api/test/start/{testId}
- POST /api/test/warning
- POST /api/test/submit/{attemptId}