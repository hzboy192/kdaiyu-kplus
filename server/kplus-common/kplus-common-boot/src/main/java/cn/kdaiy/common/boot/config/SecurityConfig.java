package cn.kdaiy.common.boot.config;

import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.config.properties.PermitAllUrlProperties;
import cn.kdaiy.common.boot.core.model.LoginUser;
import cn.kdaiy.common.boot.core.service.UserSecurityTokenService;
import cn.kdaiy.common.boot.filter.JwtTokenFilter;
import cn.kdaiy.common.boot.manager.AsyncManager;
import cn.kdaiy.common.boot.manager.factory.AsyncFactory;
import cn.kdaiy.common.boot.utils.ServletUtils;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.annotation.Resource;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * SpringSecurity 安全配置
 *
 * @author: nnd
 * @date: 2024/9/9 10:32:31
 * @version: v1.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@Slf4j
public class SecurityConfig {

    @Value("${app.security.ignore.urls:}")
    private String[] ignoreAuthUrls;

    @Value("${app.cors.allowed-origin}")
    private String[] allowedOrigins;

    @Resource
    private PermitAllUrlProperties permitAllUrl;

    @Resource
    private UserDetailsService userDetailsService;

    @Resource
    private UserSecurityTokenService securityTokenService;
    
    @Resource
    private JwtTokenFilter jwtTokenFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.formLogin().disable();
        http.httpBasic().disable();
        // CSRF禁用，因为不使用session
        http.csrf(csrf -> csrf.disable());
        // 禁用HTTP响应标头
        http.headers((headersCustomizer) -> {
            headersCustomizer.cacheControl(cache -> cache.disable()).frameOptions(options -> options.sameOrigin());
        });
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.authorizeHttpRequests((authorize) -> {
            List<String> urlList = new ArrayList<>(permitAllUrl.getUrls());
            urlList.addAll(Arrays.asList(ignoreAuthUrls));
            urlList.forEach(url -> {
                log.info("=>>Security add permit all url: {}", url);
                authorize.antMatchers(url).permitAll();
            });
            authorize.anyRequest().authenticated();
        });
        http.exceptionHandling().authenticationEntryPoint(getAuthenticationEntryPoint()).accessDeniedHandler(getAccessDeniedHandler());
        // 添加Logout filter
        http.logout(logout -> logout.logoutUrl("/logout").logoutSuccessHandler(getLogoutSuccessHandler()));
        // 添加JWT filter
        http.addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class);
        // 添加CORS filter
        http.cors().configurationSource(corsConfigurationSource());
        return http.build();
    }

    /**
     * 身份验证实现
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(bCryptPasswordEncoder());
        return new ProviderManager(daoAuthenticationProvider);
    }

    @Bean
    public AuthenticationEntryPoint getAuthenticationEntryPoint() {
        return new AuthenticationEntryPoint() {
            @Override
            public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
                response.setStatus(Constants.HTTP_STATUS_NOT_AUTH_FAILED);
                response.setContentType(ContentType.APPLICATION_JSON.toString());
                Response<?> res = new Response<>(HttpStatus.SC_UNAUTHORIZED, request.getPathInfo(), "token无效或已过期！");
                response.getWriter().print(JSON.toJSONString(res));
            }
        };
    }

    @Bean
    public AccessDeniedHandler getAccessDeniedHandler() {
        return new AccessDeniedHandler() {
            @Override
            public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
                response.setStatus(Constants.HTTP_STATUS_NOT_ALLOW);
                response.setContentType(ContentType.APPLICATION_JSON.toString());
                Response<?> res = Response.authenticationFailed(request.getPathInfo(), "权限受限，禁止访问！");
                response.getWriter().print(JSON.toJSONString(res));
            }
        };
    }

    @Bean
    public LogoutSuccessHandler getLogoutSuccessHandler() {
        return new LogoutSuccessHandler() {
            @Override
            public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
                LoginUser loginUser = securityTokenService.getLoginUser(request);
                if (StringUtils.isNotNull(loginUser)) {
                    String userName = loginUser.getUsername();
                    // 删除用户缓存记录
                    securityTokenService.delLoginUser(loginUser.getToken());
                    // 记录用户退出日志
                    AsyncManager.me().execute(AsyncFactory.recordLogininfor(userName, Constants.LOGOUT, "用户注销成功！"));
                }
                ServletUtils.renderString(response, JSON.toJSONString(Response.success("用户注销成功！")));
            }
        };
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins));
        configuration.setAllowedHeaders(Collections.singletonList("*"));
        configuration.setAllowedMethods(Collections.singletonList("*"));
        configuration.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

