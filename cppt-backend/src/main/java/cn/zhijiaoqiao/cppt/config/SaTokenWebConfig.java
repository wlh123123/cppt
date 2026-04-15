package cn.zhijiaoqiao.cppt.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.zhijiaoqiao.cppt.support.Authz;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenWebConfig implements WebMvcConfigurer {
  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new SaInterceptor(handler -> {
          SaRouter.match("/api/**", r -> {
            String method = SaHolder.getRequest().getMethod();
            if ("OPTIONS".equalsIgnoreCase(method)) return;
            String path = SaHolder.getRequest().getRequestPath();
            if ("/api/health".equals(path)) return;
            if (path.startsWith("/api/auth/")) return;
            StpUtil.checkLogin();

            if (path.startsWith("/api/assessments/") && (path.endsWith("/paper") || path.contains("/attempts"))) return;
            if (path.startsWith("/api/assessments/") && path.endsWith("/run-config")) return;
            if (path.startsWith("/api/wrong-items")) return;
            if (path.startsWith("/api/me/")) return;
            if (path.startsWith("/api/report-instances")) return;

            Authz.requireTeacher();
          });
        }))
        .addPathPatterns("/**")
        .excludePathPatterns(
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/v2/api-docs",
            "/webjars/**"
        );
  }
}
