package com.example.demo.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security Configuration
 * Configures JWT-based stateless authentication for the application.
 * Enables role-based access control and CORS.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Configure HTTP security for the application
     * - Disable CSRF (stateless API)
     * - Enable CORS
     * - Set stateless session management
     * - Add JWT filter
     * - Configure endpoint authorization
     *
     * @param http HTTP security object
     * @return configured SecurityFilterChain
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF as we're using JWT (stateless)
                .csrf(csrf -> csrf.disable())
                // Enable CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Stateless session management
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Configure endpoint authorization
                // Order matters: more specific patterns first!
                .authorizeHttpRequests(authz -> authz
                        // Public endpoints - no authentication required
                        .requestMatchers(
                                "/students",  // Register student
                                "/teachers",  // Register teacher
                                "/students/login",  // Student login
                                "/teachers/login",  // Teacher login
                                "/teachers/*",  // Get teacher info by ID (needed for fetching creator names)
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        // Student endpoints - MUST be MORE SPECIFIC and come BEFORE general /questions/**!
                        .requestMatchers(
                                "/questions/examattempt/**"  // Students can fetch questions for exam attempts (VERY SPECIFIC)
                        ).hasRole("STUDENT")
                        // Teacher endpoints - requires TEACHER role (MUST come before shared /exams/**)
                        .requestMatchers(
                                "/teachers/**"  // All teacher endpoints (includes exams, results, questions)
                        ).hasRole("TEACHER")
                        // Teacher questions endpoints
                        .requestMatchers(
                                "/questions/exam/**",  // Teacher can fetch or add questions by exam ID
                                "/questions/**"  // Teacher can perform any other question operations including delete
                        ).hasRole("TEACHER")
                        // Teacher exam delete
                        .requestMatchers(
                                "/exams/id/**"  // Teacher can delete exams by ID (SPECIFIC pattern)
                        ).hasRole("TEACHER")
                        // Other student endpoints
                        .requestMatchers(
                                "/students/*/attempts/**",
                                "/exam-attempts/**",
                                "/examAttempt/**"  // Students can submit attempts and view results
                        ).hasRole("STUDENT")
                        // Both Student and Teacher can view exams list (general GET access)
                        .requestMatchers(
                                "/exams/**"
                        ).hasAnyRole("STUDENT", "TEACHER")
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                // Add JWT filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configure CORS settings
     *
     * @return CorsConfigurationSource with allowed origins and methods
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Create AuthenticationManager bean
     *
     * @param authConfig authentication configuration
     * @return AuthenticationManager
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
