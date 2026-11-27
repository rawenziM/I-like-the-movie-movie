package com.example.movies.service;

import com.example.movies.repo.HBaseUserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@ConditionalOnProperty(prefix = "hbase", name = "enabled", havingValue = "true")
public class HBaseUserService {
    private final HBaseUserRepository repo;
    private final PasswordEncoder passwordEncoder;

    public HBaseUserService(HBaseUserRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    public void seedDefaultUsers() {
        try {
            repo.ensureTable();
            repo.upsert("admin", passwordEncoder.encode("admin123"), "ADMIN");
            repo.upsert("user", passwordEncoder.encode("123456"), "USER");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<HBaseUserRepository.UserRow> findByUsername(String username) {
        try {
            return repo.findByUsername(username);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
