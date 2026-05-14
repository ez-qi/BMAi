package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 放行核心接口
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/captcha", "/css/**", "/js/**").permitAll()
                        .anyRequest().authenticated()
                )
                // 关闭CSRF（表单登录必须关，否则登录请求被拦截）
                .csrf(csrf -> csrf.disable())
                // 禁用Security自带的登录页
                .formLogin(form -> form.disable());
        return http.build();
    }

    // 密码加密器（和UserService中一致）
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}