package com.example.websocket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration for the chat application.
 *
 * <p>Configures form-based authentication with three in-memory users
 * (alice, bob, charlie) and permits unauthenticated access to static
 * resources while requiring authentication for all other endpoints.
 * CSRF protection is disabled for WebSocket endpoints since STOMP
 * handles its own security.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Defines the HTTP security filter chain.
     *
     * <ul>
     *   <li>Permits public access to {@code /}, {@code /index.html}, and static assets.</li>
     *   <li>Requires authentication for all other requests.</li>
     *   <li>Enables default form login.</li>
     *   <li>Disables CSRF for {@code /ws/**} endpoints.</li>
     * </ul>
     *
     * @param http the {@link HttpSecurity} to configure
     * @return the built {@link SecurityFilterChain}
     * @throws Exception if an error occurs during configuration
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/css/**", "/js/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/ws/**")
                );
        return http.build();
    }

    /**
     * Provides an in-memory user store with three predefined users.
     *
     * <p>All users have the {@code USER} role and the password {@code "password"}.
     *
     * @return a {@link UserDetailsService} backed by an in-memory store
     */
    @Bean
    public UserDetailsService users() {
        UserDetails user1 = User.withDefaultPasswordEncoder()
                .username("alice").password("password").roles("USER").build();
        UserDetails user2 = User.withDefaultPasswordEncoder()
                .username("bob").password("password").roles("USER").build();
                UserDetails user3 = User.withDefaultPasswordEncoder()
                .username("charlie").password("password").roles("USER").build();
        return new InMemoryUserDetailsManager(user1, user2, user3);
    }
}
