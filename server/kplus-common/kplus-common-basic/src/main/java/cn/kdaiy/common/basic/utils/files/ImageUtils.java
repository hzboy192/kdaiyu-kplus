package cn.kdaiy.common.basic.utils.files;

import cn.hutool.core.io.IoUtil;
import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Arrays;

/**
 * 图片处理工具类
 *
 * 
 */
public class ImageUtils
{
    private static final Logger log = LoggerFactory.getLogger(ImageUtils.class);

    public static byte[] getImage(String imagePath)
    {
        InputStream is = getFile(imagePath);
        try
        {
            return IoUtil.readBytes(is);
        }
        catch (Exception e)
        {
            log.error("图片加载异常 {}", e);
            return null;
        }
        finally
        {
            IoUtil.close(is);
        }
    }

    public static InputStream getFile(String imagePath)
    {
        try
        {
            byte[] result = null;
            if (StringUtils.startsWithIgnoreCase(imagePath, "http")){
                result = readNetFile(imagePath);
            } else {
                result = readLocalFile(imagePath);
            }
            result = Arrays.copyOf(result, result.length);
            return new ByteArrayInputStream(result);
        }
        catch (Exception e)
        {
            log.error("获取图片异常 {}", e);
        }
        return null;
    }

    /**
     * 读取文件为字节数据
     * 
     * @param url 地址
     * @return 字节数据
     */
    public static byte[] readNetFile(String url)
    {
        InputStream in = null;
        try
        {
            // 网络地址
            URL urlObj = new URL(url);
            URLConnection urlConnection = urlObj.openConnection();
            urlConnection.setConnectTimeout(30 * 1000);
            urlConnection.setReadTimeout(60 * 1000);
            urlConnection.setDoInput(true);
            in = urlConnection.getInputStream();
            return IoUtil.readBytes(in);
        }
        catch (Exception e)
        {
            log.error("获取文件路径异常 {}", e);
            return null;
        }
        finally
        {
            IoUtil.close(in);
        }
    }


    public static byte[] readLocalFile(String localPath)
    {
        InputStream in = null;
        try
        {
            // 本机地址
            String downloadPath = localPath + StringUtils.substringAfter(localPath, Constants.RESOURCE_PREFIX);
            in = new FileInputStream(downloadPath);
            return IoUtil.readBytes(in);
        }
        catch (Exception e)
        {
            log.error("获取文件路径异常 {}", e);
            return null;
        }
        finally
        {
            IoUtil.close(in);
        }
    }
}
