package cn.kdaiy.oss.service.impl;

import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.PathUtils;
import cn.kdaiy.common.basic.utils.files.MimeTypeUtils;
import cn.kdaiy.common.basic.vo.UploadResult;
import cn.kdaiy.common.boot.config.AppConfig;
import cn.kdaiy.common.boot.utils.files.FileUtils;
import cn.kdaiy.oss.config.MinioProperties;
import cn.kdaiy.oss.service.StorageService;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveBucketArgs;
import io.minio.RemoveObjectArgs;
import io.minio.RemoveObjectsArgs;
import io.minio.Result;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.http.Method;
import io.minio.messages.Bucket;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static cn.kdaiy.common.boot.utils.files.FileUploadUtils.assertAllowed;
import static cn.kdaiy.common.boot.utils.files.FileUploadUtils.extractFilename;

/**
 * @author peng_hao
 */
@Service("minioFileService")
@Slf4j
@ConditionalOnBean(MinioProperties.class)
public class MinioServiceImpl implements StorageService {

    @Resource
    private MinioClient minioClient;

    @Resource
    private MinioProperties minioProperties;

    @Override
    @SneakyThrows
    public boolean bucketExists(String bucketName) {
        return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
    }

    @Override
    @SneakyThrows
    public void createBucket(String bucketName) {
        minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
    }

    @Override
    public List<String> listBucketName() {
        List<Bucket> bucketList = listBuckets();
        List<String> bucketListName = new ArrayList<>();
        for (Bucket bucket : bucketList) {
            bucketListName.add(bucket.name());
        }
        return bucketListName;
    }

    /**
     * 列出所有存储桶
     *
     * @return 存储桶列表
     */
    @SneakyThrows
    @Override
    public List<Bucket> listBuckets() {
        return minioClient.listBuckets();
    }

    @Override
    @SneakyThrows
    public boolean removeBucket(String bucketName) {
        Iterable<Result<Item>> objects = listObjects(bucketName);
        for (Result<Item> result : objects) {
            Item item = result.get();
            // 有对象文件，则删除失败
            if (item.size() > 0) {
                return false;
            }
        }
        // 删除存储桶，注意，只有存储桶为空时才能删除成功。
        minioClient.removeBucket(RemoveBucketArgs.builder().bucket(bucketName).build());
        return !bucketExists(bucketName);
    }

    /**
     * 列出存储桶中的所有对象
     *
     * @param bucketName 存储桶名称
     * @return 桶中的所有对象集合
     */
    @SneakyThrows
    public Iterable<Result<Item>> listObjects(String bucketName) {
        boolean exists = bucketExists(bucketName);
        if (exists) {
            return minioClient.listObjects(
                    ListObjectsArgs.builder().bucket(bucketName).build());
        }
        return Collections.emptyList();
    }


    @Override
    @SneakyThrows
    public List<String> listFiles(String bucketName) {
        List<String> listObjectNames = new ArrayList<String>();
        boolean exists = bucketExists(bucketName);
        if (exists) {
            Iterable<Result<Item>> objects = listObjects(bucketName);
            for (Result<Item> result : objects) {
                Item item = result.get();
                listObjectNames.add(item.objectName());
            }
        }
        return listObjectNames;
    }


    @Override
    @SneakyThrows
    public String putFile(MultipartFile file, String bucketName, String objectName) throws BizException {
        if (StringUtils.isBlank(objectName)) {
            throw new NullPointerException("file name is invalid");
        }
        InputStream inputStream = new ByteArrayInputStream(file.getBytes());
        minioClient.putObject(
                PutObjectArgs.builder().bucket(bucketName).object(objectName).stream(
                                inputStream, -1, minioProperties.getPartSize())
                        .build());
        return objectName;
    }

    @Override
    @SneakyThrows
    public String putFile(InputStream inputStream, String bucketName, String objectName) throws BizException {
        if (StringUtils.isBlank(objectName)) {
            throw new NullPointerException("file name is invalid");
        }
        minioClient.putObject(
                PutObjectArgs.builder().bucket(bucketName).object(objectName).stream(
                                inputStream, -1, minioProperties.getPartSize())
                        .build());
        return objectName;
    }

    @Override
    @SneakyThrows
    public boolean removeFile(String bucketName, String objectName) {
        boolean exists = bucketExists(bucketName);
        if (exists) {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
            return true;
        }
        return false;
    }

    @Override
    @SneakyThrows
    public boolean removeFiles(String bucketName, List<String> objectNameList) {
        boolean exists = bucketExists(bucketName);
        if (exists) {
            List<DeleteObject> objects = new LinkedList<>();
            for (String objectName : objectNameList) {
                objects.add(new DeleteObject(objectName));
            }
            Iterable<Result<DeleteError>> results =
                    minioClient.removeObjects(
                            RemoveObjectsArgs.builder().bucket(bucketName).objects(objects).build());
            for (Result<DeleteError> result : results) {
                DeleteError error = result.get();
                log.error("Error in deleting object {}; {}", error.objectName(), error.message());
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeFile(String url) {
        String[] split = url.split("/");
        if (split.length != 2) {
            log.error("remove object error: {}", url);
            return false;
        }
        return removeFile(split[0], split[1]);
    }

    @Override
    @SneakyThrows
    public String getFileUrl(String bucketName, String objectName) {
        return getFileUrl(bucketName, objectName, (int) TimeUnit.MINUTES.toSeconds(10));
    }

    @Override
    @SneakyThrows
    public String getFileUrl(String bucketName, String objectName, int expires) {
        boolean exists = bucketExists(bucketName);
        String url = "";
        if (exists) {
            url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(expires)
                            .build());
        }
        return url;
    }

    @Override
    public String downloadFile2Local(String bucketName, String objectName, String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String filePath = path + objectName;
        long start = System.currentTimeMillis();
        try (InputStream input = downloadFile(bucketName, objectName);
             BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(Paths.get(filePath)))) {
            byte[] bytes = new byte[8192];
            while ((input.read(bytes)) != -1) {
               out.write(bytes);
            }
        } catch (IOException e) {
            log.error("download file error: ", e);
        }
        log.info("cost: {}", System.currentTimeMillis() - start);
        return filePath;
    }

    @Override
    public UploadResult uploadFile(MultipartFile file, String path) {
        String bucketName, filePath;
        // path不为空时从path中提取存储桶名称和文件路径
        if (StringUtils.isNotBlank(path)) {
            filePath = PathUtils.removeFirstLevel(path);
            bucketName = PathUtils.getFirstLevel(path);
        } else {
            filePath = PathUtils.combine(AppConfig.uploadBase, extractFilename(file));
            bucketName = minioProperties.getBucketName();
        }
        UploadResult result = new UploadResult(file.getOriginalFilename());
        // 验证文件规范
        assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        String fileName = putFile(file, bucketName, filePath);
        String fullPath = PathUtils.combine(bucketName, fileName);
        result.setUrl(PathUtils.combine(minioProperties.getAccessUrl(), fullPath));
        result.setFilePath(fullPath);
        result.setFileName(FileUtils.getName(fileName));
        return result;
    }

    /**
     * 获取对象的元数据
     *
     * @param bucketName 存储桶名称
     * @param objectName 存储桶里的对象名称
     */
    @SneakyThrows
    public StatObjectResponse statObject(String bucketName, String objectName) {
        boolean exists = bucketExists(bucketName);
        if (exists) {
            return minioClient.statObject(
                    StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
        }
        return null;
    }

    @Override
    @SneakyThrows
    public InputStream downloadFile(String bucketName, String objectName) {
        boolean exists = bucketExists(bucketName);
        if (exists) {
            StatObjectResponse statObject = statObject(bucketName, objectName);
            if (statObject != null && statObject.size() > 0) {
                return minioClient.getObject(
                        GetObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectName)
                                .build());
            }
        }
        return null;
    }

    @Override
    public InputStream downloadFile(String path) throws IOException {
        String bucketName = PathUtils.getFirstLevel(path);
        String objectName = PathUtils.removeFirstLevel(path);
        InputStream inputStream = downloadFile(bucketName, objectName);
        if (inputStream == null) {
            throw new IOException("download file error: " + path);
        }
        return inputStream;
    }
}
