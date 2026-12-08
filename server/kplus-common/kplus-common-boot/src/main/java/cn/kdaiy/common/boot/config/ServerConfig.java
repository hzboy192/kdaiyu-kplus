package cn.kdaiy.common.boot.config;

import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.core.service.FileService;
import cn.kdaiy.common.boot.utils.ServletUtils;
import cn.kdaiy.common.boot.utils.SpringUtils;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * 服务相关配置
 * 
 * 
 */
@Component
public class ServerConfig
{
    /**
     * 获取完整的请求路径，包括：域名，端口，上下文访问路径
     * 
     * @return 服务地址
     */
    public String getUrl()
    {
        HttpServletRequest request = ServletUtils.getRequest();
        return getDomain(request);
    }

    /**
     * 获取域名
     *
     */
    public static String getDomain(HttpServletRequest request)
    {

        if (StringUtils.isNotEmpty(AppConfig.site)) {
            return AppConfig.site;
        }
        StringBuffer url = request.getRequestURL();
        return url.delete(url.length() - request.getRequestURI().length(), url.length()).toString();
    }

    /**
     * 获取请求地址根路径（域名+contextPath）
     */
    public String getContextUrl() {
        HttpServletRequest request = ServletUtils.getRequest();
        String contextPath = request.getServletContext().getContextPath();
        return getDomain(request) + contextPath;
    }

    /**
     * 获取默认文件服务
     */
    public FileService getDefaultFileService() {
        if (StringUtils.isEmpty(AppConfig.uploadProvider)) {
            throw new RuntimeException("uploadProvider is null");
        }
        return SpringUtils.getBean(AppConfig.uploadProvider + "FileService");
    }

}
