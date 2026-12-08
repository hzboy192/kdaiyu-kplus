package cn.kdaiy.gen.controller;

import cn.kdaiy.common.basic.utils.secure.AESUtils;
import cn.kdaiy.common.basic.utils.secure.RSAUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 加解密控制器
 *
 */
@Slf4j
@RestController
@RequestMapping("/tools/crypto")
public class CryptoController {

    /**
     * AES加密接口
     *
     * @param text 待加密文本
     * @return 加密结果
     */
    @PostMapping("/aes/encrypt")
    public Response<?> aesEncrypt(@RequestBody String text) {
        String result = AESUtils.encrypt(text);
        return Response.success(result);
    }

    /**
     * AES解密接口
     *
     * @param text 待解密文本
     * @return 解密结果
     */
    @PostMapping("/aes/decrypt")
    public Response<?> aesDecrypt(@RequestBody String text) {
        String result = AESUtils.decrypt(text);
        return Response.success(result);
    }

    /**
     * RSA加密接口
     *
     * @param text 待加密文本
     * @return 加密结果
     */
    @PostMapping("/rsa/encrypt")
    public Response<?> rsaEncrypt(@RequestBody String text) {
        try {
            String result = RSAUtils.encrypt(text, RSAUtils.PUBLIC_KEY);
            return Response.success(result);
        } catch (Exception e) {
            log.error("RSA加密异常", e);
            return Response.error("加密失败");
        }
    }

    /**
     * RSA解密接口
     *
     * @param text 待解密文本
     * @return 解密结果
     */
    @PostMapping("/rsa/decrypt")
    public Response<?> rsaDecrypt(@RequestBody String text) {
        try {
            String result = RSAUtils.decrypt(text, RSAUtils.PRIVATE_KEY);
            return Response.success(result);
        } catch (Exception e) {
            log.error("RSA解密异常", e);
            return Response.error("解密失败");
        }
    }

    /**
     * Bcrypt加密接口
     *
     * @param text 待加密文本
     * @return 加密结果
     */
    @PostMapping("/bcrypt/encrypt")
    public Response<?> bcryptEncrypt(@RequestBody String text) {
        try {
            String result = SecurityUtils.encryptPassword(text);
            return Response.success(result);
        } catch (Exception e) {
            log.error("Bcrypt解密异常!", e);
            return Response.error("解密失败!");
        }
    }

}
