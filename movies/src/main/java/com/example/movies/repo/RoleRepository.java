package com.example.movies.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.movies.domain.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
    boolean existsByName(String name);
}
