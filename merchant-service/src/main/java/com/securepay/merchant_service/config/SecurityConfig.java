
package com.securepay.merchant_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/merchants").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/merchants/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/merchants/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/merchant-kyc/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/merchant-kyc/**").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
