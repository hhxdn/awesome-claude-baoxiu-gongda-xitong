package com.repair.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "system.security")
public class SecurityConfig {
    private Integer maxLoginAttempts = 5;
    private Integer lockoutDurationMinutes = 30;
}
