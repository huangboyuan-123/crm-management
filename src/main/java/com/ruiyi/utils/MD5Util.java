package com.ruiyi.utils;

import cn.hutool.crypto.SecureUtil;

//密码加密的类
public class MD5Util {

    //加密方法
    private static String init(String txt){
        if(txt == null){
            return null;
        }
        String encry = SecureUtil.md5(txt);
        return encry;
    }

    //要提高加密的密码的安全性
    //加盐
    public static String finalMD5(String txt){
        return init(init(init(init(txt)+"bigbird")+"superbird")+"bigbird");
    }

    public static void main(String[] args) {
        System.out.println(finalMD5("123456"));
    }

}
