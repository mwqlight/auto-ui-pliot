package com.uipilot.config;

import com.uipilot.entity.User;
import com.uipilot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器
 * 用于在应用启动时创建默认用户
 * 
 * @author UI Pilot Team
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultUsers();
    }

    /**
     * 初始化默认用户
     */
    private void initializeDefaultUsers() {
        // 检查管理员用户是否存在
        if (!userRepository.findByUsernameAndDeletedFalse("admin").isPresent()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@uipilot.com");
            admin.setNickname("系统管理员");
            admin.setPhone("13800000000");
            admin.setRole("ADMIN");
            admin.setStatus(1); // 1表示启用状态
            admin.setDeleted(false);
            
            userRepository.save(admin);
            log.info("创建默认管理员用户: admin/admin123");
        }

        // 检查普通用户是否存在
        if (!userRepository.findByUsernameAndDeletedFalse("user").isPresent()) {
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@uipilot.com");
            user.setNickname("普通用户");
            user.setPhone("13900000000");
            user.setRole("USER");
            user.setStatus(1); // 1表示启用状态
            user.setDeleted(false);
            
            userRepository.save(user);
            log.info("创建默认普通用户: user/user123");
        }

        // 检查测试用户是否存在
        if (!userRepository.findByUsernameAndDeletedFalse("test").isPresent()) {
            User test = new User();
            test.setUsername("test");
            test.setPassword(passwordEncoder.encode("test123"));
            test.setEmail("test@uipilot.com");
            test.setNickname("测试用户");
            test.setPhone("13700000000");
            test.setRole("USER");
            test.setStatus(1); // 1表示启用状态
            test.setDeleted(false);
            
            userRepository.save(test);
            log.info("创建默认测试用户: test/test123");
        }

        log.info("默认用户初始化完成");
    }
}