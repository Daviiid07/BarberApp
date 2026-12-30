package org.example.barberapp.config;

import org.example.barberapp.interceptor.BarberoInterceptor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
public class WebConfig implements WebMvcConfigurer {
    private final BarberoInterceptor barberoInterceptor;

    public WebConfig(BarberoInterceptor barberoInterceptor) {
        this.barberoInterceptor = barberoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(barberoInterceptor)
                .addPathPatterns("/api/horarios/**", "/api/bloqueos/**");
    }
}
