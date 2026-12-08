package cn.kdaiy.common.basic.utils.secure;

import cn.kdaiy.common.basic.utils.RandomUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Security;

/**
 * AES加密解密工具
 * https://www.bejson.com/enc/rsa/
 *
 * @author: Francis
 * @date: 2024/9/24 21:43:24
 * @version: v1.0
 */
@Slf4j
public class AESUtils {
    public final static String KEY_ALGORITHMS = "AES";
    public final static String CIPHER_ALGORITHM = "AES/CBC/PKCS7Padding";
    public final static int KEY_SIZE_128 = 128;
    public final static int KEY_SIZE_256 = 256;
    // AES 秘钥，需要与前端保持一致
    public static String AES_CBC_KEY = "eJdtuQJdrHEkgtYwE=znr5*VYnjDpV&T";
    public static String AES_CBC_KEY_IV = "WAr72X%cGkVnHtJ8";
    
    public static String AES_SECURE_KEY_BASE64;
    private static byte[] KEY_VI_BYTE = null;

    /**
     * 对于JDK 1.8.0_151及之前的版本，需要从Oracle官网下载无限制强度管辖权策略文件（JCE无限制强度管辖权策略文件）以支持AES 256位加密。
     * 从JDK 1.8.0_152版本开始，可以通过设置运行环境中的属性来启用AES 256位加密支持：
     */
    static {
        Security.setProperty("crypto.policy", "unlimited");
        Security.addProvider(new BouncyCastleProvider());
        init();
    }

    public static void init(){
        AES_SECURE_KEY_BASE64 = Base64Utils.encode(AES_CBC_KEY.getBytes(StandardCharsets.UTF_8));
        KEY_VI_BYTE = AES_CBC_KEY_IV.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 随机生成KeyIv值
     * 
     * @return
     */
    public static String getRandomKeyIv(){
        return RandomUtils.getRandomString(16);
    }
    /**
     * 生成AES密钥
     *
     * @return
     * @throws Exception
     */
    private static String getKeyAES(int keySize) throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(KEY_ALGORITHMS);
        keyGen.init(keySize);
        SecretKey key = keyGen.generateKey();
        return Base64Utils.encode(key.getEncoded());
    }
    
    /**
     * 生成AES密钥，base64编码格式 (128)
     *
     * @return
     * @throws Exception
     */
    public static String getKeyAES_128() throws Exception {
        return getKeyAES(KEY_SIZE_128);
    }

    /**
     * 生成AES密钥，base64编码格式 (256)
     *
     * @return
     * @throws Exception
     */
    public static String getKeyAES_256() throws Exception {
        return getKeyAES(KEY_SIZE_256);
    }

    /**
     * 根据base64Key获取SecretKey对象
     *
     * @param base64Key
     * @return
     */
    public static SecretKey loadKeyAES(String base64Key) {
        byte[] bytes = Base64Utils.decode(base64Key);
        SecretKeySpec secretKeySpec = new SecretKeySpec(bytes, KEY_ALGORITHMS);
        return secretKeySpec;
    }

    /**
     * AES 加密字符串，SecretKey对象
     *
     * @param key
     * @param encryptData
     * @param encode
     * @return
     */
    public static String encrypt(SecretKey key, String keyIv, String encryptData, String encode) {
        try {
            final Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            byte[] keyIvByte = KEY_VI_BYTE;
            // 可以随机产生iv值进行加密，解密是需要提供一致的iv值
            if (StringUtils.isNotEmpty(keyIv)){
                keyIvByte = keyIv.getBytes(StandardCharsets.UTF_8);
            } 
            cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(keyIvByte));
            byte[] encryptBytes = encryptData.getBytes(encode);
            byte[] result = cipher.doFinal(encryptBytes);
            return Base64Utils.encode(result);
        } catch (Exception e) {
            log.error("加密异常:{}", e.getMessage());
            throw new RuntimeException("参数异常！");
        }
    }

    /**
     * AES 加密字符串，base64Key对象
     *
     * @param base64Key
     * @param encryptData
     * @param encode
     * @return
     */
    public static String encrypt(String base64Key, String encryptData, String encode) {
        SecretKey key = loadKeyAES(base64Key);
        return encrypt(key, null, encryptData, encode);
    }

    public static String encrypt(String encryptData) {
        SecretKey key = loadKeyAES(AES_SECURE_KEY_BASE64);
        return encrypt(key, null, encryptData, StandardCharsets.UTF_8.name());
    }

    /**
     *  加密字符串，业务根据需要自定已IV值。
     * @param encryptData
     * @param keyIv
     * @return
     */
    public static String encrypt(String encryptData, String keyIv) {
        SecretKey key = loadKeyAES(AES_SECURE_KEY_BASE64);
        return encrypt(key, keyIv, encryptData, StandardCharsets.UTF_8.name());
    }

    /**
     * AES 解密字符串，SecretKey对象
     *
     * @param key
     * @param decryptData
     * @param encode
     * @return
     */
    public static String decrypt(SecretKey key, String keyIv, String decryptData, String encode) {
        try {
            final Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            byte[] keyIvByte = KEY_VI_BYTE;
            // 可以随机产生iv值进行加密，解密是需要提供一致的iv值
            if (StringUtils.isNotEmpty(keyIv)){
                keyIvByte = keyIv.getBytes(StandardCharsets.UTF_8);
            }
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(keyIvByte));
            byte[] decryptBytes = Base64Utils.decode(decryptData);
            byte[] result = cipher.doFinal(decryptBytes);
            return new String(result, encode);
        } catch (Exception e) {
            log.error("解密异常: {}", e.getMessage());
            throw new RuntimeException("参数异常！");
        }
    }

    /**
     * AES 解密字符串，base64Key对象
     *
     * @param base64Key
     * @param decryptData
     * @param encode
     * @return
     */
    public static String decrypt(String base64Key, String decryptData, String encode) {
        SecretKey key = loadKeyAES(base64Key);
        return decrypt(key, null, decryptData, encode);
    }

    public static String decrypt(String decryptData) {
        SecretKey key = loadKeyAES(AES_SECURE_KEY_BASE64);
        return decrypt(key, null, decryptData, StandardCharsets.UTF_8.name());
    }

    /**
     * 根据指定的IV值解密
     * 
     * @param decryptData
     * @param keyIv
     * @return
     */
    public static String decrypt(String decryptData, String keyIv) {
        SecretKey key = loadKeyAES(AES_SECURE_KEY_BASE64);
        return decrypt(key, keyIv, decryptData, StandardCharsets.UTF_8.name());
    }
}
