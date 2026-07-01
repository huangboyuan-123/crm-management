package com.ruiyi.config;

import com.github.pagehelper.PageInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * PageHelper 分页插件配置
 */
@Configuration
public class PageHelperConfig {

    @Bean
    public PageInterceptor pageInterceptor() {
        PageInterceptor interceptor = new PageInterceptor();
        Properties props = new Properties();
        // 数据库方言
        props.setProperty("helperDialect", "mysql");
        // 分页合理化：pageNum<=0 时取第一页，pageNum>pages 时取最后一页
        props.setProperty("reasonable", "true");
        // 支持通过 Mapper 方法参数传递分页参数
        props.setProperty("supportMethodsArguments", "true");
        interceptor.setProperties(props);
        return interceptor;
    }
}
