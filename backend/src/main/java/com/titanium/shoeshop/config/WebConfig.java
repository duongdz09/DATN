package com.titanium.shoeshop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.MimeMappings;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload-dir:uploads/images}")
    private String uploadDir;

    @Bean
    public WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> mimeCustomizer() {
        return factory -> {
            MimeMappings mappings = new MimeMappings(MimeMappings.DEFAULT);
            mappings.add("avif", "image/avif");
            mappings.add("webp", "image/webp");
            mappings.add("png", "image/png");
            mappings.add("jpg", "image/jpeg");
            mappings.add("jpeg", "image/jpeg");
            factory.setMimeMappings(mappings);
        };
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map uploads
        File uploadFile = new File(uploadDir);
        String absoluteUploadPath = uploadFile.getAbsolutePath();
        if (!absoluteUploadPath.endsWith(File.separator)) {
            absoluteUploadPath += File.separator;
        }
        String uploadResourceLocation = "file:" + absoluteUploadPath.replace("\\", "/");
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadResourceLocation, "file:uploads/", "file:uploads/images/");

        // Map root project directory for extra folders like thuGiayModelGeminiAI, ai-results, etc.
        File projectRoot = new File(".").getAbsoluteFile().getParentFile();
        if (projectRoot == null) projectRoot = new File(".");
        String rootPath = projectRoot.getAbsolutePath().replace("\\", "/");
        if (!rootPath.endsWith("/")) rootPath += "/";

        registry.addResourceHandler("/ai-results/**")
                .addResourceLocations("file:" + rootPath + "ai-results/", "file:E:/DATN_SU26/datnSu26_trienKhai/ai-results/");

        registry.addResourceHandler("/thuGiayModelGeminiAI/**")
                .addResourceLocations("file:" + rootPath + "thuGiayModelGeminiAI/", "file:E:/DATN_SU26/datnSu26_trienKhai/thuGiayModelGeminiAI/");

        registry.addResourceHandler("/anhGiayTheoThuongHieu/**")
                .addResourceLocations("file:" + rootPath + "anhGiayTheoThuongHieu/", "file:E:/DATN_SU26/datnSu26_trienKhai/anhGiayTheoThuongHieu/");

        registry.addResourceHandler("/anhGiayColor/**")
                .addResourceLocations("file:" + rootPath + "anhGiayColor/", "file:E:/DATN_SU26/datnSu26_trienKhai/anhGiayColor/");

        registry.addResourceHandler("/anh_giay_fill_san_pham/**")
                .addResourceLocations("file:" + rootPath + "anh_giay_fill_san_pham/", "file:E:/DATN_SU26/datnSu26_trienKhai/anh_giay_fill_san_pham/");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173", 
                                "http://localhost:5174", "http://127.0.0.1:5174", 
                                "http://localhost:5175", "http://127.0.0.1:5175", 
                                "http://localhost:8081", "http://127.0.0.1:8081")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}

