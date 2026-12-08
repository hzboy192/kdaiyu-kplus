package cn.kdaiy.common.boot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 项目相关配置
 * 
 * 先通过配置文件初始化，启动完毕后再AppStartedListener中根据redis缓存进行刷新。
 */
@Configuration
public class AppConfig
{
    /** 项目名称 */
    public static String name;

    /** 域名 */
    public static String site;

    /** 版本 */
    public static String version;

    /** 版权年份 */
    public static String copyrightYear;

    /** 上传路径 */
    public static String uploadBase;

    /** 文件上传提供者 */
    public static String uploadProvider;

    /** 获取地址开关 */
    public static boolean addressEnabled;

    /** ip2region数据库路径 */
    public static String addressDbPath;

    /** 验证码类型 */
    public static String captchaType;

    /** 应用启动自定义初始化全局变量 */
    public static boolean startListenerEnabled;

    @Value("${app.upload-base:'/temp/'}")
    public void setUploadBase(String uploadBase) {
        AppConfig.uploadBase = uploadBase;
    }


    @Value("${app.address-enabled:false}")
    public void setAddressEnabled(boolean addressEnabled) {
        AppConfig.addressEnabled = addressEnabled;
    }


    @Value("${app.captcha.captchaType:'math'}")
    public void setCaptchaType(String captchaType) {
        AppConfig.captchaType = captchaType;
    }

    @Value("${app.name:'app'}")
    public void setName(String name) {
        AppConfig.name = name;
    }

    @Value("${app.version:''}")
    public void setVersion(String version) {
        AppConfig.version = version;
    }

    @Value("${app.copyright:'2024'}")
    public void setCopyrightYear(String copyright) {
        AppConfig.copyrightYear = copyright;
    }

    @Value("${app.site}")
    public void setSite(String site) {
        AppConfig.site = site;
    }

    @Value("${app.upload-provider: local}")
    public void setUploadProvider(String uploadProvider) {
        AppConfig.uploadProvider = uploadProvider;
    }

    @Value("${app.address-db-path}")
    public void setAddressDbPath(String addressDbPath) {
        AppConfig.addressDbPath = addressDbPath;
    }

    @Value("${app.start-listener-enabled:true}")
    public void setStartListenerEnabled(boolean startListenerEnabled) {
        AppConfig.startListenerEnabled = startListenerEnabled;
    }

    /**
     * 获取头像上传路径
     */
    public static String getAvatarPath() {
        return uploadBase + "/avatar";
    }

    /**
     * 获取上传路径
     */
    public static String getUploadPath() {
        return uploadBase + "/upload";
    }

    /**
     * 获取下载路径
     */
    public static String getDownloadPath() {
        return uploadBase + "/download";
    }

    /**
     * 获取导入路径
     */
    public static String getImportPath() {
        return uploadBase + "/import";
    }
}
