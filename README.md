# Email Marketing System

A web application to manage subscribers and send email campaigns in bulk. Campaigns can be sent immediately or scheduled for a later time. Emails are processed in the background through **RabbitMQ** and sent via **Gmail SMTP**, and delivery results are tracked in an analytics dashboard.

> Status: **In progress**

## Features

- Admin login with session-based authentication (passwords hashed with BCrypt)
- Subscriber management: add subscribers, duplicate email check, paginated list
- Bulk subscriber import from a CSV file (`name,email`), with duplicate skipping and batched inserts (1000 per batch)
- Campaign management: create a campaign with subject and content, send now or schedule a date and time
- Scheduler that checks every 60 seconds and triggers due campaigns
- Background email sending: campaigns are published to a RabbitMQ queue and a consumer sends to all active subscribers
- Delivery log for every email (SENT / FAILED)
- Analytics dashboard with total sent, failed and total email counts
- Test endpoint to verify the SMTP setup (`/test-email?to=<address>`)
- Controller tests with JUnit and MockMvc

## Tech Stack

| Area       | Technology                                  |
| ---------- | ------------------------------------------- |
| Language   | Java 17                                     |
| Framework  | Spring Boot (Web MVC, Data JPA, Validation) |
| Messaging  | RabbitMQ (Spring AMQP)                      |
| Email      | Spring Mail, Gmail SMTP                     |
| Database   | MySQL                                       |
| UI         | Thymeleaf, HTML, CSS                        |
| Security   | BCrypt (spring-security-crypto), HTTP session |
| Build      | Gradle (wrapper included)                   |

## How It Works

```
Create campaign (UI)
      |
      +-- send now ------> status SENDING --> RabbitMQ queue (email_queue)
      |
      +-- scheduled -----> status SCHEDULED
                              |
                  Scheduler (every 60 s) finds due campaigns
                              |
                              v
                     RabbitMQ queue (email_queue)
                              |
                              v
        EmailConsumer: for each active subscriber -> send email -> save EmailLog
                              |
                              v
                 Campaign status COMPLETED, analytics updated
```

## Project Structure

```
src/main/java/com/trl/ems/
├── config/       # Web config, auth interceptor, RabbitMQ config, default admin setup
├── consumer/     # RabbitMQ consumer that sends the emails
├── controller/   # UI controllers and REST APIs
├── entity/       # User, Subscriber, Campaign, EmailLog
├── repository/   # Spring Data JPA repositories
└── service/      # Campaign, email, bulk upload, scheduler, analytics, user services
src/main/resources/
├── application.properties
└── templates/    # Thymeleaf pages (login, dashboard, subscribers, campaigns, analytics)
src/test/         # Controller tests
```

## Prerequisites

- Java 17
- MySQL
- RabbitMQ running on `localhost:5672` (default `guest` / `guest`)
- A Gmail account with 2-Step Verification and a 16-character **App Password** (your normal Gmail password will not work)

## Setup and Run

### 1. Clone

```bash
git clone https://github.com/trl495/email-marketing-system.git
cd email-marketing-system
```

### 2. Start RabbitMQ

Install RabbitMQ locally, or run it with Docker:

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

The management UI is at `http://localhost:15672` (guest / guest).

### 3. Create the MySQL database

```sql
CREATE DATABASE email_marketing;
```

Tables are created automatically by Hibernate (`ddl-auto=update`).

### 4. Configure

`application.properties` has empty values for the database URL, mail host, mail username and mail password. Provide them with environment variables, so no secret is stored in the repository (PowerShell):

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/email_marketing?allowPublicKeyRetrieval=true&useSSL=false"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
$env:SPRING_MAIL_HOST="smtp.gmail.com"
$env:SPRING_MAIL_USERNAME="your_email@gmail.com"
$env:SPRING_MAIL_PASSWORD="your_16_char_app_password"
```

Never commit real passwords or app passwords to Git.

### 5. Run

```bash
./gradlew bootRun
```

On Windows use `gradlew.bat bootRun`. The app starts on `http://localhost:8081`.

### 6. Log in

A default admin user is created on the first start:

| Username | Password   |
| -------- | ---------- |
| `admin`  | `admin123` |

Change this password before using the app anywhere other than your own machine.

### 7. Try it

1. Open `http://localhost:8081` and log in.
2. Add a few subscribers, or upload a CSV in this format:
   ```
   name,email
   John Doe,john@example.com
   ```
3. Create a campaign. Leave the schedule empty to send immediately, or pick a future date and time.
4. Open the Analytics page to see sent and failed counts.

## Pages and Endpoints

| Path                      | Description                                |
| ------------------------- | ------------------------------------------ |
| `/login`, `/logout`       | Admin login and logout                     |
| `/dashboard`              | Home page                                  |
| `/subscribers`            | Subscriber list, add form, CSV bulk upload |
| `/campaigns`              | Create and list campaigns                  |
| `/analytics`              | Delivery statistics                        |
| `/api/subscribers`        | REST: add (POST) and list (GET) subscribers |
| `/api/campaigns`          | REST: create (POST) and list (GET) campaigns |
| `/test-email?to=<email>`  | Send a test email to check SMTP setup      |

All pages except `/login` need a logged-in session.

## Tests

```bash
./gradlew test
```

The tests need a local MySQL database. RabbitMQ listeners are disabled in the test configuration.

## Roadmap

- Unsubscribe link in emails
- HTML email templates
- Retry for failed emails
- Per-campaign analytics
- Docker Compose setup for the app, MySQL and RabbitMQ

## Author

**Venkatesh**
GitHub: [trl495](https://github.com/trl495)
