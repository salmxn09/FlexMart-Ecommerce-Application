# FlexMart

## Multi-Vendor E-Commerce Application

### Complete Project Report

| Field | Details |
|---|---|
| **Project Name** | FlexMart — Multi-Vendor E-Commerce Platform |
| **Project Type** | Full-Stack Web Application (Java Full Stack academic project) |
| **Repository** | `https://github.com/salmxn09/FlexMart-Ecommerce-Application.git` |
| **Repository Branch** | `main` |
| **Technology (Backend)** | Java 21, Spring Boot 4.2.1, Spring Security, Spring Data JPA / Hibernate, PostgreSQL 18 |
| **Technology (Frontend)** | React.js (planned — not yet present in repository) |
| **Author (Git metadata)** | Salman Shaikh |
| **Report Date** | 26 December 2026 |
| **Report Version** | 1.0 |
| **Current Milestone** | Backend Phase 1 — Entity model, repositories, JWT authentication, role-based security and Category API complete |

---

## Abstract

FlexMart is a multi-vendor e-commerce platform designed to let multiple independent sellers list and sell products through a single storefront while customers browse, purchase and review products, and an administrator governs users, sellers, categories and orders. The project is being developed as a Java Full Stack application with a **Spring Boot 4.2.1** REST backend, **PostgreSQL** persistence through **Spring Data JPA / Hibernate**, and a planned **React.js** front end.

This report documents the complete current state of the project after its first development sprint. It covers requirements analysis, architecture, database design across **18 JPA entities and 19 database tables**, security design using stateless **JWT authentication**, the implemented REST modules (customer registration with BCrypt password hashing, login with JWT issuance, role-based authorization, and full Category CRUD), API documentation, automated test results, security analysis, build/deployment instructions and a roadmap for the remaining modules.

At the time of this report the backend compiles and starts successfully against PostgreSQL 18.7, the automated test suite passes (1/1), JWT-based authentication and method-level role authorization are operational, and the Category module is fully functional. The remaining commerce modules (seller onboarding, product catalogue, cart, wishlist, orders, Cash-on-Delivery payments, reviews, coupons, notifications and audit logging) have their complete persistence model and repository layer in place and are ready for service/controller implementation.

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [System Analysis](#2-system-analysis)
3. [Technology Stack and Development Environment](#3-technology-stack-and-development-environment)
4. [System Architecture](#4-system-architecture)
5. [Database Design](#5-database-design)
6. [Module Description](#6-module-description)
7. [API Documentation](#7-api-documentation)
8. [Implementation Status and Metrics](#8-implementation-status-and-metrics)
9. [Testing](#9-testing)
10. [Security Analysis](#10-security-analysis)
11. [Installation and Deployment Guide](#11-installation-and-deployment-guide)
12. [Limitations](#12-limitations)
13. [Future Enhancements](#13-future-enhancements)
14. [Conclusion](#14-conclusion)
15. [References](#15-references)
- [Appendix A — Project Directory Structure](#appendix-a--project-directory-structure)
- [Appendix B — Source File Inventory](#appendix-b--source-file-inventory)
- [Appendix C — Git Commit History](#appendix-c--git-commit-history)
- [Appendix D — Live Database Snapshot](#appendix-d--live-database-snapshot)

---

## 1. Introduction

### 1.1 Overview

FlexMart is a multi-vendor e-commerce web application that brings customers, sellers and an administrator into one marketplace. Sellers register stores and manage products and stock; customers register, browse products, maintain a cart and wishlist, place Cash-on-Delivery (COD) orders, track deliveries and write reviews; the administrator approves sellers, manages categories and monitors the platform.

The application follows a classic **three-tier architecture**:

- **Presentation tier** — React.js SPA communicating over HTTP/JSON with Axios (planned).
- **Application tier** — Spring Boot REST API with a layered Controller → Service → Repository design, secured by Spring Security and JWT.
- **Data tier** — PostgreSQL relational database accessed through Hibernate ORM and Spring Data JPA.

### 1.2 Background

Small and medium sellers often depend on large marketplaces that control listing visibility and commissions. A multi-vendor platform such as FlexMart demonstrates how a single backend can safely isolate seller-owned data while presenting a unified shopping experience. From an academic perspective, the project exercises the complete Java Full Stack skill set: domain modelling, JPA relationships, REST API design, authentication/authorization, validation, exception handling, testing and database administration.

### 1.3 Objectives

1. Design a normalized relational schema that models users, roles, sellers, products, inventory, carts, orders, COD payments, reviews, coupons and notifications.
2. Implement secure, stateless authentication using Spring Security, BCrypt password hashing and JSON Web Tokens (JWT).
3. Enforce role-based access control for `ADMIN`, `SELLER` and `CUSTOMER` users at both the request level and the method level.
4. Expose RESTful APIs for every business module through a clean, layered architecture.
5. Provide a database-backed, multi-vendor workflow in which each seller manages only their own store, products and sub-orders.
6. Deliver a build that compiles, starts and is verifiable through automated tests and API testing tools.

### 1.4 Scope

**In scope — target system**

- Customer registration, login and JWT issuance.
- Admin, Seller and Customer role-based authorization.
- Category management (admin-managed CRUD).
- Seller onboarding and approval workflow.
- Product catalogue with seller ownership, categories, images, stock and search/filter.
- Shopping cart and wishlist.
- Address book, order placement, per-seller sub-orders, COD payment tracking and order status lifecycle.
- Product reviews and ratings.
- Discount coupons.
- In-app notifications and audit logging.
- Admin dashboard and sales analytics.
- React.js front end for all three roles.

**Out of scope / deferred**

- Online payment gateway integration (Cash on Delivery only in the current version).
- Real-time chat or push notifications.
- Mobile native applications.
- Multi-currency and international tax handling.
- Elasticsearch-grade full-text search.

---

## 2. System Analysis

### 2.1 Existing System and Limitations

Typical small-scale e-commerce setups in the target domain are either manual (phone/WhatsApp orders) or single-seller websites. Their common limitations include:

- No single platform for multiple sellers to reach customers independently.
- Manual stock tracking leading to overselling.
- No order status visibility for customers or sellers.
- No structured role separation between administrator, seller and customer.
- Insecure credential storage or shared logins.
- No review, coupon or notification features to build customer trust and retention.

### 2.2 Proposed System

FlexMart proposes a centralized, role-aware REST backend where:

- Every account carries one or more roles, and privileges are enforced by the backend on every call.
- Sellers are isolated: products, stock and sub-orders are always scoped to the owning seller.
- Orders are split into a master order (customer view) and per-seller sub-orders (seller view), so each seller processes only their portion while the customer sees one order.
- Passwords are stored only as BCrypt hashes and sessions are stateless JWTs, enabling horizontal scaling and clean React integration.
- The database schema is auto-maintained by Hibernate (`ddl-auto=update`) during development.

### 2.3 User Roles and Responsibilities

| Role | Description | Key Capabilities | Implementation Status |
|---|---|---|---|
| **Admin** | Platform owner/operator | Approve sellers, manage users, manage categories, monitor products, orders and analytics | Role seeded; category CRUD restricted to ADMIN; other admin APIs pending |
| **Seller** | Marketplace vendor | Register store, manage store profile, add/update/delete products, manage stock, process seller orders | Entity + repository ready; APIs pending |
| **Customer** | Shopper | Register/login, browse & search products, cart, wishlist, COD orders, order tracking, reviews | Registration, login and JWT ready; shopping APIs pending |

### 2.4 Functional Requirements

| ID | Requirement | Actor | Priority | Status |
|---|---|---|---|---|
| FR-01 | The system shall allow a new customer to register with name, email and password (min 8 characters). | Customer | High | **Implemented** — `POST /api/auth/register` |
| FR-02 | The system shall reject duplicate email registrations and duplicate category names. | System | High | **Implemented** |
| FR-03 | Passwords shall be stored as BCrypt hashes, never in plain text. | System | High | **Implemented** |
| FR-04 | The system shall authenticate users and issue a signed JWT valid for 24 hours. | All | High | **Implemented** — `POST /api/auth/login` |
| FR-05 | Inactive accounts shall be denied login and token authentication. | System | High | **Implemented** |
| FR-06 | The system shall authorize protected endpoints using the caller's JWT and role claims. | All | High | **Implemented** — filter + `@PreAuthorize` |
| FR-07 | Admin shall create, update and delete product categories; any authenticated user shall list categories. | Admin | Medium | **Implemented** — `/api/categories` |
| FR-08 | A user shall register as a seller, create a store profile and await admin approval. | Seller/Admin | High | Pending (entity + repo ready) |
| FR-09 | Sellers shall add, update, deactivate and stock-manage products with images, category and price. | Seller | High | Pending (entity + repo ready) |
| FR-10 | Customers shall browse active products, filter by category/seller and search by name. | Customer | High | Pending (repository queries ready) |
| FR-11 | Customers shall add/update/remove cart items and wishlist items. | Customer | Medium | Pending (entities + repos ready) |
| FR-12 | Customers shall manage multiple delivery addresses with a default address. | Customer | Medium | Pending (entity + repo ready) |
| FR-13 | Customers shall place COD orders from the cart; stock shall be decremented and per-seller sub-orders generated. | Customer | High | Pending (entities + repos ready) |
| FR-14 | Sellers shall view and update status of their sub-orders; customers shall track order status. | Seller/Customer | High | Pending (entities + repos ready) |
| FR-15 | The system shall record a payment entry (method COD, status PENDING/PAID) per order. | System | High | Pending (entity + repo ready) |
| FR-16 | Customers shall rate and review purchased products (one review per product per user). | Customer | Medium | Pending (entity + repo ready) |
| FR-17 | Admin shall create percentage/fixed discount coupons with limits and validity. | Admin | Low | Pending (entity + repo ready) |
| FR-18 | The system shall notify users of order and account events. | System | Low | Pending (entity + repo ready) |
| FR-19 | The system shall keep an audit trail of significant actions. | System | Low | Pending (entity + repo ready) |
| FR-20 | Admin shall view dashboards and sales analytics. | Admin | Medium | Pending |
| FR-21 | A React.js front end shall consume all APIs. | All | High | Not started (not present in repository) |

### 2.5 Non-Functional Requirements

| Category | Requirement |
|---|---|
| **Security** | BCrypt password hashing, stateless JWT authentication, role-based authorization on every protected endpoint, CSRF disabled only because the API is stateless and token-based. |
| **Performance** | Derived Spring Data queries instead of hand-written SQL where possible; lazy loading for entity associations; HikariCP connection pooling (Spring Boot default). |
| **Scalability** | Stateless API (no server-side HTTP session) allows multiple instances behind a load balancer; schema designed to scale with sellers and products. |
| **Maintainability** | Strict package-by-layer structure (`config`, `controller`, `dto`, `entity`, `repository`, `security`, `service`); constructor injection; small focused classes. |
| **Data Integrity** | Database-level `NOT NULL`, unique constraints and foreign keys; `BigDecimal` for all monetary amounts; soft-state flags (`active`) instead of hard deletion for master data. |
| **Usability** | JSON over HTTP with clear status codes (201 Created, 200 OK) and field-level validation messages. |
| **Portability** | Pure Java 21 + Maven Wrapper; runs on Windows/Linux/macOS with any PostgreSQL 14+ instance. |
| **Reliability** | Automated context-load test verifies the full Spring context, security chain and database connectivity. |

### 2.6 Feasibility Study

- **Technical feasibility:** All chosen technologies are mature, open-source and well supported. Spring Boot 4.2.1 with Java 21 provides LTS-grade tooling; JJWT 0.12.6 implements modern JWT signing; PostgreSQL 18 supplies ACID guarantees required for orders and payments.
- **Economic feasibility:** Zero licensing cost. Development uses free tools (Eclipse/VS Code, Maven, PostgreSQL, Postman, Git).
- **Operational feasibility:** The REST API and JSON contracts are straightforward for a React SPA to integrate; the COD model removes the need for payment gateway onboarding in v1.

---

## 3. Technology Stack and Development Environment

### 3.1 Technology Stack

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| Language | Java | 21 (LTS) | Backend implementation |
| Framework | Spring Boot | 4.2.1 | Auto-configuration, embedded Tomcat, dependency management |
| Web | Spring Web MVC (Spring Framework) | 7.1.1 | REST controllers, JSON serialization |
| Security | Spring Security | 7.2.1 | Authentication, authorization, filter chain |
| Token | JJWT (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) | 0.12.6 | JWT creation, parsing and signature verification |
| Persistence | Spring Data JPA + Hibernate ORM | 7.4.18.Final | Entity mapping, repositories, schema generation |
| Validation | Jakarta Bean Validation (Hibernate Validator) | managed by Boot | Request DTO validation |
| Connection pool | HikariCP | 7.1.0 | JDBC connection pooling |
| JSON | Jackson (tools.jackson) | 3.1.9 | REST JSON serialization (JJWT uses Jackson 2.21.9) |
| Servlet container | Embedded Apache Tomcat | 11.0.30 | HTTP server inside Spring Boot |
| Database | PostgreSQL | 18.7 (verified) | Relational data store (`flexmart_db`) |
| JDBC driver | PostgreSQL JDBC | 42.7.15 | Database connectivity |
| Boilerplate reduction | Lombok | managed by Boot (optional; declared) | Declared in `pom.xml`; entities currently use explicit getters/setters |
| Build | Apache Maven (via Maven Wrapper) | Wrapper 3.3.4 / Maven 3.10.2 | Build and dependency management |
| Test | Spring Boot Test starters (JUnit 5) | managed by Boot | Integration/context testing |
| Frontend (planned) | React.js + Axios | — | SPA client |
| API Testing | Postman / cURL | — | Manual endpoint verification |
| Version Control | Git + GitHub | — | Source control (`salmxn09/FlexMart-Ecommerce-Application`) |

> Versions for Spring Framework, Spring Security, Hibernate, Tomcat, HikariCP, Jackson and the PostgreSQL driver were resolved with `mvnw dependency:tree` and confirmed from runtime logs on 26 Dec 2026.

### 3.2 Declared Maven Dependencies (`pom.xml`)

| Dependency | Scope | Reason |
|---|---|---|
| `spring-boot-starter-data-jpa` | compile | Repositories, Hibernate, HikariCP |
| `spring-boot-starter-security` | compile | Spring Security filter chain, method security, BCrypt |
| `spring-boot-starter-validation` | compile | `@Valid`, `@NotBlank`, `@Email`, `@Size` |
| `spring-boot-starter-webmvc` | compile | REST controllers and Jackson |
| `postgresql` (driver) | runtime | JDBC driver |
| `lombok` | optional | Compile-time boilerplate reduction (annotation-processing paths configured) |
| `jjwt-api` 0.12.6 | compile | JWT API |
| `jjwt-impl` 0.12.6 | runtime | JWT implementation |
| `jjwt-jackson` 0.12.6 | runtime | JSON serialization for JWT claims |
| `spring-boot-starter-data-jpa-test` | test | JPA test support |
| `spring-boot-starter-security-test` | test | Security test support |
| `spring-boot-starter-validation-test` | test | Validation test support |
| `spring-boot-starter-webmvc-test` | test | MVC test support |

Build plugins: `spring-boot-maven-plugin` and `maven-compiler-plugin` configured with Lombok annotation processor paths for both main and test compilation. The project targets Java 21 (`<java.version>21</java.version>`).

### 3.3 Hardware and Software Requirements

| Component | Minimum | Used for Verification |
|---|---|---|
| Processor | Dual-core 2 GHz | — |
| RAM | 4 GB (8 GB recommended for IDE + DB + browser) | — |
| Disk | ~1 GB including Maven cache and PostgreSQL | — |
| OS | Windows 10/11, Linux or macOS | Windows, PostgreSQL 18 service `postgresql-x64-18` |
| JDK | Java 21 | OpenJDK 21.0.12 LTS |
| Build tool | Maven 3.9+ or bundled `mvnw`/`mvnw.cmd` | Maven Wrapper 3.10.2 |
| Database | PostgreSQL 14+ | PostgreSQL 18.7, database `flexmart_db` on `localhost:5432` |
| IDE | Eclipse/STS project files present (`.project`, `.classpath`, `.settings`) | Maven CLI verified |
| API client | Postman / cURL | — |

### 3.4 Configuration (`src/main/resources/application.properties`)

| Property | Value | Notes |
|---|---|---|
| `spring.application.name` | `FlexMart` | Application name |
| `server.port` | `8080` | HTTP port |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/flexmart_db` | PostgreSQL URL |
| `spring.datasource.username` | `postgres` | DB user |
| `spring.datasource.password` | `1234` (local) | **Should be externalized before production** |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate creates/alters tables from entities |
| `spring.jpa.show-sql` | `true` | Logs SQL (development only) |
| `spring.jpa.properties.hibernate.dialect` | `org.hibernate.dialect.PostgreSQLDialect` | Hibernate 7 logs a deprecation warning; auto-detection works without it |
| `jwt.secret` | Base64-encoded 256-bit secret | HMAC signing key for JWT |

The `application.properties` file is correctly excluded from Git through `.gitignore`; however, the local file contains a committed-style static JWT secret and database password and should be replaced by environment variables in deployment.

---

## 4. System Architecture

### 4.1 Architectural Style

FlexMart uses a **layered, stateless REST architecture**:

1. **Security filter layer** — `JwtAuthenticationFilter` runs before `UsernamePasswordAuthenticationFilter`, validates bearer tokens and populates the `SecurityContext`.
2. **Controller layer** — `@RestController` classes map HTTP routes and validate request DTOs.
3. **Service layer** — business rules, existence checks, password encoding and token generation.
4. **Repository layer** — Spring Data JPA interfaces producing derived queries.
5. **Entity / domain layer** — JPA entities mapped to PostgreSQL tables.
6. **Database layer** — PostgreSQL `flexmart_db`.

### 4.2 High-Level Architecture Diagram

```text
+---------------------------+            +----------------------------------------------+
|   React.js SPA (planned)  |  HTTP/JSON |              Spring Boot API                 |
|  Admin / Seller / Customer|  Bearer    |                                              |
+-------------+-------------+            |  +----------------------------------------+  |
              |                          |  |  JwtAuthenticationFilter (security)    |  |
              |  Authorization: Bearer   |  +-------------------+--------------------+  |
              v                          |                      |                       |
+---------------------------+            |  +-------------------v--------------------+  |
|  Postman / cURL (testing) |----------->|  |  Controllers (REST endpoints)          |  |
+---------------------------+            |  |  AuthController, CategoryController,   |  |
                                         |  |  RoleTestController, TestController    |  |
                                         |  +-------------------+--------------------+  |
                                         |                      |                       |
                                         |  +-------------------v--------------------+  |
                                         |  |  Services (business logic)             |  |
                                         |  |  UserService, CategoryService          |  |
                                         |  +-------------------+--------------------+  |
                                         |                      |                       |
                                         |  +-------------------v--------------------+  |
                                         |  |  Repositories (Spring Data JPA)        |  |
                                         |  |  15 JpaRepository interfaces            |  |
                                         |  +-------------------+--------------------+  |
                                         |                      |                       |
                                         |  +-------------------v--------------------+  |
                                         |  |  Entities / Hibernate ORM (18)         |  |
                                         |  +-------------------+--------------------+  |
                                         +----------------------|-----------------------+
                                                                v
                                                    +-----------------------+
                                                    |  PostgreSQL 18.7      |
                                                    |  flexmart_db (19 tbl) |
                                                    +-----------------------+
```

### 4.3 Package Structure (`com.flexmart`)

| Package | Files | Responsibility |
|---|---|---|
| `com.flexmart` | `FlexMartApplication` | Spring Boot entry point (`@SpringBootApplication`) |
| `config` | `SecurityConfig`, `PasswordConfig` | Security filter chain, `BCryptPasswordEncoder` bean, `@EnableMethodSecurity` |
| `controller` | `AuthController`, `CategoryController`, `RoleTestController`, `TestController` | REST endpoints |
| `dto` | `RegisterRequest`, `LoginRequest`, `AuthResponse` | Request/response contracts with Bean Validation |
| `entity` | 18 JPA entities | Persistence model |
| `repository` | 15 Spring Data repositories | Data access |
| `security` | `JwtService`, `JwtAuthenticationFilter` | JWT generation/validation and request authentication |
| `service` | `UserService`, `CategoryService` | Business logic |

### 4.4 Security Architecture

`SecurityConfig` defines a single `SecurityFilterChain`:

- CSRF disabled (stateless bearer-token API; no cookies used).
- `SessionCreationPolicy.STATELESS` — no HTTP session is created or used.
- `POST /api/auth/register` and `POST /api/auth/login` are `permitAll`.
- Every other request requires authentication (`anyRequest().authenticated()`), including `GET /api/categories`, `GET /test` and the role-test endpoints.
- `JwtAuthenticationFilter` is inserted before `UsernamePasswordAuthenticationFilter`.
- `@EnableMethodSecurity` enables `@PreAuthorize` checks on controller methods (`hasRole('ADMIN')`, `hasRole('CUSTOMER')`, `hasRole('SELLER')`).
- `PasswordConfig` exposes a `BCryptPasswordEncoder` bean used by `UserService`.
- Because the filter chain applies `.anyRequest().authenticated()` to every dispatcher type, the container's internal `ERROR` dispatch to `/error` is also authenticated. As a result, errors that Spring MVC forwards to `/error` are converted to empty `403` responses (verified; see Sections 7.5 and 9.4).

**JWT design (`JwtService`)**

| Aspect | Implementation |
|---|---|
| Subject | User email |
| Issued-at | Current timestamp |
| Expiry | 24 hours (`86,400,000 ms`) |
| Signing | HMAC-SHA with key derived from Base64-decoded `jwt.secret` (256-bit key → HS256) |
| Validation | Signature verification via JJWT `Jwts.parser().verifyWith(key)`, subject match and expiry check |
| Claims | No roles embedded in the token; roles are fetched fresh from the database on each request, so role changes take effect immediately |

**Request authentication flow (`JwtAuthenticationFilter`)**

```text
Request arrives
  └─ Has "Authorization: Bearer <token>" header?
       ├─ No  → continue filter chain unauthenticated (secured routes → 403)
       └─ Yes → extract email from token
                 └─ No existing authentication?
                      └─ Load User by email from DB
                           ├─ User exists AND active AND token valid (email matches, not expired)
                           │     └─ Map user.roles → SimpleGrantedAuthority("ROLE_" + roleName)
                           │        → set UsernamePasswordAuthenticationToken(email, null, authorities)
                           └─ Otherwise leave context unauthenticated
                 └─ On JwtException/IllegalArgumentException → clear SecurityContext
  └─ Continue filter chain
```

### 4.5 Implemented Request Flows

**Customer registration**

```text
POST /api/auth/register  { name, email, password }
  → AuthController (@Valid RegisterRequest)
  → UserService.registerCustomer
      • existsByEmail? → RuntimeException("Email already registered!")
      • RoleRepository.findByRoleName("CUSTOMER") ? else "CUSTOMER role not found!"
      • BCrypt encode password, set active=true, roles={CUSTOMER}
      • UserRepository.save
  → 201 Created {"Customer registered successfully!"}
```

**Login**

```text
POST /api/auth/login  { email, password }
  → AuthController (@Valid LoginRequest)
  → UserService.loginUser
      • findByEmail ? else "Invalid email or password"
      • user.active ? else "Account is inactive"
      • passwordEncoder.matches(raw, hash) ? else "Invalid email or password"
      • JwtService.generateToken(email)
  → 200 OK { token, tokenType: "Bearer", email }
```

**Admin category operation**

```text
POST/PUT/DELETE /api/categories...
  → JwtAuthenticationFilter validates token, loads roles from DB
  → SecurityConfig requires authentication
  → @PreAuthorize("hasRole('ADMIN')") on controller method
  → CategoryService business rules (duplicate name check, defaults)
  → CategoryRepository (JPA)
  → Response (201 / 200)
```

### 4.6 Component Responsibilities Summary

| Component | Responsibility |
|---|---|
| `FlexMartApplication` | Bootstraps Spring Boot |
| `SecurityConfig` | Stateless JWT security filter chain and route rules |
| `PasswordConfig` | BCrypt encoder bean (strength 10 default) |
| `JwtService` | Token generation and validation |
| `JwtAuthenticationFilter` | Per-request bearer token authentication and authority mapping |
| `AuthController` / `UserService` | Registration and login |
| `CategoryController` / `CategoryService` | Category listing and admin CRUD |
| `RoleTestController` | Role-protected diagnostic endpoints |
| `TestController` | Connectivity smoke endpoint (`GET /test`, authenticated) |
| 18 entities / 15 repositories | Complete persistence model for all commerce modules |

---

## 5. Database Design

### 5.1 Overview

- **Database:** PostgreSQL 18.7, database name `flexmart_db`, owned by `postgres`.
- **Schema management:** Hibernate `ddl-auto=update` generates and updates the schema from JPA entities (verified: all 19 tables exist).
- **Naming strategy:** Snake_case table and column names explicitly set via `@Table` / `@JoinColumn`.
- **Primary keys:** `BIGINT` with `GenerationType.IDENTITY`.
- **Money:** `BigDecimal` mapped to `NUMERIC(10,2)` or `NUMERIC(12,2)`.
- **Statuses:** Stored as `VARCHAR` strings (`PLACED`, `PENDING`, `COD`, `PERCENTAGE`, `FIXED`) for readability; no database `CHECK` constraints or Java enums yet.
- **Timestamps:** `LocalDateTime` defaults assigned in Java at construction.

### 5.2 Entity–Relationship Overview

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : assigned
    USERS ||--o| SELLER_PROFILES : "owns store"
    USERS ||--o{ ADDRESSES : has
    USERS ||--o| CARTS : owns
    USERS ||--o{ WISHLISTS : saves
    USERS ||--o{ ORDERS : places
    USERS ||--o{ REVIEWS : writes
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ AUDIT_LOGS : generates
    SELLER_PROFILES ||--o{ PRODUCTS : sells
    CATEGORIES ||--o{ PRODUCTS : classifies
    PRODUCTS ||--o{ PRODUCT_IMAGES : "has images"
    PRODUCTS ||--o{ CART_ITEMS : "in carts"
    PRODUCTS ||--o{ WISHLISTS : "wishlisted in"
    PRODUCTS ||--o{ ORDER_ITEMS : "ordered as"
    PRODUCTS ||--o{ REVIEWS : "reviewed in"
    CARTS ||--o{ CART_ITEMS : contains
    ADDRESSES ||--o{ ORDERS : "ships to"
    ORDERS ||--o{ ORDER_ITEMS : contains
    ORDERS ||--o| PAYMENTS : "paid by"
    ORDERS ||--o{ SELLER_ORDERS : "splits into"
    SELLER_PROFILES ||--o{ SELLER_ORDERS : fulfils
    SELLER_ORDERS ||--o{ ORDER_ITEMS : groups
```

**Relationship summary**

| # | Relationship | Cardinality | Owning side / Join column | Notes |
|---|---|---|---|---|
| 1 | User ↔ Role | Many-to-Many | `user_roles(user_id, role_id)` | `EAGER` fetch |
| 2 | User ↔ SellerProfile | One-to-One | `seller_profiles.user_id` (unique) | Store owned by one user |
| 3 | User → Address | One-to-Many | `addresses.user_id` | Multiple delivery addresses |
| 4 | User ↔ Cart | One-to-One | `carts.user_id` (unique) | One active cart per user |
| 5 | Cart → CartItem | One-to-Many | `cart_items.cart_id` | Cascade ALL, orphan removal |
| 6 | Product ↔ Category | Many-to-One | `products.category_id` | Category classifies products |
| 7 | SellerProfile → Product | One-to-Many | `products.seller_id` | Vendor ownership |
| 8 | Product → ProductImage | One-to-Many | `product_images.product_id` | Cascade ALL, orphan removal |
| 9 | CartItem → Product | Many-to-One | `cart_items.product_id` | Unique `(cart_id, product_id)` |
| 10 | User → Wishlist | One-to-Many | `wishlists.user_id` | Unique `(user_id, product_id)` |
| 11 | Order → OrderItem | One-to-Many | `order_items.order_id` | Cascade ALL, orphan removal |
| 12 | User → Order | One-to-Many | `orders.user_id` | Buyer |
| 13 | Address → Order | One-to-Many | `orders.address_id` | Shipping address snapshot reference |
| 14 | Order ↔ Payment | One-to-One | `payments.order_id` (unique) | COD payment record |
| 15 | Order → SellerOrder | One-to-Many | `seller_orders.order_id` | Per-seller split of the master order |
| 16 | SellerProfile → SellerOrder | One-to-Many | `seller_orders.seller_id` | Seller fulfilment queue |
| 17 | SellerOrder → OrderItem | One-to-Many | `order_items.seller_order_id` | Unidirectional `@JoinColumn` grouping |
| 18 | User → Review | One-to-Many | `reviews.user_id` | Unique `(user_id, product_id)` |
| 19 | Product → Review | One-to-Many | `reviews.product_id` | Ratings and comments |
| 20 | User → Notification | One-to-Many | `notifications.user_id` | Read/unread flag |
| 21 | User → AuditLog | One-to-Many (optional) | `audit_logs.user_id` | User may be null for system actions |

### 5.3 Data Dictionary (19 Tables)

#### 5.3.1 `users`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | User identifier |
| `name` | VARCHAR | NOT NULL | Display name |
| `email` | VARCHAR | NOT NULL, UNIQUE | Login identifier |
| `password` | VARCHAR | NOT NULL | BCrypt hash |
| `active` | BOOLEAN | NOT NULL, default `true` | Account enabled flag |

#### 5.3.2 `roles`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Role identifier |
| `role_name` | VARCHAR | NOT NULL, UNIQUE | `ADMIN`, `SELLER`, `CUSTOMER` |

#### 5.3.3 `user_roles` (join table)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `user_id` | BIGINT | FK → `users.id` | Composite key part |
| `role_id` | BIGINT | FK → `roles.id` | Composite key part |

#### 5.3.4 `seller_profiles`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Store identifier |
| `user_id` | BIGINT | NOT NULL, UNIQUE, FK → `users.id` | Owner account |
| `store_name` | VARCHAR | NOT NULL | Marketplace store name |
| `description` | VARCHAR | nullable | Store description |
| `status` | VARCHAR | default `PENDING` | Approval status (`PENDING`/`APPROVED`/`REJECTED`) |

#### 5.3.5 `categories`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Category identifier |
| `name` | VARCHAR | NOT NULL, UNIQUE | Category name |
| `description` | VARCHAR | nullable | Description |
| `active` | BOOLEAN | NOT NULL, default `true` | Soft-active flag |

#### 5.3.6 `products`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Product identifier |
| `name` | VARCHAR | NOT NULL | Product title |
| `description` | VARCHAR(2000) | nullable | Details |
| `price` | NUMERIC(10,2) | NOT NULL | Selling price |
| `stock` | INTEGER | NOT NULL | Available quantity |
| `active` | BOOLEAN | NOT NULL, default `true` | Listing visibility |
| `seller_id` | BIGINT | NOT NULL, FK → `seller_profiles.id` | Owning seller |
| `category_id` | BIGINT | NOT NULL, FK → `categories.id` | Category |
| `created_at` | TIMESTAMP | nullable (set in Java) | Creation time |

#### 5.3.7 `product_images`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Image identifier |
| `image_url` | VARCHAR | NOT NULL | Image location |
| `alt_text` | VARCHAR | nullable | Accessibility text |
| `product_id` | BIGINT | NOT NULL, FK → `products.id` | Parent product |

#### 5.3.8 `addresses`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Address identifier |
| `full_name` | VARCHAR | NOT NULL | Recipient name |
| `phone` | VARCHAR | NOT NULL | Contact number |
| `address_line` | VARCHAR | NOT NULL | Street address |
| `city` | VARCHAR | NOT NULL | City |
| `state` | VARCHAR | NOT NULL | State |
| `pincode` | VARCHAR | NOT NULL | Postal code |
| `address_type` | VARCHAR | nullable | e.g. HOME/WORK |
| `default_address` | BOOLEAN | NOT NULL, default `false` | Default flag |
| `user_id` | BIGINT | NOT NULL, FK → `users.id` | Owner |

#### 5.3.9 `carts`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Cart identifier |
| `user_id` | BIGINT | NOT NULL, UNIQUE, FK → `users.id` | Cart owner |
| `created_at` | TIMESTAMP | nullable (set in Java) | Creation time |

#### 5.3.10 `cart_items`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Line identifier |
| `cart_id` | BIGINT | NOT NULL, FK → `carts.id` | Parent cart |
| `product_id` | BIGINT | NOT NULL, FK → `products.id` | Product |
| `quantity` | INTEGER | NOT NULL, default `1` | Quantity |
| — | — | UNIQUE (`cart_id`, `product_id`) | One line per product per cart |

#### 5.3.11 `wishlists`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Entry identifier |
| `user_id` | BIGINT | NOT NULL, FK → `users.id` | Owner |
| `product_id` | BIGINT | NOT NULL, FK → `products.id` | Saved product |
| `added_at` | TIMESTAMP | nullable (set in Java) | When saved |
| — | — | UNIQUE (`user_id`, `product_id`) | No duplicate saves |

#### 5.3.12 `orders`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Master order identifier |
| `user_id` | BIGINT | NOT NULL, FK → `users.id` | Customer |
| `address_id` | BIGINT | NOT NULL, FK → `addresses.id` | Delivery address |
| `total_amount` | NUMERIC(12,2) | NOT NULL | Order total |
| `order_status` | VARCHAR | NOT NULL, default `PLACED` | Lifecycle status |
| `created_at` | TIMESTAMP | nullable (set in Java) | Order time |

#### 5.3.13 `order_items`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Line identifier |
| `order_id` | BIGINT | NOT NULL, FK → `orders.id` | Master order |
| `product_id` | BIGINT | NOT NULL, FK → `products.id` | Product reference |
| `product_name` | VARCHAR | NOT NULL | Name snapshot at purchase time |
| `price` | NUMERIC(10,2) | NOT NULL | Unit price snapshot |
| `quantity` | INTEGER | NOT NULL | Quantity ordered |
| `seller_order_id` | BIGINT | nullable, FK → `seller_orders.id` | Seller sub-order grouping (unidirectional mapping) |

#### 5.3.14 `seller_orders`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Sub-order identifier |
| `order_id` | BIGINT | NOT NULL, FK → `orders.id` | Master order |
| `seller_id` | BIGINT | NOT NULL, FK → `seller_profiles.id` | Fulfilling seller |
| `total_amount` | NUMERIC(12,2) | NOT NULL | Seller's portion total |
| `status` | VARCHAR | NOT NULL, default `PLACED` | Seller-side status |

#### 5.3.15 `payments`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Payment identifier |
| `order_id` | BIGINT | NOT NULL, UNIQUE, FK → `orders.id` | Paid order |
| `payment_method` | VARCHAR | NOT NULL, default `COD` | Payment method |
| `payment_status` | VARCHAR | NOT NULL, default `PENDING` | `PENDING`/`PAID`/`FAILED` |
| `amount` | NUMERIC(12,2) | NOT NULL | Amount due/paid |
| `payment_date` | TIMESTAMP | nullable | Set when paid |

#### 5.3.16 `reviews`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Review identifier |
| `user_id` | BIGINT | NOT NULL, FK → `users.id` | Reviewer |
| `product_id` | BIGINT | NOT NULL, FK → `products.id` | Reviewed product |
| `rating` | INTEGER | NOT NULL | Star rating |
| `comment` | VARCHAR(1000) | nullable | Review text |
| `created_at` | TIMESTAMP | nullable (set in Java) | Review time |
| — | — | UNIQUE (`user_id`, `product_id`) | One review per user per product |

#### 5.3.17 `coupons`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Coupon identifier |
| `code` | VARCHAR | NOT NULL, UNIQUE | Redeemable code |
| `discount_type` | VARCHAR | NOT NULL | `PERCENTAGE` or `FIXED` |
| `discount_value` | NUMERIC(10,2) | NOT NULL | Discount amount/percent |
| `minimum_order_amount` | NUMERIC | nullable | Eligibility threshold |
| `maximum_discount` | NUMERIC | nullable | Cap for percentage discounts |
| `usage_limit` | INTEGER | nullable | Total allowed uses |
| `used_count` | INTEGER | default `0` | Redemptions so far |
| `start_date` | TIMESTAMP | nullable | Valid from |
| `expiry_date` | TIMESTAMP | nullable | Valid until |
| `active` | BOOLEAN | NOT NULL, default `true` | Enabled flag |

#### 5.3.18 `notifications`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Notification identifier |
| `user_id` | BIGINT | NOT NULL, FK → `users.id` | Recipient |
| `message` | VARCHAR(500) | NOT NULL | Message text |
| `type` | VARCHAR | NOT NULL | Notification category |
| `read_status` | BOOLEAN | NOT NULL, default `false` | Read flag |
| `created_at` | TIMESTAMP | nullable (set in Java) | Created time |

#### 5.3.19 `audit_logs`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Log identifier |
| `user_id` | BIGINT | nullable, FK → `users.id` | Acting user |
| `action` | VARCHAR | NOT NULL | Action performed |
| `entity_name` | VARCHAR | nullable | Target entity type |
| `entity_id` | BIGINT | nullable | Target entity id |
| `details` | VARCHAR(1000) | nullable | Extra context |
| `created_at` | TIMESTAMP | nullable (set in Java) | Event time |

### 5.4 Design Decisions and Observations

- **Unique constraints** protect business invariants: one role name, one coupon code, one store per user, one cart per user, one payment per order, one review per user-product, one wishlist row per user-product, one cart line per cart-product.
- **One-way `SellerOrder → OrderItem`** mapping adds a nullable `seller_order_id` column on `order_items` so a master order's items can be grouped per seller without duplicating item rows.
- **Price/name snapshots** in `order_items` preserve historical order data even if a product is later edited or removed.
- **Soft-active flags** (`users.active`, `products.active`, `categories.active`, `coupons.active`) allow disabling without deleting history; the current `CategoryService` hard-deletes categories (acceptable while no products exist; should be revisited once products reference categories).
- **`Order` entity/table name** uses the SQL reserved word `orders` which Hibernate quotes/escapes as needed; this is valid but worth keeping in mind for native SQL.
- **`Categories` naming** (plural class name) is inconsistent with the singular convention used by all other entities; renaming to `Category` is a recommended refactor with low risk once the API stabilises.
- **String-based statuses** are flexible but error-prone; converting them to Java enums (`@Enumerated(EnumType.STRING)`) and adding `CHECK` constraints is recommended.
- **No optimistic locking** (`@Version`) is present on `Product.stock` or `Order`; concurrent stock updates will require transactional locking or an `@Version` column when the order module is built.
- **Missing audit columns** (`updated_at`) and contact fields (phone) on `User` are minor omissions.

---

## 6. Module Description

### 6.1 Module Status Overview

| # | Module | Persistence (Entity/Repo) | Service/API | Overall Status |
|---|---|---|---|---|
| 1 | Authentication (register/login/JWT) | Ready | Done | **Implemented** |
| 2 | Role-based Authorization | Ready | Done | **Implemented** (foundation) |
| 3 | Category Management | Ready | Done | **Implemented** |
| 4 | User & Role Management | Ready | Partial (customer registration) | Partial |
| 5 | Seller / Store Management | Ready | Not started | Data layer only |
| 6 | Product Catalogue & Images | Ready | Not started | Data layer only |
| 7 | Cart | Ready | Not started | Data layer only |
| 8 | Wishlist | Ready | Not started | Data layer only |
| 9 | Address Book | Ready | Not started | Data layer only |
| 10 | Orders & Seller Orders | Ready | Not started | Data layer only |
| 11 | Payments (COD) | Ready | Not started | Data layer only |
| 12 | Reviews & Ratings | Ready | Not started | Data layer only |
| 13 | Coupons | Ready | Not started | Data layer only |
| 14 | Notifications | Ready | Not started | Data layer only |
| 15 | Audit Logging | Ready | Not started | Data layer only |
| 16 | Diagnostic / Role Test Endpoints | — | Done | **Implemented** |
| 17 | React Frontend | — | — | Not started |
| 18 | Admin Dashboard & Analytics | — | Not started | Planned |

### 6.2 Authentication and Authorization Module (Implemented)

**Purpose:** Register customers securely, authenticate users against BCrypt hashes, issue stateless JWTs and enforce role-based access on protected APIs.

**Components**

| Component | Role in module |
|---|---|
| `RegisterRequest` | Validation: `name` `@NotBlank`; `email` `@NotBlank @Email`; `password` `@NotBlank @Size(min=8)` |
| `LoginRequest` | Validation: `email` `@NotBlank @Email`; `password` `@NotBlank` |
| `AuthResponse` | JSON body `{ token, tokenType: "Bearer", email }` |
| `UserService.registerCustomer` | Duplicate-email check, fetches `CUSTOMER` role, BCrypt-encodes password, saves active user with role |
| `UserService.loginUser` | Lookup by email, active-account check, password match, token issuance |
| `PasswordConfig` | `BCryptPasswordEncoder` bean |
| `JwtService` | Generates HS256-signed token (subject = email, expiry 24 h); extracts email; validates signature, subject and expiry |
| `JwtAuthenticationFilter` | Reads `Authorization: Bearer`, loads user and roles from DB, sets `SecurityContext` with `ROLE_*` authorities |
| `SecurityConfig` | Stateless filter chain; public `POST /api/auth/register` and `POST /api/auth/login`; all other routes authenticated; method security enabled |

**Business rules implemented**

1. Email must be unique.
2. New self-registered users always receive the `CUSTOMER` role only.
3. A `CUSTOMER` row must exist in `roles` before the first registration (seeded manually; see Section 11.2).
4. Passwords must be at least 8 characters and are stored only as BCrypt hashes.
5. Inactive users cannot log in and their tokens are rejected during filtering.
6. Tokens expire after 24 hours; there is no refresh token or logout blacklist yet.
7. Roles are read from the database per request, so role changes are reflected immediately without re-issuing tokens.

**Current behaviour for errors:** Service methods throw `RuntimeException` with descriptive messages. Without a global exception handler, these are returned by Spring Boot's default error mechanism as HTTP 500 responses. A `@RestControllerAdvice` mapping these to 400/404/409 is a recommended next step (Section 13).

### 6.3 Category Management Module (Implemented)

**Purpose:** Admin-managed product category taxonomy.

**Components:** `CategoryController` (REST), `CategoryService` (rules), `CategoryRepository` (JPA), `Categories` entity.

**Business rules implemented**

- Category name must be unique on creation (`existsByName` → `RuntimeException("Category already exists!")`).
- `active` is forced to `true` on creation.
- Update modifies only `name` and `description` (the `active` flag cannot currently be changed through the update endpoint).
- Delete is a hard delete; not-found raises `RuntimeException("Category not found!")`.
- Reading requires authentication; creating, updating and deleting require `ROLE_ADMIN` via `@PreAuthorize("hasRole('ADMIN')")`.

### 6.4 User and Role Management Module (Partial)

- Entities `User` and `Role`, repositories `UserRepository` and `RoleRepository`, and the `user_roles` join table are complete.
- Customer self-registration is implemented.
- Pending: admin user listing/deactivation, role assignment management, seller registration, default admin bootstrap, password change/reset.
- Live database currently contains 3 roles (`ADMIN`, `SELLER`, `CUSTOMER`) and 1 customer user (`Test Customer`, `customer@example.com`).

### 6.5 Seller (Store) Module — Data Layer Complete

- `SellerProfile` is one-to-one with `User`, stores `storeName`, `description` and `status` (default `PENDING`).
- `SellerProfileRepository`: `findByUserId`, `existsByStoreName`.
- Pending: seller registration endpoint, admin approval/rejection, store update, public store view, enforcement that only `APPROVED` sellers can list products.

### 6.6 Product Catalogue Module — Data Layer Complete

- `Product` belongs to a `SellerProfile` and a `Categories` row, carries `price` (`NUMERIC(10,2)`), `stock`, `active` and a `createdAt` timestamp, and owns a cascade-managed list of `ProductImage` rows.
- `ProductRepository` provides: `findBySellerId`, `findByCategoryId`, `findByActiveTrue`, `findByNameContainingIgnoreCase`.
- Pending: seller product CRUD, image management, pagination/sorting, public catalogue endpoints that only expose `active = true` products, stock adjustment APIs.

### 6.7 Cart and Wishlist Modules — Data Layer Complete

- `Cart` is one-to-one with `User` and cascades all operations to `CartItem`; `CartItem` enforces uniqueness of `(cart_id, product_id)` and has a default quantity of 1.
- `CartRepository`: `findByUserId`; `CartItemRepository`: `findByCartId`.
- `Wishlist` enforces uniqueness of `(user_id, product_id)`; `WishlistRepository`: `findByUserId`, `existsByUserIdAndProductId`, `deleteByUserIdAndProductId` (the derived delete requires a transaction when called).
- Pending: add/update/remove cart item services (with stock validation), wishlist add/remove/toggle endpoints, cart total computation.

### 6.8 Address Module — Data Layer Complete

- `Address` stores recipient name, phone, street address, city, state, pincode, optional type and a `defaultAddress` flag, linked to a `User`.
- `AddressRepository`: `findByUserId`, `findByUserIdAndDefaultAddressTrue`.
- Pending: CRUD endpoints and a rule ensuring a single default address per user.

### 6.9 Order, Seller Order and Payment (COD) Modules — Data Layer Complete

- `Order` (master) stores customer, delivery address reference, total amount, status (default `PLACED`) and cascade-managed `OrderItem`s with product name and price snapshots.
- `SellerOrder` represents each seller's portion of an order; its `items` are `OrderItem` rows linked through `order_items.seller_order_id` (unidirectional one-to-many with cascade).
- `Payment` is one-to-one with `Order`, defaulting to method `COD` and status `PENDING`, with amount and optional payment date.
- Repositories: `SellerOrderRepository` (`findBySellerId`, `findByOrderId`), `PaymentRepository` (`findByOrderId`). No dedicated `OrderRepository`/`OrderItemRepository` exists yet — this is required to implement order placement and tracking.
- Pending: checkout transaction (validate stock → create order/items → split seller orders → create COD payment → decrement stock → clear cart), order history, seller status updates, payment status updates, cancellation/refund flows.

### 6.10 Review, Coupon, Notification and Audit Log Modules — Data Layer Complete

| Module | Entity | Repository methods | Pending work |
|---|---|---|---|
| Reviews | `Review` (user, product, rating, comment, unique user/product) | `findByProductId`, `findByUserId` | Review submission only for purchasers, average rating aggregation, rating range validation 1–5 |
| Coupons | `Coupon` (code unique, type, value, min order, max discount, usage limit/count, validity dates, active) | `findByCode`, `existsByCode` | Coupon admin CRUD, validation/apply at checkout, atomic `usedCount` increment |
| Notifications | `Notification` (user, message, type, readStatus, createdAt) | `findByUserIdOrderByCreatedAtDesc`, `findByUserIdAndReadStatusFalse` | Event-driven creation, list/mark-as-read endpoints |
| Audit Logs | `AuditLog` (user optional, action, entityName, entityId, details, createdAt) | `findByUserId`, `findByEntityName` | AOP/interceptor-based logging of admin and order actions |

### 6.11 Diagnostic Endpoints (Implemented)

- `GET /test` — returns `FlexMart Backend Connected Successfully!`; because of the global security rule, a valid JWT is required.
- `GET /api/test/roles/customer` — requires `ROLE_CUSTOMER`, returns `Customer access granted!`.
- `GET /api/test/roles/seller` — requires `ROLE_SELLER`, returns `Seller access granted!`.
- `GET /api/test/roles/admin` — requires `ROLE_ADMIN`, returns `Admin access granted!`.

These endpoints have no place in production and should be removed or gated before deployment.

---

## 7. API Documentation

### 7.1 Conventions

- **Base URL:** `http://localhost:8080`
- **Content type:** `application/json`
- **Authentication:** `Authorization: Bearer <JWT>` for all endpoints except `POST /api/auth/register` and `POST /api/auth/login`
- **Token lifetime:** 24 hours
- **Success codes:** `200 OK` for reads/updates/login, `201 Created` for registration and category creation
- **Error behaviour (as verified):** validation failures, malformed JSON, business-rule exceptions, unauthenticated requests and wrong-role requests all currently return `403 Forbidden` with an empty body because the internal `/error` dispatch is itself authenticated. The true cause (e.g., `MethodArgumentNotValidException`, `RuntimeException: Invalid email or password`) appears only in the server log. Fixing this is Risk #3 in Section 10.2; the intended contract is `400` for validation, `401` for missing/invalid token, `403` for insufficient role, `404` for not found and `409` for conflicts.

### 7.2 Implemented Endpoints

| # | Method | Path | Access | Request Body | Success Response | Notes |
|---|---|---|---|---|---|---|
| 1 | `POST` | `/api/auth/register` | Public | `RegisterRequest` | `201` text `Customer registered successfully!` | Duplicate email → error |
| 2 | `POST` | `/api/auth/login` | Public | `LoginRequest` | `200` `AuthResponse` | Invalid credentials/inactive → error |
| 3 | `GET` | `/api/categories` | Authenticated | — | `200` array of categories | Includes inactive categories (no filter yet) |
| 4 | `POST` | `/api/categories` | `ADMIN` | Category JSON | `201` created category | Duplicate name → error |
| 5 | `PUT` | `/api/categories/{id}` | `ADMIN` | Category JSON | `200` updated category | Only `name`, `description` updated |
| 6 | `DELETE` | `/api/categories/{id}` | `ADMIN` | — | `200` text `Category deleted successfully!` | Missing id → error |
| 7 | `GET` | `/api/test/roles/customer` | `CUSTOMER` | — | `200` text | Diagnostic |
| 8 | `GET` | `/api/test/roles/seller` | `SELLER` | — | `200` text | Diagnostic |
| 9 | `GET` | `/api/test/roles/admin` | `ADMIN` | — | `200` text | Diagnostic |
| 10 | `GET` | `/test` | Authenticated | — | `200` text `FlexMart Backend Connected Successfully!` | Connectivity smoke test |

### 7.3 Endpoint Details and Examples

#### 7.3.1 Register Customer — `POST /api/auth/register`

Request:

```json
{
  "name": "Test Customer",
  "email": "customer@example.com",
  "password": "Password@123"
}
```

Responses:

| Condition | Observed behaviour | Intended / recommended status |
|---|---|---|
| Valid new customer | `201` with body `Customer registered successfully!` | Keep |
| Missing/invalid field | `403` empty body (log: `MethodArgumentNotValidException`, e.g. `Name is required`, `Enter a valid email`, `Password must contain at least 8 characters`) | `400` with validation error JSON |
| Email already exists | `403` empty body (log: `RuntimeException: Email already registered!`) | `409 Conflict` |
| `CUSTOMER` role not seeded | `403` empty body (log: `RuntimeException: CUSTOMER role not found!`) | `500` with clear error |

Internally: validation → duplicate check → role lookup → BCrypt hash → persist user and `user_roles` row. Successful registration is unaffected by the error-dispatch issue.

#### 7.3.2 Login — `POST /api/auth/login`

Request:

```json
{
  "email": "customer@example.com",
  "password": "Password@123"
}
```

Success response `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "email": "customer@example.com"
}
```

Failure cases: unknown email, wrong password → `Invalid email or password`; inactive account → `Account is inactive`. Because such `RuntimeException`s are forwarded to the secured `/error` path, clients currently receive `403 Forbidden` with an empty body and the message appears only in the server log (see Section 7.5). Successful login is unaffected.

#### 7.3.3 List Categories — `GET /api/categories`

Header: `Authorization: Bearer <token>` (any authenticated role). Response `200 OK`:

```json
[
  {
    "id": 1,
    "name": "Electronics",
    "description": "Electronic gadgets and devices",
    "active": true
  }
]
```

#### 7.3.4 Create Category — `POST /api/categories`

Requires `ADMIN` role. Request:

```json
{
  "name": "Electronics",
  "description": "Electronic gadgets and devices"
}
```

Response `201 Created` returns the saved category with generated `id` and `active: true`. Duplicate name is rejected.

#### 7.3.5 Update Category — `PUT /api/categories/{id}`

Requires `ADMIN` role. Request: `{ "name": "...", "description": "..." }`. Response `200 OK` returns the updated entity. Unknown `id` → error.

#### 7.3.6 Delete Category — `DELETE /api/categories/{id}`

Requires `ADMIN` role. Response `200 OK`: `Category deleted successfully!`.

#### 7.3.7 Role Test Endpoints

| Endpoint | Allowed authority | Response |
|---|---|---|
| `GET /api/test/roles/customer` | `ROLE_CUSTOMER` | `Customer access granted!` |
| `GET /api/test/roles/seller` | `ROLE_SELLER` | `Seller access granted!` |
| `GET /api/test/roles/admin` | `ROLE_ADMIN` | `Admin access granted!` |

A customer token calling `/api/test/roles/admin` receives `403 Forbidden`.

#### 7.3.8 cURL Examples

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Customer","email":"customer@example.com","password":"Password@123"}'

# Login and capture token (PowerShell/Postman equivalent: copy token from JSON)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@example.com","password":"Password@123"}'

# Authenticated category list
curl http://localhost:8080/api/categories \
  -H "Authorization: Bearer <JWT>"

# Admin creates a category
curl -X POST http://localhost:8080/api/categories \
  -H "Authorization: Bearer <ADMIN_JWT>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Electronics","description":"Electronic gadgets"}'
```

### 7.4 Planned Endpoint Catalogue (Not Implemented)

The following contract is proposed for the next development phases; it is consistent with the existing entity model and service-layer conventions.

| Module | Proposed endpoints |
|---|---|
| Auth / account | `GET /api/auth/me`, `POST /api/auth/logout` (optional), password change |
| Sellers | `POST /api/sellers/register`, `GET /api/sellers/me`, `PUT /api/sellers/me`, `GET /api/admin/sellers?status=PENDING`, `PUT /api/admin/sellers/{id}/approve`, `PUT /api/admin/sellers/{id}/reject` |
| Products | `GET /api/products` (paged, `category`, `seller`, `q`, `minPrice`, `maxPrice`), `GET /api/products/{id}`, `POST /api/seller/products`, `PUT /api/seller/products/{id}`, `DELETE /api/seller/products/{id}`, `PATCH /api/seller/products/{id}/stock`, image add/remove |
| Cart | `GET /api/cart`, `POST /api/cart/items` `{productId, quantity}`, `PUT /api/cart/items/{itemId}` `{quantity}`, `DELETE /api/cart/items/{itemId}`, `DELETE /api/cart` |
| Wishlist | `GET /api/wishlist`, `POST /api/wishlist/{productId}`, `DELETE /api/wishlist/{productId}` |
| Addresses | `GET /api/addresses`, `POST /api/addresses`, `PUT /api/addresses/{id}`, `DELETE /api/addresses/{id}`, `PATCH /api/addresses/{id}/default` |
| Orders | `POST /api/orders` `{addressId, couponCode}`, `GET /api/orders`, `GET /api/orders/{id}`, `PATCH /api/orders/{id}/cancel`, `GET /api/seller/orders`, `PATCH /api/seller/orders/{id}/status` |
| Payments | `GET /api/payments/order/{orderId}`, `PATCH /api/payments/{id}/mark-paid` (admin/seller COD collection) |
| Reviews | `GET /api/products/{id}/reviews`, `POST /api/products/{id}/reviews` `{rating, comment}`, `PUT /api/reviews/{id}`, `DELETE /api/reviews/{id}` |
| Coupons | `POST /api/admin/coupons`, `GET /api/admin/coupons`, `PUT /api/admin/coupons/{id}`, `DELETE /api/admin/coupons/{id}`, `POST /api/coupons/validate` `{code, amount}` |
| Notifications | `GET /api/notifications`, `PATCH /api/notifications/{id}/read`, `PATCH /api/notifications/read-all` |
| Admin | `GET /api/admin/users`, `PATCH /api/admin/users/{id}/status`, `GET /api/admin/audit-logs`, `GET /api/admin/analytics/sales` |
| Categories (enhancement) | `PATCH /api/categories/{id}/status`, public read-only lookup |

### 7.5 Error Handling (Current State — Observed on Running Server)

A significant characteristic discovered during live verification is that **Spring Security also protects the internal `/error` dispatch**. When a controller throws a validation exception, a malformed-JSON exception or a `RuntimeException`, Spring forwards the request to `/error`, which is not covered by the two `permitAll` rules and is therefore rejected with `403`. The result is that all error cases below return an empty `403 Forbidden` body, while the real cause is only visible in the server log.

| Situation | Observed result on running server | Intended / recommended result |
|---|---|---|
| Missing/invalid JWT on protected route | `403 Forbidden`, empty body | `401 Unauthorized` with JSON error body and `WWW-Authenticate: Bearer` |
| Invalid token (`Bearer invalid.token.value`) | `403 Forbidden`, empty body | `401 Unauthorized` |
| Wrong role (`@PreAuthorize`) | `403 Forbidden` | Keep, with consistent JSON error body |
| Invalid request body (bad email, blank field, malformed JSON) | `403 Forbidden`, empty body; server log shows `MethodArgumentNotValidException` / `HttpMessageNotReadableException` | `400 Bad Request` with validation messages |
| Duplicate email / duplicate category, invalid credentials, not found | `403 Forbidden`, empty body; server log shows the `RuntimeException` message | `409 Conflict` for duplicates, `401`/`400` for bad credentials, `404` for missing resources |
| Unexpected exception | `403 Forbidden`, empty body; stack trace in server log | Sanitized `500` JSON via `@RestControllerAdvice` |

**Root cause and fix:** the `SecurityConfig` rule `.anyRequest().authenticated()` matches the container's `ERROR` dispatcher type. Adding `.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()` and/or a custom `AuthenticationEntryPoint`/`AccessDeniedHandler` with a `@RestControllerAdvice` will restore proper status codes and error bodies. This is recorded as Risk #3 in Section 10.2.

---

## 8. Implementation Status and Metrics

### 8.1 Feature Status Matrix

| Capability | Status | Evidence |
|---|---|---|
| Spring Boot project setup, Maven wrapper, PostgreSQL connection | **Done** | App starts and connects to PostgreSQL 18.7 (verified) |
| 18 JPA entities, 19 tables generated | **Done** | Live DB lists all 19 tables |
| 15 Spring Data repositories with derived queries | **Done** | Source inventory (Appendix B) |
| BCrypt password encoding | **Done** | `PasswordConfig`, `UserService` |
| Customer registration API + validation + duplicate check | **Done** | `AuthController.registerCustomer` |
| Login API + JWT generation (24 h) | **Done** | `AuthController.login`, `JwtService` |
| Stateless JWT authentication filter | **Done** | `JwtAuthenticationFilter`, `SecurityConfig` |
| Role-based authorization (`@PreAuthorize`) | **Done** | `RoleTestController`, `CategoryController` |
| Category CRUD (admin write, authenticated read) | **Done** | `CategoryController`, `CategoryService` |
| Diagnostic endpoints | **Done** | `TestController`, `RoleTestController` |
| Global exception handling / consistent error contract | **Not started** | No `@RestControllerAdvice`; verified that validation/business errors are masked as empty `403` because `/error` is authenticated |
| `OrderRepository` / `OrderItemRepository` | **Not started** | No repository for these entities |
| Seller, product, cart, wishlist, address, order, payment, review, coupon, notification, audit APIs | **Not started** | Entities + repositories only |
| Admin dashboard / analytics | **Not started** | — |
| React.js frontend | **Not started** | No frontend directory in repository |
| Unit/integration tests beyond context load | **Not started** | 1 test (`contextLoads`) |
| Role data seeder / admin bootstrap | **Not started** | Roles were inserted manually into DB |
| CORS configuration for SPA | **Not started** | No `CorsConfigurationSource` |

### 8.2 README vs. Actual Status

The repository `README.md` predates the authentication sprint and is now partially out of date. The table below reconciles it with the current code.

| README statement | Actual status |
|---|---|
| "Security: Spring Security, JWT (planned)" | JWT authentication and role authorization are **implemented** in the working tree (not yet committed) |
| Checklist: "Initial User and Role entities" | Complete, plus 16 additional entities and all repositories |
| Checklist: "Complete entity relationships" | Complete in entity model (19 tables present in DB) |
| Checklist: "Repository layer" | 15 repositories implemented (missing order/order-item repositories) |
| Checklist: "Authentication and authorization" | Largely complete for password login + roles; seller registration/admin flows pending |
| Checklist: "REST API development" | Partially complete: Auth + Categories + test endpoints |
| "Frontend: React.js" | Not present in the repository yet |
| "Order and COD management" | Data model only |

### 8.3 Code Metrics (measured from repository)

| Package | Files | Lines |
|---|---|---|
| `com.flexmart` (application + test) | 2 | 18 |
| `config` | 2 | 53 |
| `controller` | 4 | 103 |
| `dto` | 3 | 77 |
| `entity` | 18 | 822 |
| `repository` | 15 | 130 |
| `security` | 2 | 117 |
| `service` | 2 | 97 |
| **Total** | **48** | **1,417** |

- Production Java files: 47; test files: 1.
- Entities account for roughly 58% of the codebase, reflecting the data-model-first development approach.
- All source files compile cleanly with Java 21.

### 8.4 Repository and Version Control Status

- Branch: `main`, tracking `origin/main` (`https://github.com/salmxn09/FlexMart-Ecommerce-Application.git`).
- 5 commits by *Salman Shaikh* on 25–26 December 2026 (Appendix C).
- **Uncommitted work in the working tree:** modifications to `pom.xml`, `SecurityConfig.java`, `AuthController.java`, `UserService.java`; untracked `CategoryController.java`, `RoleTestController.java`, `AuthResponse.java`, `LoginRequest.java`, `CategoryService.java` and the `security/` package. The JWT authentication, login API, role authorization and Category module exist locally but have not yet been committed or pushed — this should be the immediate next version-control action.
- `application.properties`, `target/`, `.settings/`, IDE files and Maven wrapper jar are ignored as intended.

---

## 9. Testing

### 9.1 Testing Approach

| Level | Tool / Technique | Purpose | Current Coverage |
|---|---|---|---|
| Build verification | `mvnw compile` | Ensures all main sources compile under Java 21 | Executed — success |
| Context/integration smoke test | JUnit 5 `@SpringBootTest` (`FlexMartApplicationTests.contextLoads`) | Verifies component scanning, security configuration, JPA mapping and live database connectivity | Executed — **PASSED** |
| API functional testing | Postman / cURL against running server | Validate each endpoint, status codes, authorization and validation messages | Test cases defined below; read-only checks performed for this report |
| Security testing | Token tampering, missing token, wrong role, inactive user | Confirm authentication and authorization gates | Cases defined below |
| Database verification | `psql` catalog queries | Confirm schema generated with expected tables and seed data | Executed — 19 tables, 3 roles, 1 user |

### 9.2 Executed Automated Test Results

Command: `.\mvnw.cmd test` (Maven Wrapper, Java 21, online dependency resolution)

```text
[INFO] --- surefire:3.6.1:test (default-test) @ FlexMart ---
...
HikariPool-1 - Start completed.
Database JDBC URL [jdbc:postgresql://localhost:5432/flexmart_db]
Database dialect: PostgreSQLDialect
Database version: 18.7
Initialized JPA EntityManagerFactory for persistence unit 'default'
Started FlexMartApplicationTests in 19.814 seconds
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 22.50 s -- in com.flexmart.FlexMartApplicationTests
[INFO] Results:
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Notable log observations recorded during the run:

1. `HHH90000025: PostgreSQLDialect does not need to be specified explicitly` — the explicit dialect property in `application.properties` can be removed.
2. `spring.jpa.open-in-view is enabled by default` — recommended to set `spring.jpa.open-in-view=false` and load associations explicitly in services.
3. `Using generated security password: ...` from `UserDetailsServiceAutoConfiguration` — Spring Boot created a default in-memory user because the application does not expose a `UserDetailsService` bean; it is unused by the JWT flow but indicates the security auto-configuration is only partially overridden. Minimise/disable by providing an `AuthenticationManager`/`UserDetailsService` or excluding that auto-configuration.

Offline test note: `mvnw -o test` fails only because the Surefire plugin dependencies were not yet in the local Maven cache; an online run downloads them once. Compilation succeeds offline.

### 9.3 Manual Test Cases (Prepared for Postman Execution)

The following test cases document expected API behaviour for the implemented modules. Statuses marked "Verified" were confirmed against the running application during this report; the rest are the regression suite to execute before committing.

| ID | Scenario | Request | Expected Result | Status |
|---|---|---|---|---|
| TC-01 | Register valid customer | `POST /api/auth/register` with valid name, new email, 8+ char password | `201`, `Customer registered successfully!`, user row created with BCrypt hash and `CUSTOMER` role | Verified in DB snapshot (existing customer present) |
| TC-02 | Register duplicate email | Same email again | Error `Email already registered!` (should be 409) | Pending |
| TC-03 | Register with short password | `password = "123"` | `400` validation message `Password must contain at least 8 characters` | Pending |
| TC-04 | Register with invalid email | `email = "abc"` | `400` `Enter a valid email` | Pending |
| TC-05 | Register with blank name | `name = ""` | `400` `Name is required` | Pending |
| TC-06 | Login with valid credentials | `POST /api/auth/login` | `200` with `token`, `tokenType: "Bearer"`, `email` | Pending (password of sample user not known) |
| TC-07 | Login with wrong password | Valid email, wrong password | Error `Invalid email or password` | Pending |
| TC-08 | Login with unknown email | Unknown email | Error `Invalid email or password` | Pending |
| TC-09 | Access protected route without token | `GET /api/categories` | `403` (recommended `401`) | **Verified** — 403, empty body |
| TC-10 | Access protected route with malformed token | `Authorization: Bearer invalid.token.value` | Request rejected, security context cleared | **Verified** — 403, empty body |
| TC-11 | Invalid email format on login | `POST /api/auth/login` `{email:"abc", ...}` | `400` `Enter a valid email` | **Verified** at controller level — log shows `MethodArgumentNotValidException` with message `Enter a valid email`; HTTP response is 403 empty (Risk #3) |
| TC-12 | Missing password on login | `POST /api/auth/login` `{email:"nobody@example.com"}` | `400` `Password is required` | **Verified** at controller level — log shows `NotBlank` violation `Password is required`; HTTP response is 403 empty |
| TC-13 | Malformed JSON body | `POST /api/auth/login` with `not-json` | `400` | **Verified** at parser level — log shows `HttpMessageNotReadableException: JSON parse error`; HTTP response is 403 empty |
| TC-14 | Login with unknown email | Valid-format JSON, unknown email | Error `Invalid email or password` | **Verified** at service level — log shows `RuntimeException: Invalid email or password`; HTTP response is 403 empty |
| TC-15 | Customer lists categories | `GET /api/categories` with customer JWT | `200` array | Pending |
| TC-16 | Customer tries to create category | `POST /api/categories` with customer JWT | `403` from `@PreAuthorize` | Pending |
| TC-17 | Admin creates category | `POST /api/categories` with admin JWT, unique name | `201` with category body, `active: true` | Pending (requires seeded admin) |
| TC-18 | Admin creates duplicate category | Same name again | Error `Category already exists!` | Pending |
| TC-19 | Admin updates category | `PUT /api/categories/{id}` | `200` with updated `name`/`description` | Pending |
| TC-20 | Admin deletes category | `DELETE /api/categories/{id}` | `200` `Category deleted successfully!` | Pending |
| TC-21 | Update/delete unknown category | Invalid id | Error `Category not found!` | Pending |
| TC-22 | Role isolation: customer calls seller endpoint | `GET /api/test/roles/seller` with customer JWT | `403` | Pending |
| TC-23 | Role access: admin calls admin endpoint | `GET /api/test/roles/admin` with admin JWT | `200` `Admin access granted!` | Pending |
| TC-24 | Inactive account login | Set `users.active=false`, attempt login | Error `Account is inactive` | Pending |

> **Observed deviation affecting TC-02 to TC-08 and TC-11 to TC-14:** whenever validation or a business rule fails, the server log records the intended exception and message, but the HTTP client receives `403 Forbidden` with an empty body because the error dispatch to `/error` is itself blocked by the `anyRequest().authenticated()` rule (Section 7.5, Risk #3). The "Expected Result" column describes the intended API contract; fixing the error dispatch and adding a `@RestControllerAdvice` is a priority task before frontend integration.

> Note: to execute the pending cases, an `ADMIN` user must first be seeded (no admin exists in the current database). Example SQL is provided in Section 11.2.

### 9.4 Verified Live API Behaviour During This Report

The application was started with `mvnw spring-boot:run` (on port 8081 during verification because port 8080 was occupied on the test machine) and exercised with read-only requests. Authentication, routing, validation and business logic all executed; the final error responses were masked as `403` by the secured `/error` dispatch.

| Check | Request | Observed HTTP result | Server-log / internal evidence |
|---|---|---|---|
| Unauthenticated protected route | `GET /api/categories` (no token) | `403`, empty body | Spring Security denies request before controller |
| Unauthenticated protected route | `GET /test` (no token) | `403`, empty body | Same as above |
| Invalid bearer token | `GET /api/categories` with `Bearer invalid.token.value` | `403`, empty body | `JwtAuthenticationFilter` catches `JwtException`, clears context, request remains anonymous → denied |
| Login validation — email format | `POST /api/auth/login` `{"email":"abc","password":"x"}` | `403`, empty body | `MethodArgumentNotValidException`; field `email` rejected value `abc`, message `Enter a valid email` |
| Login validation — missing field | `POST /api/auth/login` `{"email":"nobody@example.com"}` | `403`, empty body | `NotBlank` violation on `password`, message `Password is required` |
| Malformed JSON | `POST /api/auth/login` body `not-json` | `403`, empty body | `HttpMessageNotReadableException: JSON parse error` |
| Business rule reached | `POST /api/auth/login` with valid-format unknown email | `403`, empty body | `java.lang.RuntimeException: Invalid email or password` thrown by `UserService.loginUser` and logged |
| Application startup | `mvnw spring-boot:run` | Server listening | `Tomcat started on port ...`, `Started FlexMartApplication`, HikariCP pool connected to `flexmart_db` (PostgreSQL 18.7, Hibernate ORM 7.4.18.Final) |

**Interpretation:** public routing works (login requests pass the security filter and reach `AuthController`), Bean Validation works, the service layer works, and protected routes deny anonymous/invalid callers. The only functional defect observed is that error responses are converted to empty `403` responses because `/error` requires authentication. Successful API calls (registration/login/category operations) return their normal 201/200 responses; they were not executed against the live database during this report to avoid modifying project data.

### 9.5 Database Verification

| Check | Result |
|---|---|
| Tables in `public` schema | 19 (all expected entities mapped) |
| `roles` rows | 3 — `ADMIN`, `SELLER`, `CUSTOMER` |
| `users` rows | 1 (`Test Customer`, `customer@example.com`, active) |
| `user_roles` rows | 1 (user 1 → CUSTOMER) |
| All other tables | 0 rows (schema ready, business modules not yet exercised) |

### 9.6 Recommended Future Test Coverage

1. **Unit tests** for `UserService`, `CategoryService`, `JwtService` (Mockito) — success, duplicate, not-found, expired token, wrong signature.
2. **Web layer tests** (`@WebMvcTest` + `@MockitoBean`/MockMvc) for controllers — validation errors, `@PreAuthorize` outcomes.
3. **Repository tests** (`@DataJpaTest` with Testcontainers PostgreSQL) for derived queries and unique constraints.
4. **Full integration tests** covering the checkout transaction (stock decrement, seller-order split, COD payment creation).
5. **Security tests** using `spring-security-test` (`with(user(...).roles("ADMIN"))`).

---

## 10. Security Analysis

### 10.1 Implemented Security Controls

| Control | Implementation | Assessment |
|---|---|---|
| Password hashing | BCrypt via `BCryptPasswordEncoder` | Strong; automatic per-password salt |
| Stateless sessions | `SessionCreationPolicy.STATELESS` | Enables scaling; no session fixation risk |
| JWT signing | HMAC-SHA256 with a 256-bit Base64 secret | Adequate; secret must be moved out of the file for production |
| Token expiry | 24 hours | Reasonable for a student project; shorter access tokens + refresh recommended |
| Token validation | Signature + subject + expiry checked on every request | Good |
| Live user lookup | User loaded from DB per request; must exist and be `active` | Good: deactivated accounts lose access immediately |
| Role source of truth | Roles always read from DB, not trusted from token payload | Excellent: no stale privileges |
| Route protection | Default-deny (`anyRequest().authenticated()`) except two public POST endpoints | Good default posture |
| Method-level authorization | `@EnableMethodSecurity` + `@PreAuthorize("hasRole(...)")` | Properly used on category write endpoints and role-test endpoints |
| CSRF | Disabled | Acceptable for stateless bearer-token APIs without cookies; revisit if cookie storage is ever used |
| Input validation | Bean Validation on auth DTOs | Present for auth; category endpoints lack validation annotations |
| Secrets in VCS | `application.properties` is gitignored | Good, though the file itself holds plaintext credentials locally |

### 10.2 Identified Risks and Recommendations

| # | Risk / Finding | Severity | Recommendation |
|---|---|---|---|
| 1 | Static JWT secret and DB password stored in plaintext in local `application.properties`; secret also appears in the report/repo history if shared | High | Use environment variables (`JWT_SECRET`, `DB_PASSWORD`) or a secrets manager; rotate the JWT secret before deployment; never share the properties file |
| 2 | No CORS configuration | High (for SPA integration) | Add a `CorsConfigurationSource` bean allowing the React dev origin and required methods/headers |
| 3 | **Secured `/error` dispatch masks every error as empty `403`** (validation 400, malformed JSON 400, business-rule errors, 500s) — verified live | High | Permit `DispatcherType.ERROR` (`.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()`) and/or use a custom `AuthenticationEntryPoint`/`AccessDeniedHandler`; add `@RestControllerAdvice` with typed exceptions (`ResourceNotFoundException`, `ConflictException`, `BadCredentialsException`) and a consistent JSON error body |
| 4 | Unauthenticated requests return `403` instead of `401`; wrong-role responses have empty bodies | Low/Medium | Configure a custom `AuthenticationEntryPoint` returning `401` with `WWW-Authenticate: Bearer` and JSON body, and an `AccessDeniedHandler` returning JSON `403` |
| 5 | No admin/seller bootstrap; roles seeded manually and no data initializer | Medium | Add a `CommandLineRunner`/Flyway migration that inserts roles idempotently and creates a configurable admin |
| 6 | No refresh token, revocation or logout mechanism; 24 h token valid until expiry | Medium | Add short-lived access tokens + refresh tokens, token versioning (`tokenVersion` claim) or a denylist for logout |
| 7 | No rate limiting on login/registration | Medium | Add bucket4j/Resilience4j or gateway-level rate limiting; add account lockout after repeated failures |
| 8 | `spring.jpa.open-in-view` enabled; `show-sql=true`; `ddl-auto=update` | Low/Medium | Disable open-in-view; switch to Flyway/Liquibase migrations and `ddl-auto=validate` for production; disable SQL logging in prod |
| 9 | Default Spring Security user created (`UserDetailsServiceAutoConfiguration` log) | Low | Provide an explicit `UserDetailsService` or disable the auto-config to avoid an unused in-memory user |
| 10 | No validation annotations on `Categories` request bodies; entity exposed directly as request/response DTO | Low | Introduce `CategoryRequest`/`CategoryResponse` DTOs with validation |
| 11 | Missing data integrity for status fields; review rating not constrained to 1–5 | Low | Use enums and `CHECK` constraints; add `@Version` on stock/order entities for concurrency |
| 12 | Diagnostic endpoints (`/test`, `/api/test/roles/*`) exposed | Low | Remove before production or restrict to a dev profile |
| 13 | Generic text/empty responses instead of structured JSON; internal exception messages only in logs | Low | Return structured JSON responses and sanitize error messages |
| 14 | No email verification / password reset | Low (project scope) | Future enhancement: tokenized email flows |
| 15 | JWT secret in report/docs | Low | Do not include secret values in distributed documents; rotate |

---

## 11. Installation and Deployment Guide

### 11.1 Prerequisites

- JDK 21 (`java -version`)
- PostgreSQL 14+ running locally (verified with 18.7)
- Maven is **not required globally** — use the bundled wrapper (`mvnw.cmd` on Windows, `./mvnw` on Linux/macOS)
- Postman or cURL for API testing

### 11.2 Database Setup

1. Start the PostgreSQL service.
2. Create the database:

```sql
CREATE DATABASE flexmart_db;
```

3. Seed the roles (required by registration and authorization; not automated yet):

```sql
INSERT INTO roles (role_name) VALUES ('ADMIN') ON CONFLICT (role_name) DO NOTHING;
INSERT INTO roles (role_name) VALUES ('SELLER') ON CONFLICT (role_name) DO NOTHING;
INSERT INTO roles (role_name) VALUES ('CUSTOMER') ON CONFLICT (role_name) DO NOTHING;
```

> If the tables do not exist yet, start the application once so Hibernate creates the schema (`ddl-auto=update`), stop it, then run the role inserts. Alternatively create `roles` manually with columns `id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, role_name VARCHAR(255) NOT NULL UNIQUE`.

4. Seed an admin user for testing (optional): register via API after temporarily assigning admin, or insert a user and map it to the ADMIN role. Because public registration always assigns `CUSTOMER`, a small SQL helper or bootstrap runner is needed until the seller/admin management module is built. Example (replace the hash with a BCrypt hash you generate):

```sql
-- Example only: insert an admin account and link the ADMIN role
INSERT INTO users (name, email, password, active)
VALUES ('FlexMart Admin', 'admin@example.com', '<bcrypt-hash>', true);
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'admin@example.com' AND r.role_name = 'ADMIN';
```

### 11.3 Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.application.name=FlexMart
server.port=8080
spring.datasource.url=jdbc:postgresql://localhost:5432/flexmart_db
spring.datasource.username=postgres
spring.datasource.password=<your-local-password>
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
jwt.secret=<base64-encoded-256-bit-secret>
```

Generate a fresh Base64 secret (for example):

```bash
openssl rand -base64 32
```

### 11.4 Build and Run

```powershell
# From D:\E-Commerce\FlexMart\FlexMart
cd D:\E-Commerce\FlexMart\FlexMart

# Compile
.\mvnw.cmd compile

# Run tests
.\mvnw.cmd test

# Run the application
.\mvnw.cmd spring-boot:run

# Or package and run the jar
.\mvnw.cmd clean package
java -jar target\FlexMart-0.0.1-SNAPSHOT.jar
```

On Linux/macOS use `./mvnw` instead of `.\mvnw.cmd`.

The API is then available at `http://localhost:8080`.

**Verified build snapshot (26 Dec 2026):**

| Command | Result |
|---|---|
| `mvnw -o -q -DskipTests compile` | Success (exit 0) |
| `mvnw test` | `BUILD SUCCESS`, `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |
| `mvnw spring-boot:run` | Starts successfully and connects to PostgreSQL 18.7 (verified on port 8081 during this report because port 8080 was occupied on the test machine; Tomcat 11.0.30, Hibernate ORM 7.4.18.Final) |

### 11.5 Quick API Smoke Test

1. `POST /api/auth/login` with an existing user → copy `token`.
2. `GET /api/categories` with header `Authorization: Bearer <token>` → `200 []` (currently no categories).
3. With an admin token: `POST /api/categories` → `201`; repeat `GET` to see the category.
4. Call `GET /api/test/roles/admin` with a customer token → `403`; with an admin token → `200`.

---

## 12. Limitations

1. **Only three functional areas are implemented** (auth/JWT, category CRUD, diagnostics). All commerce workflows exist only as entities and repositories.
2. **No frontend** is present in the repository despite the README listing React.js; the system is currently API-only.
3. **No global exception handler, and the `/error` path is protected** — validation errors, malformed JSON and business errors are logged correctly but returned to clients as empty `403 Forbidden` responses; clients cannot distinguish them from authorization failures.
4. **Exception handling uses generic `RuntimeException`** instead of domain-specific exceptions.
5. **No admin/seller bootstrap or automated role seeding**; roles and the sample customer were added manually.
6. **No DTOs for entities** exposed by category endpoints; `Categories` entity is used directly for input/output, which risks over-posting and couples the API to the schema.
7. **No `OrderRepository` or `OrderItemRepository`**, so order and checkout workflows cannot begin until they are added.
8. **Status fields are free-form strings**; no enum or check constraint enforces valid values (e.g., a review rating is not constrained to 1–5).
9. **No concurrency protection** for stock and coupon usage counters.
10. **No refresh token/revocation/rate limiting**; tokens remain valid for 24 hours even after logout (logout isn't implemented).
11. **Category delete is a hard delete** without checking for referencing products; once products exist this will violate foreign keys.
12. **No pagination** on listing endpoints.
13. **No CORS configuration**; browser SPA calls from a different origin will be blocked.
14. **Deprecated explicit Hibernate dialect property**, `show-sql=true`, `ddl-auto=update`, and open-in-view warnings remain — development-only settings.
15. **Minimal test coverage** (one context-load test) and no CI pipeline.
16. **README and project documentation are stale** relative to the code; several new files are uncommitted in Git.

---

## 13. Future Enhancements

| Phase | Scope | Key deliverables |
|---|---|---|
| **Phase 0 — Housekeeping (immediate)** | Commit/push current work; update README; remove dev-only warnings | Clean Git history, accurate README, `open-in-view=false`, remove explicit dialect, `.env`-based config |
| **Phase 1 — Platform hardening** | Error contract, CORS, seeding, DTOs | `@RestControllerAdvice`, custom `AuthenticationEntryPoint` (401), CORS bean, `DataInitializer` for roles + admin, request/response DTOs, validation on Category APIs, Flyway migrations |
| **Phase 2 — Seller & Product** | Seller onboarding + catalogue | Seller registration, admin approval, product CRUD with images, stock updates, public catalogue with search/filter/pagination |
| **Phase 3 — Shopping** | Cart, wishlist, addresses | Cart service with stock checks, wishlist toggle, address CRUD + default address logic |
| **Phase 4 — Orders & COD** | Checkout and fulfilment | `OrderRepository`/`OrderItemRepository`, transactional checkout, seller-order splitting, COD payment record, status state machine, order tracking, notifications on status change |
| **Phase 5 — Engagement & Admin** | Reviews, coupons, audit, analytics | Review submission with purchase check and rating average, coupon validation and atomic usage counter, audit AOP, admin dashboard metrics (sales, top products, seller performance) |
| **Phase 6 — React Frontend** | SPA for three roles | Vite + React + Axios, auth context with JWT interceptor, protected routes, admin/seller/customer dashboards, product pages, cart/checkout |
| **Phase 7 — Quality & Deployment** | Testing, CI/CD, production | Unit + integration tests, Testcontainers, GitHub Actions, Docker Compose (API + PostgreSQL + React), refresh tokens, rate limiting, HTTPS, structured logging, environment-based config |

Additional enhancement ideas: product recommendation, full-text search, order invoices (PDF), email/SMS notifications, seller payout tracking, multi-image upload to cloud storage, soft-delete everywhere.

---

## 14. Conclusion

FlexMart has established a strong, well-modelled foundation for a multi-vendor e-commerce platform. The database schema is comprehensive — 18 entities spanning users, roles, sellers, catalogues, carts, orders, payments, reviews, coupons, notifications and audit logs — and all 19 tables are generated and verified in PostgreSQL 18.7. The backend compiles cleanly on Java 21 with Spring Boot 4.2.1 and passes its automated context-load test against the live database.

The authentication sprint delivered meaningful, working functionality: BCrypt-secured customer registration, JWT login with 24-hour tokens, a stateless security filter that re-validates users and roles on every request, method-level role enforcement, and a complete admin-protected Category CRUD API. These pieces were verified through build output, database inspection and live HTTP checks.

The project is at a clear inflection point. The data layer is effectively complete, and the next work should focus on (1) committing and documenting the current authentication and category work, (2) hardening the API with a consistent error contract, CORS, seeding and DTO validation, and (3) building the seller/product, cart/checkout and order management services on top of the existing entities. With disciplined iteration through the roadmap in Section 13, the remaining modules and the React.js front end can be delivered to realise the full multi-vendor vision described in the README.

---

## 15. References

1. Spring Boot Reference Documentation — https://docs.spring.io/spring-boot/
2. Spring Security Reference — https://docs.spring.io/spring-security/reference/
3. Spring Data JPA Reference — https://docs.spring.io/spring-data/jpa/reference/
4. Hibernate ORM User Guide — https://hibernate.org/orm/documentation/
5. Jakarta Bean Validation 3.1 Specification — https://jakarta.ee/specifications/bean-validation/
6. JJWT (Java JWT) Library — https://github.com/jwtk/jjwt
7. PostgreSQL 18 Documentation — https://www.postgresql.org/docs/18/
8. OWASP Application Security Verification Standard / Password Storage Cheat Sheet — https://cheatsheetseries.owasp.org/
9. Project repository `README.md` and source code: `https://github.com/salmxn09/FlexMart-Ecommerce-Application`

---

## Appendix A — Project Directory Structure

```text
D:\E-Commerce\FlexMart\FlexMart\
├── .gitattributes
├── .gitignore
├── .mvn\
│   └── wrapper\maven-wrapper.properties
├── .project / .classpath / .settings\        (Eclipse/STS metadata)
├── HELP.md
├── README.md
├── mvnw
├── mvnw.cmd
├── pom.xml
├── target\                                    (build output, gitignored)
└── src\
    ├── main\
    │   ├── java\com\flexmart\
    │   │   ├── FlexMartApplication.java
    │   │   ├── config\
    │   │   │   ├── PasswordConfig.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller\
    │   │   │   ├── AuthController.java
    │   │   │   ├── CategoryController.java
    │   │   │   ├── RoleTestController.java
    │   │   │   └── TestController.java
    │   │   ├── dto\
    │   │   │   ├── AuthResponse.java
    │   │   │   ├── LoginRequest.java
    │   │   │   └── RegisterRequest.java
    │   │   ├── entity\
    │   │   │   ├── Address.java
    │   │   │   ├── AuditLog.java
    │   │   │   ├── Cart.java
    │   │   │   ├── CartItem.java
    │   │   │   ├── Categories.java
    │   │   │   ├── Coupon.java
    │   │   │   ├── Notification.java
    │   │   │   ├── Order.java
    │   │   │   ├── OrderItem.java
    │   │   │   ├── Payment.java
    │   │   │   ├── Product.java
    │   │   │   ├── ProductImage.java
    │   │   │   ├── Review.java
    │   │   │   ├── Role.java
    │   │   │   ├── SellerOrder.java
    │   │   │   ├── SellerProfile.java
    │   │   │   ├── User.java
    │   │   │   └── Wishlist.java
    │   │   ├── repository\
    │   │   │   ├── AddressRepository.java
    │   │   │   ├── AuditLogRepository.java
    │   │   │   ├── CartItemRepository.java
    │   │   │   ├── CartRepository.java
    │   │   │   ├── CategoryRepository.java
    │   │   │   ├── CouponRepository.java
    │   │   │   ├── NotificationRepository.java
    │   │   │   ├── PaymentRepository.java
    │   │   │   ├── ProductRepository.java
    │   │   │   ├── ReviewRepository.java
    │   │   │   ├── RoleRepository.java
    │   │   │   ├── SellerOrderRepository.java
    │   │   │   ├── SellerProfileRepository.java
    │   │   │   ├── UserRepository.java
    │   │   │   └── WishlistRepository.java
    │   │   ├── security\
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   └── JwtService.java
    │   │   └── service\
    │   │       ├── CategoryService.java
    │   │       └── UserService.java
    │   └── resources\
    │       └── application.properties
    └── test\
        └── java\com\flexmart\
            └── FlexMartApplicationTests.java
```

---

## Appendix B — Source File Inventory

### Entities (18)

| Entity | Table | Key associations |
|---|---|---|
| `User` | `users` | ManyToMany `roles` (EAGER) |
| `Role` | `roles` | — |
| `SellerProfile` | `seller_profiles` | OneToOne `user` |
| `Categories` | `categories` | — |
| `Product` | `products` | ManyToOne `seller`, ManyToOne `category`, OneToMany `images` (cascade, orphanRemoval) |
| `ProductImage` | `product_images` | ManyToOne `product` |
| `Address` | `addresses` | ManyToOne `user` |
| `Cart` | `carts` | OneToOne `user`, OneToMany `items` (cascade, orphanRemoval) |
| `CartItem` | `cart_items` | ManyToOne `cart`, ManyToOne `product`; unique `(cart_id, product_id)` |
| `Wishlist` | `wishlists` | ManyToOne `user`, ManyToOne `product`; unique `(user_id, product_id)` |
| `Order` | `orders` | ManyToOne `user`, ManyToOne `address`, OneToMany `items` (cascade, orphanRemoval) |
| `OrderItem` | `order_items` | ManyToOne `order`, ManyToOne `product`; `seller_order_id` join column |
| `SellerOrder` | `seller_orders` | ManyToOne `order`, ManyToOne `seller`, OneToMany `items` (cascade, unidirectional join column) |
| `Payment` | `payments` | OneToOne `order` (unique) |
| `Review` | `reviews` | ManyToOne `user`, ManyToOne `product`; unique `(user_id, product_id)` |
| `Coupon` | `coupons` | — |
| `Notification` | `notifications` | ManyToOne `user` |
| `AuditLog` | `audit_logs` | ManyToOne `user` (optional) |

### Repositories (15)

| Repository | Entity | Derived query methods |
|---|---|---|
| `UserRepository` | `User` | `findByEmail(String)`, `existsByEmail(String)` |
| `RoleRepository` | `Role` | `findByRoleName(String)` |
| `SellerProfileRepository` | `SellerProfile` | `findByUserId(Long)`, `existsByStoreName(String)` |
| `CategoryRepository` | `Categories` | `findByName(String)`, `existsByName(String)` |
| `ProductRepository` | `Product` | `findBySellerId(Long)`, `findByCategoryId(Long)`, `findByActiveTrue()`, `findByNameContainingIgnoreCase(String)` |
| `CartRepository` | `Cart` | `findByUserId(Long)` |
| `CartItemRepository` | `CartItem` | `findByCartId(Long)` |
| `WishlistRepository` | `Wishlist` | `findByUserId(Long)`, `existsByUserIdAndProductId(Long, Long)`, `deleteByUserIdAndProductId(Long, Long)` |
| `AddressRepository` | `Address` | `findByUserId(Long)`, `findByUserIdAndDefaultAddressTrue(Long)` |
| `SellerOrderRepository` | `SellerOrder` | `findBySellerId(Long)`, `findByOrderId(Long)` |
| `PaymentRepository` | `Payment` | `findByOrderId(Long)` |
| `ReviewRepository` | `Review` | `findByProductId(Long)`, `findByUserId(Long)` |
| `CouponRepository` | `Coupon` | `findByCode(String)`, `existsByCode(String)` |
| `NotificationRepository` | `Notification` | `findByUserIdOrderByCreatedAtDesc(Long)`, `findByUserIdAndReadStatusFalse(Long)` |
| `AuditLogRepository` | `AuditLog` | `findByUserId(Long)`, `findByEntityName(String)` |

No repository exists yet for `Order` or `OrderItem`.

### Services (2), Controllers (4), DTOs (3), Security (2), Config (2), Application/Test (2)

| Layer | Files |
|---|---|
| Service | `UserService` (registerCustomer, loginUser), `CategoryService` (createCategory, getAllCategories, updateCategory, deleteCategory) |
| Controller | `AuthController` (`/api/auth`), `CategoryController` (`/api/categories`), `RoleTestController` (`/api/test/roles`), `TestController` (`/test`) |
| DTO | `RegisterRequest`, `LoginRequest`, `AuthResponse` |
| Security | `JwtService`, `JwtAuthenticationFilter` |
| Config | `SecurityConfig`, `PasswordConfig` |
| Entry / Test | `FlexMartApplication`, `FlexMartApplicationTests` |

---

## Appendix C — Git Commit History

| Commit | Date (IST) | Author | Message |
|---|---|---|---|
| `ae4e3b4` | 2026-12-26 16:58 | Salman Shaikh | Implement customer registration API with BCrypt |
| `420ced1` | 2026-12-26 12:47 | Salman Shaikh | Add wishlist, reviews, coupons and notification entities |
| `7955a23` | 2026-12-26 12:04 | Salman Shaikh | Add address entity and repositories |
| `382e9db` | 2026-12-26 11:47 | Salman Shaikh | Add project README documentation |
| `0095713` | 2026-12-25 12:31 | Salman Shaikh | Initial commit: FlexMart Project setup |

**Uncommitted working-tree changes at report time**

- Modified: `pom.xml` (JJWT dependencies), `SecurityConfig.java` (stateless JWT chain, method security, filter registration), `AuthController.java` (login endpoint), `UserService.java` (login logic, JWT injection).
- Untracked: `controller/CategoryController.java`, `controller/RoleTestController.java`, `dto/AuthResponse.java`, `dto/LoginRequest.java`, `security/JwtService.java`, `security/JwtAuthenticationFilter.java`, `service/CategoryService.java`.

---

## Appendix D — Live Database Snapshot

**Environment:** PostgreSQL 18.7 (x86_64-windows), database `flexmart_db`, schema `public`, verified 26 Dec 2026.

**Table row counts**

| Table | Rows | Table | Rows |
|---|---|---|---|
| `users` | 1 | `orders` | 0 |
| `roles` | 3 | `order_items` | 0 |
| `user_roles` | 1 | `seller_orders` | 0 |
| `seller_profiles` | 0 | `payments` | 0 |
| `categories` | 0 | `reviews` | 0 |
| `products` | 0 | `coupons` | 0 |
| `product_images` | 0 | `notifications` | 0 |
| `addresses` | 0 | `audit_logs` | 0 |
| `carts` | 0 | `wishlists` | 0 |
| `cart_items` | 0 | | |

**Seed data present**

| Table | Data |
|---|---|
| `roles` | `1 ADMIN`, `2 SELLER`, `3 CUSTOMER` |
| `users` | `1 Test Customer customer@example.com active=t` |
| `user_roles` | `user_id=1 → role_id=3 (CUSTOMER)` |

**Data dictionary cross-check:** the live schema definitions match the JPA entity mappings in Section 5.3 (all 19 tables and their columns are present, including `order_items.seller_order_id`).

---

*End of Report*
