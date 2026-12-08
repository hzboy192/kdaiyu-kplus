package cn.kdaiy.common.boot.core.service;

import cn.kdaiy.common.basic.vo.UploadResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 通用文件操作接口
 *
 * 文件存储服务提供上者实现通用文件上传下载服务，如minio 或阿里云...
 *
 * @author: PengHao
 * @date: 2025/8/19 09:40:55
 * @version: v1.0
 */
public interface FileService {
    /**
     * 上传文件
     *
     * @param file 文件
     * @param path 存储桶或路径
     * @return 文件访问路径
     */
    UploadResult uploadFile(MultipartFile file, String path);


    /**
     * 下载文件
     * @param path 文件路径
     */
    InputStream downloadFile(String path) throws IOException;
}
