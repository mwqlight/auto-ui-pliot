package com.uipilot.security;

import com.uipilot.entity.User;
import com.uipilot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义用户详情服务
 * 
 * @author UI Pilot Team
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("加载用户详情: {}", username);

        User user = userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        // 检查用户状态
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UsernameNotFoundException("用户状态异常: " + username);
        }

        // 构建权限列表
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        // 添加用户角色
        if (user.getRole() != null && !user.getRole().isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
        } else {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        // 根据用户名添加特定权限（简化实现）
        // 实际应该从数据库查询用户角色和权限
        if ("admin".equals(user.getUsername())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            authorities.add(new SimpleGrantedAuthority("user:read"));
            authorities.add(new SimpleGrantedAuthority("user:write"));
            authorities.add(new SimpleGrantedAuthority("component:read"));
            authorities.add(new SimpleGrantedAuthority("component:write"));
            authorities.add(new SimpleGrantedAuthority("project:read"));
            authorities.add(new SimpleGrantedAuthority("project:write"));
        } else {
            authorities.add(new SimpleGrantedAuthority("component:read"));
            authorities.add(new SimpleGrantedAuthority("project:read"));
            authorities.add(new SimpleGrantedAuthority("project:write"));
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}