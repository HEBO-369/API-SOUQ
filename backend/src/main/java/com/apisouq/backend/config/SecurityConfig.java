//package com.apisouq.backend.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.AuthenticationEntryPoint;
//import org.springframework.security.web.authentication.HttpStatusEntryPoint;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//public class SecurityConfig {
//
//    @Bean
//    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(csrf -> csrf.disable())
//                .exceptionHandling(exception -> exception
//                        .authenticationEntryPoint(authenticationEntryPoint())
//                )
//                .authorizeHttpRequests(authorize -> authorize
//                        .requestMatchers(HttpMethod.POST, "/api/bounties")
//                        .authenticated()
//                        .requestMatchers(HttpMethod.PUT, "/api/bounties/**")
//                        .authenticated()
//                        .requestMatchers(HttpMethod.GET, "/api/bounties/mine")
//                        .authenticated()
//                        .requestMatchers(HttpMethod.GET, "/api/bounties")
//                        .permitAll()
//                        .anyRequest().authenticated()
//                );
//
//        return http.build();
//    }
//
//    @Bean
//    AuthenticationEntryPoint authenticationEntryPoint() {
//        return new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
//    }
//}
