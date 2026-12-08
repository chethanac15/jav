# Smart Campus Facility Reservation System

A Java 17 web application for booking and managing classrooms, seminar halls, laboratories, auditoriums, and indoor sports facilities. It uses Spring Boot 3.2, Thymeleaf, Spring Security, Spring Data JPA, MySQL 8, and FullCalendar 6.

## Features

- Students register with a roll number and faculty register with an employee ID. Both can submit pending requests for eligible facilities.
- Admins manage facilities, review and filter bookings, and view counts on the dashboard. Pending faculty requests appear first.
- Browse 12 sample facilities by name, building, type, capacity, or availability. One classroom is faculty-only to demonstrate limited student access.
- View month, week, day, or list calendars. Click a future slot in a month or time-grid view to prefill the booking form. Rejected bookings are hidden until selected.
- Pending and approved bookings hold their slots. Overlapping requests receive the first available slot of the same length within the next 14 days, when one exists. Adjacent slots are allowed.
- My Bookings offers Upcoming, Past, and All tabs, with status, rejection details, and cancellation of future pending or approved bookings.
- Passwords are BCrypt-hashed, form submissions use CSRF protection, and booking history and cancellation are scoped to the signed-in owner.

## Windows and VS Code setup

1. Install a JDK 17 distribution and Apache Maven. Set `JAVA_HOME` to the JDK folder and add `%JAVA_HOME%\bin` and the Maven `bin` directory to PATH.
2. Install MySQL Server 8, configure it to listen on port 3306, and note the local root password.
3. Install VS Code and its **Extension Pack for Java** and **Spring Boot Extension Pack**. Open the project folder containing `pom.xml` and allow VS Code to import Maven dependencies.
4. Open a new PowerShell terminal and confirm `java -version` and `mvn -version` show Java 17.
5. Use a MySQL account that can create the database, or run `CREATE DATABASE IF NOT EXISTS smart_campus;` in MySQL Workbench first. For a manual table setup, open and run `src/main/resources/schema.sql` in Workbench. Hibernate updates the schema at startup and the application seeds the sample facilities and admin account.
6. Set the local password in `src/main/resources/application.properties` or set it in the current terminal. To use a different account, also set `SPRING_DATASOURCE_USERNAME`.

```powershell
$env:SPRING_DATASOURCE_PASSWORD = 'your actual MySQL password'
mvn spring-boot:run
```

7. Open `http://localhost:8080`. The calendar loads FullCalendar from jsDelivr.

### Default administrator

| Email | Password |
| --- | --- |
| `admin@campus.edu` | `Admin@123` |

Booking hours default to 08:00–20:00 with a minimum duration of 30 minutes and maximum of 8 hours. Edit the `app.booking.*` properties to change them. The application uses the server's local wall-clock time for booking rules. Run it in the campus time zone for the demo.

## Folder structure

```text
pom.xml
src/
  main/
    java/com/campus/reservation/
      config/       Security, booking settings, seed data
      controller/   Pages, forms, calendar endpoint
      dto/          Form and calendar data
      entity/       JPA models and enums
      exception/    Booking conflict and missing resource handling
      repository/   Database queries and facility lock
      service/      User, facility, booking, and scheduling rules
    resources/
      application.properties
      schema.sql
      static/       CSS and JavaScript
      templates/    Thymeleaf pages and shared fragments
  test/java/com/campus/reservation/service/
    ClashDetectionServiceTest.java
```

## Test scenarios

Run `mvn test` for the clash detection unit tests. These do not require MySQL. With the application running, try the following.

1. Register a student, open Maple Classroom, and submit a request for tomorrow from 09:00 to 10:00. Confirm Pending appears in My Bookings and on the calendar.
2. Request 09:30–10:30 at the same facility. Confirm an overlap alert and a suggestion of 10:00–11:00 on a fresh database. Choose **Book this slot** and confirm the adjacent request is saved.
3. Register as faculty in a second browser session and request a lab. Sign in as admin and confirm the pending faculty request appears ahead of the student requests.
4. Approve one request and reject another with a reason. Use the status, facility, date, and role filters. Check the calendar colors and the rejected toggle, then check the rejection reason as the student under **All**.
5. Cancel a future booking and verify its slot becomes available. Try deactivating a facility and verify it disappears from the public facility listing.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Port 8080 is in use | Run `Get-NetTCPConnection -LocalPort 8080 -State Listen` to identify the listener, or set `SERVER_PORT=8081` in your PowerShell environment before starting the app. |
| MySQL connection refused | Start the MySQL Windows service and run `Test-NetConnection localhost -Port 3306`. |
| MySQL access denied | Check the configured password, username, and database privileges. |
| Maven uses the wrong Java version | Check `$env:JAVA_HOME` and `mvn -version`. Point `JAVA_HOME` at JDK 17 and reopen VS Code or your terminal. |
| Calendar fails to load | Check browser access to jsDelivr. If the session expired, sign in again. |


## Public deployment

Use a Java 17 or Docker host and a persistent MySQL 8 database. The Dockerfile
packages the app and selects the production profile. With a Java host, run
`mvn package` and start `target/smart-campus-1.0.0.jar` with
`SPRING_PROFILES_ACTIVE=production`.

Set these environment variables in the host's configuration.

| Variable | Value |
| --- | --- |
| `JDBC_DATABASE_URL` | JDBC URL for the hosted MySQL database. Use the provider's TLS settings. |
| `DB_USERNAME` | MySQL application account |
| `DB_PASSWORD` | MySQL account password |
| `APP_ADMIN_PASSWORD` | Unique bootstrap password for `admin@campus.edu`. Use at least 12 characters and at most 72 UTF-8 bytes. |
| `PORT` | HTTP port assigned by the host, or 8080 by default |

Route HTTPS traffic through the hosting proxy and use `/login` for the
HTTP health check. The first hosted start creates the tables and sample
facilities. If the database contains the original demo admin password, the
production profile replaces it with the configured bootstrap password.
