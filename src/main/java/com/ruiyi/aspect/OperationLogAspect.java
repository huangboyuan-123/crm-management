package com.ruiyi.aspect;

import cn.hutool.extra.servlet.ServletUtil;
import com.ruiyi.common.Constants;
import com.ruiyi.service.OperationLogService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 操作日志 AOP 切面
 * 拦截所有 .do 接口（排除登录/登出/查询日志/验证码等），记录操作日志
 */
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    @AfterReturning(pointcut = "execution(* com.ruiyi.controller..*.*.do(..))")
    public void logOperation(JoinPoint joinPoint) {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            HttpServletRequest request = attributes.getRequest();
            HttpSession session = request.getSession();

            // 获取操作人
            Object username = session.getAttribute(Constants.USER_SESSION_KEY);
            if (username == null) {
                return; // 未登录不记录
            }

            // 获取请求路径和方法，提取模块名和操作类型
            String requestUri = request.getRequestURI();
            String method = request.getMethod();

            // 排除不需要记录的接口
            if (requestUri.contains("/log/getLogsByPage.do") ||
                requestUri.contains("/account/getLogin.do") ||
                requestUri.contains("/account/loginToOut.do") ||
                requestUri.contains("/captcha/getCaptcha.do") ||
                requestUri.contains("/email/send.do") ||
                "GET".equalsIgnoreCase(method)) {
                return;
            }

            // 解析模块和操作
            String module = parseModule(requestUri);
            String action = parseAction(requestUri);
            String target = requestUri;

            // 获取IP
            String ip = ServletUtil.getClientIP(request);

            operationLogService.saveLog(
                    username.toString(), module, action, target, ip);
        } catch (Exception e) {
            // 日志记录失败不影响主业务
        }
    }

    private String parseModule(String uri) {
        if (uri.contains("/account/")) return "账号管理";
        if (uri.contains("/user/")) return "客户管理";
        if (uri.contains("/dept/")) return "部门管理";
        if (uri.contains("/position/")) return "职位管理";
        if (uri.contains("/tag/")) return "标签管理";
        if (uri.contains("/followup/")) return "跟进记录";
        if (uri.contains("/product/")) return "产品管理";
        if (uri.contains("/order/")) return "订单管理";
        if (uri.contains("/payment/")) return "回款管理";
        if (uri.contains("/upload/")) return "文件上传";
        if (uri.contains("/log/")) return "操作日志";
        if (uri.contains("/notification/")) return "通知消息";
        return "其他";
    }

    private String parseAction(String uri) {
        if (uri.contains("add") || uri.contains("Add") || uri.contains("save") || uri.contains("insert")) return "新增";
        if (uri.contains("edit") || uri.contains("modify") || uri.contains("update")) return "修改";
        if (uri.contains("cut") || uri.contains("delete") || uri.contains("remove")) return "删除";
        if (uri.contains("import") || uri.contains("Import")) return "导入";
        if (uri.contains("export") || uri.contains("Export")) return "导出";
        if (uri.contains("assign")) return "分配";
        if (uri.contains("reset") || uri.contains("Reset")) return "重置";
        if (uri.contains("upload")) return "上传";
        return "操作";
    }
}
