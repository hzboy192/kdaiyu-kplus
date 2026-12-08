package cn.kdaiy.common.boot.filter;

import cn.kdaiy.common.boot.core.model.LoginUser;
import cn.kdaiy.common.boot.core.service.UserSecurityTokenService;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 
 * Security token过滤器
 * 
 * @author: Francis
 * @date: 2024/9/9 21:40:42
 * @version: v1.0
 */
@Component
public class JwtTokenFilter extends OncePerRequestFilter {
    
    @Resource
    private UserSecurityTokenService userSecurityTokenService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        LoginUser loginUser = userSecurityTokenService.getLoginUser(request);
        if (loginUser != null && SecurityUtils.getAuthentication() == null)
        {
            userSecurityTokenService.verifyToken(loginUser);
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
        filterChain.doFilter(request, response);
    }
}
