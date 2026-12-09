# HireHub

A job portal where **employers** post jobs and manage applicants, and **job seekers** browse jobs, apply, and track their applications. It has a Spring Boot REST backend with an in-memory H2 database and a single-page vanilla JavaScript frontend served from the same application.

Built for the Java Lab course (23CS46C).

---

## Features

### Job Seekers
- Register and log in
- Browse and search open jobs, with filters
- Apply to jobs with a cover letter, expected salary, notice period, and resume upload
- Track application status in "My Applications"
- View employer and company profiles from job cards
- Manage profile and change password

### Employers
- Register and log in
- Post and delete job listings
- Employer dashboard showing posted jobs
- View applicants for each job and open their profiles
- Schedule and update interviews (date, time, mode, venue or link, notes)
- Reject applications and view resumes
- Export the applicants list to Excel (`.xlsx`)
- Manage profile and change password

### Backend (REST API)
- Full CRUD for jobs, employers, job seekers, applications, interviews, offer letters, and reviews
- Application workflow: `Applied → Shortlisted → Interview → Hired / Rejected`
- Offer letters with accept / reject, and interview complete / cancel actions
- Search and filter endpoints (by keyword, status, category, skill, qualification)
- Sample data loaded automatically on startup
- Global exception handling and request validation

---

## Tech Stack

| Layer      | Technology                                   |
|------------|----------------------------------------------|
| Backend    | Java 17, Spring Boot 3.2.5                   |
| Modules    | Spring Web, Spring Data JPA, Validation, Security |
| Database   | H2 (in-memory)                               |
| Frontend   | HTML, CSS, vanilla JavaScript                |
| Excel export | SheetJS (xlsx 0.18.5, loaded from CDN)     |
| Build tool | Maven                                        |

---

## Project Structure

```
Hirehub-main/
└── hirehub/
    ├── pom.xml
    └── src/main/
        ├── java/com/hirehub/
        │   ├── HireHubApplication.java     # Entry point
        │   ├── DataSeeder.java             # Loads sample data on startup
        │   ├── SecurityConfig.java         # Open access config, CSRF off
        │   ├── WebConfig.java              # CORS for /api/**
        │   ├── GlobalExceptionHandler.java
        │   ├── controller/                 # REST controllers
        │   ├── service/                    # Business logic
        │   ├── repository/                 # Spring Data JPA repositories
        │   └── entity/                     # JPA entities
        └── resources/
            ├── application.properties
            └── static/
                ├── index.html              # Single-page UI
                ├── style.css
                └── app.js
```

---

## Getting Started

### Prerequisites
- JDK 17 or later
- Maven 3.6+ (or use your IDE's built-in Maven support)

### Run

```bash
cd hirehub
mvn spring-boot:run
```

Or build a JAR and run it:

```bash
cd hirehub
mvn clean package
java -jar target/hirehub-1.0.0.jar
```

Then open:

| What            | URL                                  |
|-----------------|--------------------------------------|
| Web app         | http://localhost:8080                |
| REST API        | http://localhost:8080/api            |
| H2 console      | http://localhost:8080/h2-console     |

**H2 console login:** JDBC URL `jdbc:h2:mem:hirehubdb`, user `sa`, empty password.

> The database is in-memory (`create-drop`), so all data resets every time the application restarts.

---

## Sample Data

`DataSeeder` loads the following on every startup.

**Employers**

| Name         | Email              | Password  | Company |
|--------------|--------------------|-----------|---------|
| Ravi Kumar   | ravi@tcs.com       | pass123   | TCS     |
| Priya Singh  | priya@infosys.com  | pass456   | Infosys |
| Anil Sharma  | anil@wipro.com     | pass789   | Wipro   |

**Job Seekers**

| Name         | Email              | Password  |
|--------------|--------------------|-----------|
| Arjun Raj    | arjun@gmail.com    | user123   |
| Sneha Patel  | sneha@gmail.com    | user456   |
| Rohan Mehta  | rohan@gmail.com    | user789   |

Plus 5 open jobs: Java Developer, QA Engineer, Business Analyst, Data Scientist, and Full Stack Developer.

---

## REST API Overview

Base URL: `http://localhost:8080/api`

### Jobs: `/api/jobs`
| Method | Endpoint                | Description                     |
|--------|-------------------------|---------------------------------|
| GET    | `/`                     | List all jobs                   |
| GET    | `/{id}`                 | Get a job                       |
| POST   | `/`                     | Create a job                    |
| PUT    | `/{id}`                 | Update a job                    |
| DELETE | `/{id}`                 | Delete a job                    |
| PATCH  | `/{id}/status?status=`  | Update job status               |
| GET    | `/filter?status=`       | Filter by status                |
| GET    | `/category?category=`   | Filter by category              |
| GET    | `/search?keyword=`      | Search jobs                     |
| GET    | `/employer/{employerId}`| Jobs posted by an employer      |

### Job Seekers: `/api/seekers`
| Method | Endpoint                    | Description                  |
|--------|-----------------------------|------------------------------|
| GET    | `/`, `/{id}`                | List / get seekers           |
| POST   | `/`                         | Create a seeker              |
| PUT    | `/{id}`                     | Update a seeker              |
| DELETE | `/{id}`                     | Delete a seeker              |
| POST   | `/login`                    | Seeker login                 |
| PATCH  | `/{id}/password`            | Change password              |
| GET    | `/available`                | Seekers available for hire   |
| GET    | `/sort/rating`              | Seekers sorted by rating     |
| GET    | `/skill?skill=`             | Filter by skill              |
| GET    | `/qualification?qualification=` | Filter by qualification  |
| GET    | `/jobs`                     | Public job listing           |

### Employers: `/api/employers`
| Method | Endpoint                | Description                  |
|--------|-------------------------|------------------------------|
| GET    | `/`, `/{id}`            | List / get employers         |
| POST   | `/`                     | Create an employer           |
| PUT    | `/{id}`                 | Update an employer           |
| DELETE | `/{id}`                 | Delete an employer           |
| POST   | `/login`                | Employer login               |
| PATCH  | `/{id}/password`        | Change password              |
| GET    | `/search?company=`      | Search by company name       |

### Applications: `/api/applications`
| Method | Endpoint                        | Description                    |
|--------|---------------------------------|--------------------------------|
| GET    | `/`, `/{id}`                    | List / get applications        |
| POST   | `/`                             | Submit an application          |
| DELETE | `/{id}`                         | Delete an application          |
| GET    | `/job/{jobId}`                  | Applications for a job         |
| GET    | `/seeker/{seekerId}`            | Applications by a seeker       |
| GET    | `/employer/{employerId}`        | Applications for an employer   |
| GET    | `/check?seekerId=&jobId=`       | Check if already applied       |
| PATCH  | `/{id}/status?status=`          | Update application status      |
| PATCH  | `/{id}/approve`                 | Approve an application         |

### Interviews: `/api/interviews`
| Method | Endpoint                    | Description                    |
|--------|-----------------------------|--------------------------------|
| GET    | `/`, `/{id}`                | List / get interviews          |
| POST   | `/`                         | Schedule an interview          |
| PUT    | `/{id}`                     | Update an interview            |
| DELETE | `/{id}`                     | Delete an interview            |
| GET    | `/seeker/{seekerId}`        | Interviews for a seeker        |
| GET    | `/employer/{employerId}`    | Interviews for an employer     |
| GET    | `/application/{appId}`      | Interviews for an application  |
| PATCH  | `/{id}/complete?result=`    | Mark completed with a result   |
| PATCH  | `/{id}/cancel`              | Cancel an interview            |

### Offer Letters: `/api/offer-letters`
| Method | Endpoint                    | Description                    |
|--------|-----------------------------|--------------------------------|
| GET    | `/`, `/{id}`                | List / get offer letters       |
| POST   | `/`                         | Issue an offer letter          |
| DELETE | `/{id}`                     | Delete an offer letter         |
| GET    | `/seeker/{seekerId}`        | Offers for a seeker            |
| GET    | `/employer/{employerId}`    | Offers issued by an employer   |
| PATCH  | `/{id}/accept`              | Accept an offer                |
| PATCH  | `/{id}/reject`              | Reject an offer                |

### Reviews: `/api/reviews`
| Method | Endpoint                    | Description                    |
|--------|-----------------------------|--------------------------------|
| GET    | `/`, `/{id}`                | List / get reviews             |
| POST   | `/`                         | Add a review                   |
| DELETE | `/{id}`                     | Delete a review                |
| GET    | `/seeker/{seekerId}`        | Reviews for a seeker           |
| GET    | `/employer/{employerId}`    | Reviews for an employer        |
| GET    | `/job/{jobId}`              | Reviews for a job              |

---

## Data Model

| Entity        | Key fields                                                                 |
|---------------|----------------------------------------------------------------------------|
| `Employer`    | name, email, company, company type, website, designation, subscription plan |
| `JobSeeker`   | name, email, qualification, skills, experience, expected salary, location, availability, rating |
| `Job`         | title, location, salary, required experience and qualification, skills, job type, work mode, category, status, openings |
| `Application` | job, seeker, status, cover letter, resume, expected salary, notice period  |
| `Interview`   | date, time, mode, venue, round, status, result, notes                      |
| `OfferLetter` | offered salary, tax, net salary, joining date, offer status                |
| `Review`      | rating, comment, reviewer role, verified flag                              |

---

## Configuration

Settings live in `src/main/resources/application.properties`:

- Server port: `8080`
- Database: H2 in-memory, `jdbc:h2:mem:hirehubdb`
- Hibernate: `ddl-auto=create-drop`
- H2 console: enabled at `/h2-console`

To use a persistent database such as MySQL, add the driver dependency to `pom.xml` and update the datasource properties.

---

## Notes

- **Security:** Spring Security is configured to permit all requests with CSRF disabled, and passwords are stored as plain text. This is suitable for a lab or demo project only and should be hardened before any real deployment.
- **Offline mode:** The frontend (`app.js`) checks whether the backend is reachable and, if not, falls back to browser `localStorage` with seeded demo data, so the UI still works standalone.
- **Excel export** relies on the SheetJS CDN script, so an internet connection is needed for that feature.

---

## Author

**Saumya S**
GitHub: [Saumya12913](https://github.com/Saumya12913)
