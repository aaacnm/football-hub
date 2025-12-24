package com.pjh.springboot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置类
 * @author football
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /** 密钥 */
    private String secret = "football-system-jwt-secret-key-2024";

    /** 过期时间(毫秒) */
    private Long expiration = 86400000L; // 24小时

    /** Token前缀 */
    private String tokenPrefix = "Bearer ";

    /** 请求头Key */
    private String headerKey = "Authorization";
}