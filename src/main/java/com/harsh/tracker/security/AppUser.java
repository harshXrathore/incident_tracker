package com.harsh.tracker.security;

import java.util.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public record AppUser(int id, String name, String hash, String role) implements UserDetails {
    public String getUsername() { return name; }
    public String getPassword() { return hash; }
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }
    public boolean isLead() { return role.equals("LEAD"); }
}
