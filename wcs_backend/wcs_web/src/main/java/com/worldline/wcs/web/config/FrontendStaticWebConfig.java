package com.worldline.wcs.web.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * 从外置目录托管前端 dist，并做 exportStatic / SPA 回退（控制器未匹配时生效）。
 */
@Configuration
@EnableConfigurationProperties(FrontendProperties.class)
public class FrontendStaticWebConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(FrontendStaticWebConfig.class);

    private final boolean frontendReady;
    private final String staticLocation;

    public FrontendStaticWebConfig(FrontendProperties frontendProperties) {
        Path dir = frontendProperties.isConfigured() ? Path.of(frontendProperties.dir()).toAbsolutePath().normalize() : null;
        this.frontendReady = dir != null && Files.isDirectory(dir);
        this.staticLocation = frontendReady ? dir.toUri().toString() : null;
        if (frontendProperties.isConfigured() && !frontendReady) {
            log.warn("wcs.frontend.dir is set but not a directory: {}", frontendProperties.dir());
        } else if (frontendReady) {
            log.info("Serving frontend static files from {}", dir);
        }
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if (!frontendReady) {
            return;
        }
        registry.addResourceHandler("/**")
                .addResourceLocations(staticLocation)
                .resourceChain(true)
                .addResolver(new SpaPathResourceResolver());
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        if (!frontendReady) {
            return;
        }
        registry.addViewController("/").setViewName("forward:/index.html");
    }

    /**
     * 解析顺序：精确文件 → {@code path/index.html}（Umi exportStatic）→ 根 {@code index.html}（深链回退）。
     */
    static final class SpaPathResourceResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource requested = super.getResource(resourcePath, location);
            if (requested != null) {
                return requested;
            }
            if (resourcePath.isEmpty() || ".".equals(resourcePath)) {
                return super.getResource("index.html", location);
            }
            boolean hasExtension = resourcePath.contains(".") && !resourcePath.endsWith(".");
            if (!hasExtension) {
                String nestedIndex = resourcePath.endsWith("/")
                        ? resourcePath + "index.html"
                        : resourcePath + "/index.html";
                Resource exportStatic = super.getResource(nestedIndex, location);
                if (exportStatic != null) {
                    return exportStatic;
                }
                return super.getResource("index.html", location);
            }
            return null;
        }
    }
}
