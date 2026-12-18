# HourBook – Sports Ground Booking Platform

HourBook is a Java/Spring Boot web application for discovering sports grounds and managing hourly reservations. It provides separate workflows for users, vendors, and administrators, with server-side booking validation, JWT-secured REST APIs, session-protected web dashboards, vendor KYC, and Razorpay payment verification.

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.x-brightgreen?logo=springboot" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Database-MySQL-blue?logo=mysql" alt="MySQL" />
  <img src="https://img.shields.io/badge/Cloud-AWS-orange?logo=amazonaws" alt="AWS" />
</p>

## Live Deployments

| Platform | Application URL |
|---|---|
| **AWS deployment** | [https://hourbook.vikasgabale.in](https://hourbook.vikasgabale.in) |
| **Render deployment** | [https://hourbook.onrender.com](https://hourbook.onrender.com) |

- **GitHub repository:** [Vikasgabale9/HourBook](https://github.com/Vikasgabale9/HourBook)
- **Developer:** [Vikas Gabale](https://github.com/Vikasgabale9)
- **Portfolio:** [vikasgabale.github.io/Portfolio](https://vikasgabale9.github.io/Portfolio/)

> AWS and Render are separate deployment environments and may use different databases, environment variables, and external-service configurations. Availability depends on the respective deployment and its external services.

## Project Demo

**Local demo video:** [Watch or download the HourBook demo](docs/videos/hourbook-demo.mp4)

**Online demo:** [Watch the HourBook project video on RepoClip](https://repoclip.io/v/44f4d559-72bc-4d9e-a7d8-db735b13273c)

The repository is expected to contain the local video at `docs/videos/hourbook-demo.mp4`. Keep this path and filename unchanged, or update the link above if you rename the video.

## Features

### User
- Register, log in, and verify accounts with OTP.
- Browse and search sports grounds.
- View ground details, images, amenities, operating hours, and hourly prices.
- Check available time slots and create bookings.
- Pay through Razorpay and view booking history/status.
- Manage profile details and cancel eligible bookings.

### Vendor
- Register, log in, and manage a vendor profile.
- Submit KYC information and documents and view KYC status.
- Add, edit, activate/deactivate, and view grounds.
- Configure sport, ground type, location, price, operating hours, slot duration, amenities, and images.
- View bookings for vendor-owned grounds and booking/revenue summaries.

### Admin
- Access the admin dashboard.
- Manage users and vendors.
- Review vendor KYC and approve/reject grounds.
- View and manage grounds and bookings.

### Booking and payments
- Hourly sports-ground reservations.
- Server-side availability and booking validation.
- Pending and confirmed booking states.
- Razorpay order creation and server-side payment signature verification.
- Booking confirmation only after successful payment verification.
- Configurable expiry handling for stale pending bookings.

## Booking and Payment Flow

1. The user selects a ground, date, and time slot.
2. The server validates the ground's status, operating hours, requested date/time, slot duration, and existing bookings.
3. A booking is created in a pending state and a Razorpay order is created.
4. The client completes Razorpay Checkout.
5. The server validates the returned order/payment details and verifies the Razorpay HMAC-SHA256 signature.
6. The booking is confirmed only after successful server-side payment verification.

The browser is not treated as the authority for payment success. Pending and confirmed bookings are considered when checking slot conflicts. The application also has configurable expiry settings for stale pending bookings.

## Application Architecture

HourBook uses a layered Spring Boot architecture:

```text
Browser (HTML / CSS / JavaScript / Thymeleaf)
                    |
                    v
          Web Controllers / REST APIs
                    |
                    v
                Services
             (business logic)
                    |
                    v
       Spring Data JPA Repositories
                    |
                    v
                  MySQL

          Razorpay Checkout / API
       (server-side order and signature checks)
```

The codebase separates controllers, services, repositories, entities/models, DTOs, security components, configuration, and exception handling.

## AWS Cloud Deployment

The AWS deployment uses an EC2-hosted Spring Boot application behind Nginx, with a private Amazon RDS MySQL database.

### AWS infrastructure

| Component | Configuration |
|---|---|
| Cloud provider | Amazon Web Services (AWS) |
| Region | Asia Pacific (Hyderabad), `ap-south-2` |
| Compute | Amazon EC2, `t3.small` |
| Operating system | Ubuntu Server 24.04 LTS |
| Java runtime | Java 17 |
| Application framework | Spring Boot |
| Reverse proxy | Nginx |
| Application port | `8989` (internal) |
| Database | Amazon RDS for MySQL |
| Database version | MySQL 8.4 |
| Database networking | Private VPC connectivity |
| Process management | Linux systemd |
| Domain/DNS provider | Hostinger |
| AWS application URL | [https://hourbook.vikasgabale.in](https://hourbook.vikasgabale.in) |

### AWS request and data flow

```text
                 Internet users
                       |
                       v
          hourbook.vikasgabale.in
                 Hostinger DNS
                       |
                       v
                  HTTPS / TLS
                       |
                       v
                AWS EC2 instance
                Ubuntu 24.04 LTS
                   t3.small
                       |
                       v
                     Nginx
                Reverse proxy
                       |
                       v
             Spring Boot application
                    Java 17
                 Port 8989
                       |
                       v
               Amazon RDS MySQL
                  MySQL 8.4
                 Private VPC
```

### EC2 application server

The deployed application server configuration includes:
- Amazon EC2 `t3.small` instance.
- Ubuntu Server 24.04 LTS.
- Java 17 runtime and Maven build environment.
- Spring Boot application deployment.
- Nginx reverse proxy.
- Application listening internally on port `8989`.
- systemd service for managing the application process.

### Nginx reverse proxy

Nginx receives incoming web requests and forwards application traffic to the Spring Boot service on the internal port `8989`. The public application is accessed through the configured domain and HTTPS endpoint.

### Amazon RDS

- Managed MySQL database (MySQL 8.4).
- Hosted within the AWS VPC.
- Private connectivity from the EC2 application server.
- Database access should be restricted to authorized application infrastructure rather than exposed directly to the public internet.

### Security and networking

- Keep the RDS database private.
- Restrict inbound traffic using security groups.
- Permit database connectivity only from authorized application infrastructure.
- Use HTTPS for public application traffic.
- Keep passwords, JWT signing secrets, payment credentials, and mail credentials out of source control.
- Use least-privilege IAM permissions for AWS resource access.

### Planned cloud integrations

The following are roadmap items and are not represented as completed integrations in this README:

| Service | Intended purpose | Status |
|---|---|---|
| Amazon S3 | Ground images and KYC document storage | Planned |
| AWS Secrets Manager | Centralized application secrets | Planned |
| EC2 IAM role | Application access to AWS resources | Planned / verify before claiming complete |
| Resend | Transactional email and OTP delivery | Planned |
| Cloud monitoring | Application and infrastructure monitoring | Future improvement |

## Render Deployment

HourBook also has a separate hosted deployment on Render:

**Application:** [https://hourbook.onrender.com](https://hourbook.onrender.com)

The Render deployment is separate from AWS. Its database, environment variables, and external-service configuration may differ from the AWS environment.

## Technology Stack

| Area | Technologies |
|---|---|
| Language | Java 17 |
| Backend framework | Spring Boot 3.5.x, Spring MVC |
| Persistence | Spring Data JPA, Hibernate, MySQL |
| Web UI | Thymeleaf, HTML, CSS, JavaScript, Bootstrap |
| Security | Spring Security, JWT/JJWT, role-based authorization |
| Payments | Razorpay Java SDK |
| Email | Spring Mail; SMTP configuration supplied through application configuration |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Cloud | AWS EC2, Amazon RDS, Nginx, Ubuntu |
| Testing/API tools | JUnit, Spring Boot Test, Postman |
| Version control | Git and GitHub |

## Prerequisites

- JDK 17.
- Maven, or the Maven wrapper included in the repository.
- MySQL 8.0 or later.
- Git.
- An IDE such as IntelliJ IDEA.
- Razorpay test credentials for payment testing.
- SMTP credentials if testing email/OTP functionality.

## Run Locally

### 1. Clone the repository

```bash
git clone https://github.com/Vikasgabale9/HourBook.git
cd HourBook
```

### 2. Create a MySQL database

```sql
CREATE DATABASE hourbook;
```

Use a dedicated local database user where possible rather than a production/admin account.

### 3. Configure application properties

Use `src/main/resources/application-example.properties` as the starting point if it exists in your checkout. Create your local `src/main/resources/application.properties` and configure your own values. Example:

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

Replace every placeholder with your own values. Never commit populated `application.properties`, `.env` files, passwords, API keys, or other secrets.

### 4. Build and run

Using Maven:

```bash
mvn clean package
mvn spring-boot:run
```

Or use the Maven wrapper:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

### 5. Open the application

```text
http://localhost:8989
```

The default local port is `8989`, unless overridden by configuration.

## Configuration Reference

The deployed application uses environment-based configuration for sensitive values. Confirm the exact environment-variable-to-property mappings in the current application configuration before deploying.

| Variable / property | Purpose |
|---|---|
| `DB_PASSWORD` | Database password, if mapped by the deployment configuration |
| `RAZORPAY_KEY_ID` | Razorpay key ID, if mapped by the deployment configuration |
| `RAZORPAY_KEY_SECRET` | Razorpay API secret, if mapped by the deployment configuration |
| `RAZORPAY_WEBHOOK_SECRET` | Webhook verification secret, if webhook handling is configured |
| `MAIL_USERNAME` | Email account used to send mail |
| `MAIL_PASSWORD` | SMTP credential |
| `JWT_SECRET` | JWT signing secret |
| `PORT` | Hosting platform port override; application default is `8989` |
| `hourbook.booking.pending-timeout-minutes` | Pending-booking expiry timeout; configured default is 15 minutes |
| `hourbook.booking.expiry-check-ms` | Pending-booking expiry check interval; configured default is 60000 ms |

Update this table whenever configuration names change in the application.

## Authentication and Security

The application has REST APIs and server-rendered Thymeleaf pages:
- REST APIs use Spring Security, JWT authentication, and role-based authorization.
- Web dashboards use session checks for user/vendor/admin pages; admin routes also use an interceptor.
- Razorpay payments use server-side signature verification.
- Database passwords, JWT signing secrets, payment credentials, and mail credentials must be supplied outside source control.

If a credential is ever committed, rotate it. Removing it from the latest commit alone does not invalidate it.

## Project Structure

```text
HourBook/
├── src/
│   ├── main/
│   │   ├── java/com/app/hourbook/
│   │   │   ├── config/         # Security, web, upload configuration, admin interceptor
│   │   │   ├── controller/     # Admin, user, vendor, ground and booking controllers
│   │   │   ├── dto/            # Request/response data transfer objects
│   │   │   ├── email/          # Email and OTP functionality
│   │   │   ├── enums/          # Booking, payment, ground, KYC and role enums
│   │   │   ├── exception/      # Custom exceptions and global exception handling
│   │   │   ├── model/          # JPA entities/domain models
│   │   │   ├── repository/     # Spring Data repositories
│   │   │   ├── security/       # JWT filter and JWT service
│   │   │   ├── service/        # Business logic
│   │   │   └── specification/  # Dynamic query specifications
│   │   └── resources/
│   │       ├── templates/
│   │       ├── static/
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

Templates and static resources are under `src/main/resources/templates` and `src/main/resources/static`.

## Testing

Run the automated test suite:

```bash
mvn test
```

For manual API checks, use Postman and test authentication, user/vendor/admin access, ground operations, booking validation, and payment verification. Use provider test credentials for payment tests.

## Production Readiness Notes

- Booking availability must be validated on the server; hiding a slot in the UI is not sufficient.
- Payment success must only be accepted after server-side signature verification.
- Review concurrency/race-condition protection for simultaneous booking attempts.
- Use database migrations rather than relying solely on automatic schema updates for controlled production releases.
- Add rate limiting, monitoring, backup/recovery, and automated integration tests.
- Uploaded KYC documents and ground images require secure storage and access controls. Do not commit runtime uploads or private documents to the repository.

## Future Improvements

- Automated integration and end-to-end tests.
- Stronger concurrency controls for simultaneous booking attempts.
- Payment webhook reconciliation.
- Amazon S3 integration for uploads.
- AWS Secrets Manager integration.
- Resend integration for transactional email and OTP.
- CI/CD automation, monitoring, and observability.

## License

No explicit open-source license is specified in this repository. Unless a license is added, do not assume that others have permission to redistribute or reuse the code.

## Author

**Vikas Vitthalrao Gabale**  
Java Developer | Spring Boot | REST APIs | MySQL | AWS

- GitHub: [Vikasgabale9](https://github.com/Vikasgabale9)
- Portfolio: [vikasgabale9.github.io/Portfolio](https://vikasgabale9.github.io/Portfolio/)
- Project: [HourBook](https://github.com/Vikasgabale9/HourBook)
