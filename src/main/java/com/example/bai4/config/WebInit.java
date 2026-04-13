package com.example.bai4.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebInit extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() { return null; }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() { return new String[]{"/"}; }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        // Đường dẫn Tomcat webapps của cậu
        String tempFolder = "E:/APP/TOMCAT/apache-tomcat-11.0.20/webapps/RikkeiFood_Temp/";

        // Bài 4 yêu cầu: maxFileSize = 2MB (2 * 1024 * 1024 = 2097152 bytes)
        long maxFileSize = 2097152L;
        long maxRequestSize = 2097152L;

        MultipartConfigElement config = new MultipartConfigElement(
                tempFolder, maxFileSize, maxRequestSize, 0
        );
        registration.setMultipartConfig(config);
    }
}