<div align="center">

# HourBook — Sports Ground Booking Platform

**Discover sports grounds. Check availability. Book hourly slots. Pay securely.**

A Java and Spring Boot application for managing sports-ground reservations through dedicated User, Vendor, and Admin workflows.

<p>
  <a href="https://hourbook.vikasgabale.in"><img src="https://img.shields.io/badge/AWS-Live%20Deployment-orange?logo=amazonaws" alt="AWS deployment"></a>
  <a href="https://hourbook.onrender.com"><img src="https://img.shields.io/badge/Render-Deployment-46E3B7?logo=render&logoColor=black" alt="Render deployment"></a>
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" alt="Java 17">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.x-brightgreen?logo=springboot" alt="Spring Boot 3.5">
  <img src="https://img.shields.io/badge/Database-MySQL-blue?logo=mysql" alt="MySQL">
  <img src="https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven" alt="Maven">
</p>

<p>
  <a href="https://github.com/Vikasgabale9/HourBook">Source Code</a> ·
  <a href="https://hourbook.vikasgabale.in">AWS Application</a> ·
  <a href="https://hourbook.onrender.com">Render Application</a> ·
  <a href="https://www.youtube.com/shorts/nSrliG1GJw8">Demo Video</a>
</p>

</div>

---

## Project Overview

HourBook is a sports-ground booking platform designed to bring players, ground owners, and administrators into one application. Users can discover grounds, review details and availability, reserve hourly slots, and complete payments. Vendors can manage their grounds and bookings, while administrators oversee platform activity and vendor verification.

The project focuses on backend fundamentals that matter in a booking system: role-based access, server-side slot validation, persistence, and payment verification.

## Live Deployments

| Environment | URL |
|---|---|
| AWS | [https://hourbook.vikasgabale.in](https://hourbook.vikasgabale.in) |
| Render | [https://hourbook.onrender.com](https://hourbook.onrender.com) |

> These are separate deployments. They may have different databases, environment variables, and third-party service configurations. Availability and enabled features depend on each environment.

## Demo

<div align="center">

[![Watch the HourBook demo](https://img.youtube.com/vi/nSrliG1GJw8/hqdefault.jpg)](https://www.youtube.com/shorts/nSrliG1GJw8)

**[▶ Watch HourBook on YouTube Shorts](https://www.youtube.com/shorts/nSrliG1GJw8)**

[![Watch the RepoClip project walkthrough](https://repoclip.io/api/badge/44f4d559-72bc-4d9e-a7d8-db735b13273c)](https://repoclip.io/v/44f4d559-72bc-4d9e-a7d8-db735b13273c)

</div>

The YouTube preview above is a clickable thumbnail; GitHub README Markdown does not embed a playable YouTube player. A repository-hosted MP4 can be linked as a file, but GitHub does not reliably render a repository MP4 as an inline README player. The local video path used by this repository is `docs/videos/hourbook-demo.mp4`.

## Core Features

### User
- Account registration, login, and OTP-based verification.
- Browse and search available sports grounds.
- View ground information, images, amenities, operating hours, and hourly pricing.
- Check available time slots and submit booking requests.
- Complete payments through Razorpay.
- View booking history and booking status.
- Manage profile details and cancel eligible bookings.

### Vendor
- Vendor registration, login, and profile management.
- Submit KYC details/documents and track verification status.
- Create, update, activate, deactivate, and manage grounds.
- Configure sport type, ground type, location, pricing, operating hours, slot duration, amenities, and images.
- View bookings for vendor-owned grounds and booking/revenue summaries.

### Admin
- Admin dashboard and administrative access controls.
- Manage users and vendors.
- Review vendor KYC submissions.
- Approve or reject grounds.
- View and manage platform grounds and bookings.

### Booking and payment
- Hourly sports-ground booking workflow.
- Server-side validation of ground status, operating hours, date, time, and slot duration.
- Pending and confirmed booking states.
- Razorpay order creation.
- Server-side Razorpay payment signature verification.
- Booking confirmation only after successful payment verification.
- Configurable expiry handling for stale pending bookings.

## Booking and Payment Lifecycle

```text
User selects ground, date and time
                 |
                 v
      Server validates availability
                 |
                 v
       Booking created as PENDING
                 |
                 v
       Razorpay order is created
                 |
                 v
       User completes checkout
                 |
                 v
 Server verifies payment signature
                 |
          +------+------+
          |             |
        Valid         Invalid
          |             |
          v             v
      CONFIRMED       Not confirmed
```

The browser is not treated as the authority for payment success. The backend verifies the Razorpay response using the payment signature before confirming a booking. Pending and confirmed bookings are considered during availability checks; stale pending bookings can be handled through the configured expiry settings.

## Architecture

HourBook follows a layered Spring Boot architecture.

```text
                  Client Browser
             Thymeleaf / HTML / CSS / JS
                         |
                         v
              Controllers / REST APIs
                         |
                         v
                   Service Layer
                Business Rules & Logic
                         |
                         v
             Spring Data JPA Repositories
                         |
                         v
                       MySQL

                 Razorpay Checkout
                         |
                         v
             Server-side Verification
```

The codebase separates web/API controllers, services, repositories, entities, DTOs, security components, configuration, and exception handling.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.5.x, Spring MVC |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL |
| Frontend | Thymeleaf, HTML, CSS, JavaScript, Bootstrap |
| Security | Spring Security, JWT/JJWT, role-based authorization |
| Payments | Razorpay Java SDK |
| Email | Spring Mail / configured SMTP integration |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Cloud deployment | AWS EC2, Amazon RDS, Nginx, Ubuntu |
| Additional deployment | Render |
| Testing and API tools | JUnit, Spring Boot Test, Postman |
| Version control | Git, GitHub |

## AWS Deployment

The AWS deployment runs the Spring Boot application on an EC2 instance behind Nginx and connects to a private Amazon RDS for MySQL database.

### Infrastructure

| Component | Configuration |
|---|---|
| AWS Region | Asia Pacific (Hyderabad), `ap-south-2` |
| Compute | Amazon EC2 `t3.small` |
| Operating system | Ubuntu Server 24.04 LTS |
| Java runtime | Java 17 |
| Reverse proxy | Nginx |
| Application port | `8989` (internal) |
| Database | Amazon RDS for MySQL 8.4 |
| Database network | Private VPC connectivity |
| Process management | Linux systemd |
| DNS / domain provider | Hostinger |
| Application URL | [hourbook.vikasgabale.in](https://hourbook.vikasgabale.in) |

### Request and data flow

```text
                Public Internet
                       |
                       v
        hourbook.vikasgabale.in
                 DNS / HTTPS
                       |
                       v
                 AWS EC2
             Ubuntu 24.04 LTS
                  t3.small
                       |
                       v
                     Nginx
                Reverse Proxy
                       |
                       v
             Spring Boot Application
                  Java 17
                Internal :8989
                       |
                       v
              Amazon RDS MySQL
               Private VPC
```

### Deployment characteristics
- Spring Boot application runs as a Linux systemd-managed service.
- Nginx acts as the reverse proxy for incoming application traffic.
- The application listens on internal port `8989`.
- Amazon RDS is accessed privately from the application infrastructure.
- Public application traffic uses the configured HTTPS domain.
- Database and application secrets must remain outside source control.

### Planned cloud improvements

The following are roadmap items, not claims of completed implementation:

| Service / capability | Intended use | Status |
|---|---|---|
| Amazon S3 | Ground images and KYC document storage | Planned |
| AWS Secrets Manager | Centralized secrets management | Planned |
| EC2 IAM role | Least-privilege access to AWS services | Planned / verify implementation |
| Resend | Transactional email and OTP delivery | Planned |
| Monitoring and alerting | Application and infrastructure observability | Future improvement |

## Render Deployment

A separate Render deployment is also available:

**[https://hourbook.onrender.com](https://hourbook.onrender.com)**

The Render environment is independent of AWS and may use different configuration, data, and external-service credentials.

## Run Locally

### Requirements
- JDK 17
- MySQL 8.0 or later
- Git
- Maven, or the Maven Wrapper included in the repository
- An IDE such as IntelliJ IDEA
- Razorpay test credentials for payment testing
- SMTP credentials if testing email/OTP delivery

### 1. Clone the repository

```bash
git clone https://github.com/Vikasgabale9/HourBook.git
cd HourBook
```

### 2. Create the database

Create a local MySQL database:

```sql
CREATE DATABASE hourbook;
```

Use a dedicated local database user rather than a production database account.

### 3. Configure the application

Create your local `src/main/resources/application.properties` (or use the project's example configuration if present). The following is an illustrative starting point; confirm property names against the application's current configuration.

```properties
spring.application.name=HourBook
server.port=8989

spring.datasource.url=jdbc:mysql://localhost:3306/hourbook
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false

jwt.secret=REPLACE_WITH_A_LONG_RANDOM_SECRET
jwt.expiration=86400000

razorpay.key.id=YOUR_RAZORPAY_TEST_KEY_ID
razorpay.key.secret=YOUR_RAZORPAY_TEST_KEY_SECRET

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_EMAIL@gmail.com
spring.mail.password=YOUR_EMAIL_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

Replace all placeholders with your own local values. Do not commit populated configuration files, passwords, API keys, JWT secrets, or other credentials.

### 4. Build and run

**Windows PowerShell**

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

**Linux / macOS**

```bash
./mvnw clean package
./mvnw spring-boot:run
```

Alternatively, if Maven is installed:

```bash
mvn clean package
mvn spring-boot:run
```

### 5. Open the application

```text
http://localhost:8989
```

The port can be changed through application configuration.

## Configuration Reference

The application needs environment-specific values for database access, authentication, payments, and email. Exact environment-variable mappings should be checked against the current application configuration before deployment.

| Configuration | Purpose |
|---|---|
| Database URL / username / password | MySQL connectivity |
| JWT signing secret | Token signing and validation |
| Razorpay key ID and secret | Payment order creation and verification |
| Razorpay webhook secret | Webhook signature validation, if webhook handling is enabled |
| SMTP username and password | Outbound email / OTP delivery |
| Server port | Application listener / hosting platform configuration |
| Pending-booking timeout | Expiry threshold for pending bookings |
| Booking expiry check interval | Frequency of pending-booking expiry checks |

Never place real production secrets in this README or commit them to Git.

## Authentication and Security

- REST APIs use Spring Security, JWT authentication, and role-based authorization.
- Server-rendered dashboards use session checks for protected user/vendor/admin pages; admin routes also use an interceptor.
- Payment confirmation depends on server-side Razorpay signature verification.
- Database credentials, JWT signing secrets, payment credentials, and email credentials must be stored outside source control.
- If a credential is accidentally committed, rotate it. Deleting it from the latest commit does not invalidate the exposed credential.

## Repository Structure

```text
HourBook/
├── src/
│   ├── main/
│   │   ├── java/com/app/hourbook/
│   │   │   ├── config/          # Security, web and application configuration
│   │   │   ├── controller/      # User, vendor, admin, ground and booking endpoints
│   │   │   ├── dto/             # Request and response DTOs
│   │   │   ├── email/           # Email and OTP functionality
│   │   │   ├── enums/           # Roles and domain status enums
│   │   │   ├── exception/       # Custom and global exception handling
│   │   │   ├── model/           # JPA entities / domain models
│   │   │   ├── repository/      # Spring Data repositories
│   │   │   ├── security/        # JWT and security components
│   │   │   ├── service/         # Business logic
│   │   │   └── specification/   # Dynamic query specifications
│   │   └── resources/
│   │       ├── templates/       # Thymeleaf views
│   │       ├── static/          # CSS, JavaScript and static assets
│   │       └── application.properties
│   └── test/
├── docs/
│   └── videos/
│       └── hourbook-demo.mp4
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

This is a high-level structure; exact package and file names may evolve as the project changes.

## Testing

Run the test suite:

```bash
mvn test
```

Or with the Maven Wrapper:

```powershell
.\mvnw.cmd test
```

For manual API verification, use Postman to exercise authentication, role permissions, ground management, booking validation, and payment verification. Use Razorpay test credentials for payment testing.

## Engineering Considerations

- **Server-side booking validation:** availability must be checked by the backend; hiding a slot in the UI is not sufficient.
- **Payment verification:** a client-side success response alone must never confirm a booking.
- **Concurrency:** simultaneous booking attempts need robust database-level or distributed coordination to prevent double booking.
- **Schema management:** controlled production releases should use database migrations rather than relying only on automatic schema updates.
- **File security:** KYC documents and uploaded ground images require access controls and secure storage.
- **Operational reliability:** production deployments should include backups, monitoring, alerting, and tested recovery procedures.

## Roadmap

- Expand automated integration and end-to-end test coverage.
- Strengthen concurrency protection for simultaneous booking attempts.
- Add payment webhook reconciliation and operational recovery paths.
- Integrate Amazon S3 for uploaded images and documents.
- Centralize application secrets with AWS Secrets Manager.
- Add transactional email delivery through Resend.
- Improve CI/CD, monitoring, and observability.

## License

No explicit open-source license is currently specified here. Unless a license is added to the repository, do not assume that the code is licensed for reuse or redistribution.

## Author

**Vikas Vitthalrao Gabale**  
Java Developer · Spring Boot · REST APIs · MySQL · AWS

- **GitHub:** [Vikasgabale9](https://github.com/Vikasgabale9)
- **Portfolio:** [vikasgabale9.github.io/Portfolio](https://vikasgabale9.github.io/Portfolio/)
- **Project repository:** [github.com/Vikasgabale9/HourBook](https://github.com/Vikasgabale9/HourBook)

---

<div align="center">

**Built with Java and Spring Boot.**

</div>
