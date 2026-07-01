package com.ruiyi.common;

//定义当前项目中公共使用的常量
//该类其实就是后端缓存数据所保存的位置
public class Constants {

    //验证码
    //登录成功之后，把验证码保存到此常量里面去
    public static final String CODE_SESSION_KEY = "CODE_SESSION_KEY";

    //登录
    public static final String USER_SESSION_KEY = "USER_SESSION_KEY";

    //登录人的id
    public static final String USER_SESSION_ID = "USER_SESSION_ID";

    //登录人的角色
    public static final String ROLE_SESSION_KEY = "ROLE_SESSION_KEY";

    //角色常量
    public static final String ROLE_SUPER_ADMIN = "1";
    public static final String ROLE_NORMAL = "0";

    //默认头像
    public static final String DEFAULT_HEAD_IMG = "default.png";

    /*邮箱验证码 头部*/
    public static final String EMAIL_CODE_HEAD = "EMAIL_";

}
