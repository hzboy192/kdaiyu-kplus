package cn.kdaiy.common.boot.core.service;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.enums.BizExpEnum;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.model.LoginBody;
import cn.kdaiy.common.boot.core.model.LoginUser;
import cn.kdaiy.common.boot.manager.AsyncManager;
import cn.kdaiy.common.boot.manager.factory.AsyncFactory;
import cn.kdaiy.common.boot.security.AuthenticationContextHolder;
import cn.kdaiy.common.boot.utils.ip.IpUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.RememberMeAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.Duration;

/**
 * 登录校验方法
 * 
 * 
 */
@Component
@Slf4j
public class SysLoginService
{
    @Resource
    private UserSecurityTokenService userSecurityTokenService;

    @Resource
    private AuthenticationManager authenticationManager;

    @Resource
    private RedisCache redisCache;
    
    @Resource
    private SysUserService userService;

    @Resource
    private SysConfigService configService;

    @Resource
    private SysCaptchaService captchaService;

    private Boolean loginCaptchaEnabled;

    private Integer maxRetryNanCaptchaCount;

    private Integer maxRetryCount;

    private Integer lockTime;

    @PostConstruct
    public void init() {
        // 登录验证码是否开启
        loginCaptchaEnabled = Convert.toBool(redisCache.getSysConfig("sys.login.captchaEnabled", "false"));
        maxRetryNanCaptchaCount = redisCache.getSysConfig("sys.login.maxRetryNanCaptchaCount", 5);
        maxRetryCount = redisCache.getSysConfig("sys.login.maxRetryCount", 5);
        lockTime = redisCache.getSysConfig("sys.login.lockTime", 10);
    }
    
    /**
     * 登录验证
     *
     * @param loginBody 登录信息
     * @return token
     */
    public String login(LoginBody loginBody) {
        // 账号超过2次错误开启启用验证码
        Integer retryCount = getPasswordErrorCount(loginBody.getUsername());
        // 登录验证码是否开启
        if (loginCaptchaEnabled && retryCount >= maxRetryNanCaptchaCount) {
            if (StringUtils.isNotEmpty(loginBody.getCode())) {
                // 验证码校验
                validateCaptcha(loginBody, retryCount);
            } else {
                redisCache.put(CacheConstants.PWD_ERR_CNT_KEY + loginBody.getUsername(), retryCount + 1, Duration.ofMinutes(lockTime));
                throw new BizException(BizExpEnum.USER_CAPTCHA_ERROR, retryCount);
            }
        }
        
        // 登录前置校验
        loginPreCheck(loginBody.getUsername(), loginBody.getPassword(), retryCount);
        // 用户验证
        Authentication authentication = null;
        try {
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginBody.getUsername(), loginBody.getPassword());
            // 该方法会去调用MyUserDetailsService.loadUserByUsername
            authentication = authenticationManager.authenticate(authenticationToken);
            AuthenticationContextHolder.setContext(authenticationToken);
        } catch (Exception e) {
            // 记录错误次数，更严格的验证可以将客户端的ip地址记录到redis，限制一段时间内登录次数（可以自定义），超出指定次数则抛出异常
            redisCache.put(CacheConstants.PWD_ERR_CNT_KEY + loginBody.getUsername(), retryCount + 1, Duration.ofMinutes(lockTime));
            if (e instanceof BadCredentialsException) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginBody.getUsername(), Constants.FAILURE, "用户名密码不匹配！"));
                throw new BizException(BizExpEnum.USER_PASSWORD_ERROR, retryCount);
            } else {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginBody.getUsername(), Constants.FAILURE, e.getMessage()));
                throw new BizException(BizExpEnum.USER_INPUT_ERROR.getCode(), e.getMessage());
            }
        } finally {
            AuthenticationContextHolder.clearContext();
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginBody.getUsername(), Constants.SUCCESS, "用户名登录成功！"));
        redisCache.delete(CacheConstants.PWD_ERR_CNT_KEY + loginBody.getUsername());
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        // 生成token
        return userSecurityTokenService.createToken(loginUser);
    }


    /**
     * 通过记住我状态来登录
     * <p>
     * 通过cookie中的token信息登录
     *
     * @param loginBody 登录信息
     * @return token
     */
    public String loginRememberMe(LoginBody loginBody) {
        RememberMeAuthenticationToken authenticationToken = new RememberMeAuthenticationToken(loginBody.getUuid(), loginBody.getPassword(), null);
        AuthenticationContextHolder.setContext(authenticationToken);
        Authentication authentication = authenticationManager.authenticate(authenticationToken);
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        // 生成新的token
        return userSecurityTokenService.createToken(loginUser);
    }
    /**
     * 校验验证码
     *
     * @param loginBody 用户名
     * @param retryCount 验证码
     *
     */
    public void validateCaptcha(LoginBody loginBody, Integer retryCount)
    {
        Response<?> response = captchaService.verification(loginBody.getCode(), loginBody.getUuid());
        if (response.getStatus() != HttpStatus.SC_OK) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginBody.getUsername(), Constants.FAILURE, response.getMessage()));
            redisCache.put(CacheConstants.PWD_ERR_CNT_KEY + loginBody.getUsername(), retryCount + 1, Duration.ofMinutes(lockTime));
            throw new BizException(BizExpEnum.USER_CAPTCHA_ERROR, retryCount);
        }
    }
    

    /**
     * 登录前置校验
     * @param username 用户名
     * @param password 用户密码
     */
    public void loginPreCheck(String username, String password, Integer retryCount)
    {
        // 用户名或密码为空 错误
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.FAILURE, "用户名密码不能为空！"));
            throw new BizException(BizExpEnum.USER_PASSWORD_ERROR, retryCount);
        }
        // IP黑名单校验
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.FAILURE, "黑名单用户，禁止访问！"));
            throw new BizException(BizExpEnum.USER_FORBIDDEN, retryCount);
        }
        // 重试次数超限
        if (retryCount >= maxRetryCount) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.FAILURE, "密码错误超过" + maxRetryCount + "次！被锁定" + lockTime + "分钟"));
            throw new BizException(BizExpEnum.USER_LOCKED, retryCount);
        }
        
    }

    /**
     * 记录登录信息
     *
     * @param userId 用户ID
     */
    public void recordLoginInfo(Long userId)
    {
        SysUserEntity sysUser = new SysUserEntity();
        sysUser.setUserId(userId);
        sysUser.setLoginIp(IpUtils.getIpAddr());
        sysUser.setLoginDate(DateUtil.date().toTimestamp());
        userService.updateUserProfile(sysUser);
    }


    /**
     * 根据用户名获取密码错误尝试的次数
     *
     * @param username 用户名
     * @return 返回密码错误尝试的次数如果之前没有错误尝试，则返回0
     */
    private Integer getPasswordErrorCount(String username) {
        // 从Redis缓存中获取特定用户名的密码错误尝试次数
        Integer retryCount = redisCache.get(CacheConstants.PWD_ERR_CNT_KEY + username);

        // 如果找不到错误尝试的记录，则默认返回0
        return retryCount == null ? 0 : retryCount;
    }
    
}
