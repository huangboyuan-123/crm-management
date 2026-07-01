package com.ruiyi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan(basePackages = "com.ruiyi.mapper")
@EnableAspectJAutoProxy
@EnableScheduling
public class CrmSpringbootApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrmSpringbootApplication.class, args);
    }

}
