package com.uipilot.annotation;

import java.lang.annotation.*;

/**
 * 角色检查注解
 * 用于标记需要特定角色才能访问的方法
 * 
 * @author UI Pilot Team
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRole {
    
    /**
     * 角色代码
     */
    String value();
    
    /**
     * 角色描述
     */
    String description() default "";
}