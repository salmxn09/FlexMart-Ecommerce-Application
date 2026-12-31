🛍️ FlexMart – Multi-Vendor E-Commerce Application

FlexMart is a full-stack multi-vendor e-commerce application developed using Java Spring Boot, React.js and PostgreSQL. It provides a platform where multiple sellers can manage products and customers can browse, purchase and track orders.

🚀 Project Overview

Detail| Technology
Project Name| FlexMart
Project Type| Multi-Vendor E-Commerce
Backend| Java 21, Spring Boot
Frontend| React.js, Vite
Database| PostgreSQL
ORM| Hibernate, Spring Data JPA
Security| Spring Security, JWT
API Testing| Postman
Payment| Cash on Delivery (COD)

✨ Features

👨‍💼 Admin Management

- Admin authentication and role-based access.
- Seller registration approval.
- Product and category management.
- Order management and status updates.
- Payment status management.
- Review approval and rejection.
- Coupon creation and management.

🏪 Seller Management

- Seller registration.
- Seller profile management.
- Product creation, updating and deletion.
- Product stock management.
- Seller-specific order management.

🛒 Customer Management

- Customer registration and login.
- Browse active products.
- Shopping cart management.
- Multiple address management.
- Place and track orders.
- Cancel orders.
- Wishlist management.
- Product reviews and ratings.
- Apply discount coupons.

💳 Payment Management

- Cash on Delivery payment method.
- Automatic payment record creation with orders.
- Customer payment history.
- Admin payment status updates.

🎟️ Coupon Management

- Create, update and delete coupons.
- Percentage and fixed discounts.
- Minimum order amount validation.
- Maximum discount restriction.
- Coupon activation and deactivation.
- Usage-limit validation.
- Automatic discount calculation during order placement.

⭐ Review & Rating Management

- Customers can review delivered products.
- One review per customer per product.
- Review approval by admin.
- Public display of approved reviews.

🧰 Technology Stack

Technology| Purpose
Java 21| Backend programming
Spring Boot| Backend framework
Spring Security| Authentication and authorization
JWT| Token-based authentication
Spring Data JPA| Database operations
Hibernate| ORM
PostgreSQL| Relational database
React.js| Frontend development
Vite| Frontend tooling
Postman| REST API testing
Git & GitHub| Version control

🏗️ Project Architecture

The application follows a layered backend architecture:
```
FlexMart
│
├── Backend
│   └── com.flexmart
│       ├── config
│       ├── controller
│       ├── dto
│       ├── entity
│       ├── repository
│       ├── security
│       └── service
│
├── Frontend
│   └── React.js + Vite
│
└── Database
    └── PostgreSQL
        └── flexmart_db
```
🔐 Security

- JWT-based authentication.
- Spring Security integration.
- Role-based authorization.
- CUSTOMER, SELLER and ADMIN roles.
- Protected REST API endpoints.
- Seller and customer data access restrictions.

🧪 API Testing

REST APIs are tested using Postman.

Tested modules include:

- Authentication
- Seller Management
- Product Management
- Cart Management
- Address Management
- Order Management
- Payment Management
- Wishlist Management
- Review Management
- Coupon Management

⚙️ Installation & Setup

Prerequisites

- Java 21
- PostgreSQL
- Node.js and npm
- Eclipse or another Java IDE
- Postman

Backend Setup

1. Clone the repository:

git clone https://github.com/salmxn09/FlexMart-Ecommerce-Application.git

2. Open the project in Eclipse.

3. Create a PostgreSQL database:

CREATE DATABASE flexmart_db;

4. Configure your local database credentials and JWT secret in "application.properties".

5. Run the Spring Boot application.

Frontend Setup

Navigate to the frontend project directory and run:

npm install
npm run dev

📌 Development Status

The backend is under active development. Core business modules have been implemented and their REST APIs tested using Postman. Frontend integration and further enhancements are ongoing.

👨‍💻 Developer

Salman Arif Shaikh

GitHub: "@salmxn09" (https://github.com/salmxn09)

Repository: "FlexMart-Ecommerce-Application" (https://github.com/salmxn09/FlexMart-Ecommerce-Application)

---

Developed as a major academic project and practical full-stack development project.
