package com.example.movies.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnProperty(name = "hbase.users.enabled", havingValue = "true", matchIfMissing = false)
public class HBaseUserDetailsService implements UserDetailsService {
    private final HBaseUserService userService;

    public HBaseUserDetailsService(HBaseUserService userService) {
        this.userService = userService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var r = userService.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("not found"));
        GrantedAuthority ga = new SimpleGrantedAuthority("ROLE_" + r.role());
        return org.springframework.security.core.userdetails.User.withUsername(r.username())
                .password(r.bcryptPassword())
                .authorities(List.of(ga))
                .build();
    }
}
 