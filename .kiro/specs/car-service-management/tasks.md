# Implementation Plan: Car Service and Maintenance Management System

## Overview

Incremental implementation in Java 17 / Spring Boot / Maven / MySQL. Each task builds on the previous — foundation first (project setup, enums, entities), then patterns, then services/controllers, then frontend, then tests and seed data.

## Tasks

- [ ] 1. Project setup — Maven, configuration, and application entry point
  - Create Maven `pom.xml` with dependencies: spring-boot-starter-web, spring-boot-starter-data-jpa, spring-boot-starter-security, mysql-connector-j, jjwt-api/impl/jackson, spring-boot-starter-validation, lombok, jqwik, junit-jupiter, mockito-core, spring-boot-test
  - Create `src/main/java/com/carservice/CarServiceApplication.java` with `@SpringBootApplication`
  - Create `src/main/resources/application.properties` with MySQL datasource url/username/password, `spring.jpa.hibernate.ddl-auto=update`, `spring.jpa.show-sql=true`, JWT secret and expiry properties
  - _Requirements: all (foundational)_

- [ ] 2. Enums
  - [ ] 2.1 Create `enums/Role.java` — CUSTOMER, SERVICE_ADVISOR, ADMIN
  - [ ] 2.2 Create `enums/ServiceType.java` — OIL_CHANGE, BRAKE_SERVICE, ENGINE_REPAIR, AC_SERVICE
  - [ ] 2.3 Create `enums/ServicePackageTier.java` — BASIC, STANDARD, PREMIUM
  - [ ] 2.4 Create `enums/ServiceStatus.java` — PENDING, APPROVED, IN_PROGRESS, COMPLETED, CANCELLED; add `getAllowedNext()` method returning the valid next statuses per state
  - _Requirements: 3.1, 3.2, 4.1, 6.1, 7.1_

- [ ] 3. Singleton pattern
  - [ ] 3.1 Create `patterns/singleton/ApplicationConfigManager.java` — volatile static instance, double-checked locking `getInstance()`, `loadConfig(Environment)`, `getValue(key)`
  - [ ] 3.2 Create `patterns/singleton/DatabaseConnectionManager.java` — same DCL pattern, exposes `getDataSourceUrl()`
  - [ ]* 3.3 Write property test for Singleton concurrency (Property 10)
    - **Property 10: Singleton getInstance always returns the same instance under concurrency**
    - **Validates: Requirements 5.1, 5.2, 5.3, 5.4**
  - _Requirements: 5.1–5.5_

- [ ] 4. JPA Entities
  - [ ] 4.1 Create `model/User.java` — id, email (unique), passwordHash, fullName, phone, Role, createdAt; `@OneToMany` vehicles
  - [ ] 4.2 Create `model/Vehicle.java` — id, customer (FK), make, model, year, licensePlate, createdAt; unique constraint (customer_id, license_plate)
  - [ ] 4.3 Create `model/ServiceRequest.java` — id, customer, vehicle, ServiceType, ServicePackageTier, inspectionProduct, cleaningProduct, estimatedCost, ServiceStatus (default PENDING), scheduledDate, createdAt, updatedAt
  - [ ] 4.4 Create `model/Payment.java` — id, serviceRequest (OneToOne unique), customer, amount, paidAt
  - [ ] 4.5 Create `model/Notification.java` — id, customer, message, type, createdAt
  - [ ] 4.6 Create `model/AuditLog.java` — id, serviceRequest, oldStatus, newStatus, timestamp
  - _Requirements: 2.1, 3.1, 8.8, 9.6, 9.8_

- [ ] 5. Repositories
  - [ ] 5.1 Create `repository/UserRepository.java` extending `JpaRepository<User, Long>`; add `findByEmail`, `findByRole`
  - [ ] 5.2 Create `repository/VehicleRepository.java`; add `findByCustomerId`, `findByCustomerIdAndLicensePlate`
  - [ ] 5.3 Create `repository/ServiceRequestRepository.java`; add `findByCustomerId`, `findAllByOrderByCreatedAtDesc`, `countByStatus`
  - [ ] 5.4 Create `repository/PaymentRepository.java`; add `findByCustomerId`, `findByServiceRequestId`, `existsByServiceRequestId`, `sumAmount`
  - [ ] 5.5 Create `repository/NotificationRepository.java`; add `findByCustomerIdOrderByCreatedAtDesc`
  - [ ] 5.6 Create `repository/AuditLogRepository.java`; add `findByServiceRequestId`
  - _Requirements: 2.3, 9.10, 10.1, 11.1–11.5_

- [ ] 6. Factory Method pattern
  - [ ] 6.1 Create `patterns/factory/CarService.java` — interface with `execute()` and `getServiceName()`
  - [ ] 6.2 Create four concrete service classes: `OilChangeService`, `BrakeService`, `EngineRepairService`, `ACService` — each implements `CarService`
  - [ ] 6.3 Create `patterns/factory/ServiceFactory.java` — abstract class with abstract `createService(): CarService` and abstract `getServiceType(): ServiceType`
  - [ ] 6.4 Create four concrete factories: `OilChangeFactory`, `BrakeServiceFactory`, `EngineRepairFactory`, `ACServiceFactory` — each extends `ServiceFactory`
  - [ ] 6.5 Create `patterns/factory/ServiceFactoryRegistry.java` — `Map<ServiceType, ServiceFactory>` populated in constructor; `getFactory(ServiceType)` returns the matching factory
  - [ ]* 6.6 Write property test for Factory registry (Property 8)
    - **Property 8: Factory registry maps every ServiceType to its correct concrete factory**
    - **Validates: Requirements 3.3**
  - _Requirements: 3.2, 3.3_

- [ ] 7. Abstract Factory pattern
  - [ ] 7.1 Create `patterns/abstractfactory/InspectionProduct.java` (interface: `getName()`, `perform()`) and `patterns/abstractfactory/CleaningProduct.java` (interface: same)
  - [ ] 7.2 Create six product classes: `BasicInspection`, `StandardInspection`, `PremiumInspection`, `BasicCleaning`, `StandardCleaning`, `PremiumCleaning` — each implements its product interface
  - [ ] 7.3 Create `patterns/abstractfactory/ServicePackageBundle.java` — holds `InspectionProduct` + `CleaningProduct`, exposes `getInspectionName()` and `getCleaningName()`
  - [ ] 7.4 Create `patterns/abstractfactory/ServicePackageFactory.java` — abstract class with abstract `createInspection()` and `createCleaning()`; concrete `getProductNames()` returns a `ServicePackageBundle`
  - [ ] 7.5 Create `BasicServicePackageFactory`, `StandardServicePackageFactory`, `PremiumServicePackageFactory` extending `ServicePackageFactory`
  - [ ]* 7.6 Write property test for Abstract Factory products (Property 9)
    - **Property 9: Service package products match the selected tier**
    - **Validates: Requirements 4.2, 4.3, 4.4**
  - _Requirements: 4.1–4.6_

- [ ] 8. Chain of Responsibility pattern
  - [ ] 8.1 Create `patterns/chain/ApprovalResult.java` — value object with `approvedBy` (String) and `approved` (boolean)
  - [ ] 8.2 Create `patterns/chain/ApprovalHandler.java` — abstract class with `nextHandler`, `setNext(handler)`, and abstract `handle(ServiceRequest, BigDecimal): ApprovalResult`
  - [ ] 8.3 Create `ServiceAdvisorHandler` — approves if cost ≤ 5000, else delegates to next
  - [ ] 8.4 Create `SeniorMechanicHandler` — approves if cost ≤ 20000, else delegates to next
  - [ ] 8.5 Create `ServiceManagerHandler` — always approves (terminal handler)
  - [ ] 8.6 Create `patterns/chain/ApprovalChainBuilder.java` — assembles `ServiceAdvisorHandler → SeniorMechanicHandler → ServiceManagerHandler`
  - [ ]* 8.7 Write property test for Chain of Responsibility routing (Property 11)
    - **Property 11: Chain routes to the correct handler for any cost**
    - **Validates: Requirements 6.1, 6.2, 6.3, 6.4**
  - _Requirements: 6.1–6.5_

- [ ] 9. Proxy pattern
  - [ ] 9.1 Create `patterns/proxy/IPaymentService.java` — interface with `processPayment(customerId, serviceRequestId, amount): PaymentResponse`
  - [ ] 9.2 Create `patterns/proxy/RealPaymentService.java` — implements `IPaymentService`; persists `Payment` record, returns `PaymentResponse`
  - [ ] 9.3 Create `patterns/proxy/PaymentServiceProxy.java` — implements `IPaymentService`; runs five precondition checks (customer exists, service request exists, status == COMPLETED, no duplicate payment, amount > 0), then delegates to `RealPaymentService`; throws appropriate exceptions on failure
  - [ ]* 9.4 Write property test for PaymentServiceProxy precondition rejection (Property 13)
    - **Property 13: Proxy rejects any failing precondition without creating a Payment**
    - **Validates: Requirements 8.2, 8.3, 8.4, 8.5, 8.6, 8.7**
  - _Requirements: 8.1–8.9_

- [ ] 10. Bridge pattern
  - [ ] 10.1 Create `patterns/bridge/NotificationSender.java` — interface with `send(customerId: Long, message: String)`
  - [ ] 10.2 Create `patterns/bridge/InAppNotificationSender.java` — persists a `Notification` record via `NotificationRepository`
  - [ ] 10.3 Create `patterns/bridge/EmailNotificationSender.java` — logs message at INFO level (simulated email)
  - [ ] 10.4 Create `patterns/bridge/AbstractNotification.java` — abstract class holding a `NotificationSender`; abstract `notify(customerId, context)`
  - [ ] 10.5 Create `patterns/bridge/ServiceStatusNotification.java` — formats status-change message and calls `sender.send()`
  - [ ] 10.6 Create `patterns/bridge/PaymentNotification.java` — formats payment-due message and calls `sender.send()`
  - _Requirements: 9.4, 9.5, 9.7, 9.8, 9.9_

- [ ] 11. Observer pattern
  - [ ] 11.1 Create `patterns/observer/ServiceRequestEvent.java` — value object with `serviceRequest`, `oldStatus`, `newStatus`
  - [ ] 11.2 Create `patterns/observer/ServiceRequestObserver.java` — interface with `update(ServiceRequestEvent)`
  - [ ] 11.3 Create `patterns/observer/ServiceRequestSubject.java` — interface with `registerObserver(o)` and `notifyObservers(event)`
  - [ ] 11.4 Create `patterns/observer/CustomerNotificationObserver.java` — on update, sends via `ServiceStatusNotification` using both `InAppNotificationSender` and `EmailNotificationSender`
  - [ ] 11.5 Create `patterns/observer/PaymentTriggerObserver.java` — on update, if `newStatus == COMPLETED`, sends via `PaymentNotification` using `InAppNotificationSender`
  - [ ] 11.6 Create `patterns/observer/AuditLogObserver.java` — on update, persists `AuditLog` record with correct old/new status and timestamp
  - [ ]* 11.7 Write property test for AuditLog on every status change (Property 15)
    - **Property 15: Every status change produces an AuditLog record with correct fields**
    - **Validates: Requirements 9.6**
  - _Requirements: 9.1–9.9_

- [ ] 12. Custom exceptions and GlobalExceptionHandler
  - [ ] 12.1 Create exception classes in `exception/`: `ResourceNotFoundException`, `DuplicateResourceException`, `UnauthorizedAccessException`, `InvalidStatusTransitionException` (carries list of allowed next statuses), `PaymentValidationException`
  - [ ] 12.2 Create `exception/GlobalExceptionHandler.java` (`@ControllerAdvice`) — handle each exception and map to correct HTTP status; return `ApiResponse` envelope with `status`, `message`, `data`, and `timestamp`; include `MethodArgumentNotValidException` handler listing all field errors; fallback `Exception` handler for 500
  - [ ]* 12.3 Write property test for error response envelope structure (Property 19)
    - **Property 19: All error responses conform to the JSON envelope structure**
    - **Validates: Requirements 13.1, 13.5**
  - _Requirements: 13.1–13.5_

- [ ] 13. DTOs
  - [ ] 13.1 Create request DTOs in `dto/request/`: `RegisterRequest` (`@NotBlank`, `@Email`, `@Size(min=8)` on password), `LoginRequest`, `VehicleRequest` (`@NotBlank`, `@Min(1900)` on year), `BookingRequest` (`@NotNull`, `@Future` on scheduledDate), `ApprovalRequest` (`@DecimalMin("0.01")`), `StatusUpdateRequest` (`@NotNull`), `PaymentRequest` (`@NotNull`, `@DecimalMin("0.01")`)
  - [ ] 13.2 Create response DTOs in `dto/response/`: `ApiResponse<T>` (status, message, data), `AuthResponse` (token, role), `UserResponse`, `VehicleResponse`, `ServiceRequestResponse` (includes customerName, vehicle, inspectionProduct, cleaningProduct, estimatedCost, status), `PaymentResponse` (includes serviceType), `NotificationResponse`, `AdminStatsResponse`
  - _Requirements: 1.1, 2.1, 3.1, 8.8, 11.5, 13.5_

- [ ] 14. Security and JWT
  - [ ] 14.1 Create `config/JwtTokenProvider.java` — `generateToken(userId, role)` signs with HMAC-SHA256 using secret from properties (24 h expiry); `validateToken(token)` returns boolean; `extractUserId` and `extractRole` helpers
  - [ ] 14.2 Create `config/JwtAuthenticationFilter.java` (`OncePerRequestFilter`) — extracts Bearer token from `Authorization` header, validates, sets `SecurityContextHolder`; skips `/api/auth/**` and static HTML resources
  - [ ] 14.3 Create `config/SecurityConfig.java` (`@Configuration`, `@EnableWebSecurity`) — disable CSRF, stateless session, permit `/api/auth/**` and static resources, require auth on all other paths; register `JwtAuthenticationFilter` before `UsernamePasswordAuthenticationFilter`; expose `BCryptPasswordEncoder` bean; configure `AuthenticationManager`
  - _Requirements: 1.3, 1.5, 1.6, 1.7_

- [ ] 15. Auth service and controller
  - [ ] 15.1 Create `service/AuthService.java` — `register(RegisterRequest)`: check duplicate email (throw `DuplicateResourceException` on conflict), bcrypt password, save `User` with role CUSTOMER, return `UserResponse`; `login(LoginRequest)`: load user, verify bcrypt, generate JWT, return `AuthResponse`
  - [ ] 15.2 Create `controller/AuthController.java` — `POST /api/auth/register` (201), `POST /api/auth/login` (200); wrap responses in `ApiResponse`
  - [ ]* 15.3 Write property tests for registration and login (Properties 1, 2, 3, 4)
    - **Property 1: Registration produces CUSTOMER role for any valid input**
    - **Property 2: Login JWT contains correct userId and role**
    - **Property 3: Wrong credentials always produce 401**
    - **Property 4: Passwords are never stored as plaintext**
    - **Validates: Requirements 1.1, 1.3, 1.4, 1.7**
  - _Requirements: 1.1–1.7_

- [ ] 16. Vehicle service and controller
  - [ ] 16.1 Create `service/VehicleService.java` — `createVehicle`: check duplicate plate for customer (throw `DuplicateResourceException`), save, return `VehicleResponse`; `getMyVehicles`: filter by customerId; `updateVehicle`: ownership check (throw `UnauthorizedAccessException`), update fields; `deleteVehicle`: ownership check, delete
  - [ ] 16.2 Create `controller/VehicleController.java` — `POST /api/vehicles` (201), `GET /api/vehicles`, `PUT /api/vehicles/{id}`, `DELETE /api/vehicles/{id}`; all `@PreAuthorize("hasRole('CUSTOMER')")`
  - [ ]* 16.3 Write property tests for vehicle isolation and ownership (Properties 5, 6)
    - **Property 5: Vehicle list contains only the requesting customer's vehicles**
    - **Property 6: Cross-customer vehicle modification is always rejected**
    - **Validates: Requirements 2.3, 2.5**
  - _Requirements: 2.1–2.6_

- [ ] 17. Checkpoint — Ensure foundation compiles and all tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 18. Service booking service and controller (Factory Method + Abstract Factory + Observer)
  - [ ] 18.1 Create `service/ServiceBookingService.java`:
    - Inject `ServiceFactoryRegistry`, all three `ServicePackageFactory` implementations, and the three observer beans
    - `book(BookingRequest, customerId)`: validate vehicle ownership (`UnauthorizedAccessException` if not owned), validate `ServiceType` / `ServicePackageTier` enums, call `ServiceFactoryRegistry.getFactory(type).createService()`, resolve `ServicePackageFactory` by tier and call `getProductNames()`, build and persist `ServiceRequest` (status PENDING), fire Observer pipeline with all three observers
  - [ ] 18.2 Create `controller/ServiceRequestController.java` — `POST /api/service-requests` (201, CUSTOMER); `GET /api/service-requests/my` (CUSTOMER); `GET /api/service-requests` (SERVICE_ADVISOR); `GET /api/service-requests/{id}` (any auth); wrap responses in `ApiResponse`
  - [ ]* 18.3 Write property tests for booking (Properties 7, 9)
    - **Property 7: Service booking creates PENDING request for all valid type-tier combinations**
    - **Property 9: Service package products match the selected tier**
    - **Validates: Requirements 3.1, 4.2, 4.3, 4.4**
  - _Requirements: 3.1–3.6, 4.1–4.6, 9.1–9.3_

- [ ] 19. Approval service and controller (Chain of Responsibility + Observer)
  - [ ] 19.1 Create `service/ApprovalService.java`:
    - `approve(requestId, estimatedCost, advisorId)`: load `ServiceRequest`, assert status PENDING, set estimatedCost, run `ApprovalChainBuilder.buildChain().handle(sr, cost)`, persist APPROVED status, fire Observer pipeline; include `approvedBy` in response
    - `reject(requestId, advisorId)`: set status CANCELLED, persist, fire Observer pipeline
  - [ ] 19.2 Wire approval and reject endpoints into `ServiceRequestController`: `POST /api/service-requests/{id}/approve` (SERVICE_ADVISOR), `POST /api/service-requests/{id}/reject` (SERVICE_ADVISOR)
  - _Requirements: 6.1–6.7_

- [ ] 20. Status update service (Observer)
  - [ ] 20.1 Create `service/StatusUpdateService.java`:
    - `updateStatus(requestId, newStatus, advisorId)`: load `ServiceRequest`, call `ServiceStatus.getAllowedNext(current)`, throw `InvalidStatusTransitionException` if `newStatus` not in allowed set, persist new status, fire Observer pipeline with old/new status event
  - [ ] 20.2 Wire into `ServiceRequestController`: `PUT /api/service-requests/{id}/status` (SERVICE_ADVISOR); on `InvalidStatusTransitionException` return 400 with `allowedNext` in response data
  - [ ]* 20.3 Write property test for status transition enforcement (Property 12)
    - **Property 12: Status transitions are strictly enforced**
    - **Validates: Requirements 7.1, 7.2**
  - _Requirements: 7.1–7.5_

- [ ] 21. Payment service and controller (Proxy + Observer)
  - [ ] 21.1 Create `service/PaymentService.java` — inject `PaymentServiceProxy`; `processPayment(PaymentRequest, customerId)` delegates to `PaymentServiceProxy.processPayment(...)`, then fires Observer pipeline for payment event
  - [ ] 21.2 Create `controller/PaymentController.java` — `POST /api/payments` (201, CUSTOMER), `GET /api/payments/my` (CUSTOMER), `GET /api/payments/{id}` (CUSTOMER with ownership check)
  - [ ]* 21.3 Write property tests for payment (Properties 13, 14, 17)
    - **Property 13: PaymentServiceProxy rejects any failing precondition without creating a Payment**
    - **Property 14: Valid payment creates a persisted Payment record (round-trip)**
    - **Property 17: Customers cannot access other customers' payments**
    - **Validates: Requirements 8.2–8.9, 10.1–10.4**
  - _Requirements: 8.1–8.9, 10.1–10.4_

- [ ] 22. Notification service and controller
  - [ ] 22.1 Create `service/NotificationService.java` — `getMyNotifications(customerId)`: query `NotificationRepository.findByCustomerIdOrderByCreatedAtDesc`, return list of `NotificationResponse`
  - [ ] 22.2 Create `controller/NotificationController.java` — `GET /api/notifications/my` (CUSTOMER); wrap in `ApiResponse`
  - [ ]* 22.3 Write property test for notification ordering (Property 16)
    - **Property 16: Notification list is always ordered by timestamp descending**
    - **Validates: Requirements 9.10**
  - _Requirements: 9.10_

- [ ] 23. Admin service and controller
  - [ ] 23.1 Create `service/AdminService.java`:
    - `getAllCustomers()`: `UserRepository.findByRole(CUSTOMER)` → list of `UserResponse`
    - `getAllVehicles()`: all vehicles → list of `VehicleResponse`
    - `getAllServiceRequests()`: all requests with customer + vehicle + payment joins → list of `ServiceRequestResponse`
    - `getAllPayments()`: all payments → list of `PaymentResponse`
    - `getStats()`: compute totalCustomers, totalRevenue (`SUM(payments.amount)`), requestsByStatus (count per status), vehiclesByServiceType → `AdminStatsResponse`
  - [ ] 23.2 Create `controller/AdminController.java` — `GET /api/admin/customers`, `/api/admin/vehicles`, `/api/admin/service-requests`, `/api/admin/payments`, `/api/admin/stats`; all `@PreAuthorize("hasRole('ADMIN')")`
  - [ ]* 23.3 Write property test for admin stats consistency (Property 18)
    - **Property 18: Admin statistics are consistent with actual data**
    - **Validates: Requirements 11.5**
  - _Requirements: 11.1–11.6_

- [ ] 24. Checkpoint — Ensure all backend tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 25. Frontend — login.html and register.html
  - [ ] 25.1 Create `src/main/resources/static/login.html` — email + password form; `fetch('POST /api/auth/login')`, store `token` and `role` in `localStorage`, redirect based on role (CUSTOMER → customer-dashboard.html, SERVICE_ADVISOR → advisor-dashboard.html, ADMIN → admin-dashboard.html); show error message on 401
  - [ ] 25.2 Create `src/main/resources/static/register.html` — email, password, fullName, phone form; `fetch('POST /api/auth/register')`, redirect to `login.html` on 201; show error on 409
  - _Requirements: 12.4, 12.5_

- [ ] 26. Frontend — customer-dashboard.html
  - Create `src/main/resources/static/customer-dashboard.html` with five nav sections:
    - My Vehicles: fetch all vehicles, render table; add vehicle form (POST), edit/delete buttons
    - Book Service: dropdowns for ServiceType, ServicePackageTier, vehicle selector, date picker → POST /api/service-requests
    - My Requests: fetch GET /api/service-requests/my, render status badges; Pay button for COMPLETED requests without payment → POST /api/payments
    - Notifications: fetch GET /api/notifications/my, render newest-first list
    - Payment History: fetch GET /api/payments/my, render table
  - On 401 response, redirect to login.html
  - _Requirements: 12.1, 12.5, 12.6_

- [ ] 27. Frontend — advisor-dashboard.html
  - Create `src/main/resources/static/advisor-dashboard.html` with sections:
    - All Service Requests: fetch GET /api/service-requests, render table with customer, vehicle, type, package, estimated cost, status
    - Approve: input field for estimatedCost → POST /api/service-requests/{id}/approve
    - Reject: POST /api/service-requests/{id}/reject
    - Update Status: dropdown (IN_PROGRESS, COMPLETED) → PUT /api/service-requests/{id}/status
  - On 401 response, redirect to login.html
  - _Requirements: 12.2, 12.5_

- [ ] 28. Frontend — admin-dashboard.html
  - Create `src/main/resources/static/admin-dashboard.html` with sections:
    - Customers: GET /api/admin/customers table
    - Vehicles: GET /api/admin/vehicles table
    - Service Requests: GET /api/admin/service-requests table
    - Payments: GET /api/admin/payments table
    - Statistics: GET /api/admin/stats, render totals, status distribution table, revenue
  - On 401 response, redirect to login.html
  - _Requirements: 12.3, 12.5_

- [ ] 29. CSS styling
  - Create `src/main/resources/static/style.css` — shared stylesheet for login, register, and all three dashboards; cover layout (nav sidebar or top nav), table styles, form styles, status badge colors (PENDING=orange, APPROVED=blue, IN_PROGRESS=yellow, COMPLETED=green, CANCELLED=red), responsive basic layout
  - Link stylesheet in all HTML pages
  - _Requirements: 12.1–12.3_

- [ ] 30. JavaScript for each dashboard
  - Ensure each dashboard's `<script>` block (or linked `.js` file) includes: JWT header injection helper (`getAuthHeaders()`), role guard on page load (read role from localStorage, redirect to login.html if missing or wrong role), section toggling for nav links
  - _Requirements: 12.4, 12.5_

- [ ] 31. Integration testing and verification
  - [ ] 31.1 Write Spring Boot integration test (`@SpringBootTest`) for JWT filter: verify protected endpoints return 401 without token, return 200/201 with valid token
  - [ ]* 31.2 Write MockMvc controller tests for `AuthController`, `VehicleController`, `ServiceRequestController`, `PaymentController` — cover happy path and main error cases
  - [ ]* 31.3 Write unit tests (JUnit 5 + Mockito) for `ServiceBookingService`, `ApprovalService`, `StatusUpdateService`, `PaymentService` — mock repositories, verify pattern class invocations
  - [ ]* 31.4 Write unit tests for `ApprovalChainBuilder` and all three `ApprovalHandler` subclasses covering boundary values (5000, 5001, 20000, 20001)
  - _Requirements: 6.1–6.4, 7.1–7.2, 13.1–13.5_

- [ ] 32. Seed data and demo setup
  - Create `src/main/resources/data.sql` (loaded by Spring Boot if `spring.sql.init.mode=always`) with INSERT statements for:
    - One ADMIN user (password bcrypt hash)
    - One SERVICE_ADVISOR user
    - Two CUSTOMER users, each with at least one vehicle
    - Sample service requests in various statuses (PENDING, APPROVED, IN_PROGRESS, COMPLETED)
    - Sample payments for COMPLETED requests
    - Sample notifications and audit logs
  - _Requirements: all roles — demo purposes_

- [ ] 33. Final checkpoint — Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for a faster MVP
- Each task references specific requirements for traceability
- Property tests use jqwik; unit/integration tests use JUnit 5 + Mockito + Spring Boot Test
- Observer pipeline is fired from `ServiceBookingService`, `ApprovalService`, `StatusUpdateService`, and `PaymentService` — always pass all three observer beans
- The `ServicePackageFactory` resolution (tier → factory) can use a simple switch/map in `ServiceBookingService` or a dedicated resolver class
- Singletons are exposed as Spring `@Bean` (via a `@Configuration` class) so they can be injected, while still implementing the classic `getInstance()` contract
- All HTML pages use `localStorage` for JWT; on any 401 response, JavaScript redirects to `login.html`
