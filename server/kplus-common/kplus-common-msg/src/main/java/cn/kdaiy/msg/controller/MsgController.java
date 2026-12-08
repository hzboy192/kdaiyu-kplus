package cn.kdaiy.msg.controller;

import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.enums.LimitType;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.RandomUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.secure.AESUtils;
import cn.kdaiy.common.basic.utils.secure.RSAUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.annotation.Anonymous;
import cn.kdaiy.common.boot.annotation.RateLimiter;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.config.AppConfig;
import cn.kdaiy.common.boot.core.entity.SysTemplatesEntity;
import cn.kdaiy.common.boot.core.service.SysConfigService;
import cn.kdaiy.common.boot.core.service.SysTemplatesService;
import cn.kdaiy.common.boot.utils.ip.IpUtils;
import cn.kdaiy.msg.service.MsgService;
import cn.kdaiy.msg.vo.MessageVo;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.apache.http.util.Asserts;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 发送消息服务
 *
 * @author: peng_hao
 * @date: 2025/1/10 09:48:24
 * @version: v1.0
 */
@Controller
@RequestMapping("/msg")
@Slf4j
public class MsgController {

    @Resource(name = "mailService")
    private MsgService mailService;

    @Resource(name = "SmsService")
    private MsgService smsService;

    @Resource
    private SysConfigService configService;

    @Resource
    private SysTemplatesService templatesService;

    @Resource
    private RedisCache redisCache;

    /**
     * 发送邮箱验证码
     * <p>
     * 步骤：<br/>
     * 1.发送邮件，<br/>
     * 2.邮件点击链接，跳转至重置密码页面，<br/>
     * 3.重置密码页面输入新密码，<br/>
     * 4.点击重置按钮，提交新密码，<br/>
     * 5.重置成功，跳转至登录页面。<br/>
     * </p>
     */
    @PostMapping("/sendMailVerificationCode")
    @Anonymous
    @RateLimiter(limitType = LimitType.IP, time = 12 * 60 * 60, count = 10, bizCode = "sendMailVerificationCode")
    @ResponseBody
    public Response<?> sendMailVerificationCode(HttpServletRequest request, @RequestBody @Valid MessageVo messageVo) {
        String ipAddress = IpUtils.getIpAddr(request);
        messageVo.setType("email");
        log.info("发送邮箱验证码，ip:{}, email:{}", ipAddress, messageVo.getTo());
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr())) {
            log.error("黑名单用户，禁止访问！ip:{}, email:{}", ipAddress, messageVo.getTo());
            throw new BizException(HttpStatus.SC_FORBIDDEN, "禁止访问！");
        }
        if (StringUtils.isEmpty(messageVo.getCode())) {
            String code = String.valueOf(RandomUtils.getRandomInt(10000, 99999));
            messageVo.setCode(code);
        }
        messageVo.setTo(AESUtils.decrypt(messageVo.getTo()));
        mailService.sendVerificationCode(messageVo);
        return Response.success();
    }

    /**
     * 发送短信证码
     * <p>
     * 注意：短信发送服务未匿名访问，无权限管控。保证不被篡改参数盗刷短信额度。对接受者（to参数）进行加密传输。加密方式和用户登录时密码加密一致。<br/>
     * 1.to 未手机号或邮箱，多个用逗号隔开<br>
     * 2.SignName 签名，未提供将使用系统配置<br/>
     * 3.TemplateCode 模板ID，未提供将使用系统配置 <br/>
     * </p>
     */
    @ResponseBody
    @PostMapping("/sendSMSVerificationCode")
    @Anonymous
    @RateLimiter(limitType = LimitType.IP, time = 12 * 60 * 60, count = 10, bizCode = "sendSMSVerificationCode")
    public Response<?> sendSMSVerificationCode(HttpServletRequest request, @RequestBody @Valid MessageVo messageVo) {
        String ipAddress = IpUtils.getIpAddr(request);
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr())) {
            log.error("黑名单用户，禁止访问！ip:{}", ipAddress);
            throw new BizException(HttpStatus.SC_FORBIDDEN, "禁止访问！");
        }
        messageVo.setType("sms");
        if (StringUtils.isEmpty(messageVo.getCode())) {
            String code = String.valueOf(RandomUtils.getRandomInt(10000, 99999));
            messageVo.setCode(code);
        }
        try {
            messageVo.setTo(AESUtils.decrypt(messageVo.getTo()));
            smsService.sendVerificationCode(messageVo);
        } catch (Exception e) {
            log.error("Send sms error！{}", e.getMessage());
            return Response.error("Send sms error！");
        }
        return Response.success();
    }


    /**
     * 发送密码重置邮件
     * <p>
     * 步骤：<br>
     * 1.发送邮件，<br>
     * 2.邮件点击链接，跳转至重置密码页面，<br/>
     * 3.重置密码页面输入新密码，<br/>
     * 4.点击重置按钮，提交新密码，<br/>
     * 5.重置成功，跳转至登录页面。<br/>
     * </p>
     */
    @ResponseBody
    @PostMapping("/sendMailPasswdReset")
    @Anonymous
    @RateLimiter(limitType = LimitType.IP, count = 10, bizCode = "sendMailPasswdReset")
    public Response<?> sendPwdResetInEmail(HttpServletRequest request, @RequestBody @Valid MessageVo messageVo) {
        String toMail = messageVo.getTo();
        String ipAddress = IpUtils.getIpAddr(request);
        log.info("发送密码重置邮件，ip:{}, email:{}", ipAddress, toMail);
        try {
            String cacheKey = CacheConstants.PWD_RESET_EMAIL + toMail;
            if (redisCache.hasKey(cacheKey)) {
                return Response.error("重置邮件已发送，请勿重复发送邮件！");
            }
            String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
            if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr())) {
                log.error("黑名单用户，禁止访问！ip:{}, email:{}", ipAddress, toMail);
                throw new BizException(HttpStatus.SC_FORBIDDEN, "禁止访问！");
            }
            Map<String, Object> params = new HashMap<>();
            params.put("userName", toMail);
            String token = RSAUtils.encrypt(toMail, RSAUtils.PUBLIC_KEY);
            String restPwdLink = AppConfig.site + "/api/msg/resetPasswd?reset_pwd_token=" + URLEncoder.encode(token, "utf-8");
            params.put("resetPwdLink", restPwdLink);
            params.put("appLink", AppConfig.site);
            SysTemplatesEntity templatesEntity = templatesService.renderByKey("email_passwd_reset", params);
            MessageVo message = new MessageVo();
            message.setSubject(templatesEntity.getTitle());
            message.setTo(toMail);
            message.setType("email");
            message.setContent(templatesEntity.getRenderContent());
            mailService.sendMessage(message);
            redisCache.put(cacheKey, token, Duration.ofMinutes(60 * 24));
        } catch (Exception e) {
            log.error("发送密码重置邮件异常! 账户：{}", toMail, e);
            return Response.error("发送密码重置邮件异常!");
        }
        return Response.success();
    }

    /**
     * 邮箱重置密码链接验证
     * <p>
     * 1.验证链接是否过期，未过期则跳转至重置密码页面。<br/>
     * 2.如果链接未过期，将token携带过去，前端解密token获取账号信息，然后设置密码。<br/>
     * </p>
     */
    @GetMapping("/validMailPasswdResetUrl")
    @Anonymous
    public String pwdResetInEmail(String reset_pwd_token) {
        try {
            Asserts.check(StringUtils.isNotEmpty(reset_pwd_token), "密码重置链接异常！");
            String email = RSAUtils.decrypt(reset_pwd_token, RSAUtils.PRIVATE_KEY);
            String cacheKey = CacheConstants.PWD_RESET_EMAIL + email;
            String message = "";
            String cacheToken = "";
            if (redisCache.hasKey(cacheKey)) {
                message = "OK";
                cacheToken = URLEncoder.encode(redisCache.get(cacheKey), "utf-8");
            } else {
                message = "链接已过期，请重新发送密码重置邮件！";
            }
            String resetPasswordUrl = configService.selectConfigByKey("sys.reset.password.url");
            if (StringUtils.isNetAddress(resetPasswordUrl)) {
                String redirectUrl = StringUtils.format(resetPasswordUrl, cacheToken, message);
                return "redirect:" + redirectUrl;
            } else {
                throw new BizException("缺少密码重置链接配置，配置编码：sys.reset.password.url");
            }
        } catch (Exception e) {
            log.error("密码重置链接异常! error: {}", e.getMessage());
            return JSONObject.toJSONString(Response.bizError(HttpStatus.SC_FORBIDDEN, "非法输入！", "密码重置链接异常!"));
        }
    }
}
