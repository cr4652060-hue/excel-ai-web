package com.bank.excelai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Value("${access.basicAuth.enabled:true}")
    private boolean authEnabled;

    @Value("${access.basicAuth.username:excelai}")
    private String username;

    @Value("${access.basicAuth.password:ChangeMe_123}")
    private String password;

    @Bean
    public UserDetailsService userDetailsService() {
        // 内网简单落地：先用 NoOp；你要更严谨可换 BCrypt
        UserDetails user = User.withUsername(username)
                .password(password)
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }

    @SuppressWarnings("deprecation")
    @Bean
    public static NoOpPasswordEncoder passwordEncoder() {
        return (NoOpPasswordEncoder) NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/app.js", "/style.css").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/analyze").authenticated()
                .anyRequest().permitAll()
        );

        if (authEnabled) {
            http.httpBasic(Customizer.withDefaults());
        } else {
            http.anonymous(Customizer.withDefaults());
        }

        return http.build();
    }
}