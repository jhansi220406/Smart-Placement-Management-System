package com.placement.config;

import com.placement.repository.StudentRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    private final StudentRepository students;

    public DatabaseUserDetailsService(StudentRepository students) {
        this.students = students;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var account = students.findByEmail(email.toLowerCase())
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));

        return User.withUsername(account.getEmail())
            .password(account.getPassword())
            .roles(account.getRole().name())
            .build();
    }
}
