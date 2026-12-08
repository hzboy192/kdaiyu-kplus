package cn.kdaiy.common.boot.core.controller;

import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.basic.vo.UploadResult;
import cn.kdaiy.common.boot.config.AppConfig;
import cn.kdaiy.common.boot.config.ServerConfig;
import cn.kdaiy.common.boot.core.service.FileService;
import cn.kdaiy.common.boot.utils.files.FileUtils;
import lombok.SneakyThrows;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用请求处理
 * 
 * 
 */
@RestController
@RequestMapping("/common")
public class CommonController
{
    private static final Logger log = LoggerFactory.getLogger(CommonController.class);

    @Resource
    private ServerConfig serverConfig;

    /**
     * 通用下载请求
     * <p></p>
     * fileName中的前缀将被替换成真是的路径
     * 
     * @param fileName 文件名称
     */
    @GetMapping("/download")
    @SneakyThrows
    public void fileDownload(String fileName, HttpServletResponse response)
    {
        if (!FileUtils.checkAllowDownload(fileName)) {
            throw new RuntimeException(StringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
        }
        String realFileName = fileName.substring(fileName.lastIndexOf("/") + 1);
        FileUtils.setAttachmentResponseHeader(response, realFileName);
        FileService fileService = serverConfig.getDefaultFileService();
        try (InputStream inputStream = fileService.downloadFile(fileName)) {
            IOUtils.copy(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载文件失败！{}", e.getMessage());
            throw new BizException("下载文件失败！文件名称错误或文件已删除。");
        }
    }

    /**
     * 通用上传请求（单个）
     *
     * oss上传请指定文件路径
     */
    @PostMapping("/upload")
    public Response<?> uploadFile(@RequestParam("file") MultipartFile file,
                                  @RequestParam(value = "filePath", required = false) String filePath) {
        try {
            FileService fileService = serverConfig.getDefaultFileService();
            UploadResult uploadResult = fileService.uploadFile(file, filePath);
            return Response.success(uploadResult);
        } catch (Exception e) {
            return Response.error(e.getMessage());
        }
    }

    /**
     * 通用上传请求（多个）
     */
    @PostMapping("/uploads")
    public Response<?> uploadFiles(List<MultipartFile> files) throws Exception
    {
        try
        {
            // 上传文件路径
            String filePath = AppConfig.getUploadPath();
            List<UploadResult> uploadResults = new ArrayList<UploadResult>();
            FileService fileService = serverConfig.getDefaultFileService();
            for (MultipartFile file : files)
            {
                // 上传并返回新文件名称
                UploadResult uploadFile = fileService.uploadFile(file, filePath);
                uploadResults.add(uploadFile);
            }
            return Response.success(uploadResults);
        }
        catch (Exception e)
        {
            return Response.error(e.getMessage());
        }
    }

    /**
     * 本地资源通用下载
     */
    /**
     * 本地资源通用下载
     */
    @GetMapping("/download/resource")
    public void resourceDownload(String resource, HttpServletRequest request, HttpServletResponse response)
            throws Exception
    {
        try
        {
            if (!FileUtils.checkAllowDownload(resource))
            {
                throw new Exception(StringUtils.format("资源文件({})非法，不允许下载。 ", resource));
            }
            // 本地资源路径
            String localPath = AppConfig.getUploadPath();
            // 数据库资源地址
            String downloadPath = localPath + StringUtils.substringAfter(resource, Constants.RESOURCE_PREFIX);
            // 下载名称
            String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, downloadName);
            FileUtils.writeBytes(downloadPath, response.getOutputStream());
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }
}
