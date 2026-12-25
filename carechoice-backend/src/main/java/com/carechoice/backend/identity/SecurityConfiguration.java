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

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/auth/register")
            )

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/",
                    "/index.html",
                    "/favicon.ico",
                    "/assets/**"
                ).permitAll()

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
                    HttpMethod.POST,
                    "/api/auth/doctor/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/csrf"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/doctor/me"
                ).hasRole("DOCTOR")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctor/appointments/my"
                ).hasRole("DOCTOR")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/me"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/auth/profile"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctors",
                    "/api/doctors/*"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctors/*/availability"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctors/*/slots"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/appointments"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/appointments/my"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/appointments/*/cancel"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/admin/appointments"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/admin/appointments/*/confirm"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/admin/doctors"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/admin/doctors/*/availability"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/actuator/health"
                ).permitAll()

                .anyRequest().denyAll()
            )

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
