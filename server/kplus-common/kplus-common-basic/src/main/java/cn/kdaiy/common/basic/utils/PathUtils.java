package cn.kdaiy.common.basic.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 路径操作工具类
 *
 * @author: peng_hao
 * @date: 2025/8/18 18:04:51
 * @version: v1.0
 */
public class PathUtils {

    private static final String PATH_SEPARATOR = "/";

    /**
     * 拼接路径
     *
     * @param paths 路径
     */
    public static String combine(String... paths) {
        return combineWithSeparator(PATH_SEPARATOR, paths);
    }

    /**
     * 拼接路径
     *
     * @param separator 分隔符
     * @param paths 路径
     */
    public static String combineWithSeparator(String separator, String... paths) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < paths.length; i++) {
            if (StringUtils.isBlank(paths[i]))
                continue;
            if (paths[i].startsWith(separator) && StringUtils.endsWith(result, separator)) {
                paths[i] = paths[i].substring(1);
            }
            result.append(paths[i]);
            if (i < paths.length - 1) {
                result.append(separator);
            }
        }
        return result.toString();
    }

    /**
     * 获取路径的第一级
     *
     * @param path 路径
     */
    public static String getFirstLevel(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        // 使用正则表达式匹配路径中的第一层目录
        Pattern pattern = Pattern.compile("^[\\\\/]*([^\\\\/]+)");
        Matcher matcher = pattern.matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 删除路径的第一级
     *
     * @param bucketName 路径
     */
    public static String removeFirstLevel(String bucketName) {
        if (bucketName == null || bucketName.isEmpty()) {
            return null;
        }
        return bucketName.replaceFirst("^[\\\\/]*[^\\\\/]+", "");
    }
}
