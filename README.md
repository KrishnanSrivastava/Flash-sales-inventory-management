# Flash Sale Inventory Management Backend

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green)
![Redis](https://img.shields.io/badge/Redis-red)
![MySQL](https://img.shields.io/badge/MySQL-blue)
![Docker](https://img.shields.io/badge/Docker-blue)

## Overview

The Flash Sale Inventory Management Backend is a high-concurrency order processing system designed to handle flash sale events efficiently.

The system uses Redis as a queue layer to manage large numbers of purchase requests while maintaining inventory consistency and preventing overselling.

The backend is built using Spring Boot and exposes REST APIs for inventory management, queue processing, order creation, payment handling, and administration.

---

## Key Features

### Inventory Management

- Product Inventory Tracking
- Stock Updates
- Inventory Validation
- Overselling Prevention

### Queue Management

- Redis-Based Queue Processing
- Queue Position Tracking
- Request Throttling
- Concurrent Request Handling

### Order Processing

- Order Creation
- Inventory Deduction
- Purchase Validation
- Order Status Management

### Administration

- Product Management
- Inventory Monitoring
- Flash Sale Control
- System Monitoring

---

## Technology Stack

### Backend

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Maven

### Database

- MySQL 8

### Cache & Queue

- Redis

### Containerization

- Docker
- Docker Compose

### API Documentation

- Swagger / OpenAPI

---

## System Architecture

```text
                 Client Applications
                          │
                          │ HTTP REST API
                          ▼
                ┌───────────────────┐
                │   Spring Boot     │
                │     Backend       │
                └───────┬─────┬─────┘
                        │     │
                        │     │
                        ▼     ▼
                 ┌────────┐ ┌────────┐
                 │ Redis  │ │ MySQL  │
                 │ Queue  │ │   DB   │
                 └────────┘ └────────┘
```

---

## Project Structure

```text
server/
│
├── controller/
│   ├── AuthController.java
│   ├── InventoryController.java
│   ├── QueueController.java
│   ├── OrderController.java
│   ├── PaymentController.java
│   └── AdminController.java
│
├── service/
│
├── repository/
│
├── entity/
│
├── config/
│
├── security/
│
└── FlashSaleApplication.java
```

---

## REST API Endpoints

### Authentication

```http
POST /api/auth/login
```

Authenticate users.

---

### Inventory

```http
GET /api/inventory
```

Retrieve available inventory.

```http
POST /api/inventory
```

Create new inventory item.

```http
PUT /api/inventory/{id}
```

Update inventory stock.

---

### Queue Management

```http
POST /api/queue/{productId}/join
```

Join purchase queue.

```http
GET /api/queue/{productId}/status
```

Check queue position.

---

### Orders

```http
POST /api/order/create
```

Create purchase order.

---

### Payments

```http
POST /api/payment
```

Process payment request.

---

## Flash Sale Workflow

```text
User Request
      │
      ▼
Join Redis Queue
      │
      ▼
Queue Processing
      │
      ▼
Inventory Validation
      │
      ▼
Order Creation
      │
      ▼
Inventory Deduction
      │
      ▼
Success Response
```

---

## Redis Queue Processing

Traditional systems often face inventory inconsistencies during high traffic.

This project uses Redis to serialize purchase requests.

```text
Multiple Users
       │
       ▼
   Redis Queue
       │
       ▼
 Sequential Processing
       │
       ▼
 Inventory Update
```

### Benefits

- Prevents Overselling
- Improves Scalability
- Reduces Database Contention
- Maintains Consistency
- Handles High Traffic

---

## Database Schema

### Users

| Column | Type |
|----------|----------|
| id | BIGINT |
| username | VARCHAR(50) |
| password | VARCHAR(255) |
| role | VARCHAR(20) |
| created_at | DATETIME |
| updated_at | DATETIME |

---

### Products

| Column | Type |
|----------|----------|
| id | BIGINT |
| name | VARCHAR |
| price | DECIMAL |
| stock | INT |
| sold | INT |

---

### Orders

| Column | Type |
|----------|----------|
| id | BIGINT |
| user_id | BIGINT |
| product_id | BIGINT |
| quantity | INT |
| status | VARCHAR |
| created_at | DATETIME |

---

## Running the Project

### Clone Repository

```bash
git clone https://github.com/KrishnanSrivastava/Flash-sales-inventory-management

cd Flash-sales-inventory-management
```

---

## Start Services

```bash
docker compose up -d
```

This starts:

- Spring Boot Backend
- Redis
- MySQL

---

## Verify Containers

```bash
docker ps
```

Expected Output:

```text
flashsale-backend
flashsale-mysql
flashsale-redis
```

---

## API Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger provides:

- API Testing
- Endpoint Documentation
- Request Models
- Response Models

---

## Useful Commands

### View Containers

```bash
docker ps
```

### View Backend Logs

```bash
docker logs Flash-sales-inventory-management
```

### Stop Services

```bash
docker compose down
```

### Remove Volumes

```bash
docker compose down -v
```

---

## Security Features

- Spring Security
- Role-Based Access Control
- Request Validation
- Inventory Consistency Checks
- Queue-Based Request Processing

---

## Future Improvements

- JWT Authentication
- Distributed Redis Cluster
- WebSocket Queue Updates
- Payment Gateway Integration
- Analytics Dashboard
- Kubernetes Deployment
- Monitoring & Observability

---

## Learning Outcomes

This project demonstrates:

- Spring Boot Development
- REST API Design
- Redis Queue Management
- Docker Containerization
- MySQL Integration
- High-Concurrency System Design
- Inventory Consistency Handling
- Flash Sale Architecture

---

## Contributors

- Krishnan Srivastava
- Madhav Sharma
- Lokesh Pathak

---

## License

This project is intended for educational and academic purposes.
