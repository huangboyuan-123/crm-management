package com.ruiyi.common;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class UploadBean {

    @Value("${upload.basePath}")
    private String baseUrl;

}
