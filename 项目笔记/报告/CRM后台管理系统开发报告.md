# CRM 后台管理系统 — 开发报告

**日期：** 2026年6月29日

---

## 一、验证码登录功能分析

### 1.1 图形验证码

**实现类：** [CaptchaController.java](../src/main/java/com/ruiyi/controller/CaptchaController.java)

- 使用 Hutool 的 `GifCaptcha` 生成 150×45 的 4 位 GIF 动图验证码
- 接口：`GET /captcha/getCaptcha.do`
- **存储位置：服务端 HTTP Session**，Key 为 `CODE_SESSION_KEY`

```java
session.setAttribute(Constants.CODE_SESSION_KEY, code);
```

### 1.2 邮箱验证码

**实现类：** [EmailCodeController.java](../src/main/java/com/ruiyi/controller/EmailCodeController.java)

- 使用 Hutool 的 `LineCaptcha` 生成 4 位数字验证码
- 接口：`POST /email/send.do`（参数：`username`、`email`）
- **存储位置：Redis**，Key 格式为 `用户名-邮箱`，有效期 **180 秒**
- 通过 QQ 邮箱 SMTP 发送验证码到用户邮箱
- 同一 Key 在有效期内有防重放机制

```java
stringRedisTemplate.opsForValue().set(redisKey, code, 180, TimeUnit.SECONDS);
```

**Redis 配置：** [application.yml](../src/main/resources/application.yml)

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    database: 0
```

### 1.3 验证码校验情况

| 验证码类型 | 存储位置 | Key | 有效期 | 登录时是否校验 |
|-----------|---------|-----|-------|:---:|
| 图形验证码 | HTTP Session | `CODE_SESSION_KEY` | Session 生命周期 | ❌ 未校验 |
| 邮箱验证码 | Redis | `用户名-邮箱` | 180 秒 | ❌ 未校验 |

> ⚠️ **发现问题：** [AccountController.java](../src/main/java/com/ruiyi/controller/AccountController.java) 的 `getLogin` 方法仅接收 `username` 和 `pwd`，前端传的 `captcha` 和 `email` 参数被后端忽略。验证码虽然能生成和存储，但登录时并未进行校验。

### 1.4 验证码流程截图

![Redis 获取验证码](../运行截图/redis获取验证码.png)

---

## 二、登录功能

### 2.1 登录接口

**Controller：** [AccountController.java](../src/main/java/com/ruiyi/controller/AccountController.java)

- 接口：`POST /account/getLogin.do`
- 参数：`username`、`pwd`

**Service：** [AccountServiceImpl.java](../src/main/java/com/ruiyi/service/impl/AccountServiceImpl.java)

登录流程：
1. 参数校验（用户名、密码非空）
2. 密码 MD5 加密
3. 数据库查询账号
4. 检查账号状态（是否被禁用）
5. 登录成功 → Session 写入用户信息

### 2.2 登录页面

**页面：** [login.html](../src/main/resources/templates/login.html)

- 使用 Layui 框架构建登录表单
- 包含：用户名、密码、邮箱、邮箱验证码获取按钮、图形验证码输入框
- 登录成功后将用户信息存入 `localStorage`，跳转至主页

### 2.3 首页截图

![首页](../运行截图/首页.png)

---

## 三、修改头像路径 — 🔧 问题修复

### 3.1 问题描述

首页登录后，顶部导航栏的头像图片不显示。

### 3.2 根因分析

**故障类：** [DownloadController.java](../src/main/java/com/ruiyi/controller/DownloadController.java)

头像请求链路：

```
main.html → <img src="/download/downloadImg.do?imgUrl=xxx">
    → DownloadController.downloadImg() → 空方法体！无任何输出 → ❌
```

该 Controller 中两个关键方法的**方法体均为空**：

| 方法 | 职责 | 原状态 |
|------|------|:---:|
| `downloadImg()` | 读取图片文件并返回给浏览器 | 空方法体 |
| `transferDefaultImg()` | 将默认头像 `default.png` 拷贝到上传目录 | 空方法体 |

### 3.3 修复方案

**`downloadImg()` 实现：**
1. 接收 `imgUrl` 参数，拼接完整文件路径 `D:/devTools/upload/{imgUrl}`
2. 文件不存在时回退到 `default.png`
3. 根据文件后缀自动设置 `Content-Type`（image/png、image/jpeg、image/gif）
4. 读取文件并通过 `ServletOutputStream` 输出到浏览器

**`transferDefaultImg()` 实现：**
1. 确保上传目录 `D:/devTools/upload/` 存在
2. 检查 `default.png` 是否存在
3. 不存在则从 classpath（`static/resources/images/default.png`）拷贝到上传目录

### 3.4 图片上传与存储

**上传接口：** [UploadController.java](../src/main/java/com/ruiyi/controller/UploadController.java)

- 接口：`POST /upload/uploadFile.do`
- 文件保存路径：`D:/devTools/upload/`（由 `application.yml` 中的 `upload.basePath` 配置）
- 文件命名：UUID + 原始后缀
- 上传后更新数据库 `account.img_url` 字段

### 3.5 涉及文件

| 文件 | 说明 |
|------|------|
| [DownloadController.java](../src/main/java/com/ruiyi/controller/DownloadController.java) | ✅ 已修复 — 头像下载 |
| [UploadController.java](../src/main/java/com/ruiyi/controller/UploadController.java) | 头像上传 |
| [UploadBean.java](../src/main/java/com/ruiyi/common/UploadBean.java) | 上传路径配置 Bean |
| [main.html](../src/main/resources/templates/main.html) | 主页头像展示 |
| [editHeadImg.html](../src/main/resources/templates/account/editHeadImg.html) | 修改头像页面 |
| [editHeadImg.js](../src/main/resources/static/resources/js/account/editHeadImg.js) | 头像上传前端逻辑 |
| [default.png](../src/main/resources/static/resources/images/default.png) | 默认头像文件 |

---

## 四、项目技术栈

| 技术 | 说明 |
|------|------|
| Spring Boot | 后端框架 |
| MyBatis | ORM 持久层 |
| Redis | 邮箱验证码缓存 |
| MySQL | 数据库（crm 库，端口 3306） |
| Thymeleaf | 模板引擎 |
| Layui + Vue + Element UI | 前端框架 |
| Hutool | 验证码生成工具 |
| JavaMail | QQ 邮箱 SMTP 发送 |

---

## 五、已发现问题与后续建议

1. **登录未校验验证码** — `AccountController.getLogin()` 没有接收和验证 `captcha`/`email` 参数，需要补充验证码校验逻辑
2. **密码硬编码** — `SendEmailUtil.java` 中 QQ 邮箱授权码写死在代码里，建议移至配置文件
3. **密码加密** — 使用 MD5（已过时），建议升级为 BCrypt

---

> 🤖 本文档由开发过程自动记录生成
