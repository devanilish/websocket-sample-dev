package com.example.websocket.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    @Test
    void usersServiceContainsAlice() {
        UserDetailsService userDetailsService = securityConfig.users();
        UserDetails alice = userDetailsService.loadUserByUsername("alice");
        assertEquals("alice", alice.getUsername());
        assertTrue(alice.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void usersServiceContainsBob() {
        UserDetailsService userDetailsService = securityConfig.users();
        UserDetails bob = userDetailsService.loadUserByUsername("bob");
        assertEquals("bob", bob.getUsername());
        assertTrue(bob.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void usersServiceContainsCharlie() {
        UserDetailsService userDetailsService = securityConfig.users();
        UserDetails charlie = userDetailsService.loadUserByUsername("charlie");
        assertEquals("charlie", charlie.getUsername());
        assertTrue(charlie.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void usersServiceReturnsThreeUsers() {
        UserDetailsService userDetailsService = securityConfig.users();
        assertNotNull(userDetailsService.loadUserByUsername("alice"));
        assertNotNull(userDetailsService.loadUserByUsername("bob"));
        assertNotNull(userDetailsService.loadUserByUsername("charlie"));
    }
}
