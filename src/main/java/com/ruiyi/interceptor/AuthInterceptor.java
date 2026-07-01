package com.ruiyi.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruiyi.annotation.RequireRole;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 统一授权拦截器
 * 1. 检查登录状态（Session 中是否有 USER_SESSION_KEY）
 * 2. 检查角色权限（读取 @RequireRole 注解并比对）
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // ---- 1. 登录检查 ----
        HttpSession session = request.getSession();
        Object userKey = session.getAttribute(Constants.USER_SESSION_KEY);

        if (userKey == null) {
            if (isAjaxRequest(request)) {
                // AJAX 请求：返回 JSON
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(
                        objectMapper.writeValueAsString(Result.NOT_LOGIN));
            } else {
                // 页面请求：重定向到登录页
                response.sendRedirect("/forward/toLogin.do");
            }
            return false;
        }

        // ---- 2. 角色检查 ----
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            RequireRole requireRole = resolveRequireRole(handlerMethod);
            if (requireRole != null) {
                String currentRole =
                        String.valueOf(session.getAttribute(Constants.ROLE_SESSION_KEY));
                if (!requireRole.value().equals(currentRole)) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                            objectMapper.writeValueAsString(Result.NO_PERMISSION));
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * 解析 @RequireRole 注解：方法级优先于类级
     */
    private RequireRole resolveRequireRole(HandlerMethod handlerMethod) {
        RequireRole annotation = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        return annotation;
    }

    /**
     * 判断是否为 AJAX / API 请求
     * axios 默认 Accept 头: "application/json, text/plain, * / *"
     * jQuery/layui 设: X-Requested-With: XMLHttpRequest
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        String xRequestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(xRequestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("application/json")) {
            return true;
        }
        return false;
    }
}
