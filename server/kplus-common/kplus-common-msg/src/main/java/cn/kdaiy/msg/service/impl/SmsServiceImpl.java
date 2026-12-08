package cn.kdaiy.msg.service.impl;

import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.msg.service.MsgService;
import cn.kdaiy.msg.vo.MessageVo;
import com.alibaba.fastjson2.JSON;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.Duration;

@Service("SmsService")
@Slf4j
public class SmsServiceImpl implements MsgService {

    @Resource
    private RedisCache redisCache;

    private String accessKeyId;

    private String accessKeySecret;

    private String signName;

    private String templateCode;

    private int captchaExpireTime;

    private String endpoint;

    private Client client;

    @PostConstruct
    public void init() {
        // 获取阿里云短信服务配置
        accessKeyId = redisCache.getSysConfig("sys.sms.aliyun.accessKeyId");
        accessKeySecret = redisCache.getSysConfig("sys.sms.aliyun.accessKeySecret");
        signName = redisCache.getSysConfig("sys.sms.aliyun.signName");
        templateCode = redisCache.getSysConfig("sys.sms.aliyun.templateCode");
        endpoint = redisCache.get("sys.sms.aliyun.endpoint", "dysmsapi.aliyuncs.com");
        captchaExpireTime = redisCache.getSysConfig("sys.sms.expire-time", 5);
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret)
                    .setEndpoint(endpoint);
            client = new Client(config);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Aliyun SMS client", e);
        }
    }

    @Override
    public void sendVerificationCode(MessageVo mvo) {
        String cacheKey = CacheConstants.CAPTCHA_TYPE_PHONE + mvo.getTo();
        String cacheCode = redisCache.get(cacheKey);
        if (StringUtils.isNotEmpty(cacheCode)) {
            throw new BizException("验证码未过期，不要重复发送！");
        }
        SendSmsRequest sendSmsRequest = new SendSmsRequest()
                .setPhoneNumbers(mvo.getTo())
                .setSignName(StringUtils.defaultIfEmpty(mvo.getSignName(), signName))
                .setTemplateCode(StringUtils.defaultIfEmpty(mvo.getTemplateCode(), templateCode))
                .setTemplateParam(StringUtils.format("{\"code\":\"{}\"}", mvo.getCode()));
        try {
            SendSmsResponse smsResponse = client.sendSms(sendSmsRequest);
            if (smsResponse.getStatusCode() == HttpStatus.SC_OK && smsResponse.getBody().getCode().equals("OK")) {
                redisCache.put(cacheKey, mvo.getCode(), Duration.ofMinutes(captchaExpireTime));
                log.info("send SMS code {} to {} response: {}", mvo.getCode(), mvo.getTo(), JSON.toJSONString(smsResponse.getBody()));
            } else {
                log.error("send SMS code failed to {} : {}", mvo.getTo(), JSON.toJSONString(smsResponse.getBody()));
                throw new BizException(StringUtils.format("发送验证码失败！{}", smsResponse.getBody().getMessage()));
            }
        } catch (Exception e) {
            log.error("Failed to send SMS: {}", e.getMessage());
            throw new RuntimeException(StringUtils.format("Failed to send SMS: {}", e.getMessage()));
        }
    }

    @Override
    public void sendMessage(MessageVo mvo) {
        throw new UnsupportedOperationException("Unsupported operation");
    }

}