package com.carechoice.backend.identity;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for CareChoice.
 */
@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            // Registration is public.
            // Other POST requests require CSRF protection.
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/auth/register")
            )

            .authorizeHttpRequests(auth -> auth

                // Allow error dispatches.
                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                // Public registration and login.
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/admin/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/csrf"
                ).permitAll()

                // Patient account information.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/me"
                ).hasRole("PATIENT")

                // Patient doctor directory.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctors",
                    "/api/doctors/*"
                ).hasRole("PATIENT")

                // Doctor schedules.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctors/*/availability"
                ).hasRole("PATIENT")

                // Available appointment slots.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctors/*/slots"
                ).hasRole("PATIENT")

                // Patient appointment booking.
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/appointments"
                ).hasRole("PATIENT")

                // Patient appointment history.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/appointments/my"
                ).hasRole("PATIENT")

                // Patient appointment cancellation.
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/appointments/*/cancel"
                ).hasRole("PATIENT")

                // Administrators can view all appointments.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/admin/appointments"
                ).hasRole("ADMIN")

                /*
                 * NEW: Administrator appointment confirmation.
                 *
                 * POST /api/admin/appointments/{appointmentId}/confirm
                 */
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/admin/appointments/*/confirm"
                ).hasRole("ADMIN")

                // Administrator doctor registration.
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/admin/doctors"
                ).hasRole("ADMIN")

                // Administrator doctor availability management.
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/admin/doctors/*/availability"
                ).hasRole("ADMIN")

                // Public application health check.
                .requestMatchers(
                    HttpMethod.GET,
                    "/actuator/health"
                ).permitAll()

                // Block all unspecified endpoints.
                .anyRequest().denyAll()
            )

            // Secure logout.
            .logout(logout -> logout

                .logoutUrl("/api/auth/logout")

                .deleteCookies("JSESSIONID")

                .logoutSuccessHandler(
                    (request, response, authentication) -> {

                        response.setStatus(
                            HttpServletResponse.SC_OK
                        );

                        response.setContentType(
                            MediaType.APPLICATION_JSON_VALUE
                        );

                        response.getWriter().write(
                            "{\"message\":\"Logout successful\"}"
                        );
                    }
                )
            )

            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
