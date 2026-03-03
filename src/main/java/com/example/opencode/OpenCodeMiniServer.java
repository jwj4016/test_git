package com.example.opencode;

import com.example.opencode.shared.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class OpenCodeMiniServer {
    public static void main(String[] args) {
        SpringApplication.run(OpenCodeMiniServer.class, args);
    }
}



