package cn.kdaiy.common.basic;

import java.util.Locale;

/**
 * 全局静态常量
 */
public class Constants {
    
    public static final String SUCCESS = "Success";

    public static final String ERROR = "Error";

    public static final String FAILURE = "Failure";

    public static final String SERVER_ERROR = "SERVER_ERROR";

    public static final String BIZ_EXCEPTION = "BIZ_EXCEPTION";

    public static final String BIZ_LOGIN_FAILED = "LOGIN_FAILED";

    public static final String PARAMS_INVALID = "PARAMS_INVALID";

    /**
     * 通用成功标识
     */
    public static final String SUCCESS_CHAR_0 = "0";

    /**
     * 通用失败标识
     */
    public static final String FAIL_CHAR_1 = "1";

    /**
     * 注销
     */
    public static final String LOGOUT = "Logout";

    /**
     * 注册
     */
    public static final String REGISTER = "Register";

    /**
     * http code 200
     */
    public static final Integer HTTP_STATUS_SUCCESS = 200;


    /**
     * http code 500
     */
    public static final Integer HTTP_STATUS_ERROR = 500;

    /**
     * http code 400 业务异常！
     */
    public static final Integer HTTP_STATUS_BIZ_ERROR = 400;

    /**
     * http code 401
     */
    public static final Integer HTTP_STATUS_NOT_AUTH_FAILED = 401;
    /**
     * http code 402 验证失败！
     */
    public static final Integer HTTP_STATUS_BIZ_VALID_FAILED = 402;
    /**
     * http code 403
     */
    public static final Integer HTTP_STATUS_NOT_ALLOW = 403;
    /**
     * http code 404
     */
    public static final Integer HTTP_STATUS_NOT_FOUND = 404;
    
    /**
     * http code 422 参数错误！
     */
    public static final Integer HTTP_STATUS_BIZ_PARAM_ERROR = 422;

    /**
     * 系统警告消息
     */
    public static final Integer HTTP_STATUS_WARN = 601;
    

    public static final String HEADER_AUTHORIZATION = "Authorization";

    public static final String HEADER_X_Forwarded_For = "X-Forwarded-For";

    public static final String HEADER_GATEWAY_TOKEN = "gateway-token";


    public static final String OFF = "off";

    public static final String ON = "on";

    /**
     * 启用：Y
     */
    public static final String ENABLE_Y = "Y";

    /**
     * 禁用：N
     */
    public static final String DISABLE_N = "N";

    /**
     * 关闭/异常：1
     */
    public static final String STATUS_1 = "1";

    /**
     * 正常：0
     */
    public static final String STATUS_0 = "0";
    

    public static final String CAN_NOT_BE_EMPTY = "{} can not be empty!";

    /**
     * UTF-8 字符集
     */
    public static final String UTF8 = "UTF-8";

    /**
     * GBK 字符集
     */
    public static final String GBK = "GBK";

    /**
     * 系统语言
     */
    public static final Locale DEFAULT_LOCALE = Locale.SIMPLIFIED_CHINESE;

    /**
     * www主域
     */
    public static final String WWW = "www.";

    /**
     * http请求
     */
    public static final String HTTP = "http://";

    /**
     * https请求
     */
    public static final String HTTPS = "https://";

    /**
     * 用户名长度限制
     */
    public static final int USERNAME_MIN_LENGTH = 2;
    public static final int USERNAME_MAX_LENGTH = 30;

    /**
     * 密码长度限制
     */
    public static final int PASSWORD_MIN_LENGTH = 6;
    public static final int PASSWORD_MAX_LENGTH = 120;

    /**
     * 所有权限标识
     */
    public static final String ALL_PERMISSION = "*:*:*";

    /**
     * 管理员角色权限标识
     */
    public static final String SUPER_ADMIN = "admin";

    /**
     * 角色权限分隔符
     */
    public static final String ROLE_DELIMETER = ",";

    /**
     * 权限标识分隔符
     */
    public static final String PERMISSION_DELIMETER = ",";

    /**
     * 验证码有效期（分钟）
     */
    public static final Integer CAPTCHA_EXPIRATION = 2;

    /**
     * 令牌
     */
    public static final String TOKEN = "token";

    /**
     * 令牌前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 用户ID
     */
    public static final String JWT_USERID = "userid";

    /**
     * 用户名称
     */
    public static final String JWT_USERNAME = "sub";

    /**
     * 用户头像
     */
    public static final String JWT_AVATAR = "avatar";

    /**
     * 创建时间
     */
    public static final String JWT_CREATED = "created";

    /**
     * 用户权限
     */
    public static final String JWT_AUTHORITIES = "authorities";

    /**
     * 资源映射路径 前缀
     */
    public static final String RESOURCE_PREFIX = "/files";

    /**
     * RMI 远程方法调用
     */
    public static final String LOOKUP_RMI = "rmi:";

    /**
     * LDAP 远程方法调用
     */
    public static final String LOOKUP_LDAP = "ldap:";

    /**
     * LDAPS 远程方法调用
     */
    public static final String LOOKUP_LDAPS = "ldaps:";
    /**
     * 删除标识：已删除
     */
    public static final String FLAG_TRUE = "1";
    
    /**
     * 删除标识：未删除
     */
    public static final String FLAG_FALSE = "0";
    
    /**
     * 自动识别json对象白名单配置（仅允许解析的包名，范围越小越安全）
     */
    public static final String[] JSON_WHITELIST_STR = { "org.springframework", "cn.kdaiy" };

    /**
     * 定时任务白名单配置（仅允许访问的包名，如其他需要可以自行添加）
     */
    public static final String[] JOB_WHITELIST_STR = {"cn.kdaiy.qrtz.task"};
    

    /**
     * 定时任务违规的字符
     */
    public static final String[] JOB_ERROR_STR = { "java.net.URL", "javax.naming.InitialContext", "org.yaml.snakeyaml",
            "org.springframework", "org.apache", "cn.kdaiy.common.utils.file", "cn.kdaiy.common.config", "cn.kdaiy.gen"};
}
