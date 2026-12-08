package cn.kdaiy.common.boot.config;

import cn.kdaiy.common.boot.interceptor.RepeatSubmitInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * 通用配置
 * 
 * 
 */
@Configuration
public class ResourcesConfig implements WebMvcConfigurer
{
    @Resource
    private RepeatSubmitInterceptor repeatSubmitInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry)
    {
    }

    /**
     * 自定义拦截规则
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry)
    {
        registry.addInterceptor(repeatSubmitInterceptor).addPathPatterns("/**");
    }

    /**
     * 跨域配置
     */
    // @Bean
    // public CorsFilter corsFilter()
    // {
    //     CorsConfiguration config = new CorsConfiguration();
    //     config.setAllowCredentials(true);
    //     // 设置访问源地址
    //     config.addAllowedOriginPattern("*");
    //     // 设置访问源请求头
    //     config.addAllowedHeader("*");
    //     // 设置访问源请求方法
    //     config.addAllowedMethod("*");
    //     // 有效期 1800秒
    //     config.setMaxAge(1800L);
    //     // 添加映射路径，拦截一切请求
    //     UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    //     source.registerCorsConfiguration("/**", config);
    //     // 返回新的CorsFilter
    //     return new CorsFilter(source);
    // }
}