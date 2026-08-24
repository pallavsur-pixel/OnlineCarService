# Requirements Document

## Introduction

A full-stack Car Service and Maintenance Management System built with Java 17, Spring Boot, Maven, MySQL, Spring Data JPA, and a plain HTML/CSS/JavaScript frontend communicating via REST APIs. The system serves three roles — Customer, Service Advisor, and Admin — and is designed as a Design Pattern Lab to demonstrate seven Gang-of-Four patterns (Singleton, Factory Method, Abstract Factory, Chain of Responsibility, Proxy, Bridge, Observer) meaningfully within the application's real business flows.

---

## Glossary

- **System**: The Car Service and Maintenance Management System as a whole.
- **Customer**: A registered end-user who owns vehicles and books car services.
- **ServiceAdvisor**: A staff member who reviews, approves or rejects, and updates service requests.
- **Admin**: A privileged staff member with read-only access to all entities and system statistics.
- **Vehicle**: A car owned by a Customer, identified by make, model, year, and license plate.
- **ServiceRequest**: A record of a Customer's booking for a specific ServiceType and ServicePackage on a Vehicle.
- **ServiceType**: One of four categories of automotive work — OilChange, BrakeService, EngineRepair, ACService.
- **ServicePackage**: A tier of bundled inspection and cleaning work — Basic, Standard, or Premium.
- **ServiceFactory**: The abstract factory base used to instantiate the concrete service object for a given ServiceType.
- **ServicePackageFactory**: The abstract factory base used to instantiate the inspection and cleaning products for a given ServicePackage tier.
- **ApprovalChain**: The Chain of Responsibility pipeline that routes a ServiceRequest to the appropriate handler based on estimated cost.
- **IPaymentService**: The interface shared by PaymentServiceProxy and RealPaymentService.
- **PaymentServiceProxy**: The Proxy implementation that validates preconditions before delegating to RealPaymentService.
- **RealPaymentService**: The concrete payment processor that records a Payment and marks it as completed.
- **Payment**: A record linking a ServiceRequest to an amount paid and a timestamp.
- **AbstractNotification**: The Bridge abstraction that composes a NotificationSender to deliver a notification message.
- **NotificationSender**: The Bridge implementor interface for delivering notifications (in-app or email).
- **Notification**: A persisted record of a message delivered to a Customer.
- **ServiceStatusNotification**: A concrete AbstractNotification triggered by ServiceRequest status changes.
- **PaymentNotification**: A concrete AbstractNotification triggered by a successful Payment.
- **Observer**: An entity that reacts to ServiceRequest status-change events.
- **AuditLog**: A persisted record of system events produced by AuditLogObserver.
- **JWT**: JSON Web Token used for stateless authentication.
- **DTO**: Data Transfer Object used to decouple API request/response shapes from internal entities.
- **GlobalExceptionHandler**: A Spring @ControllerAdvice component that maps exceptions to HTTP error responses.

---

## Requirements

### Requirement 1: User Registration and Authentication

**User Story:** As a Customer, I want to register and log in, so that I can access my personal dashboard and book services.

#### Acceptance Criteria

1. WHEN a registration request is received with a unique email, valid password, full name, and phone number, THE System SHALL create a User record with role CUSTOMER and return a 201 response.
2. IF a registration request is received with an email that already exists, THEN THE System SHALL return a 409 error response with a descriptive message.
3. WHEN a login request is received with valid credentials, THE System SHALL return a signed JWT containing the user's ID and role.
4. IF a login request is received with invalid credentials, THEN THE System SHALL return a 401 error response.
5. WHILE a JWT is valid and not expired, THE System SHALL grant access to role-protected endpoints.
6. IF a request to a protected endpoint is received without a valid JWT, THEN THE System SHALL return a 401 error response.
7. THE System SHALL store passwords as bcrypt hashes and SHALL NOT store plaintext passwords.

---

### Requirement 2: Vehicle Management

**User Story:** As a Customer, I want to add and manage my vehicles, so that I can select the correct vehicle when booking a service.

#### Acceptance Criteria

1. WHEN a Customer submits a vehicle creation request with make, model, year, and license plate, THE System SHALL persist a Vehicle record linked to that Customer and return a 201 response.
2. IF a vehicle creation request is received with a license plate that already exists for that Customer, THEN THE System SHALL return a 409 error response.
3. WHEN a Customer requests their vehicle list, THE System SHALL return only the vehicles owned by that Customer.
4. WHEN a Customer submits an update request for a vehicle they own, THE System SHALL update the vehicle record and return the updated data.
5. IF a Customer submits an update or delete request for a vehicle they do not own, THEN THE System SHALL return a 403 error response.
6. WHEN a Customer deletes a vehicle they own, THE System SHALL remove the Vehicle record and return a 200 response.

---

### Requirement 3: Service Booking via Factory Method Pattern

**User Story:** As a Customer, I want to book a car service by selecting a service type and package, so that the correct service object is created for my request.

#### Acceptance Criteria

1. WHEN a Customer submits a booking request with a ServiceType, ServicePackage tier, Vehicle ID, and scheduled date, THE System SHALL use the corresponding concrete ServiceFactory to instantiate the service object and persist a ServiceRequest with status PENDING.
2. THE ServiceFactory SHALL be an abstract class with a concrete subclass for each ServiceType: OilChangeFactory, BrakeServiceFactory, EngineRepairFactory, and ACServiceFactory.
3. THE System SHALL expose a static or registry-based lookup that maps a ServiceType enum value to its concrete ServiceFactory without requiring the caller to reference a concrete factory class directly.
4. IF a booking request references a Vehicle ID not owned by the requesting Customer, THEN THE System SHALL return a 403 error response.
5. IF a booking request references an invalid ServiceType or ServicePackage tier, THEN THE System SHALL return a 400 error response.
6. WHEN a ServiceRequest is persisted, THE System SHALL trigger the Observer pipeline defined in Requirement 9.

---

### Requirement 4: Service Package Creation via Abstract Factory Pattern

**User Story:** As a Customer, I want my chosen service package tier to automatically include the matching inspection and cleaning products, so that I receive a consistent set of bundled services.

#### Acceptance Criteria

1. THE ServicePackageFactory SHALL be an abstract class with three concrete subclasses: BasicServicePackageFactory, StandardServicePackageFactory, and PremiumServicePackageFactory.
2. WHEN the Basic tier is selected, THE BasicServicePackageFactory SHALL create a BasicInspection product and a BasicCleaning product.
3. WHEN the Standard tier is selected, THE StandardServicePackageFactory SHALL create a StandardInspection product and a StandardCleaning product.
4. WHEN the Premium tier is selected, THE PremiumServicePackageFactory SHALL create a PremiumInspection product and a PremiumCleaning product.
5. THE System SHALL associate the two products created by the ServicePackageFactory with the ServiceRequest at booking time.
6. IF an unrecognized ServicePackage tier is provided, THEN THE System SHALL return a 400 error response.

---

### Requirement 5: Singleton Configuration and Database Connection Manager

**User Story:** As a developer, I want globally shared configuration and database connection objects managed as Singletons, so that only one instance exists throughout the application lifecycle.

#### Acceptance Criteria

1. THE ApplicationConfigManager SHALL implement the Singleton pattern with an explicit static `getInstance()` method that returns the same instance on every call.
2. THE DatabaseConnectionManager SHALL implement the Singleton pattern with an explicit static `getInstance()` method that returns the same instance on every call.
3. WHEN `getInstance()` is called concurrently from multiple threads, THE ApplicationConfigManager SHALL return the same single instance without creating duplicate instances.
4. WHEN `getInstance()` is called concurrently from multiple threads, THE DatabaseConnectionManager SHALL return the same single instance without creating duplicate instances.
5. THE ApplicationConfigManager SHALL expose methods to read application-level configuration values loaded at startup.

---

### Requirement 6: Service Request Approval via Chain of Responsibility Pattern

**User Story:** As a Service Advisor, I want service requests routed to the correct approver based on estimated cost, so that authorization levels are respected.

#### Acceptance Criteria

1. WHEN a ServiceRequest approval is initiated, THE ApprovalChain SHALL pass the request through handlers in this order: ServiceAdvisorHandler → SeniorMechanicHandler → ServiceManagerHandler.
2. WHEN the estimated cost of a ServiceRequest is less than or equal to ₹5,000, THE ServiceAdvisorHandler SHALL approve the request and SHALL NOT pass it to the next handler.
3. WHEN the estimated cost of a ServiceRequest is greater than ₹5,000 and less than or equal to ₹20,000, THE SeniorMechanicHandler SHALL approve the request and SHALL NOT pass it to the next handler.
4. WHEN the estimated cost of a ServiceRequest is greater than ₹20,000, THE ServiceManagerHandler SHALL approve the request.
5. WHEN any handler approves a ServiceRequest, THE System SHALL update the ServiceRequest status to APPROVED.
6. IF a ServiceAdvisor submits a rejection decision for a ServiceRequest, THEN THE System SHALL update the ServiceRequest status to CANCELLED and SHALL NOT route the request through the ApprovalChain.
7. WHEN a ServiceRequest status changes to APPROVED or CANCELLED, THE System SHALL trigger the Observer pipeline defined in Requirement 9.

---

### Requirement 7: Service Status Management

**User Story:** As a Service Advisor, I want to update the status of a service request through its lifecycle, so that the Customer can track progress.

#### Acceptance Criteria

1. THE System SHALL enforce the following status transition sequence: PENDING → APPROVED → IN_PROGRESS → COMPLETED.
2. IF a ServiceAdvisor submits a status update that does not follow a valid transition, THEN THE System SHALL return a 400 error response with the allowed next statuses.
3. WHEN a ServiceAdvisor updates a ServiceRequest status to IN_PROGRESS or COMPLETED, THE System SHALL persist the new status and trigger the Observer pipeline defined in Requirement 9.
4. WHEN a ServiceRequest status transitions to COMPLETED, THE System SHALL trigger the PaymentTriggerObserver to notify the Customer that payment is due.
5. WHEN a ServiceAdvisor requests the list of service requests, THE System SHALL return all ServiceRequests with Customer name, Vehicle details, ServiceType, ServicePackage tier, estimated cost, and current status.

---

### Requirement 8: Payment Processing via Proxy Pattern

**User Story:** As a Customer, I want to pay for a completed service, so that the service record is marked as paid.

#### Acceptance Criteria

1. THE PaymentServiceProxy SHALL implement IPaymentService and wrap an instance of RealPaymentService.
2. WHEN a payment request is received, THE PaymentServiceProxy SHALL verify that the Customer referenced in the request exists before delegating to RealPaymentService.
3. WHEN a payment request is received, THE PaymentServiceProxy SHALL verify that the ServiceRequest referenced in the request exists before delegating to RealPaymentService.
4. WHEN a payment request is received, THE PaymentServiceProxy SHALL verify that the ServiceRequest status is COMPLETED before delegating to RealPaymentService.
5. WHEN a payment request is received, THE PaymentServiceProxy SHALL verify that no Payment record already exists for the ServiceRequest before delegating to RealPaymentService.
6. WHEN a payment request is received, THE PaymentServiceProxy SHALL verify that the submitted amount is greater than zero before delegating to RealPaymentService.
7. IF any precondition check in the PaymentServiceProxy fails, THEN THE PaymentServiceProxy SHALL return an appropriate error response without invoking RealPaymentService.
8. WHEN all precondition checks pass, THE PaymentServiceProxy SHALL delegate to RealPaymentService, which SHALL persist a Payment record and return a 201 response.
9. WHEN a Payment is successfully created, THE System SHALL trigger the Observer pipeline defined in Requirement 9.

---

### Requirement 9: Notifications via Bridge and Observer Patterns

**User Story:** As a Customer, I want to receive notifications when my service status changes or payment is processed, so that I stay informed without checking the dashboard manually.

#### Acceptance Criteria

1. THE ServiceRequest SHALL act as the Observer Subject and SHALL maintain a list of registered Observers.
2. THE System SHALL register three Observers on every ServiceRequest: CustomerNotificationObserver, PaymentTriggerObserver, and AuditLogObserver.
3. WHEN a ServiceRequest status changes, THE ServiceRequest SHALL notify all registered Observers by invoking their update method.
4. WHEN CustomerNotificationObserver is notified of a status change, THE CustomerNotificationObserver SHALL use a ServiceStatusNotification (AbstractNotification) to deliver the status change message to the Customer via both InAppNotificationSender and EmailNotificationSender.
5. WHEN PaymentTriggerObserver is notified that a ServiceRequest status has changed to COMPLETED, THE PaymentTriggerObserver SHALL use a PaymentNotification (AbstractNotification) to deliver a payment-due message to the Customer via InAppNotificationSender.
6. WHEN AuditLogObserver is notified of any status change, THE AuditLogObserver SHALL persist an AuditLog record containing the ServiceRequest ID, old status, new status, and timestamp.
7. THE AbstractNotification SHALL hold a reference to a NotificationSender implementor and SHALL delegate message delivery to that implementor.
8. THE InAppNotificationSender SHALL persist a Notification record for the target Customer in the database.
9. THE EmailNotificationSender SHALL log the email content at INFO level as a simulation of email delivery.
10. WHEN a Customer requests their notification list, THE System SHALL return all Notification records for that Customer ordered by timestamp descending.

---

### Requirement 10: Customer Payment History

**User Story:** As a Customer, I want to view my payment history, so that I can track what I have paid for.

#### Acceptance Criteria

1. WHEN a Customer requests their payment history, THE System SHALL return all Payment records associated with ServiceRequests owned by that Customer.
2. THE System SHALL include in each payment record: Payment ID, ServiceRequest ID, ServiceType, amount, and payment timestamp.
3. WHEN a Customer requests a specific Payment by ID, THE System SHALL return the payment only if it belongs to a ServiceRequest owned by that Customer.
4. IF a Customer requests a Payment that does not belong to them, THEN THE System SHALL return a 403 error response.

---

### Requirement 11: Admin Dashboard and Statistics

**User Story:** As an Admin, I want to view all customers, vehicles, service requests, and payments, as well as system statistics, so that I can monitor the health of the system.

#### Acceptance Criteria

1. WHEN an Admin requests the customer list, THE System SHALL return all User records with role CUSTOMER.
2. WHEN an Admin requests the vehicle list, THE System SHALL return all Vehicle records.
3. WHEN an Admin requests the service request list, THE System SHALL return all ServiceRequest records with associated Customer, Vehicle, and Payment data.
4. WHEN an Admin requests the payment list, THE System SHALL return all Payment records.
5. WHEN an Admin requests system statistics, THE System SHALL return: total number of customers, total number of service requests, count of service requests per status, total revenue from completed payments, and count of vehicles per ServiceType.
6. IF a non-Admin user attempts to access any Admin endpoint, THEN THE System SHALL return a 403 error response.

---

### Requirement 12: Frontend Role-Based Dashboards

**User Story:** As any user, I want a dedicated web dashboard for my role, so that I see only the actions and data relevant to me.

#### Acceptance Criteria

1. THE System SHALL provide a customer-dashboard HTML page that allows Customers to manage vehicles, book services, track service status, view notifications, make payments, and view payment history via fetch() REST API calls.
2. THE System SHALL provide an advisor-dashboard HTML page that allows Service Advisors to view service requests, approve or reject requests, and update service statuses via fetch() REST API calls.
3. THE System SHALL provide an admin-dashboard HTML page that allows Admins to view customers, vehicles, service requests, payments, and statistics via fetch() REST API calls.
4. WHEN a user logs in, THE System SHALL redirect the browser to the dashboard page corresponding to the user's role.
5. IF a user attempts to load a dashboard page for a role they do not hold, THEN THE System SHALL redirect the browser to the login page.
6. THE System SHALL expose all data needed by the frontend exclusively through REST API endpoints that return JSON.

---

### Requirement 13: Exception Handling and API Consistency

**User Story:** As a developer integrating the REST API, I want consistent error responses across all endpoints, so that I can handle errors uniformly on the frontend.

#### Acceptance Criteria

1. THE GlobalExceptionHandler SHALL intercept all unhandled exceptions and return a JSON error response containing an HTTP status code, error type, descriptive message, and request timestamp.
2. WHEN a resource is not found, THE GlobalExceptionHandler SHALL return a 404 response.
3. WHEN a validation constraint is violated on a request body, THE GlobalExceptionHandler SHALL return a 400 response listing all violated constraints.
4. WHEN an unauthorized access attempt is detected, THE GlobalExceptionHandler SHALL return a 403 response.
5. THE System SHALL return all API responses — both success and error — as JSON with a consistent envelope structure containing at least a `status`, `message`, and `data` field.
