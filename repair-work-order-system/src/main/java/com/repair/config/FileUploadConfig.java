package com.repair.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {
    private String path;
    private Long maxSize;
    private String allowedTypes;

    public String[] getAllowedTypesArray() {
        return allowedTypes.split(",");
    }
}
