package cn.kdaiy.oss.controller;

import cn.kdaiy.common.basic.exception.file.FileNameLengthLimitExceededException;
import cn.kdaiy.common.basic.utils.PathUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.files.MimeTypeUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.basic.vo.UploadResult;
import cn.kdaiy.common.boot.annotation.Anonymous;
import cn.kdaiy.common.boot.utils.files.FileUploadUtils;
import cn.kdaiy.common.boot.utils.files.FileUtils;
import cn.kdaiy.oss.config.MinioProperties;
import cn.kdaiy.oss.service.StorageService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static cn.kdaiy.common.boot.utils.files.FileUploadUtils.assertAllowed;
import static cn.kdaiy.common.boot.utils.files.FileUploadUtils.extractFilename;

/**
 * minio 文件服务
 *
 * @author: peng_hao
 * @date: 2025/8/18 15:23:01
 * @version: v1.0
 */
@RestController
@ConditionalOnBean(MinioProperties.class)
@RequestMapping("/oss/minio/")
@Slf4j
public class MinioController {

    @Resource(name = "minioFileService")
    private StorageService minioService;
    
    @Resource
    private MinioProperties minioProperties;

    /**
     * 以默认BucketName配置上传到Minio服务器
     *
     * 如指定filePath，将文件保存在指定路径下，否则生成日期文件（yyyy/mm/dd）夹保存, 若指定文件路径存在，则覆盖。
     * 指定文件路径适合只保最新一份的场景，比如用户头像、签名等。
     *
     * @param file 上传的文件
     * @param bucketName  桶名称
     * @param filePath  文件保存的根路径
     * @return 文件名称
     */
    @SneakyThrows
    @RequestMapping("/upload")
    @Anonymous
    public Response<?> uploadMinio(@RequestParam("file") MultipartFile file,
                                   @RequestParam(value = "bucketName", required = false) String bucketName,
                                   @RequestParam(value = "filePath", required = false) String filePath)
    {
        int fileNameLength = StringUtils.length(file.getOriginalFilename());
        if (fileNameLength > FileUploadUtils.DEFAULT_FILE_NAME_LENGTH)
        {
            throw new FileNameLengthLimitExceededException(FileUploadUtils.DEFAULT_FILE_NAME_LENGTH);
        }
        assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        String fileName = PathUtils.combine(minioProperties.getPrefix(), StringUtils.defaultIfBlank(filePath, extractFilename(file)));
        bucketName = StringUtils.defaultIfEmpty(bucketName, minioProperties.getBucketName());
        try (InputStream inputStream = file.getInputStream())
        {
            UploadResult result = new UploadResult(file.getOriginalFilename());
            fileName = minioService.putFile(inputStream, bucketName, fileName);
            String fullPath = PathUtils.combine(bucketName, fileName);
            result.setUrl(PathUtils.combine(minioProperties.getEndpoint(), fullPath));
            result.setFilePath(fullPath);
            result.setFileName(FileUtils.getName(fileName));
            return Response.success(result);
        }
        catch (Exception e)
        {
            log.error("Upload file [{}/{}] error: ", bucketName, fileName, e);
            throw new IOException(e);
        }
    }

    /**
     * 创建存储桶
     * 
     * @param bucketName 桶名称
     */
    @PostMapping("/addBucket/{bucketName}")
    public Response<String> addBucket(@PathVariable String bucketName) {
        minioService.createBucket(bucketName);
        return Response.success();
    }

    /**
     * 获取存储桶对象列表
     * 
     * @param bucketName 桶名称
     */
    @GetMapping("/show/{bucketName}")
    public Response<?> show(@PathVariable String bucketName) {
        return Response.success(minioService.listFiles(bucketName));
    }

    /**
     * 获取存储桶列表
     * 
     */
    @GetMapping("/showBucketName")
    public Response<?> showBucketName() {
        return Response.success(minioService.listBucketName());
    }

    /**
     * 删除存储桶
     * 
     * @param bucketName 桶名称
     */
    @DeleteMapping("/removeBucket/{bucketName}")
    public Response<String> delBucketName(@PathVariable String bucketName) {
        return minioService.removeBucket(bucketName) ? Response.success() : Response.error();
    }

    /**
     * 删除桶下的对象
     * 
     * @param bucketName 桶名称
     * @param objectName 对象名称
     */
    @DeleteMapping("/removeObject/{bucketName}/{objectName}")
    public Response<String> delObject(@PathVariable("bucketName") String bucketName, @PathVariable("objectName") String objectName) {
        return minioService.removeFile(bucketName, objectName) ? Response.success() : Response.error();
    }

    /**
     * 批量删除桶中文件
     * 
     * @param bucketName 桶名称
     * @param objectNameList 文件名称集合
     */
    @DeleteMapping("/removeListObject/{bucketName}")
    public Response<String> delListObject(@PathVariable("bucketName") String bucketName,
                                                 @RequestBody List<String> objectNameList) {
        return minioService.removeFiles(bucketName, objectNameList) ? Response.success() : Response.error();
    }

    /**
     * 下载文件
     * 
     * @param bucketName 桶名称
     * @param objectName 文件名称
     */
    @GetMapping("/download/{bucketName}/{objectName}")
    public void download(HttpServletResponse response, 
                         @PathVariable("bucketName") String bucketName, 
                         @PathVariable("objectName") String objectName) {
        try (InputStream in = minioService.downloadFile(bucketName, objectName)) {
            response.setHeader("Content-Disposition", "inline;filename="
                    + URLEncoder.encode(objectName, StandardCharsets.UTF_8.toString()));
            response.setCharacterEncoding("UTF-8");
            IOUtils.copy(in, response.getOutputStream());
        } catch (IOException e) {
            log.error("Download file error: ", e);
        }
    }

    /**
     * 通过URL下载文件
     * 
     * @param bucketName 桶名称
     * @param objectName 文件名称
     */
    @GetMapping("/download/by/url")
    public Response<String> getObjectUrl(@RequestParam(value = "bucketName", required = false) String bucketName,
                                         @RequestParam("objectName") String objectName) {
        return Response.success(minioService.getFileUrl(bucketName, objectName));
    }
}
