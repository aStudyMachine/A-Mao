package cn.studymachine.common.web.config;

import cn.studymachine.common.core.constant.GlobalConst;
import cn.studymachine.common.web.interceptor.TraceLogWebInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author wukun
 * @since 2023/12/21
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {


    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // rest api 统一添加 /api 前缀
        configurer.addPathPrefix(GlobalConst.BASE_API_PREFIX,
                c -> c.isAnnotationPresent(RestController.class) || c.isAnnotationPresent(Controller.class));
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 先绑定链路标识，使登录校验拒绝的请求也能带 traceId。
        registry.addInterceptor(new TraceLogWebInterceptor())
                .addPathPatterns(GlobalConst.BASE_API_PREFIX + "/**")
                .order(Ordered.HIGHEST_PRECEDENCE);
    }

    /**
     * 解决前端跨域问题
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("*");

    }

}
