package com.uipilot.annotation;

import java.lang.annotation.*;

/**
 * 权限检查注解
 * 用于标记需要特定权限才能访问的方法
 * 
 * @author UI Pilot Team
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {
    
    /**
     * 权限代码
     */
    String value();
    
    /**
     * 权限描述
     */
    String description() default "";
}