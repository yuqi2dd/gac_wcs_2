package com.worldline.wcs.web.config;

import com.worldline.wcs.web.security.BootstrapUserProperties;
import com.worldline.wcs.web.security.CorsProperties;
import com.worldline.wcs.web.security.JwtAuthenticationFilter;
import com.worldline.wcs.web.security.JwtProperties;
import com.worldline.wcs.web.security.RestAuthenticationEntryPoint;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Web 安全配置，统一配置 JWT 认证、公开端点和本地开发跨域规则。
 */
@Configuration
@EnableConfigurationProperties({JwtProperties.class, BootstrapUserProperties.class, CorsProperties.class})
public class SecurityConfig {

    private static final Pattern STATIC_ASSET_PATH = Pattern.compile(
            ".*\\.(?i)(js|css|map|ico|png|jpe?g|gif|svg|webp|woff2?|ttf|eot|html|txt|json)$");

    private static final Set<String> PUBLIC_EXACT_PATHS = Set.of(
            "/",
            "/index.html",
            "/env.js",
            "/favicon.ico",
            "/favicon.png",
            "/manifest.json",
            "/robots.txt");

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            RestAuthenticationEntryPoint restAuthenticationEntryPoint) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(restAuthenticationEntryPoint))
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/api/auth/login",
                                "/login/**",
                                "/actuator/health",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html").permitAll()
                        .requestMatchers(request ->
                                HttpMethod.GET.matches(request.getMethod())
                                        && isFrontendPublicGet(request)).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * 外置前端：静态资源与浏览器文档导航放行；API（通常 Accept 为 json / XHR）仍走鉴权。
     */
    static boolean isFrontendPublicGet(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }
        if (path.isEmpty()) {
            path = "/";
        }
        if (PUBLIC_EXACT_PATHS.contains(path)) {
            return true;
        }
        if (STATIC_ASSET_PATH.matcher(path).matches()) {
            return true;
        }
        String fetchDest = request.getHeader("Sec-Fetch-Dest");
        if (fetchDest != null && "document".equalsIgnoreCase(fetchDest.trim())) {
            return true;
        }
        String accept = request.getHeader("Accept");
        if (accept != null) {
            String normalized = accept.toLowerCase(Locale.ROOT);
            int html = normalized.indexOf("text/html");
            if (html >= 0) {
                int json = normalized.indexOf("application/json");
                return json < 0 || html < json;
            }
        }
        return false;
    }

    /**
     * 跨域规则：本地开发 + 单机部署（经 nginx 的 http/https 公网 Origin）。
     * 模式由 {@link CorsProperties} / {@code WCS_CORS_ALLOWED_ORIGIN_PATTERNS} 配置。
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(corsProperties.resolvedAllowedOriginPatterns());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization", "X-Trace-Id"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
