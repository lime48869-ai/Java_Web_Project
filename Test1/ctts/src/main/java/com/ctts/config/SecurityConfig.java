package com.ctts.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密配置：仅注册 BCryptPasswordEncoder，不启用 Security 过滤链
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 强度 10 表示 BCrypt 加密轮数
        return new BCryptPasswordEncoder(10);
    }
}
