package com.ruiyi.annotation;

import java.lang.annotation.*;

/**
 * 角色权限注解
 * 可用于方法或类级别，方法级优先于类级
 * value 默认 "1" 表示需要超级管理员角色
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {

    /**
     * 访问所需的角色值
     * "1" = 超级管理员, "0" = 普通用户
     */
    String value() default "1";
}
