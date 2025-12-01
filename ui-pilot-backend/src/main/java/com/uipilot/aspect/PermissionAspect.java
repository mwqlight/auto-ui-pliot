package com.uipilot.aspect;

import com.uipilot.exception.BusinessException;
import com.uipilot.service.PermissionService;
import com.uipilot.service.UserSecurityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 权限检查切面
 * 
 * @author UI Pilot Team
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class PermissionAspect {

    private final PermissionService permissionService;
    private final UserSecurityService userSecurityService;

    /**
     * 环绕通知，检查权限注解
     */
    @Around("@annotation(com.uipilot.annotation.RequiresPermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("用户未认证");
        }

        // 获取方法签名和注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        com.uipilot.annotation.RequiresPermission permissionAnnotation = 
            method.getAnnotation(com.uipilot.annotation.RequiresPermission.class);
        
        if (permissionAnnotation == null) {
            // 如果没有权限注解，直接执行方法
            return joinPoint.proceed();
        }

        String permissionCode = permissionAnnotation.value();
        
        // 获取当前用户ID
        Long currentUserId = userSecurityService.getCurrentUserId();
        
        // 检查用户是否拥有权限
        boolean hasPermission = permissionService.hasPermission(currentUserId, permissionCode);
        
        if (!hasPermission) {
            log.warn("用户 {} 没有权限: {}", authentication.getName(), permissionCode);
            throw new BusinessException("权限不足: " + permissionCode);
        }
        
        log.debug("用户 {} 权限检查通过: {}", authentication.getName(), permissionCode);
        
        // 权限检查通过，执行方法
        return joinPoint.proceed();
    }

    /**
     * 环绕通知，检查角色注解
     */
    @Around("@annotation(com.uipilot.annotation.RequiresRole)")
    public Object checkRole(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("用户未认证");
        }

        // 获取方法签名和注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        com.uipilot.annotation.RequiresRole roleAnnotation = 
            method.getAnnotation(com.uipilot.annotation.RequiresRole.class);
        
        if (roleAnnotation == null) {
            // 如果没有角色注解，直接执行方法
            return joinPoint.proceed();
        }

        String roleCode = roleAnnotation.value();
        
        // 检查用户是否拥有角色
        boolean hasRole = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + roleCode));
        
        if (!hasRole) {
            log.warn("用户 {} 没有角色: {}", authentication.getName(), roleCode);
            throw new BusinessException("角色权限不足: " + roleCode);
        }
        
        log.debug("用户 {} 角色检查通过: {}", authentication.getName(), roleCode);
        
        // 角色检查通过，执行方法
        return joinPoint.proceed();
    }
}