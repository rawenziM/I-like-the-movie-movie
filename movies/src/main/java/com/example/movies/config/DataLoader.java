// src/main/java/com/example/movies/config/DataLoader.java
package com.example.movies.config;

import com.example.movies.domain.Role;
import com.example.movies.domain.User;
import com.example.movies.repo.RoleRepository;
import com.example.movies.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

  private final RoleRepository roleRepo;
  private final UserRepo userRepo;
  private final PasswordEncoder encoder;

  @Override public void run(String... args) {
    roleRepo.findByName("USER").orElseGet(() -> roleRepo.save(Role.builder().name("USER").build()));
    Role admin = roleRepo.findByName("ADMIN").orElseGet(() -> roleRepo.save(Role.builder().name("ADMIN").build()));

    if (!userRepo.existsByUsername("admin")) {
      User u = new User();
      u.setUsername("admin");
      u.setEmail("admin@local");
      u.setPassword(encoder.encode("admin123")); // BCrypt
      u.setRole(admin);
      userRepo.save(u);
      log.info("Admin user created: admin / admin123");
    }
  }
}
