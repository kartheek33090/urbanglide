
package com.klu.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Passenger books rides
                .requestMatchers(HttpMethod.POST, "/rides")
                    .hasRole("PASSENGER")

                // Passenger views own rides
                .requestMatchers(HttpMethod.GET, "/rides/my-rides")
                    .hasRole("PASSENGER")

                // Driver views assigned rides
                .requestMatchers(HttpMethod.GET, "/rides/my-assigned-rides")
                    .hasRole("DRIVER")

                // Admin views all rides
                .requestMatchers(HttpMethod.GET, "/rides")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/rides/*")
                    .hasAnyRole("ADMIN", "PASSENGER", "DRIVER")

                // Admin assigns drivers
                .requestMatchers(HttpMethod.PUT, "/rides/*/driver/*")
                    .hasRole("ADMIN")

                // Admin and driver can update ride status
                .requestMatchers(HttpMethod.PUT, "/rides/*/status")
                    .hasAnyRole("ADMIN", "DRIVER")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
