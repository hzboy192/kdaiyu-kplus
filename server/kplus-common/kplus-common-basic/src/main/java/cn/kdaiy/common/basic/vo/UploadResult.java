package cn.kdaiy.common.basic.vo;

import lombok.Data;

/**
 * 文件上传结果
 *
 * @author: Francis
 * @date: 2025/8/19 20:25:58
 * @version: v1.0
 */
@Data
public class UploadResult {
    
    private String fileName;
    
    private String filePath;
    
    private String url;
    
    private Long fileSize;
    
    private String fileType;
    
    private String fileExt;
    
    private String originalFileName;

    public UploadResult(){
        
    }

    public UploadResult(String originalFileName){
        this.originalFileName = originalFileName;
    }

    public UploadResult(String fileName, String filePath, String url) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.url = url;
    }

    public UploadResult(String fileName, String filePath, String url, String originalFileName) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.url = url;
        this.originalFileName = originalFileName;
    }
}
