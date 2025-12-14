package com.compshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // ❗ Для учебного проекта
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        // 🌍 ПУБЛИЧНЫЕ СТРАНИЦЫ
                        .requestMatchers(
                                "/",
                                "/index",
                                "/login",
                                "/product/**",
                                "/cart/**",

                                // 🖼️ СТАТИКА
                                "/images/**",
                                "/uploads/**",
                                "/css/**",
                                "/js/**"
                        ).permitAll()

                        // 🔐 АДМИНКА
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // ❗ ВСЁ ОСТАЛЬНОЕ — АВТОРИЗАЦИЯ
                        .anyRequest().authenticated()
                )

                // 🔑 ФОРМА ЛОГИНА
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/admin", true)
                        .permitAll()
                )

                // 🚪 ЛОГАУТ
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }

    // 🔐 ШИФРОВАНИЕ ПАРОЛЕЙ
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
