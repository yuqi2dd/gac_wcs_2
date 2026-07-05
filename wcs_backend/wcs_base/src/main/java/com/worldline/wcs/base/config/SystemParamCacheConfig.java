package com.worldline.wcs.base.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SystemParamCacheProperties.class)
public class SystemParamCacheConfig {
}
