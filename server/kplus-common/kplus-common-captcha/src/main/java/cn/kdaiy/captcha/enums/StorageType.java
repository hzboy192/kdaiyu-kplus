package cn.kdaiy.captcha.enums;

/**
 * aj验证码存储类型
 *
 * @author: PengHao
 * @date: 2025/10/15 11:27:50
 * @version: v1.0
 */
public enum StorageType {
    /**
     * 内存.
     */
    local,
    /**
     * redis.
     */
    redis,
    /**
     * 其他.
     */
    other,
}
