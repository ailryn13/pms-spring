# API Path Deviations from PRD

This document outlines intentional API path deviations from the original PRD specification
for the CampusConnect Placement Management System.

## Super Admin APIs

| PRD Specification | Actual Implementation | Reason |
|-------------------|----------------------|--------|
| `GET /api/admin/colleges` | `GET /api/v1/super-admin/colleges` | Version namespacing for future API evolution |
| `POST /api/admin/colleges` | `POST /api/v1/super-admin/colleges` | Clearer role separation from regular Admin |
| `PUT /api/admin/colleges/{id}` | `PUT /api/v1/super-admin/colleges/{id}` | Consistent with v1 prefix |
| `DELETE /api/admin/colleges/{id}` | `DELETE /api/v1/super-admin/colleges/{id}` | Consistent with v1 prefix |

## Eligibility APIs (Extended Feature)

| PRD Specification | Actual Implementation | Reason |
|-------------------|----------------------|--------|
| Not specified | `GET /api/v1/eligibility/check/{studentId}/job/{jobDriveId}` | Extended feature for eligibility preview |
| Not specified | `GET /api/v1/eligibility/job/{jobDriveId}/eligible-students` | Admin/Moderator utility |
| Not specified | `GET /api/v1/eligibility/job/{jobDriveId}/ineligible-students` | Admin/Moderator utility |

## Notes

1. **Version Prefix (`/api/v1/`)**: Used for newer endpoints to support API versioning strategy
2. **Role-Specific Prefixes**: SuperAdmin uses `/super-admin/` to clearly distinguish from regular Admin operations
3. **All PRD-specified endpoints are implemented** at their documented paths; these are additional/renamed endpoints

## Compliance Summary

- **Core Student APIs**: ✅ Exact match (`/api/student/*`)
- **Core Auth APIs**: ✅ Exact match (`/api/auth/*`)
- **Moderator APIs**: ✅ Exact match (`/api/moderator/*`) including new `/reject` endpoint
- **Job API**: ✅ Exact match (`/api/jobs/*`)
- **Test/Proctoring APIs**: ✅ Exact match (`/api/test/*`)
- **Super Admin APIs**: ⚠️ Path updated with versioning
