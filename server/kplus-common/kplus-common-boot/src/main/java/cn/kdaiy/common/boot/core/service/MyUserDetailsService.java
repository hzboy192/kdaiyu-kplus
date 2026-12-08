package cn.kdaiy.common.boot.core.service;

import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 用户信息服务
 *
 * @author: nnd
 * @date: 2024/9/9 11:00:36
 * @version: v1.0
 */
@Service
@Slf4j
public class MyUserDetailsService implements UserDetailsService {
    
    @Resource
    private SysUserService sysUserService;
    
    @Resource
    private SysPermissionService permissionService;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUserEntity user = sysUserService.getUserByUsername(username);
        if (StringUtils.isNull(user))
        {
            throw new BizException(HttpStatus.SC_UNAUTHORIZED, "账号不存在！");
        }
        else if (Constants.FLAG_TRUE.equals(user.getDelFlag()))
        {
            throw new BizException(HttpStatus.SC_UNAUTHORIZED, "账号信息异常！");
        }
        else if (Constants.FLAG_TRUE.equals(user.getStatus()))
        {
            throw new BizException(HttpStatus.SC_FORBIDDEN, "账号禁止访问！");
        }

        return createLoginUser(user);
    }

    public UserDetails createLoginUser(SysUserEntity user)
    {
        return new LoginUser(user.getUserId(), user.getDeptId(), user, permissionService.getMenuPermission(user));
    }
}

