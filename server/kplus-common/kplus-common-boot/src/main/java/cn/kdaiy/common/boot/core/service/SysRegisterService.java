package cn.kdaiy.common.boot.core.service;

import cn.hutool.core.convert.Convert;
import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.secure.AESUtils;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.model.RegisterBody;
import cn.kdaiy.common.boot.manager.AsyncManager;
import cn.kdaiy.common.boot.manager.factory.AsyncFactory;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 注册校验方法
 * 
 */
@Component
public class SysRegisterService
{
    @Resource
    private SysUserService userService;

    @Resource
    private SysConfigService configService;

    @Resource
    private SysUserRoleService roleUserService;

    @Resource
    private RedisCache redisCache;

    /**
     * 注册
     */
    @Transactional
    public void register(RegisterBody registerBody)
    {
        Boolean captchaEnabled = Convert.toBool(redisCache.getSysConfig("sys.account.registerCaptchaEnabled", "false"));
        SysUserEntity sysUser = new SysUserEntity();
        String codeKey = "";
        // 验证码开关
        if (captchaEnabled)
        {
            codeKey = userService.validateCaptcha(registerBody.getUsername(), registerBody.getUuid(), registerBody.getCode());
        }

        String plainPassword = validRegister(registerBody);
        sysUser.setUserName(registerBody.getUsername());
        sysUser.setPassword(SecurityUtils.encryptPassword(plainPassword));
        sysUser.setEmail(registerBody.getEMail());
        sysUser.setPhonenumber(registerBody.getTelPhone());
        sysUser.setNickName(registerBody.getNickName());
        sysUser.setIdCard(registerBody.getIdCard());
        String deptId = redisCache.get(CacheConstants.SYS_CONFIG_KEY + "sys.user.registerDept");
        sysUser.setDeptId(StringUtils.isBlank(deptId) ? 0L : Long.parseLong(deptId));
        boolean regFlag = userService.registerUser(sysUser);
        if (!regFlag) {
            throw new BizException("注册失败,请联系系统管理人员。");
        } else {
            if (StringUtils.isNotEmpty(registerBody.getDefaultRole())) {
                roleUserService.setUserRoles(sysUser.getUserId(), registerBody.getDefaultRole());
            } else {
                roleUserService.addDefaultRole(sysUser.getUserId());
            }
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(registerBody.getUsername(), "register", "用户注册成功！"));
        }
        userService.removeCaptcha(codeKey);
    }

    public String validRegister(RegisterBody registerBody) {
        SysUserEntity user = new SysUserEntity();
        user.setUserName(registerBody.getUsername());
        if (StringUtils.isEmpty(registerBody.getUsername())) {
            throw new BizException("用户名不能为空！");
        }
        if (StringUtils.isEmpty(registerBody.getPassword())) {
            throw new BizException("用户密码不能为空！");
        }
        // 前端密码使用AES加密传输，校验只使用解密后的明文
        String password;
        try {
            password = AESUtils.decrypt(registerBody.getPassword());
        } catch (RuntimeException e) {
            throw new BizException("密码格式错误！");
        }
        if (registerBody.getUsername().length() < Constants.USERNAME_MIN_LENGTH
                || registerBody.getUsername().length() > Constants.USERNAME_MAX_LENGTH) {
            throw new BizException("账户长度必须在2到20个字符之间！");
        }
        if (password.length() < Constants.PASSWORD_MIN_LENGTH
                || password.length() > Constants.PASSWORD_MAX_LENGTH) {
            throw new BizException("密码长度必须在5到120个字符之间！");
        }
        if (!userService.checkUserNameUnique(user)) {
            throw new BizException("注册账号已存在！");
        }

        // 识别账户类型更新到对于字段
        if (StringUtils.isEmpty(registerBody.getEMail()) && StringUtils.isEmail(registerBody.getUsername())) {
            registerBody.setEMail(registerBody.getUsername());
        }
        if (StringUtils.isEmpty(registerBody.getTelPhone()) && StringUtils.isPhoneNumber(registerBody.getUsername())) {
            registerBody.setTelPhone(registerBody.getUsername());
        }
        user.setEmail(registerBody.getEMail());
        user.setPhonenumber(registerBody.getTelPhone());
        user.setIdCard(registerBody.getIdCard());
        if (StringUtils.isNotEmpty(registerBody.getEMail()) && !userService.checkEmailUnique(user)) {
            throw new BizException("邮箱已注册！");
        }
        if (StringUtils.isNotEmpty(registerBody.getTelPhone()) && !userService.checkPhoneUnique(user)) {
            throw new BizException("手机号已注册！");
        }
        if (StringUtils.isNotEmpty(registerBody.getIdCard()) && !userService.checkIdCardUnique(user)) {
            throw new BizException("身份证号已注册！");
        }
        return password;
    }


}
