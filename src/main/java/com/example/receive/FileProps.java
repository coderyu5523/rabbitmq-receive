package com.example.receive;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "file.target")
public class FileProps {
    // application.properties: file.target.path=...
    private String path;

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getTargetPath() { return path; } // 사용 편의
}
