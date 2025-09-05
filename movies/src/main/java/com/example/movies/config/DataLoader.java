package com.example.movies.config;

import com.example.movies.domain.Movie;
import com.example.movies.domain.MovieType;
import com.example.movies.domain.Role;
import com.example.movies.domain.User;
import com.example.movies.repo.MovieRepository;
import com.example.movies.repo.RoleRepository;
import com.example.movies.repo.UserRepo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.InputStream;
import java.util.*;

@Component
public class DataLoader implements org.springframework.boot.CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final RoleRepository roleRepo;
    private final UserRepo userRepo;
    private final MovieRepository movieRepo;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(RoleRepository roleRepo, UserRepo userRepo, MovieRepository movieRepo, PasswordEncoder passwordEncoder) {
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.movieRepo = movieRepo;
        this.passwordEncoder = passwordEncoder;
    }

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (!seedEnabled) {
            log.info("Seeding disabled. Skipping.");
            return;
        }
        seedRoles();
        seedAdmin();
        seedMoviesFromJson("data.json"); // classpath: src/main/resources/data.json
    }

    private void seedRoles() {
        createRoleIfMissing("USER");
        createRoleIfMissing("ADMIN");
    }

    private void createRoleIfMissing(String name) {
        if (!roleRepo.existsByName(name)) {
            Role r = new Role();
            r.setName(name);
            roleRepo.save(r);
            log.info("Role created: {}", name);
        }
    }

    private void seedAdmin() {
        final String adminUsername = "admin";
        if (userRepo.existsByUsername(adminUsername)) return;

        Role adminRole = roleRepo.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("ADMIN role missing"));

        User u = new User();
        u.setUsername(adminUsername);
        u.setPassword(passwordEncoder.encode("admin123")); // Admin şifresi
        u.setEmail("admin@movies.com"); // Email alanı gerekli
        u.setRole(adminRole);
        userRepo.save(u);
        log.info("Admin user created: {}", adminUsername);
    }

    private void seedMoviesFromJson(String classpathFile) {
        try (InputStream is = new ClassPathResource(classpathFile).getInputStream()) {
            List<Map<String, Object>> items = objectMapper.readValue(is, new TypeReference<>() {});
            int inserted = 0, skipped = 0;

            for (Map<String, Object> m : items) {
                String title = str(m.get("Title"));
                Integer year = intv(m.get("Year"));
                if (title == null || year == null) {
                    log.warn("Skipping movie due to missing title or year: {}", m);
                    skipped++;
                    continue;
                }

                if (movieRepo.existsByTitleAndYear(title, String.valueOf(year))) {
                    skipped++;
                    continue;
                }

                Movie mv = new Movie();
                mv.setTitle(title);
                mv.setYear(String.valueOf(year));
                mv.setDirector(str(m.get("Director")));
                mv.setWriter(str(m.get("Writer")));
                mv.setImdbRating(parseDouble(m.get("imdbRating")));
                
                String typeStr = str(m.get("Type"));
                if (typeStr != null) {
                    try {
                        mv.setType(MovieType.valueOf(typeStr.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        log.warn("Unknown movie type: {}, setting to MOVIE", typeStr);
                        mv.setType(MovieType.MOVIE);
                    }
                }
                movieRepo.save(mv);
                inserted++;
            }
            log.info("Movies seeded. inserted={}, skipped={}", inserted, skipped);
        } catch (Exception e) {
            log.error("Movie seeding failed for file: {}", classpathFile, e);
        }
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o).trim();
    }

    private static Integer intv(Object o) {
        try {
            return o == null ? null : Integer.valueOf(String.valueOf(o).replaceAll("\\D", ""));
        } catch (Exception e) {
            log.warn("Failed to parse integer: {}", o, e);
            return null;
        }
    }

    private static Double parseDouble(Object o) {
        try {
            return o == null ? null : Double.valueOf(String.valueOf(o));
        } catch (Exception e) {
            log.warn("Failed to parse double: {}", o, e);
            return null;
        }
    }

    public static Logger getLog() {
        return log;
    }

    public RoleRepository getRoleRepo() {
        return roleRepo;
    }

    public UserRepo getUserRepo() {
        return userRepo;
    }

    public MovieRepository getMovieRepo() {
        return movieRepo;
    }

    public PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public boolean isSeedEnabled() {
        return seedEnabled;
    }

    public void setSeedEnabled(boolean seedEnabled) {
        this.seedEnabled = seedEnabled;
    }
}