package com.ruiyi.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.GifCaptcha;
import com.ruiyi.common.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

//验证码
@Controller
@RequestMapping("/captcha")
public class CaptchaController {

    @RequestMapping("/getCaptcha.do")
    public void getCaptcha(HttpServletResponse response, HttpSession session) throws IOException {
        GifCaptcha gifCaptcha = CaptchaUtil.createGifCaptcha(150,45,4);
        String code = gifCaptcha.getCode();
        //把code的值保存到端缓存代码中去
        session.setAttribute(Constants.CODE_SESSION_KEY,code);
        //将验证码写到页面去
        gifCaptcha.write(response.getOutputStream());
    }

}
