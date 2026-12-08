# Smart Campus Facility Reservation System — full source

## .gitignore

```text
/target/
/.vscode/
.env
```

## .dockerignore

```text
target/
.git/
.vscode/
.env
.env.*
SOURCE-LISTING.md
```

## Dockerfile

```text
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/smart-campus-1.0.0.jar ./app.jar
USER 10001:10001
ENV SPRING_PROFILES_ACTIVE=production
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

## pom.xml

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.12</version>
    </parent>
    <groupId>com.campus</groupId>
    <artifactId>smart-campus</artifactId>
    <version>1.0.0</version>
    <properties><java.version>17</java.version></properties>
    <dependencies>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-security</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-thymeleaf</artifactId></dependency>
        <dependency><groupId>org.thymeleaf.extras</groupId><artifactId>thymeleaf-extras-springsecurity6</artifactId></dependency>
        <dependency><groupId>com.mysql</groupId><artifactId>mysql-connector-j</artifactId><scope>runtime</scope></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
    </dependencies>
    <build><plugins>
        <plugin><groupId>org.springframework.boot</groupId><artifactId>spring-boot-maven-plugin</artifactId></plugin>
    </plugins></build>
</project>
```

## README.md

````markdown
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
````

## src/main/java/com/campus/reservation/config/AppProperties.java

```java
package com.campus.reservation.config;

import java.time.LocalTime;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.booking")
public record AppProperties(LocalTime openTime, LocalTime closeTime, int minMinutes, int maxHours) {
    public AppProperties {
        if (openTime == null || closeTime == null || !openTime.isBefore(closeTime)
                || minMinutes <= 0 || maxHours <= 0 || minMinutes > maxHours * 60L) {
            throw new IllegalArgumentException("Invalid campus booking hours or duration limits.");
        }
    }
}
```

## src/main/java/com/campus/reservation/config/DataSeeder.java

```java
package com.campus.reservation.config;

import com.campus.reservation.entity.*;
import com.campus.reservation.repository.*;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {
    private static final String ADMIN_EMAIL = "admin@campus.edu";
    private static final String DEMO_PASSWORD = "Admin@123";
    private final UserRepository users;
    private final FacilityRepository facilities;
    private final PasswordEncoder encoder;
    private final boolean production;
    private final String bootstrapPassword;

    public DataSeeder(UserRepository users, FacilityRepository facilities, PasswordEncoder encoder,
                      Environment environment, @Value("${APP_ADMIN_PASSWORD:}") String bootstrapPassword) {
        this.users = users;
        this.facilities = facilities;
        this.encoder = encoder;
        this.production = environment.matchesProfiles("production");
        this.bootstrapPassword = bootstrapPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdministrator();
        if (facilities.count() > 0) return;
        seed("Maple Classroom", FacilityType.CLASSROOM, 40, "North Academic Block", 1, "Flexible seating for study groups.", "Whiteboards, projector");
        seed("Cedar Classroom", FacilityType.CLASSROOM, 55, "North Academic Block", 2, "Tiered classroom for lectures.", "Projector, lectern");
        seed("Fig Classroom", FacilityType.CLASSROOM, 32, "South Academic Block", 1, "Classroom reserved for faculty-led teaching.", "Display, whiteboard");
        seed("Computing Lab", FacilityType.LAB, 36, "Technology Centre", 1, "Workstations for computing practicals.", "36 PCs, network access");
        seed("Electronics Lab", FacilityType.LAB, 24, "Technology Centre", 2, "Benches for supervised electronics practicals.", "Oscilloscopes, soldering stations");
        seed("Lotus Seminar Hall", FacilityType.SEMINAR_HALL, 80, "Library Annex", 1, "Hall for guest talks and student presentations.", "Microphones, projector");
        seed("Jasmine Seminar Hall", FacilityType.SEMINAR_HALL, 110, "Library Annex", 2, "Larger hall for seminars and panels.", "Stage, sound system");
        seed("Centenary Auditorium", FacilityType.AUDITORIUM, 420, "Arts Centre", 0, "Main campus performance venue.", "Stage lighting, backstage rooms");
        seed("Studio Auditorium", FacilityType.AUDITORIUM, 180, "Arts Centre", 1, "Auditorium for screenings and showcases.", "Projection screen, sound system");
        seed("Badminton Court", FacilityType.SPORTS, 12, "Indoor Sports Centre", 0, "Two marked badminton courts.", "Nets, changing rooms");
        seed("Table Tennis Room", FacilityType.SPORTS, 16, "Indoor Sports Centre", 1, "Four tables for individual or doubles practice.", "Tables, nets");
        seed("Indoor Basketball Court", FacilityType.SPORTS, 28, "Indoor Sports Centre", 0, "Full indoor court for practice and games.", "Hoops, scoreboard");
    }

    private void seedAdministrator() {
        var existing = users.findByEmail(ADMIN_EMAIL);
        if (existing.isPresent()) {
            User admin = existing.get();
            if (production && admin.getRole() != Role.ADMIN) {
                throw new IllegalStateException("The bootstrap administrator email belongs to another role.");
            }
            if (production && encoder.matches(DEMO_PASSWORD, admin.getPassword())) {
                admin.setPassword(encoder.encode(initialAdminPassword()));
            }
            return;
        }
        User admin = new User();
        admin.setFullName("Campus Administrator");
        admin.setEmail(ADMIN_EMAIL);
        admin.setPassword(encoder.encode(initialAdminPassword()));
        admin.setRole(Role.ADMIN);
        users.save(admin);
    }

    private String initialAdminPassword() {
        if (!production && bootstrapPassword.isBlank()) {
            return DEMO_PASSWORD;
        }
        if (bootstrapPassword.isBlank() || bootstrapPassword.length() < 12
                || bootstrapPassword.getBytes(StandardCharsets.UTF_8).length > 72
                || DEMO_PASSWORD.equals(bootstrapPassword)) {
            throw new IllegalStateException("Set APP_ADMIN_PASSWORD to a unique password of 12 or more characters and at most 72 UTF-8 bytes.");
        }
        return bootstrapPassword;
    }

    private void seed(String name, FacilityType type, int capacity, String location, int floor,
                      String description, String amenities) {
        Facility facility = new Facility();
        facility.setName(name);
        facility.setType(type);
        facility.setCapacity(capacity);
        facility.setLocation(location);
        facility.setFloor(floor);
        facility.setDescription(description);
        facility.setAmenities(amenities);
        var roles = new HashSet<>(type.getEligibleRoles());
        if (name.equals("Fig Classroom")) roles.remove(Role.STUDENT);
        facility.setAllowedRoles(roles);
        facilities.save(facility);
    }
}
```

## src/main/java/com/campus/reservation/config/SecurityConfig.java

```java
package com.campus.reservation.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Spring Security's default CSRF protection applies to all form mutations.
        return http.authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login", "/register", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/admin/**", "/dashboard/admin").hasRole("ADMIN")
                        .requestMatchers("/bookings/**").hasAnyRole("STUDENT", "FACULTY")
                        .requestMatchers("/dashboard/student").hasRole("STUDENT")
                        .requestMatchers("/dashboard/faculty").hasRole("FACULTY")
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/dashboard", true))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }
}
```

## src/main/java/com/campus/reservation/controller/AdminController.java

```java
package com.campus.reservation.controller;

import com.campus.reservation.entity.*;
import com.campus.reservation.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final FacilityService facilities;
    private final BookingService bookings;
    private final UserService users;

    public AdminController(FacilityService facilities, BookingService bookings, UserService users) {
        this.facilities = facilities;
        this.bookings = bookings;
        this.users = users;
    }

    @InitBinder("facility")
    void bindFacility(WebDataBinder binder) {
        binder.setAllowedFields("name", "type", "capacity", "location", "floor",
                "description", "amenities", "active", "allowedRoles");
    }

    @GetMapping("/facilities")
    public String facilities(Model model) {
        model.addAttribute("facilities", facilities.all());
        return "admin/facilities";
    }

    @GetMapping("/facilities/new")
    public String createForm(Model model) {
        model.addAttribute("facility", new Facility());
        return facilityForm(null, model);
    }

    @GetMapping("/facilities/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("facility", facilities.require(id));
        return facilityForm(id, model);
    }

    @PostMapping({"/facilities", "/facilities/{id}"})
    public String save(@PathVariable(required = false) Long id, @Valid @ModelAttribute("facility") Facility facility,
                       BindingResult errors, Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                facilities.save(id, facility);
                redirect.addFlashAttribute("success", "Facility saved.");
                return "redirect:/admin/facilities";
            } catch (IllegalArgumentException ex) {
                errors.reject("facility", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                errors.rejectValue("name", "duplicate", "A facility already uses this name.");
            }
        }
        return facilityForm(id, model);
    }

    @PostMapping("/facilities/{id}/deactivate")
    public String deactivate(@PathVariable Long id, RedirectAttributes redirect) {
        facilities.deactivate(id);
        redirect.addFlashAttribute("success", "Facility deactivated.");
        return "redirect:/admin/facilities";
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) BookingStatus status,
                           @RequestParam(required = false) Long facilityId,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           @RequestParam(required = false) Role role, Model model) {
        model.addAttribute("bookings", bookings.queue(status, facilityId, date, role));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("facilities", facilities.all());
        model.addAttribute("status", status);
        model.addAttribute("facilityId", facilityId);
        model.addAttribute("date", date);
        model.addAttribute("role", role);
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/review")
    public String review(@PathVariable Long id, @RequestParam boolean approve,
                         @RequestParam(required = false) String reason, Principal principal, RedirectAttributes redirect) {
        try {
            bookings.review(id, users.require(principal.getName()), approve, reason);
            redirect.addFlashAttribute("success", approve ? "Booking approved." : "Booking rejected.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    private String facilityForm(Long id, Model model) {
        model.addAttribute("editId", id);
        model.addAttribute("types", FacilityType.values());
        model.addAttribute("roles", java.util.List.of(Role.STUDENT, Role.FACULTY));
        return "admin/facility-form";
    }
}
```

## src/main/java/com/campus/reservation/controller/AuthController.java

```java
package com.campus.reservation.controller;

import com.campus.reservation.dto.RegisterRequest;
import com.campus.reservation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService users;

    public AuthController(UserService users) { this.users = users; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registration", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registration") RegisterRequest registration,
                           BindingResult errors, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                users.register(registration);
                redirect.addFlashAttribute("success", "Your account is ready. Sign in to continue.");
                return "redirect:/login";
            } catch (IllegalArgumentException ex) {
                errors.reject("registration", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                errors.reject("registration", "An account already uses this email.");
            }
        }
        registration.setPassword(null);
        return "register";
    }
}
```

## src/main/java/com/campus/reservation/controller/BookingController.java

```java
package com.campus.reservation.controller;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.BookingRequest;
import com.campus.reservation.entity.Role;
import com.campus.reservation.exception.BookingClashException;
import com.campus.reservation.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/bookings")
public class BookingController {
    private final BookingService bookings;
    private final FacilityService facilities;
    private final UserService users;
    private final AppProperties hours;

    public BookingController(BookingService bookings, FacilityService facilities, UserService users, AppProperties hours) {
        this.bookings = bookings;
        this.facilities = facilities;
        this.users = users;
        this.hours = hours;
    }

    @GetMapping("/new")
    public String form(@ModelAttribute("booking") BookingRequest request, Principal principal, Model model) {
        populate(model, users.require(principal.getName()).getRole());
        return "bookings/new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("booking") BookingRequest request, BindingResult errors,
                         Principal principal, Model model, RedirectAttributes redirect) {
        var user = users.require(principal.getName());
        if (!errors.hasErrors()) {
            try {
                bookings.create(user, request);
                redirect.addFlashAttribute("success", "Booking submitted for admin approval.");
                return "redirect:/bookings/mine";
            } catch (BookingClashException ex) {
                model.addAttribute("clash", ex.getMessage());
                model.addAttribute("suggestion", ex.getSuggestion());
            } catch (IllegalArgumentException ex) {
                errors.reject("booking", ex.getMessage());
            }
        }
        populate(model, user.getRole());
        return "bookings/new";
    }

    @GetMapping("/mine")
    public String mine(@RequestParam(defaultValue = "upcoming") String tab, Principal principal, Model model) {
        if (!java.util.Set.of("upcoming", "past", "all").contains(tab)) tab = "upcoming";
        model.addAttribute("tab", tab);
        model.addAttribute("bookings", bookings.history(users.require(principal.getName()), tab));
        return "bookings/my-bookings";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            bookings.cancel(id, users.require(principal.getName()));
            redirect.addFlashAttribute("success", "Booking cancelled.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/bookings/mine?tab=all";
    }

    private void populate(Model model, Role role) {
        model.addAttribute("facilities", facilities.bookable(role));
        model.addAttribute("hours", hours);
    }
}
```

## src/main/java/com/campus/reservation/controller/CalendarRestController.java

```java
package com.campus.reservation.controller;

import com.campus.reservation.dto.CalendarEventDto;
import com.campus.reservation.exception.GlobalExceptionHandler.NotFound;
import com.campus.reservation.service.*;
import java.security.Principal;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/facilities")
public class CalendarRestController {
    private final FacilityService facilities;
    private final BookingService bookings;
    private final UserService users;

    public CalendarRestController(FacilityService facilities, BookingService bookings, UserService users) {
        this.facilities = facilities;
        this.bookings = bookings;
        this.users = users;
    }

    @GetMapping("/{id}/events")
    public List<CalendarEventDto> events(@PathVariable Long id, @RequestParam(required = false) String start,
                                         @RequestParam(required = false) String end,
                                         @RequestParam(defaultValue = "false") boolean rejected, Principal principal) {
        try {
            facilities.visible(id, users.require(principal.getName()).getRole());
            LocalDate today = LocalDate.now();
            LocalDate from = start == null ? today.minusMonths(1) : calendarDate(start);
            LocalDate through = end == null ? today.plusMonths(1) : calendarDate(end).minusDays(1);
            if (through.isBefore(from) || through.isAfter(from.plusYears(1))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid calendar range.");
            }
            return bookings.events(id, from, through, rejected);
        } catch (NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid calendar date.");
        }
    }

    private LocalDate calendarDate(String value) {
        return LocalDate.parse(value.substring(0, Math.min(value.length(), 10)));
    }
}
```

## src/main/java/com/campus/reservation/controller/DashboardController.java

```java
package com.campus.reservation.controller;

import com.campus.reservation.entity.BookingStatus;
import com.campus.reservation.repository.*;
import com.campus.reservation.service.UserService;
import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final UserService users;
    private final FacilityRepository facilities;
    private final BookingRepository bookings;

    public DashboardController(UserService users, FacilityRepository facilities, BookingRepository bookings) {
        this.users = users;
        this.facilities = facilities;
        this.bookings = bookings;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Principal principal) {
        return "redirect:/dashboard/" + users.require(principal.getName()).getRole().name().toLowerCase(Locale.ROOT);
    }

    @GetMapping("/dashboard/student")
    public String student(Principal principal, Model model) {
        model.addAttribute("user", users.require(principal.getName()));
        return "dashboard-student";
    }

    @GetMapping("/dashboard/faculty")
    public String faculty(Principal principal, Model model) {
        model.addAttribute("user", users.require(principal.getName()));
        return "dashboard-faculty";
    }

    @GetMapping("/dashboard/admin")
    public String admin(Model model) {
        var metrics = new LinkedHashMap<String, Long>();
        metrics.put("Total facilities", facilities.count());
        metrics.put("Total bookings", bookings.count());
        metrics.put("Pending", bookings.countByStatus(BookingStatus.PENDING));
        metrics.put("Approved", bookings.countByStatus(BookingStatus.APPROVED));
        metrics.put("Rejected", bookings.countByStatus(BookingStatus.REJECTED));
        metrics.put("Today's bookings", bookings.countByBookingDate(LocalDate.now()));
        model.addAttribute("metrics", metrics);
        return "dashboard-admin";
    }
}
```

## src/main/java/com/campus/reservation/controller/FacilityController.java

```java
package com.campus.reservation.controller;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.entity.FacilityType;
import com.campus.reservation.service.*;
import java.security.Principal;
import java.time.*;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/facilities")
public class FacilityController {
    private final FacilityService facilities;
    private final UserService users;
    private final AppProperties properties;

    public FacilityController(FacilityService facilities, UserService users, AppProperties properties) {
        this.facilities = facilities;
        this.users = users;
        this.properties = properties;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, @RequestParam(required = false) FacilityType type,
                       @RequestParam(required = false) Integer capacity,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime start,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime end,
                       Model model) {
        model.addAttribute("types", FacilityType.values());
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        model.addAttribute("capacity", capacity);
        model.addAttribute("date", date);
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        try {
            model.addAttribute("facilities", facilities.browse(q, type, capacity, date, start, end));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("facilities", List.of());
        }
        return "facilities/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Principal principal, Model model) {
        var role = users.require(principal.getName()).getRole();
        var facility = facilities.visible(id, role);
        model.addAttribute("facility", facility);
        model.addAttribute("bookable", facility.isActive() && facility.allows(role));
        model.addAttribute("hours", properties);
        return "facilities/details";
    }
}
```

## src/main/java/com/campus/reservation/dto/BookingRequest.java

```java
package com.campus.reservation.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;

public class BookingRequest {
    @NotNull @Positive
    private Long facilityId;

    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate bookingDate;

    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime startTime;

    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime endTime;

    @NotBlank @Size(max = 500)
    private String purpose;

    @NotNull @Positive
    private Integer expectedAttendees;

    public Long getFacilityId() { return facilityId; }
    public void setFacilityId(Long facilityId) { this.facilityId = facilityId; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public Integer getExpectedAttendees() { return expectedAttendees; }
    public void setExpectedAttendees(Integer expectedAttendees) { this.expectedAttendees = expectedAttendees; }
}
```

## src/main/java/com/campus/reservation/dto/CalendarEventDto.java

```java
package com.campus.reservation.dto;

import java.time.LocalDateTime;

public record CalendarEventDto(Long id, String title, LocalDateTime start, LocalDateTime end, String color) {}
```

## src/main/java/com/campus/reservation/dto/RegisterRequest.java

```java
package com.campus.reservation.dto;

import jakarta.validation.constraints.*;
import com.campus.reservation.entity.Role;

public class RegisterRequest {
    @NotBlank @Size(max = 100)
    private String fullName;

    @NotBlank @Email @Size(max = 254)
    private String email;

    @NotBlank @Size(min = 8, max = 72)
    private String password;

    @NotNull
    private Role role;

    @NotBlank @Size(max = 100)
    private String department;

    @NotBlank @Size(max = 50)
    private String identifier;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }
}
```

## src/main/java/com/campus/reservation/dto/SlotSuggestion.java

```java
package com.campus.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SlotSuggestion(LocalDate date, LocalTime startTime, LocalTime endTime) {}
```

## src/main/java/com/campus/reservation/entity/Booking.java

```java
package com.campus.reservation.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "bookings", indexes = @Index(name = "idx_booking_facility_date", columnList = "facility_id, booking_date"))
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Facility facility;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Column(nullable = false, length = 500)
    private String purpose;

    @Column(nullable = false)
    private int expectedAttendees;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(length = 500)
    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    private User reviewedBy;

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Facility getFacility() { return facility; }
    public void setFacility(Facility facility) { this.facility = facility; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public int getExpectedAttendees() { return expectedAttendees; }
    public void setExpectedAttendees(int expectedAttendees) { this.expectedAttendees = expectedAttendees; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDateTime getStart() { return bookingDate.atTime(startTime); }
    public LocalDateTime getEnd() { return bookingDate.atTime(endTime); }

    public boolean isCancellable() {
        return (status == BookingStatus.PENDING || status == BookingStatus.APPROVED)
                && getStart().isAfter(LocalDateTime.now());
    }

    @PreUpdate
    void updateTimestamp() {
        updatedAt = LocalDateTime.now();
    }
}
```

## src/main/java/com/campus/reservation/entity/BookingStatus.java

```java
package com.campus.reservation.entity;

public enum BookingStatus {
    PENDING, APPROVED, REJECTED, CANCELLED
}
```

## src/main/java/com/campus/reservation/entity/Facility.java

```java
package com.campus.reservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "facilities")
public class Facility {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FacilityType type;

    @Min(1)
    @Column(nullable = false)
    private int capacity;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String location;

    @NotNull
    @Column(nullable = false)
    private Integer floor;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @Size(max = 500)
    @Column(length = 500)
    private String amenities;

    @Column(nullable = false)
    private boolean active = true;

    @NotEmpty
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "facility_allowed_roles", joinColumns = @JoinColumn(name = "facility_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Set<Role> allowedRoles = new HashSet<>();

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public FacilityType getType() { return type; }
    public void setType(FacilityType type) { this.type = type; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Set<Role> getAllowedRoles() { return allowedRoles; }
    public void setAllowedRoles(Set<Role> allowedRoles) { this.allowedRoles = allowedRoles; }

    public boolean allows(Role role) {
        return type.getEligibleRoles().contains(role) && allowedRoles.contains(role);
    }
}
```

## src/main/java/com/campus/reservation/entity/FacilityType.java

```java
package com.campus.reservation.entity;

import java.util.Set;

public enum FacilityType {
    CLASSROOM("Classroom", "🏫", Role.STUDENT, Role.FACULTY),
    LAB("Laboratory", "🔬", Role.FACULTY),
    SEMINAR_HALL("Seminar hall", "🎤", Role.STUDENT, Role.FACULTY),
    AUDITORIUM("Auditorium", "🎭", Role.STUDENT, Role.FACULTY),
    SPORTS("Indoor sports", "🏸", Role.STUDENT);

    private final String label;
    private final String icon;
    private final Set<Role> eligibleRoles;

    FacilityType(String label, String icon, Role... roles) {
        this.label = label;
        this.icon = icon;
        this.eligibleRoles = Set.of(roles);
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
    public Set<Role> getEligibleRoles() { return eligibleRoles; }
}
```

## src/main/java/com/campus/reservation/entity/Role.java

```java
package com.campus.reservation.entity;

public enum Role {
    STUDENT, FACULTY, ADMIN
}
```

## src/main/java/com/campus/reservation/entity/User.java

```java
package com.campus.reservation.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "campus_users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(length = 100)
    private String department;

    @Column(length = 50)
    private String identifier;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

## src/main/java/com/campus/reservation/exception/BookingClashException.java

```java
package com.campus.reservation.exception;

import com.campus.reservation.dto.SlotSuggestion;

public class BookingClashException extends RuntimeException {
    private final SlotSuggestion suggestion;

    public BookingClashException(SlotSuggestion suggestion) {
        super("This facility already has a pending or approved booking during that time.");
        this.suggestion = suggestion;
    }

    public SlotSuggestion getSuggestion() { return suggestion; }
}
```

## src/main/java/com/campus/reservation/exception/GlobalExceptionHandler.java

```java
package com.campus.reservation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFound.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound() { return "error/404"; }

    public static class NotFound extends RuntimeException {}
}
```

## src/main/java/com/campus/reservation/repository/BookingRepository.java

```java
package com.campus.reservation.repository;

import com.campus.reservation.entity.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {
    // Strict comparisons allow consecutive bookings to touch at their endpoints.
    @Query("""
            select case when count(b) > 0 then true else false end from Booking b
            where b.facility.id = :facilityId and b.bookingDate = :date
              and b.status in :statuses and b.startTime < :end and b.endTime > :start
            """)
    boolean hasOverlap(@Param("facilityId") Long facilityId, @Param("date") LocalDate date,
                       @Param("start") LocalTime start, @Param("end") LocalTime end,
                       @Param("statuses") Collection<BookingStatus> statuses);

    List<Booking> findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
            Long facilityId, LocalDate from, LocalDate through, Collection<BookingStatus> statuses);

    @EntityGraph(attributePaths = "facility")
    List<Booking> findByUserIdOrderByBookingDateDescStartTimeDesc(Long userId);

    @Query("select b.facility.id from Booking b where b.id = :id")
    Optional<Long> findFacilityId(@Param("id") Long id);

    long countByStatus(BookingStatus status);
    long countByBookingDate(LocalDate date);
}
```

## src/main/java/com/campus/reservation/repository/FacilityRepository.java

```java
package com.campus.reservation.repository;

import com.campus.reservation.entity.Facility;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    List<Facility> findByActiveTrueOrderByNameAsc();
    List<Facility> findAllByOrderByNameAsc();
    Optional<Facility> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Facility f where f.id = :id")
    Optional<Facility> lockById(@Param("id") Long id);
}
```

## src/main/java/com/campus/reservation/repository/UserRepository.java

```java
package com.campus.reservation.repository;

import com.campus.reservation.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

## src/main/java/com/campus/reservation/service/BookingService.java

```java
package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.*;
import com.campus.reservation.entity.*;
import com.campus.reservation.exception.BookingClashException;
import com.campus.reservation.exception.GlobalExceptionHandler.NotFound;
import com.campus.reservation.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final FacilityRepository facilities;
    private final ClashDetectionService clashes;
    private final AppProperties properties;

    public BookingService(BookingRepository bookings, FacilityRepository facilities,
                          ClashDetectionService clashes, AppProperties properties) {
        this.bookings = bookings;
        this.facilities = facilities;
        this.clashes = clashes;
        this.properties = properties;
    }

    // All writes to a facility's schedule acquire the same lock before reading bookings.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void create(User user, BookingRequest request) {
        LocalDate date = request.getBookingDate();
        LocalTime start = request.getStartTime();
        LocalTime end = request.getEndTime();
        Duration duration = Duration.between(start, end);
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Choose an end time after the start.");
        }
        if (start.isBefore(properties.openTime()) || end.isAfter(properties.closeTime())) {
            throw new IllegalArgumentException("Choose a slot between " + properties.openTime()
                    + " and " + properties.closeTime() + ".");
        }
        if (duration.compareTo(Duration.ofMinutes(properties.minMinutes())) < 0
                || duration.compareTo(Duration.ofHours(properties.maxHours())) > 0) {
            throw new IllegalArgumentException("Bookings must last between " + properties.minMinutes()
                    + " minutes and " + properties.maxHours() + " hours.");
        }
        Facility facility = lock(request.getFacilityId());
        if (!date.atTime(start).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Choose a future start time.");
        }
        if (!facility.isActive() || !facility.allows(user.getRole())) {
            throw new IllegalArgumentException("This facility is unavailable for your role.");
        }
        if (request.getExpectedAttendees() > facility.getCapacity()) {
            throw new IllegalArgumentException("This facility holds up to " + facility.getCapacity() + " people.");
        }
        if (clashes.overlaps(facility.getId(), date, start, end)) {
            throw new BookingClashException(clashes.nextSlot(facility.getId(), date.atTime(start), duration).orElse(null));
        }
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setFacility(facility);
        booking.setBookingDate(date);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setPurpose(request.getPurpose().strip());
        booking.setExpectedAttendees(request.getExpectedAttendees());
        bookings.save(booking);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void review(Long id, User reviewer, boolean approve, String reason) {
        Facility facility = lockForBooking(id);
        Booking booking = bookings.findById(id).orElseThrow(NotFound::new);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Only pending bookings can be reviewed.");
        }
        if (reason != null && reason.length() > 500) {
            throw new IllegalArgumentException("The rejection reason must be at most 500 characters.");
        }
        if (approve) {
            if (!facility.isActive() || !facility.allows(booking.getUser().getRole())
                    || booking.getExpectedAttendees() > facility.getCapacity()
                    || !booking.getStart().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("This booking no longer meets the facility or scheduling rules.");
            }
            if (clashes.overlapsApproved(facility.getId(), booking.getBookingDate(),
                    booking.getStartTime(), booking.getEndTime())) {
                throw new IllegalArgumentException("An approved booking already occupies this slot.");
            }
        }
        booking.setStatus(approve ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        booking.setRejectionReason(approve || reason == null || reason.isBlank() ? null : reason.strip());
        booking.setReviewedBy(reviewer);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancel(Long id, User user) {
        lockForBooking(id);
        Booking booking = bookings.findById(id).orElseThrow(NotFound::new);
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new NotFound();
        }
        if (!booking.isCancellable()) {
            throw new IllegalArgumentException("Only future pending or approved bookings can be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
    }

    public List<Booking> history(User user, String tab) {
        LocalDateTime now = LocalDateTime.now();
        return bookings.findByUserIdOrderByBookingDateDescStartTimeDesc(user.getId()).stream()
                .filter(b -> switch (tab) {
                    case "upcoming" -> b.getEnd().isAfter(now) && b.getStatus() != BookingStatus.CANCELLED
                            && b.getStatus() != BookingStatus.REJECTED;
                    case "past" -> !b.getEnd().isAfter(now);
                    default -> true;
                }).toList();
    }

    @Transactional(readOnly = true)
    public List<Booking> queue(BookingStatus status, Long facilityId, LocalDate date, Role role) {
        Specification<Booking> filters = (root, query, cb) -> {
            var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
            var user = root.join("user");
            root.fetch("facility");
            root.fetch("user");
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (facilityId != null) predicates.add(cb.equal(root.get("facility").get("id"), facilityId));
            if (date != null) predicates.add(cb.equal(root.get("bookingDate"), date));
            if (role != null) predicates.add(cb.equal(user.get("role"), role));
            query.orderBy(
                    cb.asc(cb.selectCase().when(cb.equal(root.get("status"), BookingStatus.PENDING), 0).otherwise(1)),
                    cb.asc(cb.selectCase().when(cb.equal(user.get("role"), Role.FACULTY), 0).otherwise(1)),
                    cb.asc(root.get("bookingDate")), cb.asc(root.get("startTime")), cb.asc(root.get("id")));
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
        return bookings.findAll(filters);
    }

    public List<CalendarEventDto> events(Long facilityId, LocalDate from, LocalDate through, boolean rejected) {
        Set<BookingStatus> statuses = EnumSet.of(BookingStatus.PENDING, BookingStatus.APPROVED);
        if (rejected) statuses.add(BookingStatus.REJECTED);
        return bookings.findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
                facilityId, from, through, statuses).stream().map(b -> new CalendarEventDto(
                        b.getId(), switch (b.getStatus()) {
                            case PENDING -> "Pending";
                            case APPROVED -> "Approved";
                            case REJECTED -> "Rejected";
                            case CANCELLED -> "Cancelled";
                        }, b.getStart(), b.getEnd(), switch (b.getStatus()) {
                            case PENDING -> "#a64b13";
                            case APPROVED -> "#187353";
                            case REJECTED -> "#b43142";
                            case CANCELLED -> "#607087";
                        })).toList();
    }

    private Facility lockForBooking(Long id) {
        return lock(bookings.findFacilityId(id).orElseThrow(NotFound::new));
    }

    private Facility lock(Long id) {
        return facilities.lockById(id).orElseThrow(NotFound::new);
    }
}
```

## src/main/java/com/campus/reservation/service/ClashDetectionService.java

```java
package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.SlotSuggestion;
import com.campus.reservation.entity.*;
import com.campus.reservation.repository.BookingRepository;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ClashDetectionService {
    private static final Set<BookingStatus> BLOCKING = Set.of(BookingStatus.PENDING, BookingStatus.APPROVED);
    private final BookingRepository bookings;
    private final AppProperties properties;

    public ClashDetectionService(BookingRepository bookings, AppProperties properties) {
        this.bookings = bookings;
        this.properties = properties;
    }

    public boolean overlaps(Long facilityId, LocalDate date, LocalTime start, LocalTime end) {
        return bookings.hasOverlap(facilityId, date, start, end, BLOCKING);
    }

    public boolean overlapsApproved(Long facilityId, LocalDate date, LocalTime start, LocalTime end) {
        return bookings.hasOverlap(facilityId, date, start, end, Set.of(BookingStatus.APPROVED));
    }

    public Optional<SlotSuggestion> nextSlot(Long facilityId, LocalDateTime requested, Duration duration) {
        LocalDate date = requested.toLocalDate();
        LocalDate deadline = date.plusDays(14);
        var byDate = bookings.findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
                facilityId, date, deadline, BLOCKING).stream().collect(Collectors.groupingBy(Booking::getBookingDate));

        // Jump past each conflicting interval, preserving adjacent free windows.
        for (LocalDate day = date; !day.isAfter(deadline); day = day.plusDays(1)) {
            LocalDateTime candidate = day.atTime(properties.openTime());
            LocalDateTime close = day.atTime(properties.closeTime());
            if (day.equals(date) && requested.isAfter(candidate)) {
                candidate = requested;
            }
            for (Booking booking : byDate.getOrDefault(day, List.of())) {
                if (!candidate.plus(duration).isAfter(booking.getStart())) {
                    break;
                }
                if (booking.getEnd().isAfter(candidate)) {
                    candidate = booking.getEnd();
                }
            }
            LocalDateTime end = candidate.plus(duration);
            if (!end.isAfter(close)) {
                return Optional.of(new SlotSuggestion(day, candidate.toLocalTime(), end.toLocalTime()));
            }
        }
        return Optional.empty();
    }
}
```

## src/main/java/com/campus/reservation/service/CustomUserDetailsService.java

```java
package com.campus.reservation.service;

import com.campus.reservation.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public CustomUserDetailsService(UserRepository users) { this.users = users; }

    @Override
    public UserDetails loadUserByUsername(String email) {
        var user = users.findByEmail(UserService.normalizeEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Account unavailable"));
        return User.withUsername(user.getEmail()).password(user.getPassword())
                .roles(user.getRole().name()).disabled(!user.isEnabled()).build();
    }
}
```

## src/main/java/com/campus/reservation/service/FacilityService.java

```java
package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.entity.*;
import com.campus.reservation.exception.GlobalExceptionHandler.NotFound;
import com.campus.reservation.repository.FacilityRepository;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacilityService {
    private final FacilityRepository facilities;
    private final ClashDetectionService clashes;
    private final AppProperties hours;

    public FacilityService(FacilityRepository facilities, ClashDetectionService clashes, AppProperties hours) {
        this.facilities = facilities;
        this.clashes = clashes;
        this.hours = hours;
    }

    public List<Facility> browse(String query, FacilityType type, Integer capacity,
                                 LocalDate date, LocalTime start, LocalTime end) {
        boolean checkTime = date != null || start != null || end != null;
        if (checkTime && (date == null || start == null || end == null || !end.isAfter(start))) {
            throw new IllegalArgumentException("Enter a date and a time range with the end after the start.");
        }
        if (checkTime && (start.isBefore(hours.openTime()) || end.isAfter(hours.closeTime())
                || !date.atTime(start).isAfter(LocalDateTime.now()))) {
            throw new IllegalArgumentException("Choose a future time range within operating hours.");
        }
        String term = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        return facilities.findByActiveTrueOrderByNameAsc().stream()
                .filter(f -> f.getName().toLowerCase(Locale.ROOT).contains(term)
                        || f.getLocation().toLowerCase(Locale.ROOT).contains(term))
                .filter(f -> type == null || f.getType() == type)
                .filter(f -> capacity == null || f.getCapacity() >= capacity)
                .filter(f -> !checkTime || !clashes.overlaps(f.getId(), date, start, end))
                .toList();
    }

    public List<Facility> all() { return facilities.findAllByOrderByNameAsc(); }

    public List<Facility> bookable(Role role) {
        return facilities.findByActiveTrueOrderByNameAsc().stream().filter(f -> f.allows(role)).toList();
    }

    public Facility require(Long id) {
        return facilities.findById(id).orElseThrow(NotFound::new);
    }

    public Facility visible(Long id, Role role) {
        Facility facility = require(id);
        if (!facility.isActive() && role != Role.ADMIN) {
            throw new NotFound();
        }
        return facility;
    }

    @Transactional
    public void save(Long id, Facility input) {
        if (!input.getType().getEligibleRoles().containsAll(input.getAllowedRoles())) {
            throw new IllegalArgumentException("Select only roles eligible for this facility type.");
        }
        Facility facility = id == null ? new Facility() : facilities.lockById(id).orElseThrow(NotFound::new);
        facility.setName(input.getName().strip());
        facility.setType(input.getType());
        facility.setCapacity(input.getCapacity());
        facility.setLocation(input.getLocation().strip());
        facility.setFloor(input.getFloor());
        facility.setDescription(input.getDescription());
        facility.setAmenities(input.getAmenities());
        facility.setActive(input.isActive());
        facility.getAllowedRoles().clear();
        facility.getAllowedRoles().addAll(input.getAllowedRoles());
        facilities.saveAndFlush(facility);
    }

    @Transactional
    public void deactivate(Long id) {
        facilities.lockById(id).orElseThrow(NotFound::new).setActive(false);
    }
}
```

## src/main/java/com/campus/reservation/service/UserService.java

```java
package com.campus.reservation.service;

import com.campus.reservation.dto.RegisterRequest;
import com.campus.reservation.entity.*;
import com.campus.reservation.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public void register(RegisterRequest request) {
        if (request.getRole() != Role.STUDENT && request.getRole() != Role.FACULTY) {
            throw new IllegalArgumentException("Choose Student or Faculty.");
        }
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Use a password of at most 72 UTF-8 bytes.");
        }
        User user = new User();
        user.setEmail(normalizeEmail(request.getEmail()));
        if (users.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("An account already uses this email.");
        }
        user.setFullName(request.getFullName().strip());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setDepartment(request.getDepartment().strip());
        user.setIdentifier(request.getIdentifier().strip());
        users.save(user);
    }

    public User require(String email) {
        return users.findByEmail(normalizeEmail(email)).orElseThrow();
    }

    static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
```

## src/main/java/com/campus/reservation/SmartCampusApplication.java

```java
package com.campus.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SmartCampusApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartCampusApplication.class, args);
    }
}
```

## src/main/resources/application-production.properties

```properties
spring.datasource.url=${JDBC_DATABASE_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
server.port=${PORT:8080}
server.forward-headers-strategy=framework
server.servlet.session.cookie.secure=true
spring.thymeleaf.cache=true
```

## src/main/resources/application.properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_campus?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true
spring.datasource.username=root
# Change your_password to your local MySQL password or set SPRING_DATASOURCE_PASSWORD.
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.sql.init.mode=never
spring.thymeleaf.cache=false
server.port=8080
server.error.include-stacktrace=never
server.error.include-message=never
app.booking.open-time=08:00
app.booking.close-time=20:00
app.booking.min-minutes=30
app.booking.max-hours=8
```

## src/main/resources/schema.sql

```sql
CREATE DATABASE IF NOT EXISTS smart_campus CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE smart_campus;

CREATE TABLE IF NOT EXISTS campus_users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'FACULTY', 'STUDENT') NOT NULL,
    department VARCHAR(100),
    identifier VARCHAR(50),
    enabled BIT NOT NULL,
    created_at DATETIME(6) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS facilities (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    type ENUM('AUDITORIUM', 'CLASSROOM', 'LAB', 'SEMINAR_HALL', 'SPORTS') NOT NULL,
    capacity INT NOT NULL,
    location VARCHAR(120) NOT NULL,
    floor INT NOT NULL,
    description VARCHAR(2000),
    amenities VARCHAR(500),
    active BIT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS facility_allowed_roles (
    facility_id BIGINT NOT NULL,
    role ENUM('ADMIN', 'FACULTY', 'STUDENT') NOT NULL,
    PRIMARY KEY (facility_id, role),
    CONSTRAINT fk_allowed_role_facility FOREIGN KEY (facility_id) REFERENCES facilities (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    facility_id BIGINT NOT NULL,
    booking_date DATE NOT NULL,
    start_time TIME(6) NOT NULL,
    end_time TIME(6) NOT NULL,
    purpose VARCHAR(500) NOT NULL,
    expected_attendees INT NOT NULL,
    status ENUM('APPROVED', 'CANCELLED', 'PENDING', 'REJECTED') NOT NULL,
    rejection_reason VARCHAR(500),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    reviewed_by_id BIGINT,
    INDEX idx_booking_facility_date (facility_id, booking_date),
    CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES campus_users (id),
    CONSTRAINT fk_booking_facility FOREIGN KEY (facility_id) REFERENCES facilities (id),
    CONSTRAINT fk_booking_reviewer FOREIGN KEY (reviewed_by_id) REFERENCES campus_users (id)
) ENGINE=InnoDB;
```

## src/main/resources/static/css/style.css

```css
:root {
    color-scheme: light;
    --ink: #153033;
    --muted: #4b6264;
    --paper: #f4f7f5;
    --white: #fff;
    --line: #d7e3df;
    --accent: #146450;
    --accent-dark: #104d40;
    --radius: 14px;
    font: 16px/1.55 "Segoe UI", system-ui, sans-serif;
    color: var(--ink);
    background: var(--paper);
}

* { box-sizing: border-box; }
[hidden] { display: none !important; }
body { margin: 0; min-height: 100vh; display: flex; flex-direction: column; }
h1, h2, p, dl { margin: 0 0 .85rem; }
h1 { font-size: clamp(2rem, 4.5vw, 3.3rem); letter-spacing: -.045em; line-height: 1.08; }
h2 { font-size: 1.3rem; letter-spacing: -.02em; }
p, small, td > span { color: var(--muted); }
a { color: var(--accent-dark); font-weight: 650; text-underline-offset: .2em; }
:focus-visible { outline: 3px solid #c98616; outline-offset: 3px; }
.site-header {
    background: #102d29;
    color: white;
    padding: .85rem max(1rem, calc((100vw - 1160px) / 2));
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: .8rem 1.5rem;
    flex-wrap: wrap;
}
.site-header a { color: white; text-decoration: none; }
.site-header a:hover { text-decoration: underline; }
.site-header nav, .actions, .legend, .inline {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: .6rem 1rem;
}
.site-header nav { font-size: .92rem; }
.brand { display: inline-flex; gap: .65rem; align-items: center; font-size: 1.12rem; white-space: nowrap; }
.brand-icon {
    background: #b9e3cb;
    color: #102d29;
    display: grid;
    place-items: center;
    width: 2.15rem;
    height: 2.15rem;
    border-radius: 8px;
    font-size: .77rem;
    font-weight: 800;
}
.container { width: min(1160px, calc(100% - 2rem)); margin: 2rem auto; flex: 1; }
.site-footer { padding: 1.4rem 1rem; text-align: center; color: var(--muted); border-top: 1px solid var(--line); }
.panel, .table-wrap {
    background: var(--white);
    border: 1px solid var(--line);
    border-radius: var(--radius);
    box-shadow: 0 6px 22px #15303308;
}
.panel { padding: clamp(1rem, 3vw, 1.6rem); }
.hero, .auth-intro {
    padding: clamp(1.5rem, 5vw, 3.5rem);
    background: linear-gradient(130deg, #cde9d9, #e4f0ec 75%);
    border-radius: var(--radius);
}
.hero p, .auth-intro p { max-width: 55ch; }
.eyebrow { font-size: .75rem; font-weight: 750; letter-spacing: .1em; text-transform: uppercase; color: var(--accent-dark); }
.auth-panel { display: grid; grid-template-columns: 1.3fr 1fr; gap: 1rem; align-items: stretch; margin: 2rem auto; max-width: 960px; }
.auth-intro { display: grid; align-content: center; }
.auth-form { padding: clamp(1.3rem, 4vw, 2.2rem); }
.auth-form form + p { margin: 1rem 0 0; }
.page-heading { margin-block-end: 1rem; }
.split, .facility-summary, .calendar-heading { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 1rem; }
.split h1, .calendar-heading h2 { margin: 0; }
.back { display: inline-block; margin-bottom: 1rem; }
.card-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(230px, 100%), 1fr)); gap: 1rem; }
.metrics { margin-top: 1rem; }
.metrics dd { margin: .25rem 0 0; font-size: 2.2rem; font-weight: 760; }
.facility-card h2 { margin-bottom: .35rem; }
.facility-card p { margin-bottom: .45rem; }
.facility-card a { display: inline-block; margin-top: .5rem; }
.facility-icon { display: inline-grid; place-items: center; width: 2.55rem; height: 2.55rem; border-radius: 10px; background: #e3f2eb; margin-bottom: .6rem; }
.filters { display: flex; flex-wrap: wrap; align-items: end; gap: .8rem; margin-bottom: 1.2rem; }
.filters > label { flex: 1 1 120px; }
.form-panel { max-width: 640px; margin-inline: auto; }
.form-stack, .review-form { display: grid; gap: .85rem; }
.form-stack > button { justify-self: start; }
.form-row { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: .8rem; }
label { display: grid; gap: .25rem; font-size: .9rem; font-weight: 650; }
label.inline { gap: .5rem; }
input, select, textarea, button { font: inherit; }
input:not([type=checkbox]), select, textarea {
    width: 100%;
    min-height: 2.55rem;
    border: 1px solid #aabdb8;
    border-radius: 8px;
    background: white;
    color: var(--ink);
    padding: .4rem .65rem;
}
textarea { resize: vertical; }
input[type=checkbox] { accent-color: var(--accent); width: 1rem; height: 1rem; }
fieldset { border: 1px solid var(--line); border-radius: 8px; }
fieldset .inline { display: inline-flex; margin-right: 1rem; }
button, .button {
    display: inline-block;
    border: 1px solid transparent;
    border-radius: 8px;
    padding: .5rem .9rem;
    color: white;
    background: var(--accent);
    font-weight: 700;
    font-size: .9rem;
    cursor: pointer;
    text-decoration: none;
}
button:hover, .button:hover { background: var(--accent-dark); }
button:disabled { opacity: .55; cursor: default; }
.secondary { background: white; color: var(--accent-dark); border-color: #aabdb8; }
.secondary:hover { background: #e3f2eb; }
.nav-button { background: transparent; border-color: #75958b; }
.alert { border: 1px solid currentColor; border-radius: 8px; padding: .7rem .9rem; }
.alert p:last-child { margin-bottom: 0; }
.alert.success { color: #15553d; background: #e6f5e9; }
.alert.error, .field-error { color: #9a2538; }
.alert.error { background: #fcecee; }
.alert.warning { color: #75410e; background: #fff2dc; }
.alert.warning p { color: inherit; }
.empty { padding: 1rem 0; }
.tabs { display: flex; flex-wrap: wrap; gap: .5rem; margin: 0 0 1rem; }
.tabs a { padding: .45rem .75rem; border-radius: 6px; text-decoration: none; }
.tabs [aria-current=page] { background: #dbefe5; }
.table-wrap { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; text-align: left; }
th, td { border-bottom: 1px solid var(--line); padding: .75rem 1rem; vertical-align: top; }
th { background: #eaf3ee; white-space: nowrap; }
td { overflow-wrap: anywhere; }
td p { margin-top: .35rem; margin-bottom: 0; }
tr:last-child td { border: 0; }
.review-form { min-width: 12rem; }
.badge { display: inline-block; border-radius: 99px; padding: .15rem .55rem; font-size: .78rem; font-weight: 750; }
.badge.APPROVED { color: #146144; background: #dff3e7; }
.badge.PENDING { color: #86420d; background: #ffecd6; }
.badge.REJECTED { color: #9c2a3b; background: #fbe3e8; }
.badge.CANCELLED { color: #47566a; background: #e9edf2; }
.calendar-panel { margin-top: 1rem; }
.calendar-panel .legend { margin: .7rem 0 1rem; }
.calendar-panel .fc { --fc-button-bg-color: #146450; --fc-button-border-color: #146450; --fc-button-hover-bg-color: #104d40; }
.calendar-panel .fc a { text-decoration: none; }
.calendar-panel .fc-toolbar-title { font-size: 1.2rem; }
.calendar-panel .fc-toolbar.fc-header-toolbar { flex-wrap: wrap; gap: .6rem; }
@media (max-width: 680px) {
    .auth-panel { grid-template-columns: 1fr; margin: 0; }
    .container { margin-block: 1.2rem; }
    th, td { padding: .6rem; }
    .calendar-panel .fc { font-size: .78rem; }
}
```

## src/main/resources/static/js/booking.js

```javascript
(() => {
    const form = document.querySelector('#booking-form');
    const suggestion = document.querySelector('#use-slot');

    if (suggestion) {
        suggestion.addEventListener('click', () => {
            form.elements.bookingDate.value = suggestion.dataset.date;
            form.elements.startTime.value = suggestion.dataset.start;
            form.elements.endTime.value = suggestion.dataset.end;
        });
        // A suggestion is calculated for the selected facility only.
        form.elements.facilityId.addEventListener('change', () => {
            suggestion.disabled = true;
        });
    }
})();
```

## src/main/resources/static/js/calendar.js

```javascript
(() => {
    const element = document.querySelector('#calendar');
    const rejected = document.querySelector('#show-rejected');
    const error = document.querySelector('#calendar-error');

    function showError(message) {
        error.textContent = message;
        error.hidden = false;
    }

    if (!window.FullCalendar) {
        showError('The calendar could not load. Check your connection and reload the page.');
        return;
    }

    function bookSlot(info) {
        const date = info.dateStr.slice(0, 10);
        const start = info.allDay ? element.dataset.open : info.dateStr.slice(11, 19);
        const [hours, minutes, seconds = 0] = start.split(':').map(Number);
        const endSeconds = hours * 3600 + minutes * 60 + seconds + Number(element.dataset.minutes) * 60;
        const end = [Math.floor(endSeconds / 3600), Math.floor(endSeconds / 60) % 60, endSeconds % 60]
            .map(part => String(part).padStart(2, '0')).join(':');
        if (end.slice(0, 5) > element.dataset.close.slice(0, 5)
                || new Date(date + 'T' + start) <= new Date()) {
            showError('Choose a future slot with enough time before the facility closes.');
            return;
        }
        const url = new URL(element.dataset.booking, window.location.origin);
        url.searchParams.set('bookingDate', date);
        url.searchParams.set('startTime', start);
        url.searchParams.set('endTime', end);
        window.location.assign(url);
    }

    const calendar = new FullCalendar.Calendar(element, {
        initialView: window.matchMedia('(max-width: 620px)').matches ? 'listWeek' : 'timeGridWeek',
        headerToolbar: { left: 'prev,next today', center: 'title', right: 'dayGridMonth,timeGridWeek,timeGridDay,listWeek' },
        buttonText: { dayGridMonth: 'Month', timeGridWeek: 'Week', timeGridDay: 'Day', listWeek: 'List' },
        height: 'auto',
        nowIndicator: true,
        allDaySlot: false,
        slotMinTime: element.dataset.open,
        slotMaxTime: element.dataset.close,
        dateClick: element.dataset.booking ? bookSlot : undefined,
        events(info, success, failure) {
            error.hidden = true;
            const url = new URL(element.dataset.events, window.location.origin);
            url.searchParams.set('start', info.startStr);
            url.searchParams.set('end', info.endStr);
            url.searchParams.set('rejected', rejected.checked);
            const headers = { Accept: 'application/json' };
            const token = document.querySelector('meta[name="csrf-token"]');
            const header = document.querySelector('meta[name="csrf-header"]');
            if (token && header) headers[header.content] = token.content;

            fetch(url, { headers, credentials: 'same-origin' })
                .then(response => {
                    if (!response.ok || response.redirected) throw new Error('Calendar request failed');
                    return response.json();
                })
                .then(success)
                .catch(cause => {
                    showError('Could not load bookings. Refresh the page or sign in again.');
                    failure(cause);
                });
        }
    });
    rejected.addEventListener('change', () => calendar.refetchEvents());
    calendar.render();
})();
```

## src/main/resources/templates/admin/bookings.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Booking queue')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <div class="page-heading"><h1>Booking queue</h1><p>Pending faculty requests appear first.</p></div>
    <form class="panel filters" th:action="@{/admin/bookings}" method="get">
        <label>Status <select name="status"><option value="">All statuses</option>
            <option th:each="s : ${statuses}" th:value="${s}" th:text="${s}" th:selected="${s == status}"></option>
        </select></label>
        <label>Facility <select name="facilityId"><option value="">All facilities</option>
            <option th:each="f : ${facilities}" th:value="${f.id}" th:text="${f.name}" th:selected="${f.id == facilityId}"></option>
        </select></label>
        <label>Date <input type="date" name="date" th:value="${date}"></label>
        <label>Role <select name="role"><option value="">All roles</option>
            <option value="STUDENT" th:selected="${role != null and role.name() == 'STUDENT'}">Student</option>
            <option value="FACULTY" th:selected="${role != null and role.name() == 'FACULTY'}">Faculty</option>
        </select></label>
        <div class="actions"><button type="submit">Apply filters</button><a th:href="@{/admin/bookings}">Reset</a></div>
    </form>
    <p class="empty" th:if="${#lists.isEmpty(bookings)}">No bookings match these filters.</p>
    <div class="table-wrap" th:unless="${#lists.isEmpty(bookings)}"><table>
        <thead><tr><th>Requester</th><th>Facility and time</th><th>Purpose</th><th>Status</th><th>Review</th></tr></thead>
        <tbody><tr th:each="b : ${bookings}">
            <td><strong th:text="${b.user.fullName}"></strong><br><span th:text="${b.user.role}"></span></td>
            <td><strong th:text="${b.facility.name}"></strong><br><span th:text="|${b.bookingDate} · ${b.startTime}–${b.endTime}|"></span></td>
            <td><span th:text="${b.purpose}"></span><br><small th:text="|${b.expectedAttendees} attendees|"></small></td>
            <td><span class="badge" th:classappend="${b.status.name()}" th:text="${b.status}"></span>
                <p th:if="${b.rejectionReason}" th:text="${b.rejectionReason}"></p></td>
            <td><form class="review-form" th:if="${b.status.name() == 'PENDING'}"
                      th:action="@{/admin/bookings/{id}/review(id=${b.id})}" method="post">
                <label>Rejection reason <input name="reason" maxlength="500" placeholder="Optional"></label>
                <div class="actions"><button type="submit" name="approve" value="true">Approve</button>
                    <button type="submit" class="secondary" name="approve" value="false">Reject</button></div>
            </form></td>
        </tr></tbody>
    </table></div>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/admin/facilities.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Manage facilities')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <div class="page-heading split"><h1>Manage facilities</h1><a class="button" th:href="@{/admin/facilities/new}">Add facility</a></div>
    <div class="table-wrap"><table><thead><tr><th>Facility</th><th>Type</th><th>Capacity</th><th>Status</th><th>Actions</th></tr></thead>
    <tbody><tr th:each="f : ${facilities}">
        <td><a th:href="@{/facilities/{id}(id=${f.id})}" th:text="${f.name}"></a><br><span th:text="${f.location}"></span></td>
        <td th:text="${f.type.label}"></td><td th:text="${f.capacity}"></td>
        <td><span class="badge" th:classappend="${f.active ? 'APPROVED' : 'CANCELLED'}" th:text="${f.active ? 'Active' : 'Inactive'}"></span></td>
        <td><div class="actions">
            <a th:href="@{/admin/facilities/{id}/edit(id=${f.id})}">Edit</a>
            <form th:if="${f.active}" th:action="@{/admin/facilities/{id}/deactivate(id=${f.id})}" method="post">
                <button class="secondary" type="submit">Deactivate</button></form>
        </div></td>
    </tr></tbody></table></div>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/admin/facility-form.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Facility editor')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <a class="back" th:href="@{/admin/facilities}">← Manage facilities</a>
    <section class="panel form-panel">
    <h1 th:text="${editId == null ? 'Add facility' : 'Edit facility'}"></h1>
    <form class="form-stack" th:action="${editId == null} ? @{/admin/facilities} : @{/admin/facilities/{id}(id=${editId})}"
          th:object="${facility}" method="post">
        <p class="alert error" role="alert" th:each="message : ${#fields.globalErrors()}" th:text="${message}"></p>
        <label>Facility name<input type="text" th:field="*{name}" maxlength="120" required>
            <span class="field-error" th:errors="*{name}"></span></label>
        <label>Type <select th:field="*{type}" required><option value="">Choose a type</option>
            <option th:each="item : ${types}" th:value="${item}" th:text="${item.label}"></option>
        </select><span class="field-error" th:errors="*{type}"></span></label>
        <div class="form-row">
        <label>Capacity<input type="number" th:field="*{capacity}" min="1" required>
            <span class="field-error" th:errors="*{capacity}"></span></label>
        <label>Floor<input type="number" th:field="*{floor}" required>
            <span class="field-error" th:errors="*{floor}"></span></label>
        </div>
        <label>Building or location<input type="text" th:field="*{location}" maxlength="120" required>
            <span class="field-error" th:errors="*{location}"></span></label>
        <label>Description <textarea th:field="*{description}" maxlength="2000" rows="3"></textarea>
            <span class="field-error" th:errors="*{description}"></span></label>
        <label>Amenities<input type="text" th:field="*{amenities}" maxlength="500">
            <span class="field-error" th:errors="*{amenities}"></span></label>
        <fieldset><legend>Allowed booking roles</legend>
            <label class="inline" th:each="r : ${roles}">
                <input type="checkbox" th:field="*{allowedRoles}" th:value="${r}">
                <span th:text="${r.name() == 'STUDENT' ? 'Student' : 'Faculty'}"></span>
            </label><span class="field-error" th:errors="*{allowedRoles}"></span>
        </fieldset>
        <label class="inline"><input type="checkbox" th:field="*{active}"> Active</label>
        <button type="submit">Save facility</button>
    </form>
    </section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/bookings/my-bookings.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('My bookings')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <div class="page-heading split"><h1>My bookings</h1><a class="button" th:href="@{/bookings/new}">New booking</a></div>
    <nav class="tabs" aria-label="Booking history">
        <a th:each="option : ${ {'upcoming', 'past', 'all'} }"
           th:href="@{/bookings/mine(tab=${option})}" th:attr="aria-current=${option == tab ? 'page' : null}"
           th:text="${#strings.capitalize(option)}"></a>
    </nav>
    <p class="empty" th:if="${#lists.isEmpty(bookings)}">No bookings in this view.</p>
    <div class="table-wrap" th:unless="${#lists.isEmpty(bookings)}"><table>
        <thead><tr><th>Facility</th><th>Date and time</th><th>Purpose</th><th>Status</th><th>Action</th></tr></thead>
        <tbody><tr th:each="b : ${bookings}">
            <td th:text="${b.facility.name}"></td>
            <td><span th:text="${b.bookingDate}"></span><br><span th:text="|${b.startTime}–${b.endTime}|"></span></td>
            <td th:text="${b.purpose}"></td>
            <td><span class="badge" th:classappend="${b.status.name()}" th:text="${b.status}"></span>
                <p th:if="${b.rejectionReason}" th:text="${b.rejectionReason}"></p></td>
            <td><form th:if="${b.cancellable}" th:action="@{/bookings/{id}/cancel(id=${b.id})}" method="post">
                <button class="secondary" type="submit">Cancel</button></form></td>
        </tr></tbody>
    </table></div>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/bookings/new.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('New')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="panel form-panel">
    <h1>Request a booking</h1>
    <p th:text="|Operating hours ${hours.openTime()}–${hours.closeTime()} · ${hours.minMinutes()} minutes to ${hours.maxHours()} hours|"></p>
    <div class="alert warning" th:if="${clash}" role="alert">
        <p th:text="${clash}"></p>
        <p th:if="${suggestion}" th:text="|Next available slot: ${suggestion.date()} · ${suggestion.startTime()}–${suggestion.endTime()}|"></p>
        <p th:unless="${suggestion}">No matching slot was found in the next 14 days.</p>
        <button type="submit" form="booking-form" id="use-slot" th:if="${suggestion}"
            th:data-date="${suggestion.date()}" th:data-start="${suggestion.startTime()}" th:data-end="${suggestion.endTime()}">Book this slot</button>
    </div>
    <p class="empty" th:if="${#lists.isEmpty(facilities)}">There are no active facilities available for your role.</p>
    <form id="booking-form" class="form-stack" th:action="@{/bookings}" th:object="${booking}" method="post">
        <p class="alert error" role="alert" th:each="message : ${#fields.globalErrors()}" th:text="${message}"></p>
        <label>Facility <select th:field="*{facilityId}" required>
            <option value="">Choose a facility</option>
            <option th:each="f : ${facilities}" th:value="${f.id}" th:text="${f.name + ' · capacity ' + f.capacity}"></option>
        </select><span class="field-error" th:errors="*{facilityId}"></span></label>
        <label>Booking date<input type="date" th:field="*{bookingDate}" required>
            <span class="field-error" th:errors="*{bookingDate}"></span></label>
        <div class="form-row">
        <label>Start time<input type="time" th:field="*{startTime}" step="1" required>
            <span class="field-error" th:errors="*{startTime}"></span></label>
        <label>End time<input type="time" th:field="*{endTime}" step="1" required>
            <span class="field-error" th:errors="*{endTime}"></span></label>
        </div>
        <label>Purpose <textarea th:field="*{purpose}" maxlength="500" rows="3" required></textarea>
            <span class="field-error" th:errors="*{purpose}"></span></label>
        <label>Expected attendees<input type="number" th:field="*{expectedAttendees}" min="1" required>
            <span class="field-error" th:errors="*{expectedAttendees}"></span></label>
        <button type="submit" th:disabled="${#lists.isEmpty(facilities)}">Submit request</button>
    </form>
    </section>
    <script defer th:src="@{/js/booking.js}"></script>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/dashboard-admin.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Admin dashboard')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="hero">
        <p class="eyebrow">Administration</p>
        <h1>Campus overview</h1>
        <div class="actions"><a class="button" th:href="@{/admin/bookings}">Review bookings</a>
            <a class="button secondary" th:href="@{/admin/facilities}">Manage facilities</a></div>
    </section>
    <dl class="card-grid metrics">
        <div class="panel" th:each="metric : ${metrics}"><dt th:text="${metric.key}"></dt><dd th:text="${metric.value}"></dd></div>
    </dl>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/dashboard-faculty.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Dashboard')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="hero">
        <p class="eyebrow">faculty dashboard</p>
        <h1 th:text="|Welcome, ${user.fullName}|">Welcome</h1>
        <p>Request classrooms, labs, seminar halls, and auditoriums. Faculty requests receive priority in the review queue.</p>
        <div class="actions"><a class="button" th:href="@{/facilities}">Browse facilities</a>
            <a class="button secondary" th:href="@{/bookings/mine}">My bookings</a></div>
    </section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/dashboard-student.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Dashboard')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="hero">
        <p class="eyebrow">student dashboard</p>
        <h1 th:text="|Welcome, ${user.fullName}|">Welcome</h1>
        <p>Request student-access classrooms, seminar halls, auditoriums, and indoor sports facilities.</p>
        <div class="actions"><a class="button" th:href="@{/facilities}">Browse facilities</a>
            <a class="button secondary" th:href="@{/bookings/mine}">My bookings</a></div>
    </section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/error/400.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Invalid request')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="hero"><h1>Invalid request</h1><p>Check the information you entered and try again.</p>
        <a class="button" th:href="@{/}">Back to Smart Campus</a></section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/error/403.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Access denied')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="hero"><h1>Access denied</h1><p>Your account does not have access to this page, or your session expired.</p>
        <a class="button" th:href="@{/}">Back to Smart Campus</a></section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/error/404.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Page not found')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="hero"><h1>Page not found</h1><p>The page or resource could not be found.</p>
        <a class="button" th:href="@{/}">Back to Smart Campus</a></section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/error/500.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Something went wrong')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="hero"><h1>Something went wrong</h1><p>We could not complete your request. Please try again in a moment.</p>
        <a class="button" th:href="@{/}">Back to Smart Campus</a></section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/facilities/details.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Details')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <a class="back" th:href="@{/facilities}">← All facilities</a>
    <section class="panel facility-summary">
        <div><p class="eyebrow" th:text="${facility.type.label}"></p>
        <h1 th:text="${facility.name}"></h1>
        <p th:text="${facility.description}"></p>
        <p th:text="|${facility.location} · Floor ${facility.floor} · Capacity ${facility.capacity}|"></p>
        <p th:if="${facility.amenities != null and !facility.amenities.isBlank()}" th:text="|Amenities: ${facility.amenities}|"></p>
        <p th:unless="${bookable}" th:text="${facility.active ? 'Booking access depends on your account role.' : 'This facility is inactive.'}"></p></div>
        <a class="button" th:if="${bookable}" th:href="@{/bookings/new(facilityId=${facility.id})}">Book this facility</a>
    </section>
    <section class="panel calendar-panel">
        <div class="calendar-heading"><h2>Booking calendar</h2>
            <label class="inline"><input type="checkbox" id="show-rejected"> Show rejected</label></div>
        <div class="legend"><span class="badge APPROVED">Approved</span><span class="badge PENDING">Pending</span><span class="badge REJECTED">Rejected</span></div>
        <p id="calendar-error" class="alert error" role="alert" hidden></p>
        <div id="calendar"
            th:data-events="@{/api/facilities/{id}/events(id=${facility.id})}"
            th:data-booking="${bookable} ? @{/bookings/new(facilityId=${facility.id})} : ''"
            th:data-open="${hours.openTime()}" th:data-close="${hours.closeTime()}"
            th:data-minutes="${hours.minMinutes()}"></div>
    </section>
    <script defer src="https://cdn.jsdelivr.net/npm/fullcalendar@6.1.15/index.global.min.js"></script>
    <script defer th:src="@{/js/calendar.js}"></script>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/facilities/list.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('List')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <div class="page-heading"><h1>Find a facility</h1><p>Search campus spaces and check availability.</p></div>
    <form class="panel filters" th:action="@{/facilities}" method="get">
        <label>Search <input name="q" type="search" th:value="${q}" placeholder="Name or building"></label>
        <label>Type <select name="type"><option value="">All types</option>
            <option th:each="item : ${types}" th:value="${item}" th:text="${item.label}" th:selected="${item == type}"></option>
        </select></label>
        <label>Minimum capacity <input name="capacity" type="number" min="1" th:value="${capacity}"></label>
        <label>Available on <input name="date" type="date" th:value="${date}"></label>
        <label>From <input name="start" type="time" th:value="${start}"></label>
        <label>Until <input name="end" type="time" th:value="${end}"></label>
        <div class="actions"><button type="submit">Apply filters</button><a th:href="@{/facilities}">Reset</a></div>
    </form>
    <p class="empty" th:if="${#lists.isEmpty(facilities) and error == null}">No facilities match these filters.</p>
    <div class="card-grid">
        <article class="panel facility-card" th:each="f : ${facilities}">
            <span class="facility-icon" aria-hidden="true" th:text="${f.type.icon}"></span>
            <p class="eyebrow" th:text="${f.type.label}"></p>
            <h2 th:text="${f.name}"></h2>
            <p th:text="|${f.location} · Floor ${f.floor}|"></p>
            <p th:text="|Capacity ${f.capacity}|"></p>
            <a th:href="@{/facilities/{id}(id=${f.id})}">View schedule <span aria-hidden="true">→</span></a>
        </article>
    </div>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/layout/base.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:fragment="head(title)">
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta th:if="${_csrf != null}" name="csrf-token" th:content="${_csrf.token}">
    <meta th:if="${_csrf != null}" name="csrf-header" th:content="${_csrf.headerName}">
    <title th:text="${title + ' | Smart Campus'}">Smart Campus</title>
    <link rel="stylesheet" th:href="@{/css/style.css}">
</head>
<body>
<header class="site-header" th:fragment="navbar">
    <a class="brand" th:href="@{/}"><span class="brand-icon" aria-hidden="true">SC</span> Smart Campus</a>
    <nav aria-label="Main navigation">
        <a sec:authorize="isAuthenticated()" th:href="@{/dashboard}">Dashboard</a>
        <a sec:authorize="isAuthenticated()" th:href="@{/facilities}">Facilities</a>
        <a sec:authorize="hasAnyRole('STUDENT','FACULTY')" th:href="@{/bookings/mine}">My Bookings</a>
        <a sec:authorize="hasRole('ADMIN')" th:href="@{/admin/bookings}">Booking Queue</a>
        <a sec:authorize="hasRole('ADMIN')" th:href="@{/admin/facilities}">Manage Facilities</a>
        <a sec:authorize="isAnonymous()" th:href="@{/login}">Sign in</a>
        <a sec:authorize="isAnonymous()" th:href="@{/register}">Register</a>
        <form sec:authorize="isAuthenticated()" th:action="@{/logout}" method="post">
            <button class="nav-button" type="submit">Sign out</button>
        </form>
    </nav>
</header>
<div th:fragment="alerts">
    <p th:if="${success}" th:text="${success}" class="alert success" role="status"></p>
    <p th:if="${error}" th:text="${error}" class="alert error" role="alert"></p>
</div>
<footer class="site-footer" th:fragment="footer">Smart Campus Facility Reservation System</footer>
</body>
</html>
```

## src/main/resources/templates/login.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Sign in')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="auth-panel">
        <div class="auth-intro">
            <p class="eyebrow">Campus reservations</p>
            <h1>Book a campus space</h1>
            <p>Reserve classrooms, seminar halls, laboratories, auditoriums, and indoor sports facilities.</p>
        </div>
        <div class="panel auth-form">
            <h2>Sign in</h2>
            <p th:if="${param.error}" class="alert error" role="alert">Sign-in failed. Check your email and password.</p>
            <p th:if="${param.logout}" class="alert success" role="status">You signed out.</p>
            <form class="form-stack" th:action="@{/login}" method="post">
                <label>Email <input name="username" type="email" autocomplete="username" required></label>
                <label>Password <input name="password" type="password" autocomplete="current-password" required></label>
                <button type="submit">Sign in</button>
            </form>
            <p>New here? <a th:href="@{/register}">Create an account</a></p>
        </div>
    </section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/main/resources/templates/register.html

```html
<!doctype html>
<html lang="en" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{layout/base :: head('Register')}"></head>
<body>
<header th:replace="~{layout/base :: navbar}"></header>
<main class="container">
    <div th:replace="~{layout/base :: alerts}"></div>
    <section class="panel form-panel">
    <h1>Create an account</h1>
    <p>Register as a student or faculty member to request campus facilities.</p>
    <form class="form-stack" th:action="@{/register}" th:object="${registration}" method="post">
        <p class="alert error" role="alert" th:each="message : ${#fields.globalErrors()}" th:text="${message}"></p>
        <label>Full name<input type="text" th:field="*{fullName}" autocomplete="name" maxlength="100" required>
            <span class="field-error" th:errors="*{fullName}"></span></label>
        <label>Email<input type="email" th:field="*{email}" autocomplete="email" maxlength="254" required>
            <span class="field-error" th:errors="*{email}"></span></label>
        <label>Password <input type="password" name="password" autocomplete="new-password" minlength="8" maxlength="72" required>
            <span class="field-error" th:errors="*{password}"></span></label>
        <label>Account type <select th:field="*{role}" required>
            <option value="">Choose a role</option><option value="STUDENT">Student</option><option value="FACULTY">Faculty</option>
        </select><span class="field-error" th:errors="*{role}"></span></label>
        <label>Department<input type="text" th:field="*{department}" maxlength="100" required>
            <span class="field-error" th:errors="*{department}"></span></label>
        <label>Roll number or employee ID<input type="text" th:field="*{identifier}" maxlength="50" required>
            <span class="field-error" th:errors="*{identifier}"></span></label>
        <button type="submit">Create account</button>
    </form>
    <p>Already registered? <a th:href="@{/login}">Sign in</a></p>
    </section>
</main>
<footer th:replace="~{layout/base :: footer}"></footer>
</body>
</html>
```

## src/test/java/com/campus/reservation/service/ClashDetectionServiceTest.java

```java
package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.SlotSuggestion;
import com.campus.reservation.entity.*;
import com.campus.reservation.repository.BookingRepository;
import java.time.*;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ClashDetectionServiceTest {
    private static final LocalDate DAY = LocalDate.of(2030, 5, 6);
    private static final Long FACILITY = 1L;
    private static final Set<BookingStatus> BLOCKING = Set.of(BookingStatus.PENDING, BookingStatus.APPROVED);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final ClashDetectionService service = new ClashDetectionService(bookings,
            new AppProperties(LocalTime.of(8, 0), LocalTime.of(20, 0), 30, 8));

    @Test
    void reportsOverlapWithPendingOrApprovedBooking() {
        modelOverlapWith(booking("09:00", "10:00"));
        assertTrue(service.overlaps(FACILITY, DAY, LocalTime.of(9, 30), LocalTime.of(10, 30)));
    }

    @Test
    void acceptsAdjacentSlotsOnBothSides() {
        modelOverlapWith(booking("09:00", "10:00"));
        assertFalse(service.overlaps(FACILITY, DAY, LocalTime.of(8, 0), LocalTime.of(9, 0)));
        assertFalse(service.overlaps(FACILITY, DAY, LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    @Test
    void suggestsFirstGapThatFitsTheFullDuration() {
        stubSchedule(booking("09:00", "10:00"), booking("10:30", "11:30"), booking("12:30", "13:00"));
        SlotSuggestion expected = new SlotSuggestion(DAY, LocalTime.of(11, 30), LocalTime.of(12, 30));
        assertEquals(expected, service.nextSlot(FACILITY, DAY.atTime(9, 30), Duration.ofHours(1)).orElseThrow());
    }

    @Test
    void continuesAtOpeningTimeWhenTheRequestedDayIsFull() {
        stubSchedule(booking("18:30", "19:45"));
        SlotSuggestion expected = new SlotSuggestion(DAY.plusDays(1), LocalTime.of(8, 0), LocalTime.of(9, 0));
        assertEquals(expected, service.nextSlot(FACILITY, DAY.atTime(19, 0), Duration.ofHours(1)).orElseThrow());
    }

    @Test
    void stopsAtTheFourteenDaySearchLimit() {
        var schedule = java.util.stream.IntStream.rangeClosed(0, 14).mapToObj(offset -> {
            Booking occupied = booking("08:00", "20:00");
            occupied.setBookingDate(DAY.plusDays(offset));
            return occupied;
        }).toArray(Booking[]::new);
        stubSchedule(schedule);
        assertTrue(service.nextSlot(FACILITY, DAY.atTime(9, 0), Duration.ofHours(1)).isEmpty());
    }

    private void modelOverlapWith(Booking existing) {
        when(bookings.hasOverlap(eq(FACILITY), eq(DAY), any(LocalTime.class), any(LocalTime.class), eq(BLOCKING)))
                .thenAnswer(call -> existing.getStartTime().isBefore(call.getArgument(3))
                        && existing.getEndTime().isAfter(call.getArgument(2)));
    }

    private void stubSchedule(Booking... schedule) {
        when(bookings.findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
                FACILITY, DAY, DAY.plusDays(14), BLOCKING)).thenReturn(List.of(schedule));
    }

    private Booking booking(String start, String end) {
        Booking booking = new Booking();
        booking.setBookingDate(DAY);
        booking.setStartTime(LocalTime.parse(start));
        booking.setEndTime(LocalTime.parse(end));
        return booking;
    }
}
```
