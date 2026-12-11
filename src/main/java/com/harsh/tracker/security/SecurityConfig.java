package com.harsh.tracker.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.PUT, "/api/incidents/*/assignee/*").hasRole("LEAD")
                .requestMatchers("/login.html", "/common.js", "/style.css").permitAll()
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login.html").loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true).failureUrl("/login.html?error").permitAll())
            .logout(l -> l.logoutSuccessUrl("/login.html").permitAll())
            .csrf(csrf -> csrf.spa())
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService users(JdbcTemplate db) {
        return name -> db.query("SELECT id, name, password_hash, role FROM users WHERE name = ?",
                (rs, i) -> new AppUser(rs.getInt("id"), rs.getString("name"),
                    rs.getString("password_hash"), rs.getString("role")), name)
            .stream().findFirst()
            .orElseThrow(() -> new UsernameNotFoundException(name));
    }

    // Gives seeded users a hashed password on first start, so none is stored in the code
    @Bean
    ApplicationRunner seedPasswords(JdbcTemplate db, PasswordEncoder encoder,
                                    @Value("${app.seed-password}") String password) {
        return args -> {
            for (Integer id : db.queryForList("SELECT id FROM users WHERE password_hash IS NULL", Integer.class)) {
                db.update("UPDATE users SET password_hash = ? WHERE id = ?", encoder.encode(password), id);
            }
        };
    }
}
