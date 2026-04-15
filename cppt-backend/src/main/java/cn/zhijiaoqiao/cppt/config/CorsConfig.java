package cn.zhijiaoqiao.cppt.config;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
  @Value("${cppt.security.cors-origins:*}")
  private String corsOrigins;

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    List<String> origins = Arrays.stream(String.valueOf(corsOrigins).split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .collect(Collectors.toList());
    if (origins.isEmpty()) origins = java.util.Collections.singletonList("*");
    boolean allowAny = origins.stream().anyMatch(s -> "*".equals(s));
    boolean hasNull = origins.stream().anyMatch(s -> "null".equalsIgnoreCase(s));
    if (allowAny && !hasNull) {
      origins = new java.util.ArrayList<>(origins);
      origins.add("null");
    }
    registry.addMapping("/**")
        .allowedOrigins(origins.toArray(new String[0]))
        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        .allowedHeaders("*")
        .allowCredentials(false)
        .maxAge(3600);
  }
}
