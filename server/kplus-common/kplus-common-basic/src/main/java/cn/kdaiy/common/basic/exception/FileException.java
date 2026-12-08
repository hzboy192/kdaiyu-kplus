package cn.kdaiy.common.basic.exception;

import java.io.IOException;

/**
 * 文件异常。
 *
 * @author: nnd
 * @date: 2024/9/30 10:01:07
 * @version: v1.0
 */
public class FileException extends IOException {
    
    public FileException(){
        super("文件异常！");
    }
    public FileException(final String message){
        super(message);
    }
}
