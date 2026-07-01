package com.ruiyi.config;

import com.ruiyi.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置
 * 注册授权拦截器，定义公开路径排除列表
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // 拦截所有请求
                .addPathPatterns("/**")
                // 排除公开路径
                .excludePathPatterns(
                        // 登录 / 登出
                        "/account/getLogin.do",
                        "/account/loginToOut.do",
                        // 登录页面
                        "/forward/toLogin.do",
                        "/forward/toSimpleLogin.do",
                        // 验证码
                        "/captcha/getCaptcha.do",
                        // 邮箱验证码
                        "/email/send.do",
                        // 图片下载/展示
                        "/download/downloadImg.do",
                        // 静态资源（JS / CSS / 图片 / layui / element-ui 等）
                        "/resources/**",
                        // 错误页面
                        "/error/**",
                        // 首页 & 根路径
                        "/",
                        "/index.html"
                );
    }
}
