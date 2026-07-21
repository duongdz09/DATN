package com.titanium.shoeshop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload-dir:uploads/images}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = new java.io.File(uploadDir).getAbsolutePath();
        if (!absolutePath.endsWith(java.io.File.separator)) {
            absolutePath += java.io.File.separator;
        }
        String resourceLocation = "file:" + absolutePath.replace("\\", "/");
        registry.addResourceHandler("/uploads/images/**")
                .addResourceLocations(resourceLocation);

        // Map E:/DATN_SU26/datnSu26_trienKhai/ai-results/ to /ai-results/**
        String aiResultsPath = "E:/DATN_SU26/datnSu26_trienKhai/ai-results/";
        registry.addResourceHandler("/ai-results/**")
                .addResourceLocations("file:" + aiResultsPath);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/uploads/images/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173", "http://localhost:5174", "http://127.0.0.1:5174")
                .allowedMethods("GET", "OPTIONS")
                .allowCredentials(true);

        registry.addMapping("/ai-results/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173", "http://localhost:5174", "http://127.0.0.1:5174")
                .allowedMethods("GET", "OPTIONS")
                .allowCredentials(true);
    }
}
