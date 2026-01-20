# Full Stack Migration Plan: Node.js/MongoDB/React → Java/Spring Boot/PostgreSQL/Next.js

## Project Overview

**Project**: CampusConnect - Multi-tenant SaaS Placement Management System  
**Current Stack**: Node.js + Express + MongoDB + React  
**Target Stack**: Java 21 + Spring Boot 3.x + PostgreSQL 15+ + Next.js  
**Scale Target**: 10,000+ simultaneous users during placement drives  
**Multi-tenancy Strategy**: Column-based isolation (`college_id` on all tables)  
**Timeline**: 12-16 weeks

---

## Phase 0: Pre-Migration Setup (Week 1)

### Tasks
- [ ] Set up Java 21 + Spring Boot 3.x project with Maven in new `backend-spring/` directory alongside existing `backend-node/`
- [ ] Configure PostgreSQL 15+ database (local + cloud instance) with proper schemas
- [ ] Set up Next.js 14+ project with App Router in new `frontend-next/` alongside existing `frontend/`
- [ ] Configure CI/CD pipelines to run both old and new systems in parallel
- [ ] Create database migration scripts using Flyway or Liquibase
- [ ] Set up development environment with Docker Compose for PostgreSQL + Redis

### Deliverables
- Spring Boot project skeleton with layered architecture (Controller → Service → Repository)
- Next.js project skeleton with App Router structure
- PostgreSQL database instance with initial schema
- Docker Compose configuration for local development

---

## Phase 1: Core Infrastructure & Auth (Week 2-3)

### Tasks
- [ ] **PostgreSQL Schema Design**: Create normalized tables for `colleges`, `users` with proper FK relationships
- [ ] **Normalize StudentData**: Break down 1221-line model into ~20 related tables:
  - `student_data` (main profile)
  - `education_tenth`, `education_twelfth`, `education_graduation`
  - `semester_records`
  - `technical_skills`, `soft_skills`
  - `projects`
  - `certifications`
  - `internships`, `work_experiences`
  - `achievements`
  - `publications`
- [ ] **Spring Security + JWT**: Implement authentication matching current flow
  - Access token (short-lived) + HTTP-only refresh cookie
  - CAPTCHA validation on login
  - Account lockout after 5 failed attempts
- [ ] **Multi-tenancy Filter**: Create `TenantFilter` to inject `college_id` into all queries via Spring AOP
- [ ] **Role-Based Access**: Implement `@PreAuthorize` annotations for 4-tier hierarchy:
  - SuperAdmin → Admin → Moderator → Student
- [ ] **Data Migration Script**: Write ETL script to migrate MongoDB documents to PostgreSQL

### Key Entities

```java
// User Entity
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String email;
    
    private String password; // BCrypt hashed
    
    @Enumerated(EnumType.STRING)
    private Role role; // SUPERADMIN, ADMIN, MODERATOR, STUDENT
    
    @ManyToOne
    @JoinColumn(name = "college_id")
    private College college;
    
    private boolean isActive;
    private int failedLoginAttempts;
    private LocalDateTime lockoutUntil;
}

// College Entity
@Entity
@Table(name = "colleges")
public class College {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String name;
    
    @Column(unique = true)
    private String code;
    
    private String address;
    
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus subscriptionStatus;
}
```

### Deliverables
- Complete PostgreSQL schema with all foreign keys
- JWT authentication service with refresh token rotation
- Multi-tenant query filtering
- MongoDB to PostgreSQL ETL script (first run)

---

## Phase 2: Student Domain (Week 4-6)

### Tasks
- [ ] **JPA Entities**: Create all student-related entities with proper relationships
- [ ] **Student API**: Implement all 15 student endpoints:
  - `GET /api/students/profile` - Get student profile
  - `PUT /api/students/profile` - Update student profile
  - `POST /api/students/photo` - Upload profile photo
  - `POST /api/students/resume` - Upload resume
  - `POST /api/students/resume/generate` - Generate resume from profile
  - `GET /api/students/jobs` - Get jobs with eligibility status
  - `GET /api/students/eligible-jobs` - Get only eligible jobs
  - `GET /api/students/applications` - Get student applications
  - `GET /api/students/placement-card` - Get placement card data
  - `GET /api/students/notifications` - Get notifications
  - `PUT /api/students/notifications/:id/read` - Mark notification read
  - `PUT /api/students/notifications/read-all` - Mark all read
  - `POST /api/students/delete-request` - Request profile deletion
  - `GET /api/students/offers` - Get job offers
  - `POST /api/students/offers/:id/accept` - Accept offer
- [ ] **File Upload Service**: Integrate AWS S3 SDK + Cloudinary SDK
- [ ] **Profile Completion Service**: Port weighted calculation logic:
  ```java
  public class ProfileCompletionService {
      private static final Map<String, Integer> WEIGHTS = Map.of(
          "basicInfo", 14,      // phone, dob, gender, address
          "education", 18,      // 10th, 12th, graduation
          "academics", 10,      // CGPA
          "skills", 14,         // technical, frameworks, soft skills
          "projects", 14,       // At least 2 projects
          "experience", 10,     // Internships or work experience
          "certifications", 5,
          "achievements", 5,
          "testScores", 3,
          "patents", 2,
          "resume", 5
      );
  }
  ```
- [ ] **Eligibility Service**: Implement multi-criteria eligibility checking:
  - 10th percentage check
  - 12th percentage check
  - CGPA check
  - Backlog check (current and total)
  - Department/branch check
  - Verification status check

### Key Entities

```java
@Entity
@Table(name = "student_data")
public class StudentData {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "college_id")
    private College college;
    
    // Personal Info
    private String fullName;
    private String registerNumber;
    private LocalDate dateOfBirth;
    private String phone;
    private String gender;
    private String permanentAddress;
    private String currentAddress;
    
    // Academics
    private BigDecimal cgpa;
    private BigDecimal tenthPercentage;
    private BigDecimal twelfthPercentage;
    private Integer currentBacklogs;
    private Integer totalBacklogs;
    
    // Status
    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus; // PENDING, VERIFIED, REJECTED
    
    @Enumerated(EnumType.STRING)
    private PlacementStatus placementStatus; // ELIGIBLE, NOT_ELIGIBLE, PLACED, OPTED_OUT
    
    // Files
    private String photoUrl;
    private String resumeUrl;
    
    // Relationships
    @OneToMany(mappedBy = "studentData", cascade = CascadeType.ALL)
    private List<Project> projects;
    
    @OneToMany(mappedBy = "studentData", cascade = CascadeType.ALL)
    private List<TechnicalSkill> technicalSkills;
    
    @OneToMany(mappedBy = "studentData", cascade = CascadeType.ALL)
    private List<Certification> certifications;
    
    @OneToMany(mappedBy = "studentData", cascade = CascadeType.ALL)
    private List<Internship> internships;
}
```

### Deliverables
- All student JPA entities with relationships
- Complete student REST API (15 endpoints)
- File upload integration (S3 + Cloudinary)
- Profile completion calculation service
- Eligibility checking service

---

## Phase 3: Jobs & Applications (Week 7-8)

### Tasks
- [ ] **Job Entity**: Create `Job`, `JobEligibility`, `HiringRound`, `JobAttachment` tables
- [ ] **Application Entity**: Create `Application`, `ApplicationRound` with 27-status state machine
- [ ] **Application Workflow Service**: Implement status transitions:
  ```
  pending → under_review → shortlisted → 
    aptitude_scheduled → aptitude_cleared/aptitude_rejected →
    technical_scheduled → technical_cleared/technical_rejected →
    hr_scheduled → hr_cleared/hr_rejected →
    selected → offered → offer_accepted/offer_rejected → joined
  ```
- [ ] **Job API** (12 endpoints):
  - `POST /api/jobs` - Create job
  - `GET /api/jobs` - Get all jobs (filtered by role)
  - `GET /api/jobs/:id` - Get job by ID
  - `PUT /api/jobs/:id` - Update job
  - `PUT /api/jobs/:id/status` - Change job status
  - `DELETE /api/jobs/:id` - Delete job
  - `PUT /api/jobs/:id/extend` - Extend deadline
  - `GET /api/jobs/:id/eligibility` - Check eligibility
  - `GET /api/jobs/:id/statistics` - Get job statistics
  - `POST /api/jobs/bulk/status` - Bulk update status
  - `POST /api/jobs/bulk/close-expired` - Close expired jobs
  - `GET /api/jobs/special/closing-soon` - Get jobs closing soon
- [ ] **Application API**:
  - `POST /api/applications` - Create application (student)
  - `GET /api/applications` - Get applications (filtered by role)
  - `PUT /api/applications/:id/status` - Update status (admin/moderator)
  - `PUT /api/applications/:id/rejection-reason` - Add rejection reason

### Key Entities

```java
@Entity
@Table(name = "jobs")
public class Job {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    private String company;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String location;
    private String workMode; // ONSITE, REMOTE, HYBRID
    private String employmentType; // FULL_TIME, PART_TIME, INTERNSHIP, CONTRACT
    
    private BigDecimal salaryLpa;
    private Integer stipend;
    
    private LocalDateTime applicationDeadline;
    private LocalDateTime driveDate;
    
    @Enumerated(EnumType.STRING)
    private JobStatus status; // DRAFT, ACTIVE, INACTIVE, CLOSED, CANCELLED
    
    @ManyToOne
    @JoinColumn(name = "college_id")
    private College college;
    
    @ManyToOne
    @JoinColumn(name = "posted_by")
    private User postedBy;
    
    @OneToOne(mappedBy = "job", cascade = CascadeType.ALL)
    private JobEligibility eligibility;
    
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL)
    private List<HiringRound> hiringRounds;
}

@Entity
@Table(name = "applications", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "student_id"}))
public class Application {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job;
    
    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;
    
    @ManyToOne
    @JoinColumn(name = "college_id")
    private College college;
    
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;
    
    private Integer currentRound;
    private LocalDateTime appliedAt;
    
    // Selection details
    private LocalDateTime selectionDate;
    private Integer offeredCtc;
    private String offeredRole;
    private LocalDate joiningDate;
    
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private List<ApplicationRound> rounds;
}
```

### Deliverables
- Job and Application JPA entities
- Application state machine with all 27 statuses
- Complete Job REST API (12 endpoints)
- Complete Application REST API (4 endpoints)

---

## Phase 4: Admin & Moderator Features (Week 9-10)

### Tasks
- [ ] **Moderator Management API**:
  - `GET /api/admin/moderators` - Get moderators
  - `POST /api/admin/moderators` - Create moderator
  - `PUT /api/admin/moderators/:id` - Update moderator
  - `PATCH /api/admin/moderators/:id/toggle` - Toggle status
- [ ] **Verification Workflow API**:
  - `GET /api/verification/queue` - Get verification queue
  - `GET /api/verification/count` - Get queue count
  - `GET /api/verification/:id` - Get verification details
  - `POST /api/verification/:id/approve` - Approve verification
  - `POST /api/verification/:id/reject` - Reject verification
- [ ] **Profile Lock/Unlock**: Implement personal and academic info locking
- [ ] **Invitation System API**:
  - `GET /api/invitations` - Get all invitations
  - `POST /api/invitations` - Create invitation
  - `POST /api/invitations/bulk` - Bulk create
  - `POST /api/invitations/:id/resend` - Resend invitation
  - `DELETE /api/invitations/:id` - Cancel invitation
- [ ] **Email Service**: Spring Mail with Gmail SMTP
- [ ] **Analytics Service**:
  - `GET /api/analytics/placement-stats` - Placement statistics
  - `GET /api/analytics/eligibility-violations` - Eligibility violations
  - `GET /api/analytics/weekly-summary` - Weekly summary
  - `GET /api/analytics/export` - Export data (Excel/CSV)
- [ ] **Audit Logging**: AOP-based audit trail with 37 action types
- [ ] **Notification Service**: WebSocket with Spring WebSocket/STOMP

### Deliverables
- Complete Admin API for moderator management
- Verification workflow with profile locking
- Invitation system with email integration
- Analytics and export services
- Real-time notification via WebSocket
- Comprehensive audit logging

---

## Phase 5: Next.js Frontend (Week 11-14)

### Tasks
- [ ] **Project Setup**:
  - Next.js 14+ with App Router
  - TailwindCSS 3.x
  - Shadcn/ui component library
  - React Query for data fetching
  - Zod for validation
- [ ] **Auth Context & Middleware**:
  - JWT token handling
  - Role-based route protection
  - Middleware for authentication
- [ ] **Student Dashboard**: Migrate `StudentDash.jsx` (3093 lines) into modular components:
  - `app/(student)/dashboard/page.tsx`
  - `components/student/ProfileSection.tsx`
  - `components/student/JobsSection.tsx`
  - `components/student/ApplicationsSection.tsx`
  - `components/student/NotificationsSection.tsx`
- [ ] **Admin Dashboard**: Migrate `AdminDashboard.jsx` (1720 lines):
  - `app/(admin)/dashboard/page.tsx`
  - `components/admin/StatsCards.tsx`
  - `components/admin/JobManagement.tsx`
  - `components/admin/ModeratorManagement.tsx`
- [ ] **Moderator Dashboard**:
  - `app/(moderator)/dashboard/page.tsx`
  - `components/moderator/VerificationQueue.tsx`
  - `components/moderator/StudentSearch.tsx`
- [ ] **SuperAdmin Dashboard**:
  - `app/(superadmin)/dashboard/page.tsx`
  - `components/superadmin/CollegeManagement.tsx`
- [ ] **Forms Migration**: Convert all forms with server actions
- [ ] **API Integration**: Server components + React Query

### File Structure

```
frontend-next/
├── app/
│   ├── (auth)/
│   │   ├── login/page.tsx
│   │   ├── register/page.tsx
│   │   └── forgot-password/page.tsx
│   ├── (student)/
│   │   ├── dashboard/page.tsx
│   │   ├── jobs/page.tsx
│   │   ├── applications/page.tsx
│   │   └── profile/page.tsx
│   ├── (admin)/
│   │   ├── dashboard/page.tsx
│   │   ├── jobs/page.tsx
│   │   ├── moderators/page.tsx
│   │   └── analytics/page.tsx
│   ├── (moderator)/
│   │   ├── dashboard/page.tsx
│   │   ├── verification/page.tsx
│   │   └── students/page.tsx
│   ├── (superadmin)/
│   │   ├── dashboard/page.tsx
│   │   └── colleges/page.tsx
│   └── layout.tsx
├── components/
│   ├── ui/ (shadcn components)
│   ├── student/
│   ├── admin/
│   ├── moderator/
│   └── shared/
├── lib/
│   ├── api.ts
│   ├── auth.ts
│   └── utils.ts
└── middleware.ts
```

### Deliverables
- Complete Next.js application with App Router
- All dashboards migrated (Student, Admin, Moderator, SuperAdmin)
- All forms with validation
- Real-time updates via WebSocket
- Mobile-responsive design

---

## Phase 6: Testing & Cutover (Week 15-16)

### Tasks
- [ ] **Unit Tests**: JUnit 5 for services and utilities
- [ ] **Integration Tests**: Testcontainers for PostgreSQL testing
- [ ] **API Tests**: MockMvc for controller testing
- [ ] **Frontend Tests**: Jest + React Testing Library
- [ ] **E2E Tests**: Playwright for critical flows
- [ ] **Load Testing**: JMeter/Gatling for 10,000+ concurrent users
- [ ] **Data Validation**: Compare MongoDB vs PostgreSQL data integrity
- [ ] **Gradual Traffic Shift**:
  - Week 15: Route 10% traffic to new system
  - Week 15.5: Route 50% traffic
  - Week 16: Route 100% traffic
- [ ] **Monitoring**: Set up Prometheus + Grafana dashboards
- [ ] **Deprecation**: Archive Node.js/MongoDB after 2-week observation

### Test Coverage Targets
- Unit tests: 80%+ coverage
- Integration tests: All critical paths
- E2E tests: Authentication, job application, verification workflow

### Deliverables
- Complete test suite
- Load testing reports
- Data migration validation report
- Production deployment
- Monitoring dashboards

---

## Risk Mitigation

### Technical Risks
| Risk | Mitigation |
|------|------------|
| Data loss during migration | Run continuous MongoDB→PostgreSQL sync; keep MongoDB as backup |
| Performance regression | Load test early; optimize N+1 queries with JPA fetch strategies |
| Authentication issues | Run parallel auth systems; gradual token migration |
| File upload failures | Keep Cloudinary/S3 configs identical; test thoroughly |

### Operational Risks
| Risk | Mitigation |
|------|------------|
| Extended downtime | Blue-green deployment; instant rollback capability |
| User confusion | Maintain identical UI/UX; provide user guides |
| Data inconsistency | Implement data validation jobs; reconciliation reports |

---

## Success Criteria

- [ ] All 60+ API endpoints functional with identical behavior
- [ ] All 4 dashboards fully operational
- [ ] Authentication flow working with same UX
- [ ] File uploads (photos, resumes) working
- [ ] Email notifications working
- [ ] Real-time updates working
- [ ] Multi-tenancy properly enforced
- [ ] Performance: <500ms API response time (p95)
- [ ] Scale: Handle 10,000+ concurrent users
- [ ] Zero data loss in migration

---

## Open Questions

1. **Database Migration Strategy**: One-time big-bang migration or continuous sync?
   - Recommendation: Continuous sync with final cutover

2. **Frontend Migration Priority**: Parallel with backend or sequential?
   - Option A: Parallel (faster, more resources needed)
   - Option B: Sequential (safer, longer timeline)

3. **Assessment & Proctoring Module**: Include now or defer?
   - PRD specifies: Tab switch detection, clipboard lock, auto-disqualification
   - Option A: Include in Phase 4
   - Option B: Defer to separate Phase 7

4. **Mobile App**: React Native mentioned in roadmap - include in scope?
   - Recommendation: Defer to post-migration phase
