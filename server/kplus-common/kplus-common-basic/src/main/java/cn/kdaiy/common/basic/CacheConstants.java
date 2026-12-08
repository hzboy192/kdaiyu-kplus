package cn.kdaiy.common.basic;

/**
 * 缓存的key 常量
 * 
 * 
 */
public class CacheConstants
{
    /**
     * 应用key前缀
     */
    public static final String APP_PREFIX_KEY = "app:";

    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = APP_PREFIX_KEY + "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = APP_PREFIX_KEY + "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = APP_PREFIX_KEY + "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = APP_PREFIX_KEY + "sys_dict:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = APP_PREFIX_KEY + "security:rep_limit:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = APP_PREFIX_KEY + "security:rate_limit:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = APP_PREFIX_KEY + "pwd_err_cnt:";

    /**
     * 客户端尝试登录错误次数 redis key
     */
    public static final String TRY_LOGIN_ERR_CNT_KEY = APP_PREFIX_KEY + "try_login_err_cnt:";

    /**
     * 验证码类型(手机)
     */
    public static final String CAPTCHA_TYPE_PHONE = CAPTCHA_CODE_KEY + "phone:";

    /**
     * 验证码类型(邮箱)
     */
    public static final String CAPTCHA_TYPE_EMAIL = CAPTCHA_CODE_KEY + "email:";


    /**
     * 密码重置邮件
     */
    public static final String PWD_RESET_EMAIL = APP_PREFIX_KEY + "pwd:reset:";

}
