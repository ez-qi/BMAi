package com.example.demo.config;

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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭CSRF（表单POST必须关）
                .csrf(csrf -> csrf.disable())
                // 2. 授权规则：放行所有登录相关请求，其他需认证
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/captcha", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("admin")
                        .anyRequest().authenticated()
                )
                // 3. 核心：完全禁用Security的表单登录处理（关键！）
                .formLogin(form -> form.disable())
                // 4. 禁用HTTP Basic认证（避免干扰）
                .httpBasic(httpBasic -> httpBasic.disable())
                // 5. 登出配置（保留）
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .permitAll()
                );
        return http.build();
    }
}