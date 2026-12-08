package cn.kdaiy.msg.service.impl;

import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.entity.SysTemplatesEntity;
import cn.kdaiy.common.boot.core.service.SysTemplatesService;
import cn.kdaiy.common.boot.utils.SpringUtils;
import cn.kdaiy.msg.service.MsgService;
import cn.kdaiy.msg.vo.MessageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static cn.kdaiy.msg.config.EmailConfig.captchaExpireTime;
import static cn.kdaiy.msg.config.EmailConfig.user;

@Slf4j
@Service("mailService")
public class MailServiceImpl implements MsgService {

    @Value("${app.name}")
    private String appName;

    @Resource
    private RedisCache redisCache;

    @Resource
    private SysTemplatesService templatesService;

    @Override
    public void sendVerificationCode(MessageVo mvo) {
        String cacheKey = CacheConstants.CAPTCHA_TYPE_EMAIL + mvo.getTo();
        String cacheCode = redisCache.get(cacheKey);
        if (StringUtils.isNotEmpty(cacheCode)) {
            throw new BizException("验证码未过期，不要重复发送！");
        }
        SysTemplatesEntity template = templatesService.getOneByKey("email_verify_code");
        if (template == null) {
            throw new BizException("邮件验证码模板不存在！");
        }
        String content = StringUtils.format(template.getTplContent(), mvo.getCode(), captchaExpireTime);
        mvo.setContent(content);
        sendEmail(mvo);
        redisCache.put(cacheKey, mvo.getCode(), Duration.ofMinutes(captchaExpireTime));
    }

    @Override
    public void sendMessage(MessageVo mvo) {
        sendEmail(mvo);
    }

    private void sendEmail(MessageVo mvo) {
        // 输入验证
        if (StringUtils.isEmpty(mvo.getTo()) || StringUtils.isEmpty(mvo.getSubject()) || StringUtils.isEmpty(mvo.getCode())) {
            throw new IllegalArgumentException("收件人、主题和内容不能为空!");
        }
        try {
            JavaMailSender mailSender = SpringUtils.getBean(JavaMailSender.class);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(StringUtils.defaultString(mvo.getFrom(), user), appName);
            helper.setTo(mvo.getTo());
            helper.setSubject(mvo.getSubject());
            helper.setText(mvo.getContent(), true);
            mailSender.send(message);
            log.info("Send email to {} successfully!", mvo.getTo());
        } catch (Exception e) {
            log.error("Failed to send email to {}.", mvo.getTo(), e);
            throw new RuntimeException("邮件发送异常！");
        }
    }

}