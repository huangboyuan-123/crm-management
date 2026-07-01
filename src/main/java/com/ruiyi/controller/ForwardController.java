package com.ruiyi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ForwardController {

    // 根路径默认跳转到简洁登录页
    @RequestMapping("/")
    public String index() {
        return "redirect:/forward/toSimpleLogin.do";
    }

    //跳转到登录页面
    @RequestMapping("/forward/toLogin.do")
    public String toLogin(){
        return "login";
    }

    //跳转到简洁登录页面
    @RequestMapping("/forward/toSimpleLogin.do")
    public String toSimpleLogin(){
        return "login-simple";
    }

    //除了登录之外，其他页面的跳转
    @RequestMapping("/forward/toPage.do")
    public String toPage(String pageUrl){
        return pageUrl;
    }

}
