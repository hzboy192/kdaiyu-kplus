package cn.kdaiy.common.basic.enums;

import cn.kdaiy.common.basic.exception.BaseExceptEnum;

/**
 * 业务异常类型
 *
 * @author: peng_hao
 * @date: 2025/1/22 10:07:50
 * @version: v1.0
 */
public enum BizExpEnum implements BaseExceptEnum {
    
    SYSTEM_ERROR(500, "系统异常!"),
    
    PARAM_ERROR(400, "参数错误!"),
    
    USER_NOT_EXIST(400100, "用户不存在!"),
    
    USER_PASSWORD_ERROR(400101, "用户名或密码错误!"),
    
    USER_NOT_PERMISSION(400403, "用户无权限!"),
    
    USER_CAPTCHA_ERROR(400104, "验证码错误!"),

    USER_INPUT_ERROR(400105, "用户输入非法！"),

    USER_FORBIDDEN(400106, "用户被禁止访问！"),
    
    USER_LOCKED(400107, "用户被锁定！"),

    USER_REPEATED_SUBMIT(400108, "不允许重复提交，请稍候再试！"),

    USER_RATE_LIMIT(400109, "访问过于频繁，请稍候再试！");

    private final Integer code;

    private final String message;

    BizExpEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}
