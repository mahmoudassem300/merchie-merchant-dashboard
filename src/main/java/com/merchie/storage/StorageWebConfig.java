package com.merchie.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Serves locally-stored uploads as static files so the URLs returned by
 * {@link LocalStorageService} resolve in dev. The pattern is permitted (GET) in
 * {@code SecurityConfig}. In production the static handler is irrelevant — files
 * are served by a CDN.
 */
@Configuration
public class StorageWebConfig implements WebMvcConfigurer {

    private final String baseDir;
    private final String pathPattern;

    public StorageWebConfig(
            @Value("${storage.local.base-dir:uploads}") String baseDir,
            @Value("${storage.public-path-pattern:/uploads/**}") String pathPattern) {
        this.baseDir = baseDir;
        this.pathPattern = pathPattern;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(baseDir).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler(pathPattern).addResourceLocations(location);
    }
}
