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
