package com.yoowkim.checkmate.adapter.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

/** CORS 등 웹 공통 설정. */
@Configuration
public class WebConfig {

    private final List<String> allowedOriginPatterns;

    public WebConfig(@Value("${check-mate.web.allowed-origin-patterns:http://localhost:*,http://127.0.0.1:*}") String origins) {
        this.allowedOriginPatterns = List.of(origins.split(","));
    }

    /** FE(Expo 등)에서 API 호출 허용 */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(allowedOriginPatterns);
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}
