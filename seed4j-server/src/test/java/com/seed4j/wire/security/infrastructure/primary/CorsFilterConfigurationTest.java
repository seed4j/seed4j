package com.seed4j.wire.security.infrastructure.primary;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;

@UnitTest
class CorsFilterConfigurationTest {

  private static final List<String> ORIGINS = List.of("http://localhost:8100", "http://localhost:9000");

  @Test
  void shouldNotRegisterCorsConfigurationsWithoutAllowedOrigins() {
    var configuration = new CorsFilterConfiguration(new CorsConfiguration());

    assertThat(configuration.corsConfigurationSource().getCorsConfigurations()).isEmpty();
  }

  @Test
  void shouldNotRegisterCorsConfigurationsWithEmptyAllowedOrigins() {
    var corsConfiguration = new CorsConfiguration();
    corsConfiguration.setAllowedOrigins(List.of());
    corsConfiguration.setAllowedOriginPatterns(List.of());

    var configuration = new CorsFilterConfiguration(corsConfiguration);

    assertThat(configuration.corsConfigurationSource().getCorsConfigurations()).isEmpty();
  }

  @Test
  void shouldRegisterCorsConfigurationsWithAllowedOrigins() {
    var corsConfiguration = new CorsConfiguration();
    corsConfiguration.setAllowedOrigins(ORIGINS);

    assertRegisteredCorsConfigurations(corsConfiguration);
  }

  @Test
  void shouldRegisterCorsConfigurationsWithAllowedOriginPatterns() {
    var corsConfiguration = new CorsConfiguration();
    corsConfiguration.setAllowedOriginPatterns(ORIGINS);

    assertRegisteredCorsConfigurations(corsConfiguration);
  }

  @Test
  void shouldBuildCorsFilter() {
    assertThat(new CorsFilterConfiguration(new CorsConfiguration()).corsFilter()).isNotNull();
  }

  private static void assertRegisteredCorsConfigurations(CorsConfiguration corsConfiguration) {
    var configuration = new CorsFilterConfiguration(corsConfiguration);

    assertThat(configuration.corsConfigurationSource().getCorsConfigurations())
      .containsOnlyKeys("/api/**", "/management/**", "/v2/api-docs", "/v3/api-docs", "/swagger-resources", "/swagger-ui/**")
      .allSatisfy((path, registered) -> assertThat(registered).isSameAs(corsConfiguration));
  }
}
