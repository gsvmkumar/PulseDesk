# PulseDesk

PulseDesk is a student project built using Spring Boot and PostgreSQL.  
It is a backend-only support ticket management system with JWT authentication, role-based access, tenant-based data separation, SLA handling, audit logging, comments, and Swagger API testing.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Maven
- Swagger / OpenAPI
- Spring Scheduler
- Spring AOP
- Spring Mail
- Spring AI

## Features

- Multi-tenant support ticket backend
- JWT-based authentication
- Role-based access for Admin, Agent, and Customer
- Ticket creation, assignment, status updates, resolve, close, reopen
- Internal and public comments
- SLA policy management
- SLA escalation scheduler
- Audit log tracking
- Swagger UI for API testing
- Seeded sample users and sample tickets

## Roles

### Admin
- View all users in tenant
- Create agent/customer users
- Manage SLA policies
- Assign tickets
- View audit logs

### Agent
- View assigned or unassigned tickets
- Update ticket status
- Resolve tickets
- Add comments
- Add internal notes

### Customer
- Create tickets
- View only their own tickets
- Add public comments
- Reopen or close their tickets

## Project Structure

```text
com.pulsedesk
├── config
├── controller
├── service
├── repository
├── entity
├── dto
├── security
├── tenant
├── aop
├── scheduler
├── exception
└── enums
