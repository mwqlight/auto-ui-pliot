package com.uipilot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * JPA配置类
 * 
 * @author UI Pilot Team
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {

    /**
     * 审计信息提供者
     */
    @Bean
    public AuditorAware<Long> auditorProvider() {
        return new AuditorAware<Long>() {
            @Override
            public Optional<Long> getCurrentAuditor() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication == null || !authentication.isAuthenticated()) {
                    return Optional.empty();
                }
                
                // 这里需要根据实际用户ID获取逻辑来调整
                // 简化实现：返回默认值
                return Optional.of(1L);
            }
        };
    }
}