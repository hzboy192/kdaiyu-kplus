package cn.kdaiy.common.boot.core.service.impl;

/**
 * 服务器本地存储服务
 *
 * @author: PengHao
 * @date: 2025/8/19 14:31:02
 * @version: v1.0
 */

import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.utils.PathUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.UploadResult;
import cn.kdaiy.common.boot.config.AppConfig;
import cn.kdaiy.common.boot.config.ServerConfig;
import cn.kdaiy.common.boot.core.service.FileService;
import cn.kdaiy.common.boot.utils.files.FileUploadUtils;
import cn.kdaiy.common.boot.utils.files.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

import static cn.kdaiy.common.boot.utils.files.FileUploadUtils.extractFilename;
import static cn.kdaiy.common.boot.utils.files.FileUploadUtils.getPathFileName;

@Service("localFileService")
public class LocalFileServiceImpl implements FileService {

    @Resource
    private ServerConfig serverConfig;

    @Override
    public UploadResult uploadFile(MultipartFile file, String path) {
        // 未指定保存路径，则按规则生成日期路径
        String filePath = StringUtils.defaultIfEmpty(path, PathUtils.combine(AppConfig.getUploadPath(), extractFilename(file)));

        UploadResult result = new UploadResult(file.getOriginalFilename());
        // 上传并返回新文件名称
        String fullName = FileUploadUtils.upload(filePath, file);
        // 如果未指定保存路径，则返回相对映射路径
        result.setFilePath(StringUtils.isEmpty(path) ? getPathFileName(fullName) : fullName);
        result.setFileName(FileUtils.getName(fullName));
        result.setUrl(serverConfig.getUrl() + fullName);
        return result;
    }

    @Override
    public InputStream downloadFile(String fileName) throws IOException {
        String filePath = StringUtils.replace(fileName, Constants.RESOURCE_PREFIX, AppConfig.getUploadPath());
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException(filePath);
        }
        return Files.newInputStream(file.toPath());
    }
}
