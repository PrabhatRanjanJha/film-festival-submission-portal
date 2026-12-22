package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.Instant;

/** Sample data for local demos. Password for every account: Password123 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final FestivalRepository festivals;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, FestivalRepository festivals, PasswordEncoder encoder) {
        this.users = users;
        this.festivals = festivals;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        User organizer = user("Olivia Organizer", "organizer@fest.test", Role.ORGANIZER);
        user("Ravi Reviewer", "reviewer1@fest.test", Role.REVIEWER);
        user("Sana Reviewer", "reviewer2@fest.test", Role.REVIEWER);
        user("Farah Filmmaker", "filmmaker@fest.test", Role.FILMMAKER);
        if (festivals.count() == 0) {
            festivals.save(new Festival("Bengaluru Film Festival", Instant.parse("2027-12-31T18:00:00Z"), organizer));
        }
    }

    private User user(String name, String email, Role role) {
        return users.findByEmail(email).orElseGet(() ->
                users.save(new User(name, email, encoder.encode("Password123"), role)));
    }
}