package com.lightningwms.common.config;

import com.lightningwms.common.storage.StorageProperties;
import com.lightningwms.security.RoleAuthorizationInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.util.StringUtils;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final RoleAuthorizationInterceptor roleAuthorizationInterceptor;
    private final StorageProperties storageProperties;

    public WebMvcConfig(RoleAuthorizationInterceptor roleAuthorizationInterceptor, StorageProperties storageProperties) {
        this.roleAuthorizationInterceptor = roleAuthorizationInterceptor;
        this.storageProperties = storageProperties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        StorageProperties.Local local = storageProperties.getLocal() == null ? new StorageProperties.Local() : storageProperties.getLocal();
        String urlPrefix = StringUtils.hasText(local.getUrlPrefix()) ? local.getUrlPrefix().trim() : "/uploads";
        if (!urlPrefix.startsWith("/")) {
            urlPrefix = "/" + urlPrefix;
        }
        Path uploadRoot = Paths.get(StringUtils.hasText(local.getPath()) ? local.getPath().trim() : "uploads")
            .toAbsolutePath()
            .normalize();
        registry.addResourceHandler(urlPrefix.replaceAll("/+$", "") + "/**")
            .addResourceLocations(uploadRoot.toUri().toString());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(roleAuthorizationInterceptor)
            .addPathPatterns("/api/**")
            .excludePathPatterns(
                "/api/auth/login",
                "/api/auth/register",
                "/api/auth/register/code",
                "/api/auth/forgot-password",
                "/api/auth/forgot-password/code",
                "/api/customer/**",
                "/api/files/avatars",
                "/api/auth/logout",
                "/api/health",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/actuator/health"
            );
    }
}
