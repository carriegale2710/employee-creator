# Employee Creator - Change Log

## 04/11/2026

### Backend - MySQL for Local Development

- Moved `main` back to MySQL for local development: `mysql-connector-j` driver, datasource URL (default port 3306) and `MySQLDialect`.
- PostgreSQL now lives only on the `render-deploy` branch, which keeps its own driver, datasource config and `render.yaml`. Removed `render.yaml` from `main`.
- Updated README setup steps and the sequence diagram. Setup now uses `employee/application-secrets.properties`, the file Spring imports, instead of `employee/.env`, which Spring does not load.
- Corrected the archived AWS database in the README to MySQL.

### Backend - Render Keep-Alive Monitor

- Render free-tier web services spin down after 15 minutes without inbound traffic, causing slow cold starts on the demo API.
- Added an UptimeRobot HTTP(s) monitor (5 minute interval) that hits `GET /healthcheck` (`HealthCheckController`) to keep the service awake. The endpoint does not touch the database.
- Chose UptimeRobot over a GitHub Actions cron because scheduled workflows are delayed or dropped under load and are disabled after 60 days of repo inactivity. UptimeRobot also emails on downtime.
- No code changes. Paid Render instances (Starter) never spin down if the monitor is no longer wanted.

---

## 03/09/2026

### Backend - PostgreSQL Demo Deployment

- Due to limited budget (AWS no longer free tier), the demo deployment is migrating from AWS to Render + Neon (offers Free Tier). Saves more than $22/month.
- Replaced the MySQL runtime driver and datasource configuration with PostgreSQL settings for the demo deployment.
- Updated setup and deployment documentation accordingly.
- Outdated AWS files left in ./github/workflows/ as archives only.

---

## 03/08/2026

### Backend - Domain Migration & Deploy Fix

- **Custom Domain:** Migrated backend from Elastic IP/path-based routing to a dedicated subdomain (`api.employeecreator.site`) with its own Nginx server block and Let's Encrypt certificate
- **CORS:** Updated allowed origins to match the new frontend domain
- **CI/CD Fix:** Rewrote outdated `spring-ec2-deploy.yml` to new production setup:
  - EC2 SSH user (`ec2-user`(linux) → `ubuntu`)
  - Raw `nohup` process -> managed systemd service
  - MySQLdb creds no longer passed inline (reads from `.env` file).

**Impact:** Backend is now reachable on a stable branded subdomain with HTTPS, and deploys reliably restart the actual production process instead of spawning an untracked one.

### Frontend - Custom Domain Migration for Live Demo

- **Custom Domain:** Migrated frontend from EC2-hosted domain to dedicated custom domain (`employeecreator.site`) served via CloudFront
- **HTTPS:** Issued and attached new ACM certificate for the new domain
- **CI/CD:** Updated S3 deploy step to sync the full `dist/` folder on commit. It was syncing only `dist/assets/`, which would silently skip files like `favicon.ico`, `manifest.json`.

**Impact:** Frontend is now served from its own branded domain with working HTTPS and reliable client-side routing on all routes.

---

## 05/08/2025

### Backend - Entity Refactoring

- **Code Quality:** Improved readability of Employee entity class methods and business logic
- **Architecture:** Enhanced domain model encapsulation and method naming consistency
- **Documentation:** Updated README files and Changelogs during for code review purposes.

---

## 04/08/2025

### Backend - Minor Hotfix + Stakeholder Feedback

#### Bug Fixes + Error handling

- Resolved phone regex validations (CreateEmployeeDTO and UpdateEmployeeDTO)
- Included format edgecases for phone + name fields (punctuation)
- improved error handling & logging messages from backend
  **Impact:** More robust input validation and better developer onboarding + debugging experience.

#### Stakeholder Feedback - Code Review

Presented full project showcase to team leaders for feedback.

**Positive Feedback:**

- Dynamic business logic for Employee status calculation proves highly useful for HR workflows
- Comprehensive documentation, particularly ERD and API sequence diagrams, greatly assists developer onboarding

**Improvement Recommendations:**

_User Experience Enhancements:_

- Remove unnecessary ID number displays for employees/contracts in frontend interfaces - prioritize names for better UX
- Display employee ID and name information directly on Contract form to reduce cognitive load for users
- Remove employee ID as required field in ContractDTO since forms pre-populate this data (reduces human error risk)

_Performance Optimization Considerations:_

- **Challenge:** Private virtual methods (like `getEmployeeStatus()`) from Employee entity may impact loading performance with larger databases
- **Potential Solutions:**
  1. Relocate business logic methods like `getEmployeeStatus()` to service layers for improved separation of concerns
  2. Implement eager loading using JOIN SQL queries for related data
  3. Apply selective data fetching ie. only loading what's needed. Load contracts **only** when viewing **_individual employees_**, not in employee list views (optimize for 1 vs 50+ record scenarios) **(simplest)**
  4. Introduce pagination for employee list views to reduce initial data load per request**(long-term solution)**

**Impact:** Better maintainability and clearer business logic separation, improving UX of front-end from backend.

### Frontend - Validation & UI Improvements

- **Tailwind CSS Integration:** Complete migration from SCSS to Tailwind for consistent styling
- **Form Validation:** Enhanced useValidation hook with centralized validation rules
- **UI Components:** Refactored Button, Input, and Card components with Tailwind styling
- **Phone Validation:** Fixed regex patterns to handle international phone formats correctly

**Impact:** Improved user experience with consistent styling and better form validation.

---

## 31/07/2025

### Backend - Lombok Integration & Contract System Enhancement

- **Data Seeding:** Realistic test data generation for development and testing using Faker library
- **Health Check:** Enhanced health check log response with more detailed system information
- **Code Reduction:** Implemented Lombok to eliminate boilerplate code in entities and DTOs

Refactors

- **Contract Enums:** Added ContractType and Department enums for better data consistency
- **Employee Status:** Dynamic enum status calculation based on active contracts
- **Enhanced DTOs:** Improved validation patterns in CreateContractDTO with comprehensive field validation

**Impact:** Reduced codebase size, improved type safety, realistic data for front-end, and better system monitoring.

### Frontend - Contract System Integration

- **Contract Management:** Complete contract CRUD functionality with employee integration
- **Data Seeding:** Realistic test data generation for development and testing
- **Employee Status:** Dynamic status calculation based on active contracts
- **API Service:** Enhanced error handling and consistent API communication patterns

**Impact:** Full contract lifecycle management with improved data relationships.

---

## 28/07/2025

### Backend - Web Configuration

- **Configuration Improvements:** Fixes CORS errors for both development and production application build modes. Works with dev, preview and deployed front-ends.

**Impact:** Improved system reliability, enhanced developer experience.

### Frontend - Dev vs Prod. Mode API Configuration

- **Configuration Consistency:** Aligned development logging [(log2j4)](https://www.geeksforgeeks.org/advance-java/how-to-configure-log4j-2-logging-in-spring-boot/) configurations across different environments.

**Impact:** Improved developer experience, better build processes.

---

## 25/07/2025

### Backend - Service Layer Error Handling

- Implemented custom exception handling in service layer
- Created `EmailAlreadyExistsException` for duplicate email validation
- Enhanced `GlobalExceptionHandler` to return proper error messages
- Fixed employee update logic to prevent false positives when updating same employee
- Added `@Transactional` annotation for safe employee deletion with contracts
- Updated service unit tests to include contract repository mocking

### Frontend - TypeScript Configuration & Testing Setup

- Fixed TypeScript project references configuration for Vitest testing
- Resolved `toBeInTheDocument` matcher issues with proper jest-dom setup
- Configured proper build pipeline for React TypeScript application
- Updated tsconfig files to properly handle testing environment

---

## 24/07/2025

### Backend - Employee Management & Form Validation

#### New Features

- **Safe Employee Deletion:** When an employee is removed, all their contracts are automatically deleted too
- **Better Form Updates:** Improved how employee information is updated with better error checking
- **Email Validation Fix:** Fixed bug where the system incorrectly said an email was already taken

#### Technical Improvements

- **Data Safety:** Added safeguards to prevent data corruption during employee deletion
- **Better Error Messages:** Users now get clearer feedback when something goes wrong
- **Testing Updates:** Improved automated tests to catch more potential issues

**Impact:** Makes the system more reliable and easier to use when managing employee records.

### Frontend - Form Implementation & User Experience

#### User Interface Improvements

- **Better Forms:** Built comprehensive forms with better organization and error handling
- **Form Submission:** Added ability to create new records with proper validation
- **Two-Form System:** Enhanced both Employee and Contract forms to work together smoothly
- **Error Messages:** Improved feedback when users make mistakes or something goes wrong

#### User Experience Updates

- **Navigation:** Added Cancel buttons and better page navigation
- **Visual Polish:** Updated app icon and page titles for better branding
- **Form Flow:** Made form submission smoother with loading indicators and success messages

#### Testing & Quality

- **Form Testing:** Added comprehensive testing for both Contract and Employee forms (95 new tests)
- **Better Coverage:** Enhanced existing tests to catch more potential issues
- **Test Data:** Created better mock data for testing contract functionality

#### Technical Updates

- **Advanced Forms:** Integrated React Hook Form for better form handling and validation
- **Type Safety:** Enhanced TypeScript usage for better error prevention
- **Service Improvements:** Better error handling in employee and contract services

---

## 23/07/2025

### Backend - System Architecture & Contract Management

#### System Improvements

- **Simplified Data Handling:** Moved complex data processing to the server to make the user interface faster and simpler
- **Better Data Organization:** Improved how employee and contract information is organized and sent to users
- **Cleaner Code Structure:** Reorganized backend code for easier maintenance and future updates

#### Contract Management Features

- **Contract System:** Built a complete system for managing employee contracts
- **Database Updates:** Created proper storage for contract information linked to employees
- **Testing Framework:** Added automated testing to ensure contract features work correctly

#### Goals & Results

- **Main Goal:** Make the user interface simpler by handling complex tasks on the server
- **Approach:** Move business logic from the user's browser to our servers
- **Benefit:** More consistent performance and easier maintenance

**Related frontend changes:** Frontend simplification reflected in component architecture improvements

### Frontend - Contract Form Development

#### Contract Form Creation

- **New Contract Form:** Built comprehensive contract form with proper validation and error handling
- **Specialized Inputs:** Created custom input fields specifically designed for contract information
- **New Pages:** Added dedicated page for creating contracts with proper navigation
- **Better Organization:** Organized contract form components with consistent styling

#### System Integration

- **Contract Services:** Built complete contract management system with create, read, update, delete capabilities
- **Server Connection:** Connected contract forms to backend database with proper error handling
- **Test Data:** Created mock contract data for development and testing purposes
- **Employee Integration:** Updated employee services to work with the new contract system

#### User Experience Design

- **User Flow Planning:** Created detailed diagrams showing how users navigate between forms
- **Smooth Interactions:** Designed intuitive navigation between employee and contract management
- **Form Navigation:** Documented and optimized the user journey through form processes

#### Technical Integration

- **System Connection:** Connected frontend contract forms with backend contract management
- **Data Flow:** Established proper communication between contract forms and employee management
- **Reusable Components:** Built form components that can be reused across different parts of the app

---

## 22/07/2025

### Backend - Contract Management System

#### Contract System Development

**Complete Contract Management:** Built a system to handle employee contracts with proper database relationships

- **Database Design:** Created contract storage that properly links to employee records
- **Employee Relationships:** Set up system where each employee can have multiple contracts over time
- **Department Integration:** Added department lookup system for consistent job categorization
- **Data Validation:** Built in checks to ensure contract information is accurate and complete

#### User Interface Features

- **Complete CRUD Operations:** Users can create, view, update, and delete contracts
- **Business Logic:** Added rules and workflows for contract management
- **Database Queries:** Created efficient ways to search and retrieve contract information
- **Data Transfer:** Built secure methods for sending contract data between server and user interface

#### Testing & Quality

- **Automated Testing:** Created comprehensive tests to ensure contract features work correctly
- **Data Validation:** Added multiple layers of checking to prevent errors
- **Error Handling:** Built in proper error messages and recovery for when things go wrong

**Business Impact:** Enables flexible contract management supporting multiple contracts per employee over time, essential for HR tracking and compliance.

### Frontend - Advanced Contract Features

#### Contract Form Enhancements

- **Template System:** Added ability to copy previous contracts as templates for new ones
- **Pre-filled Forms:** Enhanced contract forms to automatically fill in information from existing contracts
- **Dropdown Selections:** Added dropdown menus for departments and contract types
- **Real-time Validation:** Forms now check for errors as users type and provide immediate feedback

#### Interface & Navigation Improvements

- **Department Integration:** Connected department dropdown to backend database for consistent options
- **Contract Types:** Added proper contract type selection with predefined options
- **Better Navigation:** Added "New Contract" button to employee cards for easier workflow
- **Visual Improvements:** Applied better styling to make forms more visually appealing

#### System Architecture

- **Modular Design:** Restructured contract forms for better reusability and easier maintenance
- **Better Data Handling:** Enhanced how contract form data is managed and processed
- **Error Handling:** Implemented comprehensive error checking and user-friendly error messages

#### Quality Assurance

- **Form Testing:** Added comprehensive testing for form validation and user interactions
- **Integration Testing:** Tested how contract forms work with the overall employee management system
- **Data Validation:** Verified that data flows correctly between forms and database

---

## 20/07/2025

### Backend - Employee Entity Enhancement & Testing

#### Database Schema Updates

- **Extended Employee Entity:** Added phone number and address fields for comprehensive employee profiles
- **Enhanced Data Model:** Improved employee information storage capabilities

#### Feature Development

**Employee Update Functionality:**

- Implemented `updateById` PATCH endpoint with comprehensive validation
- Applied Test-Driven Development (TDD) methodology with parallel test and implementation development
- Resolved end-to-end test issues for employee update operations

#### Testing Improvements

**Test Suite Enhancements:**

- ✅ Fixed individual test execution for `UpdateEmployeeByIdTests`
- ⚠️ Resolved concurrent test execution issues (404 errors during batch runs)
- Added comprehensive validation for duplicate email handling during updates

**Contract Feature Foundation:**

- Leveraged existing employee architecture patterns for rapid contract feature development
- Completed end-to-end and service layer tests for contract functionality

**Related frontend changes:** See [Component Architecture & Database Updates](#15072025)

---

## 19/07/2025

### Backend - API Error Handling Implementation

#### Error Handling Strategy

**Comprehensive Error Response System:**

- Implemented standardized error handling across all API endpoints
- Added proper HTTP status code mapping for different error scenarios
- Enhanced API reliability and developer experience

#### Employee Endpoint Improvements

**Delete Operations:**

- ✅ Return `400 BAD REQUEST` for invalid input parameters
- ✅ Return `204 NO_CONTENT` for successful deletion operations

**Create Operations:**

- ✅ Return `400 BAD REQUEST` for invalid first/last name validation
- ✅ Return `400 BAD REQUEST` for duplicate email constraint violations

**Impact:** Improved API consistency and error debugging capabilities for client applications.

---

## 16/07/2025

### Frontend - Form Features & Testing

#### Form Development

- **Edit Functionality:** Implemented edit feature with prefilled form data from card selection
- **Form Components:** Created basic form inputs and submit button functionality with proper styling
- **Component Testing:** Added comprehensive form component tests covering user interactions
- **UX Patterns:** Enhanced user interaction patterns for better form usability

---

## 15/07/2025

### Frontend - Component Architecture & Database Updates

#### React Components

- Deconstructed React components for List and Form pages
- Improved component separation and reusability

#### Database Schema Updates

- Updated frontend to handle new schema where Department is no longer stored directly in Employee
- Adapted to new Contract entity structure with start date and department
- Modified components to handle employees with multiple contracts

**Related backend changes:** See [Employee Entity Enhancement & Testing](#20072025)

---

## 14/07/2025

### Backend - Production Logging Infrastructure

#### Logging Strategy Implementation

**Enterprise Logging Setup:**

- **Framework Migration:** Configured SLF4J facade with Log4j2 replacing default Logback
- **Environment Profiles:** Created development profile with console and file logging
- **Log Configuration:** Implemented `log4j2-spring.xml` with structured formatting and filtering
- **Application Integration:** Added logging to `EmployeeApplication` controller layer

#### Technical Benefits

- **Debugging:** Enhanced development experience with structured log output
- **Monitoring:** Foundation for production monitoring and troubleshooting
- **Performance:** Efficient log4j2 performance characteristics
- **Flexibility:** Profile-based configuration for different environments

**Production Readiness:** Establishes logging foundation required for enterprise deployment.

---

## 12/07/2025

### Backend - Infrastructure & Deployment Preparation

#### Health Check Implementation

- **Load Balancer Support:** Created dedicated health check controller endpoint
- **Monitoring Integration:** Enables AWS load balancer health monitoring
- **Deployment Readiness:** Foundation for production infrastructure

#### Domain Configuration (In Progress)

- **Custom Domain:** Acquired domain from Porkbun for production deployment
- **CI/CD Pipeline:** Initiated auto-deployment workflow for Spring Boot EC2 deployment
- **Status:** On hold - pending infrastructure configuration completion

**Next Steps:** Complete AWS security group configuration and domain SSL setup.

---

## 11/07/2025

### Frontend - AWS Deployment

#### Frontend Deployment

- Successfully deployed React frontend as [static app](https://d3bcyx0s1yb5do.cloudfront.net/) in AWS S3 (Simple Storage Service)
- Created React build, test and deploy [Github workflow](.github/workflows/react-deploy.yml)
- Configured CloudFront distribution for global content delivery

---

## 10/07/2025

### Backend - AWS Production Deployment

#### Deployment Success

- **Environment Configuration:** Resolved environment variable loading issues in `application.properties`
- **AWS EC2 Deployment:** Successfully deployed Spring Boot application to production
- **Public Access:** API now available at `ec2-3-107-209-102.ap-southeast-2.compute.amazonaws.com:8080/employees`

#### Technical Achievements

- **Infrastructure:** Established production-ready AWS EC2 environment
- **Configuration Management:** Proper environment variable handling for production deployment
- **Service Availability:** 24/7 accessible REST API endpoints

**Milestone:** First successful production deployment with public API access.

---

## 09/07/2025

### Frontend - Foundation & Initial Development

#### Project Setup

- Deconstructed UI design mockups provided into React components using Figma
- Created bonus data flow Mermaid diagrams for documentation
- Installed Vite + TypeScript + SCSS stack for React frontend development

#### Core Components

- Created `employee-service.ts` to handle data fetching from database
- Built basic React presentational components: List, Card, Button
- Implemented employee services: `getAll()`, `getById()`

#### Backend Integration

- Implemented WebConfig for CORS error resolution
- Established data flow: Page → List → Card component architecture
- Added basic SCSS styling for Card components

**Related backend changes:** See [Core CRUD API & Testing Infrastructure](#08072025)

---

## 08/07/2025

### Backend - Core CRUD API & Testing Infrastructure

#### REST API Implementation

**Employee Management Endpoints:**

- `GET /employees` - Retrieve all employee records
- `GET /employees/{id}` - Retrieve specific employee by ID
- `POST /employees` - Create new employee record
- `DELETE /employees/{id}` - Remove employee record

#### Testing Infrastructure

**Automated Testing Pipeline:**

- **CI/CD Integration:** Implemented GitHub Actions for automated testing workflows
- **Test Coverage:** Comprehensive end-to-end test cases covering all endpoints and edge cases
- **Database Testing:** H2 in-memory database configuration for isolated test execution
- **Architecture:** ModelMapper integration for simplified entity-DTO transformation

#### Technical Foundation

**Development Tools:**

- **Testing Stack:** JUnit, Mockito, REST Assured for comprehensive API testing
- **Data Validation:** JSON schema validation for API request/response consistency
- **Quality Assurance:** Smoke tests and service layer unit tests
- **Documentation:** Endpoint specification and testing protocols

**Impact:** Established robust foundation for scalable employee management system with comprehensive testing coverage.

**Related frontend changes:** See [Backend Integration](#09072025)

---

## 06/07/2025 - 07/07/2025

### Backend - API Architecture & Testing Foundation

#### System Architecture Design

**API Planning & Documentation:**

- **Endpoint Specification:** Comprehensive mapping of REST endpoints with expected HTTP status codes
- **System Design:** Created Mermaid diagrams for application layers and user flow visualization
- **Technical Research:** Test-Driven Development (TDD) framework evaluation and implementation strategy

#### Initial Development

**Core Application Structure:**

- **Spring Boot Setup:** Basic `HomeController` with localhost health check functionality
- **Entity Layer:** `Employee` entity with proper getter/setter implementation
- **Service Architecture:** Foundation controller, service, and repository classes
- **Basic Functionality:** Initial GET endpoint implementation and testing

#### Testing Infrastructure Foundation

**End-to-End Testing Setup:**

- **Dependencies:** Spring Boot Test Starter (JUnit, Mockito, testing utilities)
- **Database Strategy:** H2 in-memory database for isolated testing environment
- **API Testing:** REST Assured library integration for automated HTTP request testing
- **Test Data:** H2 database seeding with mock data for comprehensive testing scenarios
- **CI/CD:** GitHub Actions integration with automated test badge reporting

#### Documentation & Organization

- **Asset Management:** Organized project documentation and technical specifications
- **Development Workflow:** Established systematic approach to feature development and testing

**Foundation Impact:** Established comprehensive development foundation enabling rapid, test-driven feature development.

---

## 05/07/2025

### Backend - Project Initialization & Database Setup

#### Project Foundation

**Spring Boot Application Setup:**

- **Framework Installation:** Spring Boot with essential dependencies for web API development
- **Database Integration:** MySQL database configuration and connection setup
- **Environment Configuration:** `application.properties` configuration for development environment

#### Database Design

**Schema Planning:**

- **Database Architecture:** Designed employee database schema with MySQL
- **Data Modeling:** Defined comprehensive employee table structure with appropriate data types
- **Documentation:** Detailed data type specifications in `assets/data/README.md`
- **Validation:** Database connection testing and table synchronization verification

#### Development Infrastructure

- **Development Environment:** Local MySQL database integration
- **Data Persistence:** JPA/Hibernate configuration for object-relational mapping
- **Architecture Planning:** Established foundation for scalable employee management system

**Project Milestone:** Successfully established development environment with database connectivity and initial schema design.
