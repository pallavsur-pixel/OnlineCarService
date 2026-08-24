# Design Document: Car Service and Maintenance Management System

## Overview

A full-stack Car Service and Maintenance Management System built with Java 17, Spring Boot, Maven, MySQL, Spring Data JPA, and a plain HTML/CSS/JavaScript frontend. The system implements three user roles (Customer, ServiceAdvisor, Admin) and demonstrates seven Gang-of-Four design patterns within real business flows.

The application follows a layered architecture: REST controllers receive HTTP requests, delegate to service classes, which call JPA repositories, which map to MySQL entities. All seven patterns are isolated in a dedicated `patterns/` package but are invoked from the service layer during normal business operations.

JWT-based stateless authentication protects all non-public endpoints. A `GlobalExceptionHandler` ensures uniform JSON error responses.

---

## Architecture

### Layered Architecture

```
HTTP Request
     │
     ▼
┌─────────────────────────────┐
│       Controller Layer       │  REST endpoints, request validation, HTTP status
│  (@RestController, DTOs)     │
└─────────────┬───────────────┘
              │
              ▼
┌─────────────────────────────┐
│        Service Layer         │  Business logic, pattern orchestration
│  (@Service, patterns/ calls) │
└─────────────┬───────────────┘
              │
              ▼
┌─────────────────────────────┐
│      Repository Layer        │  JPA data access
│  (Spring Data JPA)           │
└─────────────┬───────────────┘
              │
              ▼
┌─────────────────────────────┐
│        Model Layer           │  JPA entities, enums
│  (@Entity, @Enum)            │
└─────────────────────────────┘
```

### Security Layer (Cross-Cutting)

```
HTTP Request → JwtAuthenticationFilter → SecurityContext → Controller
                      │
                      ▼
               JwtTokenProvider (validates token, extracts userId + role)
```

### Pattern Invocation Map

| Pattern              | Invoked By                          | Location                              |
|----------------------|-------------------------------------|---------------------------------------|
| Singleton            | Spring @Bean / direct call          | patterns/singleton/                   |
| Factory Method       | ServiceBookingService               | patterns/factory/                     |
| Abstract Factory     | ServiceBookingService               | patterns/abstractfactory/             |
| Chain of Responsibility | ApprovalService                  | patterns/chain/                       |
| Proxy                | PaymentService                      | patterns/proxy/                       |
| Bridge               | NotificationService                 | patterns/bridge/                      |
| Observer             | ServiceRequest (domain event)       | patterns/observer/                    |

---

## Components and Interfaces

### Package Structure (complete file listing)

```
src/main/java/com/carservice/
├── CarServiceApplication.java
│
├── config/
│   ├── SecurityConfig.java            # Spring Security + JWT filter chain
│   ├── JwtTokenProvider.java          # JWT creation and validation
│   └── JwtAuthenticationFilter.java   # OncePerRequestFilter for JWT
│
├── controller/
│   ├── AuthController.java            # POST /api/auth/register, /api/auth/login
│   ├── VehicleController.java         # CRUD /api/vehicles
│   ├── ServiceRequestController.java  # /api/service-requests
│   ├── PaymentController.java         # /api/payments
│   ├── NotificationController.java    # /api/notifications
│   └── AdminController.java           # /api/admin/**
│
├── service/
│   ├── AuthService.java
│   ├── VehicleService.java
│   ├── ServiceBookingService.java     # orchestrates Factory + AbstractFactory + Observer
│   ├── ApprovalService.java           # orchestrates Chain of Responsibility
│   ├── StatusUpdateService.java       # enforces status transitions + Observer
│   ├── PaymentService.java            # delegates to PaymentServiceProxy
│   ├── NotificationService.java       # retrieves Notification records
│   └── AdminService.java
│
├── repository/
│   ├── UserRepository.java
│   ├── VehicleRepository.java
│   ├── ServiceRequestRepository.java
│   ├── PaymentRepository.java
│   ├── NotificationRepository.java
│   └── AuditLogRepository.java
│
├── model/
│   ├── User.java
│   ├── Vehicle.java
│   ├── ServiceRequest.java
│   ├── ServicePackageProducts.java    # embeddable or linked entity for package products
│   ├── Payment.java
│   ├── Notification.java
│   └── AuditLog.java
│
├── dto/
│   ├── request/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── VehicleRequest.java
│   │   ├── BookingRequest.java
│   │   ├── ApprovalRequest.java       # approve/reject with estimated cost
│   │   ├── StatusUpdateRequest.java
│   │   └── PaymentRequest.java
│   └── response/
│       ├── ApiResponse.java           # envelope: status, message, data
│       ├── AuthResponse.java          # JWT token
│       ├── UserResponse.java
│       ├── VehicleResponse.java
│       ├── ServiceRequestResponse.java
│       ├── PaymentResponse.java
│       ├── NotificationResponse.java
│       └── AdminStatsResponse.java
│
├── enums/
│   ├── Role.java                      # CUSTOMER, SERVICE_ADVISOR, ADMIN
│   ├── ServiceType.java               # OIL_CHANGE, BRAKE_SERVICE, ENGINE_REPAIR, AC_SERVICE
│   ├── ServicePackageTier.java        # BASIC, STANDARD, PREMIUM
│   └── ServiceStatus.java             # PENDING, APPROVED, IN_PROGRESS, COMPLETED, CANCELLED
│
├── patterns/
│   ├── singleton/
│   │   ├── ApplicationConfigManager.java
│   │   └── DatabaseConnectionManager.java
│   │
│   ├── factory/
│   │   ├── ServiceFactory.java            # abstract class
│   │   ├── OilChangeFactory.java
│   │   ├── BrakeServiceFactory.java
│   │   ├── EngineRepairFactory.java
│   │   ├── ACServiceFactory.java
│   │   ├── ServiceFactoryRegistry.java    # maps ServiceType → ServiceFactory
│   │   └── CarService.java                # product interface/base returned by factories
│   │
│   ├── abstractfactory/
│   │   ├── ServicePackageFactory.java         # abstract class
│   │   ├── BasicServicePackageFactory.java
│   │   ├── StandardServicePackageFactory.java
│   │   ├── PremiumServicePackageFactory.java
│   │   ├── InspectionProduct.java             # interface
│   │   ├── CleaningProduct.java               # interface
│   │   ├── BasicInspection.java
│   │   ├── StandardInspection.java
│   │   ├── PremiumInspection.java
│   │   ├── BasicCleaning.java
│   │   ├── StandardCleaning.java
│   │   ├── PremiumCleaning.java
│   │   └── ServicePackageBundle.java          # holds InspectionProduct + CleaningProduct
│   │
│   ├── chain/
│   │   ├── ApprovalHandler.java               # abstract handler
│   │   ├── ServiceAdvisorHandler.java
│   │   ├── SeniorMechanicHandler.java
│   │   ├── ServiceManagerHandler.java
│   │   └── ApprovalChainBuilder.java          # assembles the chain
│   │
│   ├── proxy/
│   │   ├── IPaymentService.java               # interface
│   │   ├── RealPaymentService.java
│   │   └── PaymentServiceProxy.java
│   │
│   ├── bridge/
│   │   ├── NotificationSender.java            # implementor interface
│   │   ├── InAppNotificationSender.java
│   │   ├── EmailNotificationSender.java
│   │   ├── AbstractNotification.java          # abstraction
│   │   ├── ServiceStatusNotification.java
│   │   └── PaymentNotification.java
│   │
│   └── observer/
│       ├── ServiceRequestObserver.java        # observer interface
│       ├── ServiceRequestSubject.java         # subject interface
│       ├── CustomerNotificationObserver.java
│       ├── PaymentTriggerObserver.java
│       └── AuditLogObserver.java
│
└── exception/
    ├── GlobalExceptionHandler.java
    ├── ResourceNotFoundException.java
    ├── DuplicateResourceException.java
    ├── UnauthorizedAccessException.java
    ├── InvalidStatusTransitionException.java
    └── PaymentValidationException.java

src/main/resources/
├── application.properties
└── schema.sql  (optional — handled by Hibernate ddl-auto)

src/main/resources/static/
├── login.html
├── register.html
├── customer-dashboard.html
├── advisor-dashboard.html
└── admin-dashboard.html
```

---

## Data Models

### Entity Relationship Diagram

```
User ──< Vehicle
User ──< ServiceRequest (as customer)
Vehicle ──< ServiceRequest
ServiceRequest ──< Payment
ServiceRequest ──< Notification (via User)
ServiceRequest ──< AuditLog
User ──< Notification
```

### Database Schema

#### Table: users
| Column        | Type          | Constraints                  |
|---------------|---------------|------------------------------|
| id            | BIGINT        | PK, AUTO_INCREMENT           |
| email         | VARCHAR(255)  | UNIQUE, NOT NULL             |
| password_hash | VARCHAR(255)  | NOT NULL                     |
| full_name     | VARCHAR(255)  | NOT NULL                     |
| phone         | VARCHAR(20)   | NOT NULL                     |
| role          | VARCHAR(20)   | NOT NULL (CUSTOMER/SERVICE_ADVISOR/ADMIN) |
| created_at    | DATETIME      | NOT NULL                     |

#### Table: vehicles
| Column       | Type         | Constraints                    |
|--------------|--------------|--------------------------------|
| id           | BIGINT       | PK, AUTO_INCREMENT             |
| customer_id  | BIGINT       | FK → users.id, NOT NULL        |
| make         | VARCHAR(100) | NOT NULL                       |
| model        | VARCHAR(100) | NOT NULL                       |
| year         | INT          | NOT NULL                       |
| license_plate| VARCHAR(20)  | NOT NULL                       |
| created_at   | DATETIME     | NOT NULL                       |
| UNIQUE(customer_id, license_plate)             |

#### Table: service_requests
| Column            | Type         | Constraints                          |
|-------------------|--------------|--------------------------------------|
| id                | BIGINT       | PK, AUTO_INCREMENT                   |
| customer_id       | BIGINT       | FK → users.id, NOT NULL              |
| vehicle_id        | BIGINT       | FK → vehicles.id, NOT NULL           |
| service_type      | VARCHAR(30)  | NOT NULL                             |
| service_package   | VARCHAR(20)  | NOT NULL                             |
| inspection_product| VARCHAR(50)  | NOT NULL (product name from factory) |
| cleaning_product  | VARCHAR(50)  | NOT NULL (product name from factory) |
| estimated_cost    | DECIMAL(10,2)| NULLABLE (set at approval)           |
| status            | VARCHAR(20)  | NOT NULL, DEFAULT 'PENDING'          |
| scheduled_date    | DATE         | NOT NULL                             |
| created_at        | DATETIME     | NOT NULL                             |
| updated_at        | DATETIME     | NOT NULL                             |

#### Table: payments
| Column             | Type          | Constraints                        |
|--------------------|---------------|------------------------------------|
| id                 | BIGINT        | PK, AUTO_INCREMENT                 |
| service_request_id | BIGINT        | FK → service_requests.id, UNIQUE, NOT NULL |
| customer_id        | BIGINT        | FK → users.id, NOT NULL            |
| amount             | DECIMAL(10,2) | NOT NULL                           |
| paid_at            | DATETIME      | NOT NULL                           |

#### Table: notifications
| Column      | Type         | Constraints                      |
|-------------|--------------|----------------------------------|
| id          | BIGINT       | PK, AUTO_INCREMENT               |
| customer_id | BIGINT       | FK → users.id, NOT NULL          |
| message     | TEXT         | NOT NULL                         |
| type        | VARCHAR(30)  | NOT NULL (STATUS_CHANGE/PAYMENT) |
| created_at  | DATETIME     | NOT NULL                         |

#### Table: audit_logs
| Column             | Type         | Constraints                        |
|--------------------|--------------|------------------------------------|
| id                 | BIGINT       | PK, AUTO_INCREMENT                 |
| service_request_id | BIGINT       | FK → service_requests.id, NOT NULL |
| old_status         | VARCHAR(20)  | NOT NULL                           |
| new_status         | VARCHAR(20)  | NOT NULL                           |
| timestamp          | DATETIME     | NOT NULL                           |

---

### JPA Entity Classes

#### User.java
```java
@Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false) private String email;
    @Column(nullable = false) private String passwordHash;
    @Column(nullable = false) private String fullName;
    @Column(nullable = false) private String phone;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Role role;
    @Column(nullable = false) private LocalDateTime createdAt;
    @OneToMany(mappedBy = "customer") private List<Vehicle> vehicles;
}
```

#### Vehicle.java
```java
@Entity @Table(name = "vehicles",
    uniqueConstraints = @UniqueConstraint(columnNames = {"customer_id","license_plate"}))
public class Vehicle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "customer_id", nullable = false) private User customer;
    private String make, model, licensePlate;
    private int year;
    private LocalDateTime createdAt;
}
```

#### ServiceRequest.java
```java
@Entity @Table(name = "service_requests")
public class ServiceRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "customer_id") private User customer;
    @ManyToOne @JoinColumn(name = "vehicle_id") private Vehicle vehicle;
    @Enumerated(EnumType.STRING) private ServiceType serviceType;
    @Enumerated(EnumType.STRING) private ServicePackageTier servicePackage;
    private String inspectionProduct;
    private String cleaningProduct;
    private BigDecimal estimatedCost;
    @Enumerated(EnumType.STRING) private ServiceStatus status;
    private LocalDate scheduledDate;
    private LocalDateTime createdAt, updatedAt;
}
```

#### Payment.java
```java
@Entity @Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne @JoinColumn(name = "service_request_id", unique = true) private ServiceRequest serviceRequest;
    @ManyToOne @JoinColumn(name = "customer_id") private User customer;
    private BigDecimal amount;
    private LocalDateTime paidAt;
}
```

#### Notification.java
```java
@Entity @Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "customer_id") private User customer;
    private String message;
    private String type;
    private LocalDateTime createdAt;
}
```

#### AuditLog.java
```java
@Entity @Table(name = "audit_logs")
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "service_request_id") private ServiceRequest serviceRequest;
    private String oldStatus, newStatus;
    private LocalDateTime timestamp;
}
```

---

## REST API Endpoints

All responses wrap data in the envelope: `{ "status": <int>, "message": <string>, "data": <object|array|null> }`.

### Authentication

| Method | Path                  | Role  | Description           |
|--------|-----------------------|-------|-----------------------|
| POST   | /api/auth/register    | Public| Register new customer |
| POST   | /api/auth/login       | Public| Login, receive JWT    |

**POST /api/auth/register**
```json
Request:  { "email": "a@b.com", "password": "secret", "fullName": "Jane Doe", "phone": "555-1234" }
Response 201: { "status": 201, "message": "User registered", "data": { "id": 1, "email": "a@b.com", "role": "CUSTOMER" } }
Response 409: { "status": 409, "message": "Email already exists", "data": null }
```

**POST /api/auth/login**
```json
Request:  { "email": "a@b.com", "password": "secret" }
Response 200: { "status": 200, "message": "Login successful", "data": { "token": "<jwt>", "role": "CUSTOMER" } }
Response 401: { "status": 401, "message": "Invalid credentials", "data": null }
```

---

### Vehicles

| Method | Path                  | Role     | Description                  |
|--------|-----------------------|----------|------------------------------|
| POST   | /api/vehicles         | CUSTOMER | Create vehicle               |
| GET    | /api/vehicles         | CUSTOMER | List own vehicles            |
| PUT    | /api/vehicles/{id}    | CUSTOMER | Update own vehicle           |
| DELETE | /api/vehicles/{id}    | CUSTOMER | Delete own vehicle           |

**POST /api/vehicles**
```json
Request:  { "make": "Toyota", "model": "Camry", "year": 2020, "licensePlate": "ABC-123" }
Response 201: { "status": 201, "message": "Vehicle created", "data": { "id": 5, "make": "Toyota", ... } }
Response 409: { "status": 409, "message": "License plate already registered", "data": null }
```

---

### Service Requests

| Method | Path                              | Role           | Description                    |
|--------|-----------------------------------|----------------|--------------------------------|
| POST   | /api/service-requests             | CUSTOMER       | Book a service                 |
| GET    | /api/service-requests             | SERVICE_ADVISOR| List all requests              |
| GET    | /api/service-requests/my          | CUSTOMER       | List own requests              |
| GET    | /api/service-requests/{id}        | ANY AUTH       | Get single request             |
| POST   | /api/service-requests/{id}/approve| SERVICE_ADVISOR| Approve (runs chain)           |
| POST   | /api/service-requests/{id}/reject | SERVICE_ADVISOR| Reject → CANCELLED             |
| PUT    | /api/service-requests/{id}/status | SERVICE_ADVISOR| Update status                  |

**POST /api/service-requests**
```json
Request:  { "vehicleId": 5, "serviceType": "OIL_CHANGE", "servicePackage": "BASIC", "scheduledDate": "2025-08-01" }
Response 201: { "status": 201, "message": "Service booked", "data": { "id": 10, "status": "PENDING", "inspectionProduct": "BasicInspection", "cleaningProduct": "BasicCleaning", ... } }
```

**POST /api/service-requests/{id}/approve**
```json
Request:  { "estimatedCost": 8500.00 }
Response 200: { "status": 200, "message": "Request approved", "data": { "id": 10, "status": "APPROVED", "approvedBy": "SeniorMechanicHandler" } }
```

**PUT /api/service-requests/{id}/status**
```json
Request:  { "newStatus": "IN_PROGRESS" }
Response 200: { "status": 200, "message": "Status updated", "data": { "id": 10, "status": "IN_PROGRESS" } }
Response 400: { "status": 400, "message": "Invalid transition", "data": { "allowedNext": ["COMPLETED"] } }
```

---

### Payments

| Method | Path                   | Role     | Description              |
|--------|------------------------|----------|--------------------------|
| POST   | /api/payments          | CUSTOMER | Submit payment           |
| GET    | /api/payments/my       | CUSTOMER | View payment history     |
| GET    | /api/payments/{id}     | CUSTOMER | View specific payment    |

**POST /api/payments**
```json
Request:  { "serviceRequestId": 10, "amount": 150.00 }
Response 201: { "status": 201, "message": "Payment processed", "data": { "id": 3, "serviceRequestId": 10, "amount": 150.00, "paidAt": "2025-08-02T10:00:00" } }
```

---

### Notifications

| Method | Path                   | Role     | Description                      |
|--------|------------------------|----------|----------------------------------|
| GET    | /api/notifications/my  | CUSTOMER | List own notifications (desc)    |

---

### Admin

| Method | Path                        | Role  | Description              |
|--------|-----------------------------|-------|--------------------------|
| GET    | /api/admin/customers        | ADMIN | All customers            |
| GET    | /api/admin/vehicles         | ADMIN | All vehicles             |
| GET    | /api/admin/service-requests | ADMIN | All service requests     |
| GET    | /api/admin/payments         | ADMIN | All payments             |
| GET    | /api/admin/stats            | ADMIN | System statistics        |

**GET /api/admin/stats response data:**
```json
{
  "totalCustomers": 42,
  "totalServiceRequests": 130,
  "requestsByStatus": { "PENDING": 10, "APPROVED": 20, "IN_PROGRESS": 15, "COMPLETED": 80, "CANCELLED": 5 },
  "totalRevenue": 15200.00,
  "vehiclesByServiceType": { "OIL_CHANGE": 50, "BRAKE_SERVICE": 30, "ENGINE_REPAIR": 25, "AC_SERVICE": 25 }
}
```

---

## Design Patterns — Detailed Design

### Pattern 1: Singleton

**Classes:** `ApplicationConfigManager`, `DatabaseConnectionManager`

**Rationale:** Both classes hold globally shared state (application properties and DB connection metadata) and must not be duplicated. Spring's `@Bean` singleton scope doesn't satisfy the requirement for an *explicit* `getInstance()` method, so these are implemented as classic double-checked locking singletons and exposed as Spring `@Bean` for injection.

**Class structure:**
```
ApplicationConfigManager
  - instance : ApplicationConfigManager   [static, volatile]
  - configValues : Map<String, String>
  + getInstance() : ApplicationConfigManager  [static, synchronized init]
  + getValue(key) : String
  + loadConfig(env: Environment) : void

DatabaseConnectionManager
  - instance : DatabaseConnectionManager  [static, volatile]
  - dataSourceUrl : String
  + getInstance() : DatabaseConnectionManager [static, synchronized init]
  + getDataSourceUrl() : String
```

**Thread safety:** Double-checked locking with `volatile` field:
```java
public static ApplicationConfigManager getInstance() {
    if (instance == null) {
        synchronized (ApplicationConfigManager.class) {
            if (instance == null) instance = new ApplicationConfigManager();
        }
    }
    return instance;
}
```

---

### Pattern 2: Factory Method

**Classes:** `ServiceFactory` (abstract), `OilChangeFactory`, `BrakeServiceFactory`, `EngineRepairFactory`, `ACServiceFactory`, `ServiceFactoryRegistry`

**Rationale:** Each `ServiceType` requires a different kind of service object. The Factory Method isolates the instantiation decision. The registry provides O(1) lookup without a switch statement in calling code.

**Class structure:**
```
ServiceFactory (abstract)
  + createService() : CarService  [abstract factory method]
  + getServiceType() : ServiceType [abstract]

OilChangeFactory extends ServiceFactory
  + createService() : OilChangeService

BrakeServiceFactory extends ServiceFactory
  + createService() : BrakeService

EngineRepairFactory extends ServiceFactory
  + createService() : EngineRepairService

ACServiceFactory extends ServiceFactory
  + createService() : ACService

ServiceFactoryRegistry
  - registry : Map<ServiceType, ServiceFactory>  [initialized at startup]
  + getFactory(type: ServiceType) : ServiceFactory
```

**Sequence (booking flow):**
```
ServiceBookingService.book(request)
  → ServiceFactoryRegistry.getFactory(OIL_CHANGE)
  → OilChangeFactory.createService()
  → returns OilChangeService (CarService)
  → persist ServiceRequest with serviceType=OIL_CHANGE
```

---

### Pattern 3: Abstract Factory

**Classes:** `ServicePackageFactory` (abstract), three concrete factories, `InspectionProduct` interface, `CleaningProduct` interface, six product classes, `ServicePackageBundle`

**Rationale:** Each service tier bundles two related products. The Abstract Factory ensures that products from different tiers are never mixed — Basic always gets BasicInspection + BasicCleaning.

**Class structure:**
```
ServicePackageFactory (abstract)
  + createInspection() : InspectionProduct  [abstract]
  + createCleaning()   : CleaningProduct    [abstract]
  + getProductNames()  : ServicePackageBundle

BasicServicePackageFactory extends ServicePackageFactory
  + createInspection() : BasicInspection
  + createCleaning()   : BasicCleaning

StandardServicePackageFactory / PremiumServicePackageFactory  (same pattern)

InspectionProduct (interface)
  + getName() : String
  + perform()  : void

CleaningProduct (interface)
  + getName() : String
  + perform()  : void

ServicePackageBundle
  - inspectionProduct : InspectionProduct
  - cleaningProduct   : CleaningProduct
  + getInspectionName() : String
  + getCleaningName()   : String
```

**Usage in booking:**
```
factory = new BasicServicePackageFactory()
bundle  = factory.getProductNames()
→ serviceRequest.inspectionProduct = "BasicInspection"
→ serviceRequest.cleaningProduct   = "BasicCleaning"
```

---

### Pattern 4: Chain of Responsibility

**Classes:** `ApprovalHandler` (abstract), `ServiceAdvisorHandler`, `SeniorMechanicHandler`, `ServiceManagerHandler`, `ApprovalChainBuilder`

**Rationale:** Approval authority varies by cost. The chain routes each request to exactly one handler based on the cost threshold, keeping threshold logic out of the service layer.

**Class structure:**
```
ApprovalHandler (abstract)
  - nextHandler : ApprovalHandler
  + setNext(handler: ApprovalHandler) : ApprovalHandler
  + handle(request: ServiceRequest, cost: BigDecimal) : ApprovalResult [abstract]

ServiceAdvisorHandler extends ApprovalHandler
  + handle(): approves if cost ≤ 5000, else passes to next

SeniorMechanicHandler extends ApprovalHandler
  + handle(): approves if cost ≤ 20000, else passes to next

ServiceManagerHandler extends ApprovalHandler
  + handle(): always approves (last in chain)

ApprovalChainBuilder
  + buildChain() : ApprovalHandler  [returns head of chain]

ApprovalResult
  - approvedBy : String
  - approved   : boolean
```

**Chain assembly:**
```
ServiceAdvisorHandler → SeniorMechanicHandler → ServiceManagerHandler
```

**Sequence:**
```
ApprovalService.approve(requestId, estimatedCost)
  → ApprovalChainBuilder.buildChain()
  → chain.handle(serviceRequest, 8500.00)
  → ServiceAdvisorHandler: 8500 > 5000 → pass
  → SeniorMechanicHandler: 8500 ≤ 20000 → approve
  → serviceRequest.status = APPROVED
  → notifyObservers()
```

---

### Pattern 5: Proxy

**Classes:** `IPaymentService` (interface), `RealPaymentService`, `PaymentServiceProxy`

**Rationale:** Payment must be guarded by several preconditions. The Proxy isolates these checks, keeping `RealPaymentService` free of validation logic.

**Class structure:**
```
IPaymentService (interface)
  + processPayment(customerId, serviceRequestId, amount) : PaymentResponse

RealPaymentService implements IPaymentService
  + processPayment(...) : persists Payment, returns PaymentResponse

PaymentServiceProxy implements IPaymentService
  - real     : RealPaymentService
  - userRepo : UserRepository
  - srRepo   : ServiceRequestRepository
  - pmtRepo  : PaymentRepository
  + processPayment(...):
      1. customer exists?        → else 404
      2. serviceRequest exists?  → else 404
      3. status == COMPLETED?    → else 400
      4. no duplicate payment?   → else 409
      5. amount > 0?             → else 400
      6. delegate to real.processPayment(...)
```

---

### Pattern 6: Bridge

**Classes:** `NotificationSender` (implementor interface), `InAppNotificationSender`, `EmailNotificationSender`, `AbstractNotification` (abstraction), `ServiceStatusNotification`, `PaymentNotification`

**Rationale:** Notification types (status change, payment) and delivery channels (in-app, email) vary independently. The Bridge decouples them so new channels or notification types can be added without touching existing code.

**Class structure:**
```
NotificationSender (interface)
  + send(customerId: Long, message: String) : void

InAppNotificationSender implements NotificationSender
  + send(...): persists Notification record

EmailNotificationSender implements NotificationSender
  + send(...): logs at INFO level (simulated email)

AbstractNotification (abstract)
  - sender : NotificationSender
  + AbstractNotification(sender)
  + notify(customerId: Long, context: Object) : void  [abstract]

ServiceStatusNotification extends AbstractNotification
  + notify(customerId, context): formats status-change message → sender.send()

PaymentNotification extends AbstractNotification
  + notify(customerId, context): formats payment-due message → sender.send()
```

**Usage example:**
```
// CustomerNotificationObserver notified of status change:
new ServiceStatusNotification(new InAppNotificationSender()).notify(customerId, event)
new ServiceStatusNotification(new EmailNotificationSender()).notify(customerId, event)
```

---

### Pattern 7: Observer

**Classes:** `ServiceRequestObserver` (interface), `ServiceRequestSubject` (interface), `CustomerNotificationObserver`, `PaymentTriggerObserver`, `AuditLogObserver`

**Rationale:** Multiple side effects must fire on every status change (notify customer, trigger payment prompt, write audit log). The Observer decouples status-change logic from side-effect logic.

**Class structure:**
```
ServiceRequestObserver (interface)
  + update(event: ServiceRequestEvent) : void

ServiceRequestSubject (interface)
  + registerObserver(o: ServiceRequestObserver) : void
  + notifyObservers(event: ServiceRequestEvent) : void

ServiceRequestEvent (value object)
  - serviceRequest  : ServiceRequest
  - oldStatus       : ServiceStatus
  - newStatus       : ServiceStatus

CustomerNotificationObserver implements ServiceRequestObserver
  + update(event): uses ServiceStatusNotification (Bridge) via InApp + Email senders

PaymentTriggerObserver implements ServiceRequestObserver
  + update(event): if newStatus == COMPLETED → uses PaymentNotification via InApp sender

AuditLogObserver implements ServiceRequestObserver
  + update(event): persists AuditLog record
```

**Observer registration and notification (in StatusUpdateService):**
```
ServiceRequestEvent event = new ServiceRequestEvent(sr, OLD, NEW);
List<ServiceRequestObserver> observers = [
    customerNotificationObserver,
    paymentTriggerObserver,
    auditLogObserver
];
observers.forEach(o -> o.update(event));
```

---

## Service Layer Responsibilities

### AuthService
- `register(RegisterRequest)`: validate uniqueness, bcrypt password, save User, return UserResponse
- `login(LoginRequest)`: verify password hash, generate JWT via JwtTokenProvider

### VehicleService
- `createVehicle(request, customerId)`: check duplicate license plate for customer, save
- `getMyVehicles(customerId)`: fetch by customer ID
- `updateVehicle(id, request, customerId)`: ownership check → update
- `deleteVehicle(id, customerId)`: ownership check → delete

### ServiceBookingService
- `book(BookingRequest, customerId)`:
  1. Validate vehicle ownership
  2. Validate ServiceType / ServicePackageTier enums
  3. `ServiceFactoryRegistry.getFactory(type).createService()`
  4. `ServicePackageFactoryResolver.getFactory(tier)` → `getProductNames()`
  5. Build and persist `ServiceRequest` with status PENDING
  6. Fire Observer pipeline

### ApprovalService
- `approve(requestId, estimatedCost, advisorId)`:
  1. Load ServiceRequest, assert PENDING
  2. Set estimatedCost
  3. Run `ApprovalChainBuilder.buildChain().handle(sr, cost)` → status APPROVED
  4. Fire Observer pipeline
- `reject(requestId, advisorId)`: set status CANCELLED, fire Observer

### StatusUpdateService
- `updateStatus(requestId, newStatus, advisorId)`:
  1. Validate transition via `ServiceStatus.getAllowedNext(current)`
  2. Persist new status
  3. Fire Observer pipeline

### PaymentService
- `processPayment(PaymentRequest, customerId)`: delegate to `PaymentServiceProxy.processPayment(...)`

### NotificationService
- `getMyNotifications(customerId)`: fetch ordered by createdAt DESC

### AdminService
- Aggregate read-only queries: all customers, vehicles, requests, payments, stats computation

---

## DTO Designs

### Request DTOs

```java
// RegisterRequest
{ email, password, fullName, phone }  // @NotBlank, @Email, @Size(min=8) on password

// LoginRequest
{ email, password }

// VehicleRequest
{ make, model, year, licensePlate }  // @NotBlank, @Min(1900) on year

// BookingRequest
{ vehicleId, serviceType, servicePackage, scheduledDate }  // @NotNull, @Future on date

// ApprovalRequest
{ estimatedCost }  // @DecimalMin("0.01")

// StatusUpdateRequest
{ newStatus }  // @NotNull

// PaymentRequest
{ serviceRequestId, amount }  // @NotNull, @DecimalMin("0.01")
```

### Response DTOs

```java
// ApiResponse<T>  — universal envelope
{ int status, String message, T data }

// AuthResponse
{ String token, String role }

// VehicleResponse
{ Long id, String make, String model, int year, String licensePlate }

// ServiceRequestResponse
{ Long id, String customerName, VehicleResponse vehicle, String serviceType,
  String servicePackage, String inspectionProduct, String cleaningProduct,
  BigDecimal estimatedCost, String status, LocalDate scheduledDate }

// PaymentResponse
{ Long id, Long serviceRequestId, String serviceType, BigDecimal amount, LocalDateTime paidAt }

// NotificationResponse
{ Long id, String message, String type, LocalDateTime createdAt }

// AdminStatsResponse
{ long totalCustomers, long totalRequests, Map<String,Long> requestsByStatus,
  BigDecimal totalRevenue, Map<String,Long> vehiclesByServiceType }
```

---

## Security Design

### JWT Flow

```
1. POST /api/auth/login
   → AuthService validates credentials
   → JwtTokenProvider.generateToken(userId, role)
   → Returns: { "token": "eyJ...", "role": "CUSTOMER" }

2. Subsequent requests:
   Header: Authorization: Bearer eyJ...
   → JwtAuthenticationFilter.doFilterInternal()
   → JwtTokenProvider.validateToken(token)
   → Extract userId + role
   → Set SecurityContextHolder authentication
   → Controller proceeds

3. Role enforcement:
   → @PreAuthorize("hasRole('CUSTOMER')") on customer endpoints
   → @PreAuthorize("hasRole('SERVICE_ADVISOR')") on advisor endpoints
   → @PreAuthorize("hasRole('ADMIN')") on admin endpoints
```

### SecurityConfig highlights
- CSRF disabled (stateless REST)
- Session management: STATELESS
- Public paths: `/api/auth/**`, `/login.html`, `/register.html`, static resources
- `JwtAuthenticationFilter` inserted before `UsernamePasswordAuthenticationFilter`
- `BCryptPasswordEncoder` bean

### JwtTokenProvider
- Signs with HMAC-SHA256, secret from `application.properties`
- Expiry: 24 hours (configurable)
- Claims: `userId`, `role`

---

## Exception Handling Design

### GlobalExceptionHandler (@ControllerAdvice)

| Exception                          | HTTP Status | Error Type           |
|------------------------------------|-------------|----------------------|
| ResourceNotFoundException          | 404         | NOT_FOUND            |
| DuplicateResourceException         | 409         | CONFLICT             |
| UnauthorizedAccessException        | 403         | FORBIDDEN            |
| InvalidStatusTransitionException   | 400         | INVALID_TRANSITION   |
| PaymentValidationException         | 400         | PAYMENT_ERROR        |
| MethodArgumentNotValidException    | 400         | VALIDATION_ERROR     |
| JwtException / AuthException       | 401         | UNAUTHORIZED         |
| Exception (fallback)               | 500         | INTERNAL_ERROR       |

**Error Response format:**
```json
{
  "status": 404,
  "message": "ServiceRequest not found with id: 99",
  "data": null,
  "timestamp": "2025-08-01T10:30:00"
}
```

**Validation error (400) data field:**
```json
{
  "status": 400,
  "message": "Validation failed",
  "data": {
    "errors": [
      { "field": "email", "message": "must be a valid email" },
      { "field": "password", "message": "size must be between 8 and 255" }
    ]
  }
}
```

---

## Frontend Page Designs

All pages store the JWT in `localStorage` and attach it as `Authorization: Bearer <token>` in every `fetch()` call. On 401 responses, all pages redirect to `/login.html`.

### login.html
- Form: email + password inputs, submit button
- On success: store `token` and `role` → redirect based on role:
  - CUSTOMER → `customer-dashboard.html`
  - SERVICE_ADVISOR → `advisor-dashboard.html`
  - ADMIN → `admin-dashboard.html`

### register.html
- Form: email, password, fullName, phone
- On 201: redirect to `login.html`

### customer-dashboard.html
Sections (toggled via nav):
1. **My Vehicles** — GET /api/vehicles, POST /api/vehicles, PUT, DELETE
2. **Book Service** — dropdown: ServiceType + ServicePackage + Vehicle + Date → POST /api/service-requests
3. **My Requests** — GET /api/service-requests/my, shows status badge
4. **Notifications** — GET /api/notifications/my, ordered newest first
5. **Payments** — GET /api/payments/my; button to pay completed requests → POST /api/payments

### advisor-dashboard.html
Sections:
1. **All Service Requests** — GET /api/service-requests, full table with customer/vehicle/cost/status
2. **Approve Request** — input estimatedCost → POST /api/service-requests/{id}/approve
3. **Reject Request** — POST /api/service-requests/{id}/reject
4. **Update Status** — dropdown IN_PROGRESS/COMPLETED → PUT /api/service-requests/{id}/status

### admin-dashboard.html
Sections:
1. **Customers** — GET /api/admin/customers
2. **Vehicles** — GET /api/admin/vehicles
3. **Service Requests** — GET /api/admin/service-requests
4. **Payments** — GET /api/admin/payments
5. **Statistics** — GET /api/admin/stats → render bar charts / tables inline

---

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Property-based testing is applicable here because the core business logic (registration, factory dispatch, chain routing, proxy validation, status transitions, ownership checks, notification ordering) all involve pure or near-pure functions whose correctness should hold across a wide range of inputs. The PBT library used is **jqwik** (Java property-based testing framework for JUnit 5).

---

### Property 1: Registration produces CUSTOMER role for any valid input

*For any* valid registration payload (unique email, non-empty password, non-empty name, non-empty phone), the system SHALL create a user with role CUSTOMER and return HTTP 201.

**Validates: Requirements 1.1**

---

### Property 2: Login JWT contains correct userId and role

*For any* registered user, logging in with that user's correct credentials SHALL return a JWT whose decoded claims contain the correct userId and the user's role.

**Validates: Requirements 1.3**

---

### Property 3: Wrong credentials always produce 401

*For any* registered user, submitting a login request with a password that differs from the registered password SHALL return HTTP 401.

**Validates: Requirements 1.4**

---

### Property 4: Passwords are never stored as plaintext

*For any* registration request with any password string, the value stored in the database SHALL NOT equal the plaintext password string, and SHALL be verifiable as a valid BCrypt hash of that plaintext password.

**Validates: Requirements 1.7**

---

### Property 5: Vehicle list contains only the requesting customer's vehicles

*For any* system state with multiple customers each having different vehicles, a GET request to /api/vehicles by any customer SHALL return only the vehicles owned by that specific customer and no vehicles owned by any other customer.

**Validates: Requirements 2.3**

---

### Property 6: Cross-customer vehicle modification is always rejected

*For any* two distinct customers where customer B owns a vehicle, an update or delete request from customer A targeting that vehicle SHALL return HTTP 403.

**Validates: Requirements 2.5**

---

### Property 7: Service booking creates PENDING request for all valid type-tier combinations

*For any* combination of ServiceType (OIL_CHANGE, BRAKE_SERVICE, ENGINE_REPAIR, AC_SERVICE) and ServicePackageTier (BASIC, STANDARD, PREMIUM) submitted with a valid vehicle and future date, the system SHALL create a ServiceRequest with status PENDING and the correct serviceType value.

**Validates: Requirements 3.1**

---

### Property 8: Factory registry maps every ServiceType to its correct concrete factory

*For any* ServiceType enum value, the ServiceFactoryRegistry SHALL return a non-null factory instance whose concrete class corresponds exactly to that ServiceType (OIL_CHANGE → OilChangeFactory, etc.).

**Validates: Requirements 3.3**

---

### Property 9: Service package products match the selected tier

*For any* ServicePackageTier, booking a service with that tier SHALL produce a ServiceRequest whose inspectionProduct and cleaningProduct fields exactly match the products defined for that tier (Basic → BasicInspection + BasicCleaning, Standard → StandardInspection + StandardCleaning, Premium → PremiumInspection + PremiumCleaning).

**Validates: Requirements 4.2, 4.3, 4.4**

---

### Property 10: Singleton getInstance always returns the same instance under concurrency

*For any* number of concurrent threads calling ApplicationConfigManager.getInstance() or DatabaseConnectionManager.getInstance(), all invocations SHALL return the exact same object reference (reference equality), with no duplicate instances created.

**Validates: Requirements 5.1, 5.2, 5.3, 5.4**

---

### Property 11: Chain of Responsibility routes to the correct handler for any cost

*For any* estimated cost value, the ApprovalChain SHALL route to exactly the handler whose threshold covers that cost: cost ≤ ₹5,000 → ServiceAdvisorHandler approves; ₹5,000 < cost ≤ ₹20,000 → SeniorMechanicHandler approves; cost > ₹20,000 → ServiceManagerHandler approves.

**Validates: Requirements 6.1, 6.2, 6.3, 6.4**

---

### Property 12: Status transitions are strictly enforced

*For any* service request in any given status, a transition attempt to a valid next status SHALL succeed (200), and a transition attempt to any other status SHALL fail with HTTP 400 and include the set of allowed next statuses in the response.

**Validates: Requirements 7.1, 7.2**

---

### Property 13: PaymentServiceProxy rejects any failing precondition without creating a Payment

*For any* payment request that violates at least one precondition (non-existent customer, non-existent service request, non-COMPLETED status, duplicate payment, or amount ≤ 0), the PaymentServiceProxy SHALL return an error response and NO Payment record SHALL be persisted.

**Validates: Requirements 8.2, 8.3, 8.4, 8.5, 8.6, 8.7**

---

### Property 14: Valid payment creates a persisted Payment record (round-trip)

*For any* service request that is in COMPLETED status with no prior payment, submitting a valid payment amount SHALL return HTTP 201 and the Payment record SHALL subsequently appear in the customer's payment history with the correct amount and serviceRequestId.

**Validates: Requirements 8.8, 10.1, 10.2**

---

### Property 15: Every status change produces an AuditLog record with correct fields

*For any* status change on any service request (from old status to new status), the system SHALL persist exactly one AuditLog record containing the serviceRequestId, the correct oldStatus, the correct newStatus, and a non-null timestamp.

**Validates: Requirements 9.6**

---

### Property 16: Notification list is always ordered by timestamp descending

*For any* customer with any number of notifications created at different timestamps, the notification list endpoint SHALL return those notifications ordered strictly by createdAt descending (newest first).

**Validates: Requirements 9.10**

---

### Property 17: Customers cannot access other customers' payments

*For any* two distinct customers where customer B has a payment, a request by customer A to access that specific payment by ID SHALL return HTTP 403.

**Validates: Requirements 10.3, 10.4**

---

### Property 18: Admin statistics are consistent with actual data

*For any* system state, the admin statistics response SHALL satisfy: totalCustomers equals the actual count of CUSTOMER-role users, totalRevenue equals the sum of all Payment amounts, and requestsByStatus counts match the actual distribution of ServiceRequest statuses.

**Validates: Requirements 11.5**

---

### Property 19: All error responses conform to the JSON envelope structure

*For any* exception or error condition triggered by any API request, the response body SHALL be a JSON object containing at minimum the fields `status` (integer), `message` (string), and `data` (any or null).

**Validates: Requirements 13.1, 13.5**

---

## Error Handling

### Status Code Mapping

| Scenario                                  | HTTP Status | Exception Class                       |
|-------------------------------------------|-------------|---------------------------------------|
| Resource not found                        | 404         | ResourceNotFoundException             |
| Duplicate email / license plate           | 409         | DuplicateResourceException            |
| Ownership violation                       | 403         | UnauthorizedAccessException           |
| Invalid status transition                 | 400         | InvalidStatusTransitionException      |
| Payment precondition failure              | 400/404/409 | PaymentValidationException            |
| Bean validation failure                   | 400         | MethodArgumentNotValidException       |
| Missing / invalid JWT                     | 401         | Spring Security AuthenticationException|
| Any other unhandled exception             | 500         | Exception                             |

### ServiceStatus Transition Table

```java
PENDING    → allowed next: [APPROVED, CANCELLED]
APPROVED   → allowed next: [IN_PROGRESS]
IN_PROGRESS→ allowed next: [COMPLETED]
COMPLETED  → allowed next: []   (terminal)
CANCELLED  → allowed next: []   (terminal)
```

`InvalidStatusTransitionException` carries the list of allowed next statuses for use in the 400 response body.

### Payment Proxy Error Cases

| Precondition fails         | Error                             |
|----------------------------|-----------------------------------|
| Customer not found         | ResourceNotFoundException (404)   |
| ServiceRequest not found   | ResourceNotFoundException (404)   |
| Status != COMPLETED        | PaymentValidationException (400)  |
| Payment already exists     | DuplicateResourceException (409)  |
| Amount ≤ 0                 | PaymentValidationException (400)  |

---

## Testing Strategy

### Dual Testing Approach

Both unit/example-based tests and property-based tests are used together for comprehensive coverage.

**Unit tests (JUnit 5 + Mockito):**
- Specific behavior examples and integration points
- Error conditions and edge cases (duplicate email, invalid ServiceType string, etc.)
- Controller layer with MockMvc (Spring Boot Test)
- Service layer with mocked repositories

**Property-based tests (jqwik):**
- All 19 correctness properties above
- Minimum 100 iterations per property (jqwik default: 1000)
- Each property test references its design property via comment tag

### Property Test Configuration

Each property-based test must include a comment tag in the format:
```java
// Feature: car-service-management, Property N: <property_text>
@Property(tries = 100)
void propertyN(...) { ... }
```

### Test Tagging Example

```java
// Feature: car-service-management, Property 11: Chain routes to correct handler for any cost
@Property(tries = 200)
void chainRoutesCorrectlyForAnyCost(@ForAll @BigDecimalRange(min="0.01", max="50000.00") BigDecimal cost) {
    ApprovalHandler chain = ApprovalChainBuilder.buildChain();
    ApprovalResult result = chain.handle(mockRequest(), cost);
    if (cost.compareTo(new BigDecimal("5000")) <= 0)
        assertThat(result.getApprovedBy()).isEqualTo("ServiceAdvisorHandler");
    else if (cost.compareTo(new BigDecimal("20000")) <= 0)
        assertThat(result.getApprovedBy()).isEqualTo("SeniorMechanicHandler");
    else
        assertThat(result.getApprovedBy()).isEqualTo("ServiceManagerHandler");
}
```

### Test Layers

| Layer              | Tool                  | Scope                                     |
|--------------------|-----------------------|-------------------------------------------|
| Unit               | JUnit 5 + Mockito     | Service logic, pattern classes, DTOs      |
| Property-based     | jqwik                 | All 19 correctness properties             |
| Integration (web)  | Spring Boot Test      | Controller + security filter chain        |
| Integration (data) | Testcontainers + MySQL| Repository queries, transaction behavior  |
| Smoke              | Spring Boot Test      | JWT filter, public/protected route access |
