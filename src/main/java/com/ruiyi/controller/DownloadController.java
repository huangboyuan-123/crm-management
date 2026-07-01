package com.ruiyi.controller;

import com.ruiyi.common.UploadBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;

@Controller
@RequestMapping("/download")
public class DownloadController {

    @Autowired
    private UploadBean uploadBean;

    //拷贝默认图片到服务器所指定的位置
    //D:/devTools/upload该路径里面如果已经有默认图片了，那么就不需要在拷贝；如果没有默认图片，则需要拷贝进来
    /*
    * @ModelAttribute主要的作用是将数据添加到对应的路径中去，最终用于页面的显示
    * 该注解用在方法上，被这个注解定义过的方法会在controller层里面的每一个方法执行前被调用
    * */
    @ModelAttribute
    public void transferDefaultImg(HttpServletRequest request) throws IOException {
        //确保上传目录存在
        String basePath = uploadBean.getBaseUrl();
        File dir = new File(basePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        //如果默认头像不存在，从 classpath 拷贝过去
        File defaultImg = new File(basePath, "default.png");
        if (!defaultImg.exists()) {
            ClassPathResource resource = new ClassPathResource("static/resources/images/default.png");
            if (resource.exists()) {
                try (InputStream is = resource.getInputStream();
                     FileOutputStream fos = new FileOutputStream(defaultImg)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                }
            }
        }
    }

    //头像的下载
    @RequestMapping("/downloadImg.do")
    public void downloadImg(String imgUrl, HttpServletResponse response) throws IOException {
        String basePath = uploadBean.getBaseUrl();

        //如果 imgUrl 为空，使用默认头像
        if (imgUrl == null || imgUrl.trim().isEmpty()) {
            imgUrl = "default.png";
        }

        File imgFile = new File(basePath, imgUrl);

        //文件不存在时回退到默认头像
        if (!imgFile.exists()) {
            imgFile = new File(basePath, "default.png");
        }

        //默认头像也不存在，返回 404
        if (!imgFile.exists()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "图片不存在");
            return;
        }

        //根据后缀设置 Content-Type
        String fileName = imgFile.getName();
        String ext = "";
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex > 0) {
            ext = fileName.substring(dotIndex + 1).toLowerCase();
        }
        switch (ext) {
            case "jpg":
            case "jpeg":
                response.setContentType("image/jpeg");
                break;
            case "png":
                response.setContentType("image/png");
                break;
            case "gif":
                response.setContentType("image/gif");
                break;
            default:
                response.setContentType("image/png");
        }

        //读取文件并输出到响应流
        try (FileInputStream fis = new FileInputStream(imgFile);
             ServletOutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();
        }
    }

}
