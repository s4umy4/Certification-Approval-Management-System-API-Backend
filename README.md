# Certification Approval Management System (FSD-31)

## 1. Project Overview
A REST backend where **applicants** submit certification requests and **verifiers** verify or reject them.
The critical rule is enforced in the service layer with one atomic MongoDB update:
**every request can be verified or rejected only once.** After that, every further action returns `409 Conflict`.

## 2. Tech Stack
Java 21 · Spring Boot 3.5 · Spring Security (JWT, stateless) · Spring Data MongoDB · MongoDB (Atlas in production)
· springdoc-openapi (Swagger UI) · Lombok · Maven · Docker (deployment)

## 3. User Roles and Permissions
| Action | APPLICANT | VERIFIER |
|---|:-:|:-:|
| Register / log in | yes | yes |
| Submit a certification request | yes | no (403) |
| View own requests and their status | yes | no (403) |
| View one request | own only | any |
| View all requests (filter by status) | no (403) | yes |
| Verify / reject a request | no (403) | yes, once per request |

## 4. API Endpoints
Base path `/api`. All endpoints except register and login need `Authorization: Bearer <JWT>`.

| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Register as APPLICANT or VERIFIER |
| POST | `/api/auth/login` | public | Returns the JWT access token |
| GET | `/api/auth/me` | any | Current user |
| POST | `/api/certifications` | APPLICANT | Submit a request (status `PENDING`) |
| GET | `/api/certifications/my` | APPLICANT | My requests with live status |
| GET | `/api/certifications?status=PENDING` | VERIFIER | All requests, optional status filter |
| GET | `/api/certifications/{id}` | owner / VERIFIER | One request |
| PATCH | `/api/certifications/{id}/verify` | VERIFIER | Verify a PENDING request (body optional: `{"remarks":"..."}`) |
| PATCH | `/api/certifications/{id}/reject` | VERIFIER | Reject a PENDING request (body: `{"remarks":"..."}` required) |

Swagger UI: `/swagger-ui.html`

Status codes: `400` validation, `401` missing/invalid JWT or bad login, `403` wrong role or someone else's request,
`404` not found, `409` already processed / duplicate email.

## 5. Database Schema (MongoDB)
**users**
| Field | Type | Notes |
|---|---|---|
| _id | ObjectId | |
| name | String | |
| email | String | unique index, stored lower-case |
| passwordHash | String | BCrypt |
| role | String | `APPLICANT` or `VERIFIER` |
| createdAt | Date | |

**certification_requests**
| Field | Type | Notes |
|---|---|---|
| _id | ObjectId | |
| applicantId, applicantName | String | who submitted |
| certificationName, issuingOrganization, credentialId, description | String | |
| issueDate, expiryDate | String (yyyy-MM-dd) | |
| status | String | `PENDING` -> `VERIFIED` or `REJECTED` (final) |
| submittedAt | Date | |
| verifiedById, verifiedByName, remarks, decidedAt | String / Date | set once by the verifier |

## 6. Run Locally
1. Install JDK 21, Maven 3.9+ and MongoDB (or run `docker compose up -d`).
2. Copy `.env.example` to `.env` and set `JWT_SECRET` (at least 32 random characters).
3. `mvn spring-boot:run`
4. Open http://localhost:8080/swagger-ui.html

Environment variables: `MONGODB_URI`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `CORS_ALLOWED_ORIGINS`, `PORT`.

## 7. Live Links
- Frontend: _add link_
- Backend: _add link_
- Swagger UI: _add backend link_/swagger-ui.html
