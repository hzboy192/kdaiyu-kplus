package cn.kdaiy.oss.service;

import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.boot.core.service.FileService;
import io.minio.messages.Bucket;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

/**
 * 对象存储服务
 */
public interface StorageService extends FileService {

    /**
     * 判断 bucket是否存在
     *
     * @param bucketName 桶名称
     * @return 是否存在
     */
    boolean bucketExists(String bucketName);

    /**
     * 创建 bucket
     *
     * @param bucketName 桶名称
     */
    void createBucket(String bucketName);

    /**
     * 列出所有存储桶
     *
     * @return 桶集合
     */
    List<Bucket> listBuckets();

    /**
     * 列出所有存储桶名称
     *
     * @return 桶名称集合
     */
    List<String> listBucketName();

    /**
     * 根据桶名删除桶
     *
     * @param bucketName 桶名称
     * @return 是否成功
     */
    boolean removeBucket(String bucketName);

    /**
     * 列出存储桶中的所有对象名称
     *
     * @param bucketName 桶名称
     * @return 桶中对象集合
     */
    List<String> listFiles(String bucketName);

    /**
     * 文件上传
     *
     * @param multipartFile 文件
     * @param path    桶名称或路径（第一层路径识别为存储桶）
     * @return minio里的名称
     */
    String putFile(MultipartFile multipartFile, String bucketName, String path) throws BizException;

    /**
     * 从流文件上传
     *
     * @param inputStream 文件输入流
     * @param path    桶名称或路径（第一层路径识别为存储桶）
     * @throws BizException 文件名称错误抛出
     * @return minio里的名称
     */
    String putFile(InputStream inputStream, String bucketName, String path) throws BizException;


    /**
     * 删除文件
     *
     * @param bucketName 桶名称
     * @param objectName 文件名
     * @return 是否成功
     */
    boolean removeFile(String bucketName, String objectName);


    /**
     * 批量删除文件
     *
     * @param bucketName     桶名称
     * @param objectNameList 文件名列表
     * @return 是否成功
     */
    boolean removeFiles(String bucketName, List<String> objectNameList);


    /**
     * 根据url删除文件
     *
     * @param url     桶名称/文件名
     * @return 是否成功
     */
    boolean removeFile(String url);

    /**
     * 获取文件路径(有效期10分钟)
     *
     * @param bucketName 桶名称
     * @param objectName 文件名
     * @return 文件路径
     */
    String getFileUrl(String bucketName, String objectName);

    /**
     * 获取文件路径指定有效期
     *
     * @param bucketName 桶名称
     * @param objectName 文件名
     * @param expires 过期时间(seconds)
     * @return 文件路径
     */
    String getFileUrl(String bucketName, String objectName, int expires);

    /**
     * 文件流下载
     *
     * @param bucketName 桶名称
     * @param objectName 文件名
     * @return 文件流
     */
    InputStream downloadFile(String bucketName, String objectName);

    /**
     * 下载文件到本地目录
     *
     * @param bucketName 桶名称
     * @param objectName 文件名
     * @param path 本地存放目录
     * @return 文件路径
     */
    String downloadFile2Local(String bucketName, String objectName, String path);
}
