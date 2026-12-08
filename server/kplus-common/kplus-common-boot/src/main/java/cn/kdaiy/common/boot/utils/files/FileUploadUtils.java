package cn.kdaiy.common.boot.utils.files;

import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.exception.FileException;
import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.basic.utils.PathUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.files.MimeTypeUtils;
import cn.kdaiy.common.basic.utils.uuid.Seq;
import cn.kdaiy.common.boot.config.AppConfig;
import lombok.SneakyThrows;
import org.apache.commons.io.FilenameUtils;
import org.apache.tomcat.util.http.fileupload.impl.FileSizeLimitExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;

/**
 * 文件上传工具类
 */
public class FileUploadUtils
{
    /**
     * 默认大小 50M
     */
    public static final long DEFAULT_MAX_SIZE = 50 * 1024 * 1024L;

    /**
     * 默认的文件名最大长度 100
     */
    public static final int DEFAULT_FILE_NAME_LENGTH = 100;


    /**
     * 以默认配置进行文件上传
     *
     * @param file 上传的文件
     * @return 文件名称
     */
    public static String upload(MultipartFile file) throws IOException
    {
        try
        {
            return upload(AppConfig.getUploadPath(), file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        }
        catch (Exception e)
        {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 根据文件路径上传
     *
     * @param filePath 文件存储路径
     * @param file 上传的文件
     * @return 文件名称
     */
    @SneakyThrows
    public static String upload(String filePath, MultipartFile file) {
        try
        {
            return upload(filePath, file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        }
        catch (Exception e)
        {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 文件上传
     *
     * @param filePath 文件存储路径
     * @param file 上传的文件
     * @param allowedExtension 上传文件类型
     * @return 返回上传成功的文件名
     */
    @SneakyThrows
    public static String upload(String filePath, MultipartFile file, String[] allowedExtension) {
        int fileNameLength = Objects.requireNonNull(file.getOriginalFilename()).length();
        if (fileNameLength > FileUploadUtils.DEFAULT_FILE_NAME_LENGTH)
        {
            throw new RuntimeException("File name length limit less then "+FileUploadUtils.DEFAULT_FILE_NAME_LENGTH);
        }

        assertAllowed(file, allowedExtension);
        
        String absPath = getAbsoluteFile(filePath).getAbsolutePath();
        file.transferTo(Paths.get(absPath));
        return filePath;
    }

    /**
     * 编码文件名
     */
    public static String extractFilename(MultipartFile file)
    {
        return StringUtils.format("{}/{}_{}.{}", DateUtils.datePath(),
                FilenameUtils.getBaseName(file.getOriginalFilename()), Seq.getId(Seq.uploadSeqType), getExtension(file));
    }

    @SneakyThrows
    public static File getAbsoluteFile(String filePath)
    {
        File desc = new File(filePath);

        if (!desc.exists())
        {
            if (!desc.getParentFile().exists())
            {
                boolean res = desc.getParentFile().mkdirs();
                if (!res) {
                    throw new IOException("File upload path cannot be created:" + desc.getPath());
                }
            }
        }
        return desc;
    }

    public static String getPathFileName(String filePath) {
        int dirLastIndex = AppConfig.getUploadPath().length() + 1;
        String currentDir = StringUtils.substring(filePath, dirLastIndex);
        return PathUtils.combine(Constants.RESOURCE_PREFIX, currentDir);
    }

    /**
     * 文件大小校验
     *
     * @param file 上传的文件
     */
    @SneakyThrows
    public static void assertAllowed(MultipartFile file, String[] allowedExtension) {
        long size = file.getSize();
        if (size > DEFAULT_MAX_SIZE)
        {
            throw new FileSizeLimitExceededException("File size big than default max size.",size, DEFAULT_MAX_SIZE / 1024 / 1024);
        }

        String extension = getExtension(file);
        if (allowedExtension != null && !isAllowedExtension(extension, allowedExtension))
        {
            if (allowedExtension == MimeTypeUtils.IMAGE_EXTENSION)
            {
                throw new FileException("图片文件类型异常！允许上传类型："+ Arrays.toString(allowedExtension));
            }
            else if (allowedExtension == MimeTypeUtils.FLASH_EXTENSION)
            {
                throw new FileException("Flash文件类型异常！允许上传类型："+ Arrays.toString(allowedExtension));
            }
            else if (allowedExtension == MimeTypeUtils.MEDIA_EXTENSION)
            {
                throw new FileException("音频文件类型异常！允许上传类型："+ Arrays.toString(allowedExtension));
            }
            else if (allowedExtension == MimeTypeUtils.VIDEO_EXTENSION)
            {
                throw new FileException("视频文件类型异常！允许上传类型："+ Arrays.toString(allowedExtension));
            }
            else
            {
                throw new FileException("文件类型异常！允许上传类型："+ Arrays.toString(allowedExtension));
            }
        }
    }

    /**
     * 判断MIME类型是否是允许的MIME类型
     */
    public static boolean isAllowedExtension(String extension, String[] allowedExtension)
    {
        for (String str : allowedExtension)
        {
            if (str.equalsIgnoreCase(extension))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文件名的后缀
     *
     * @param file 表单文件
     * @return 后缀名
     */
    public static String getExtension(MultipartFile file)
    {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        if (StringUtils.isEmpty(extension))
        {
            extension = MimeTypeUtils.getExtension(Objects.requireNonNull(file.getContentType()));
        }
        return extension;
    }
}
