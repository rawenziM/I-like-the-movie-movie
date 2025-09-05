package com.example.movies.service;

import com.example.movies.repo.UserRepo;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import static org.springframework.security.core.authority.AuthorityUtils.createAuthorityList;   

@Service
public class DbUserDetailsService implements UserDetailsService {
  private final UserRepo repo;
  public DbUserDetailsService(UserRepo repo){ this.repo = repo; } 

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    var u = repo.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("user not found"));
    return new org.springframework.security.core.userdetails.User(
        u.getUsername(), u.getPassword(), createAuthorityList("ROLE_" + u.getRole().toString()));
  }
}