package com.example.movies.config;

import com.example.movies.service.HBaseUserService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "hbase.users.enabled", havingValue = "true", matchIfMissing = false)
public class HBaseUserSeeder implements CommandLineRunner {
    private final HBaseUserService userService;

    public HBaseUserSeeder(HBaseUserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) throws Exception {
        userService.seedDefaultUsers();
    }
}
