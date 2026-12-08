package cn.kdaiy.common.boot.core.service;

import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.enums.BizExpEnum;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.security.AuthenticationContextHolder;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;

/**
 * 登录密码方法
 * 
 * 
 */
@Component
public class SysPasswordService
{
    @Resource
    private RedisCache redisCache;

    @Value(value = "${user.password.maxRetryCount}")
    private int maxRetryCount;

    @Value(value = "${user.password.lockTime}")
    private int lockTime;

    /**
     * 登录账户密码错误次数缓存键名
     * 
     * @param username 用户名
     * @return 缓存键key
     */
    private String getCacheKey(String username)
    {
        return CacheConstants.PWD_ERR_CNT_KEY + username;
    }

    public void validate(SysUserEntity user)
    {
        Authentication usernamePasswordAuthenticationToken = AuthenticationContextHolder.getContext();
        String username = usernamePasswordAuthenticationToken.getName();
        String password = usernamePasswordAuthenticationToken.getCredentials().toString();

        Integer retryCount = redisCache.get(getCacheKey(username));

        if (retryCount == null)
        {
            retryCount = 0;
        }

        if (retryCount >= maxRetryCount)
        {
            throw new BizException(BizExpEnum.USER_FORBIDDEN, retryCount);
        }

        if (!matches(user, password))
        {
            retryCount = retryCount + 1;
            redisCache.put(getCacheKey(username), retryCount, Duration.ofMinutes(lockTime));
            throw new BizException(BizExpEnum.USER_PASSWORD_ERROR, retryCount);
        }
        else
        {
            clearLoginRecordCache(username);
        }
    }

    public boolean matches(SysUserEntity user, String rawPassword)
    {
        return SecurityUtils.matchesPassword(rawPassword, user.getPassword());
    }

    public void clearLoginRecordCache(String loginName)
    {
        if (redisCache.hasKey(getCacheKey(loginName)))
        {
            redisCache.delete(getCacheKey(loginName));
        }
    }
}
