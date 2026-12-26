FlexMart – Multi-Vendor E-Commerce Application

FlexMart is an advanced full-stack multi-vendor e-commerce web application developed as a major academic project and Java Full Stack development project.

The platform allows multiple sellers to register and manage their products while customers can browse products, add items to their shopping cart and place orders using Cash on Delivery (COD).

Project Overview

- Project Name: FlexMart
- Project Type: Multi-Vendor E-Commerce Application
- Frontend: React.js
- Backend: Java 21, Spring Boot
- Database: PostgreSQL
- ORM: Hibernate, Spring Data JPA
- Security: Spring Security, JWT (planned)
- Payment: Cash on Delivery (COD)

User Roles

Admin

- Manage users and sellers.
- Approve seller registrations.
- Manage product categories.
- Monitor products and orders.

Seller

- Register and manage store profile.
- Add, update and delete products.
- Manage product stock.
- View and process seller orders.

Customer

- Register and log in.
- Browse and search products.
- Add products to cart and wishlist.
- Place COD orders.
- Track orders and submit reviews.

Planned Features

- Role-based authentication and authorization.
- Multi-vendor product management.
- Product search and filtering.
- Shopping cart and wishlist.
- Inventory management.
- Order processing and tracking.
- Cash on Delivery.
- Product reviews and ratings.
- Admin dashboard and sales analytics.

Technology Stack

Technology| Purpose
Java 21| Backend programming
Spring Boot| Backend framework
Spring Data JPA| Database operations
Hibernate| ORM
PostgreSQL| Relational database
React.js| Frontend
Axios| API communication
Postman| API testing
Git & GitHub| Version control

Project Structure
```
FlexMart/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/flexmart/
│   │   │       └── FlexMartApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```
Current Development Status

- [x] Spring Boot project setup
- [x] PostgreSQL database connection
- [x] Initial User and Role entities
- [x] Seller, Category and Product entity development
- [ ] Complete entity relationships
- [ ] Repository layer
- [ ] Authentication and authorization
- [ ] REST API development
- [ ] React frontend integration
- [ ] Order and COD management
- [ ] Testing and deployment

Database

Database name: "flexmart_db"

PostgreSQL is used to store user accounts, seller profiles, products, categories, shopping carts and order information.

Installation

Backend:

1. Clone the repository.
2. Open the project in Eclipse or another Java IDE.
3. Configure PostgreSQL credentials in "application.properties".
4. Create the "flexmart_db" database.
5. Run the Spring Boot application.

Frontend setup and run instructions will be added as the frontend module is developed.

Project Status

Currently under active development.

Developed for academic purposes and practical learning of Java Full Stack development.