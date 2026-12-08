package cn.kdaiy.captcha.service.impl;

import cn.kdaiy.captcha.vo.CaptchaVO;
import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.secure.Base64Utils;
import cn.kdaiy.common.basic.utils.uuid.IdUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.service.SysCaptchaService;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.FastByteArrayOutputStream;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.Serializable;
import java.time.Duration;
import java.util.Properties;

import static com.google.code.kaptcha.Constants.KAPTCHA_BORDER;
import static com.google.code.kaptcha.Constants.KAPTCHA_BORDER_COLOR;
import static com.google.code.kaptcha.Constants.KAPTCHA_IMAGE_HEIGHT;
import static com.google.code.kaptcha.Constants.KAPTCHA_IMAGE_WIDTH;
import static com.google.code.kaptcha.Constants.KAPTCHA_NOISE_COLOR;
import static com.google.code.kaptcha.Constants.KAPTCHA_NOISE_IMPL;
import static com.google.code.kaptcha.Constants.KAPTCHA_OBSCURIFICATOR_IMPL;
import static com.google.code.kaptcha.Constants.KAPTCHA_SESSION_CONFIG_KEY;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_CHAR_LENGTH;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_CHAR_SPACE;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_FONT_COLOR;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_FONT_NAMES;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_FONT_SIZE;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_IMPL;

/**
 * 数学验证码
 *
 * @author: peng_hao
 * @date: 2025/1/17 10:35:22
 * @version: v1.0
 */
@Component("CaptchaService")
@Slf4j
@ConditionalOnProperty(name = "app.captcha.type", havingValue = "math")
public class MathCaptchaServiceImpl implements SysCaptchaService {
    
    @Resource
    private RedisCache redisCache;

    private DefaultKaptcha captchaProducer;
    
    
    @PostConstruct
    public void init() {
        captchaProducer = new DefaultKaptcha();
        Properties config = new Properties();
        // 是否有边框 默认为true 我们可以自己设置yes，no
        config.setProperty(KAPTCHA_BORDER, "yes");
        // 边框颜色 默认为Color.BLACK
        config.setProperty(KAPTCHA_BORDER_COLOR, "105,179,90");
        // 验证码文本字符颜色 默认为Color.BLACK
        config.setProperty(KAPTCHA_TEXTPRODUCER_FONT_COLOR, "blue");
        // 验证码图片宽度 默认为200
        config.setProperty(KAPTCHA_IMAGE_WIDTH, "160");
        // 验证码图片高度 默认为50
        config.setProperty(KAPTCHA_IMAGE_HEIGHT, "60");
        // 验证码文本字符大小 默认为40
        config.setProperty(KAPTCHA_TEXTPRODUCER_FONT_SIZE, "35");
        // KAPTCHA_SESSION_KEY
        config.setProperty(KAPTCHA_SESSION_CONFIG_KEY, "kaptchaCodeMath");
        // 验证码文本生成器
        config.setProperty(KAPTCHA_TEXTPRODUCER_IMPL, "cn.kdaiy.captcha.config.KaptchaTextCreator");
        // 验证码文本字符间距 默认为2
        config.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_SPACE, "3");
        // 验证码文本字符长度 默认为5
        config.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "6");
        // 验证码文本字体样式 默认为new Font("Arial", 1, fontSize), new Font("Courier", 1, fontSize)
        config.setProperty(KAPTCHA_TEXTPRODUCER_FONT_NAMES, "Arial,Courier");
        // 验证码噪点颜色 默认为Color.BLACK
        config.setProperty(KAPTCHA_NOISE_COLOR, "white");
        // 干扰实现类
        config.setProperty(KAPTCHA_NOISE_IMPL, "com.google.code.kaptcha.impl.NoNoise");
        // 图片样式 水纹com.google.code.kaptcha.impl.WaterRipple 鱼眼com.google.code.kaptcha.impl.FishEyeGimpy 阴影com.google.code.kaptcha.impl.ShadowGimpy
        config.setProperty(KAPTCHA_OBSCURIFICATOR_IMPL, "com.google.code.kaptcha.impl.ShadowGimpy");
        
        captchaProducer.setConfig(new Config(config));
        
        log.info("Math Captcha init finish!");
    }

    @Override
    public Response<?> getCaptcha(Serializable captcha) {
        CaptchaVO captchaVO = (CaptchaVO) captcha;
        // 保存验证码信息
        String uuid = IdUtils.simpleUUID();
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + uuid;

        String capStr = null, code = null;
        BufferedImage image = null;

        // 生成验证码
        String capText = captchaProducer.createText();
        capStr = capText.substring(0, capText.lastIndexOf("@"));
        code = capText.substring(capText.lastIndexOf("@") + 1);
        image = captchaProducer.createImage(capStr);
        redisCache.put(verifyKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));
        // 转换流信息写出
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        try {
            ImageIO.write(image, "jpg", os);
        } catch (IOException e) {
            return Response.error(e.getMessage());
        }
        Response<?> ajax = Response.success();
        ajax.put("uuid", uuid);
        ajax.put("img", Base64Utils.encode(os.toByteArray()));
        return ajax;
    }

    @Override
    public Response<?> check(Serializable captcha) {
        CaptchaVO captchaVO = (CaptchaVO) captcha;
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + captchaVO.getClientUid();
        String cacheCaptcha = redisCache.get(verifyKey);
        if (cacheCaptcha == null)
        {
            throw new BizException("验证码已失效！");
        }
        if (!cacheCaptcha.equalsIgnoreCase(captchaVO.getCaptchaVerification()))
        {
            throw new BizException("验证码错误！");
        }
        return Response.success();
    }

    @Override
    public Response<?> verification(String captcha, String clientId) {
        CaptchaVO captchaVO = new CaptchaVO();
        captchaVO.setCaptchaVerification(captcha);
        captchaVO.setClientUid(clientId);
        return check(captchaVO);
    }

    public String captchaType() {
        return "math";
    }
}
