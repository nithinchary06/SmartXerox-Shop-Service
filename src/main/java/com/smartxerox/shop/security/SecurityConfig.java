package com.smartxerox.shop.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${smartxerox.admin-api-key:}") String adminKey) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET,
                        "/api/v1/shops/*",
                        "/api/v1/shops/code/*",
                        "/api/v1/shops/*/availability",
                        "/api/v1/shops/*/qr").permitAll()
                // The API-key filter validates these two mutation routes before authorization.
                .requestMatchers(HttpMethod.POST, "/api/v1/shops").permitAll()
                .requestMatchers(HttpMethod.PATCH, "/api/v1/shops/*/status").permitAll()
                .anyRequest().denyAll())
            .addFilterBefore(new AdminApiKeyFilter(adminKey), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
