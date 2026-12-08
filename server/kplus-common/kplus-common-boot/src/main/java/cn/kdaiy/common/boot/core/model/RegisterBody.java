package cn.kdaiy.common.boot.core.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户注册对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RegisterBody extends LoginBody
{

    /**
     * 昵称
     */
    private String nickName;
    /**
     * 手机号
     */
    private String telPhone;

    /**
     * 邮箱
     */
    private String eMail;

    /**
     *  身份证号码
     */
    private String idCard;

    /**
     * 性别
     */
    private String sex;

    /**
     * 邀请码
     */
    private String inviteCode;

    /**
     * 默认角色
     */
    private String defaultRole;
}
