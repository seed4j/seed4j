package com.seed4j.wire.security.infrastructure.primary;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.CollectionUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
class CorsFilterConfiguration {

  private static final Logger log = LoggerFactory.getLogger(CorsFilterConfiguration.class);

  private static final List<String> CORS_PATHS = List.of(
    "/api/**",
    "/management/**",
    "/v2/api-docs",
    "/v3/api-docs",
    "/swagger-resources",
    "/swagger-ui/**"
  );

  private final CorsConfiguration corsConfiguration;

  public CorsFilterConfiguration(CorsConfiguration corsConfiguration) {
    this.corsConfiguration = corsConfiguration;
  }

  @Bean
  public CorsFilter corsFilter() {
    return new CorsFilter(corsConfigurationSource());
  }

  UrlBasedCorsConfigurationSource corsConfigurationSource() {
    var source = new UrlBasedCorsConfigurationSource();

    if (hasNoAllowedOrigins()) {
      return source;
    }

    log.debug("Registering CORS filter");
    CORS_PATHS.forEach(path -> source.registerCorsConfiguration(path, corsConfiguration));

    return source;
  }

  private boolean hasNoAllowedOrigins() {
    return (
      CollectionUtils.isEmpty(corsConfiguration.getAllowedOrigins())
      && CollectionUtils.isEmpty(corsConfiguration.getAllowedOriginPatterns())
    );
  }
}
