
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
            JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/drivers/internal/**").permitAll()

                .requestMatchers(HttpMethod.PUT, "/drivers/*/availability").permitAll()

                .requestMatchers(HttpMethod.GET, "/drivers/me").hasRole("DRIVER")

                .requestMatchers(HttpMethod.GET, "/drivers/available")
                    .hasAnyRole("ADMIN", "PASSENGER", "DRIVER")

                .requestMatchers(HttpMethod.POST, "/drivers").hasRole("ADMIN")

                .requestMatchers(HttpMethod.PUT, "/drivers/*").hasRole("ADMIN")

                .requestMatchers(HttpMethod.DELETE, "/drivers/*").hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/drivers", "/drivers/*")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
