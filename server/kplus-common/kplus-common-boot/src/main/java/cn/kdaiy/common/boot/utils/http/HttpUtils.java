package cn.kdaiy.common.boot.utils.http;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;

/**
 * 通用http发送方法
 * <p>
 * 简单场景使用，若需高频使用，请使用HttpClient并配置连接池，也可以使用hutool-http模块提供的工具方法。
 * </p>
 */
public class HttpUtils
{
    private static final Logger log = LoggerFactory.getLogger(HttpUtils.class);

    public static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/137.0.0.0 Safari/537.36";

    private static final Map<String, String> headers = new HashMap<>();

    private static final String FORWARD_HEADER_PREFIX = "x-forward-header-";

    /**
     * 向指定 URL 发送GET方法的请求
     *
     * @param url 发送请求的 URL
     * @return 所代表远程资源的响应结果
     */
    public static String sendGet(String url)
    {
        return sendGet(url, StringUtils.EMPTY);
    }

    /**
     * 向指定 URL 发送GET方法的请求
     *
     * @param url 发送请求的 URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return 所代表远程资源的响应结果
     */
    public static String sendGet(String url, String param)
    {
        return sendGet(url, param);
    }
    /**
     * 向指定 URL 发送GET方法的请求
     *
     * @param url 发送请求的 URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return 所代表远程资源的响应结果
     */
    public static String sendGet(String url, String param, Map<String, String> headers)
    {
        return sendHttp("GET", url, param, headers);
    }

    public static String sendPost(String url, String param) {
        return sendPost(url, param, headers);
    }

    /**
     * 向指定 URL 发送POST方法的请求
     *
     * @param url 发送请求的 URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return 所代表远程资源的响应结果
     */
    public static String sendPost(String url, String param, Map<String, String> headers)
    {
        return sendHttp("POST", url, param, headers);
    }

    /**
     * 通用HTTP请求方法
     *
     * @param method 请求方法 (GET, POST, PUT, DELETE等)
     * @param url 请求地址
     * @param param 请求参数
     * @param headers 请求头
     * @return 响应结果
     */
    public static String sendHttp(String method, String url, String param, Map<String, String> headers) {
        PrintWriter out = null;
        BufferedReader in = null;
        StringBuilder result = new StringBuilder();
        boolean isHttps = StringUtils.startsWithIgnoreCase(url, "https://");
        try {
            if (StringUtils.equalsAnyIgnoreCase(method, "DELETE", "GET")) {
                url = url + (param.indexOf("?") > 0 ? "&" : "?") + param;
            }
            SSLContext sc = null;
            if (isHttps) {
                sc = SSLContext.getInstance("SSL");
                sc.init(null, new TrustManager[]{new TrustAnyTrustManager()}, new java.security.SecureRandom());
            }

            URL realUrl = new URL(url);
            URLConnection connection = realUrl.openConnection();
            connection.setConnectTimeout(10000);  // 10秒连接超时
            connection.setReadTimeout(30000);     // 30秒读取超时
            connection.setUseCaches(false);
            connection.setRequestProperty("user-agent", USER_AGENT);
            connection.setRequestProperty("host", realUrl.getHost());
            connection.setRequestProperty("content-type", "application/json;charset=utf-8");

            // 设置自定义请求头
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    if (StringUtils.startsWithIgnoreCase(entry.getKey(), FORWARD_HEADER_PREFIX)) {
                        connection.setRequestProperty(
                                entry.getKey().substring(StringUtils.length(FORWARD_HEADER_PREFIX)),
                                entry.getValue());
                    }
                }
            }

            if (isHttps) {
                HttpsURLConnection httpsConn = (HttpsURLConnection) connection;
                httpsConn.setSSLSocketFactory(sc.getSocketFactory());
                httpsConn.setHostnameVerifier(new TrustAnyHostnameVerifier());
            }

            // 设置请求方法和参数
            if (StringUtils.equalsAnyIgnoreCase(method, "POST", "PUT")) {
                connection.setDoOutput(true);
                connection.setDoInput(true);
                out = new PrintWriter(connection.getOutputStream());
                out.print(param);
                out.flush();
            }

            int responseCode = 0;
            if (connection instanceof HttpsURLConnection) {
                HttpsURLConnection httpsConn = (HttpsURLConnection) connection;
                httpsConn.setRequestMethod(method);
                responseCode = httpsConn.getResponseCode();
            } else {
                HttpURLConnection httpConn = (HttpURLConnection) connection;
                httpConn.setRequestMethod(method);
                responseCode = httpConn.getResponseCode();
            }

            // 根据响应状态码选择输入流
            if (responseCode >= 200 && responseCode < 300) {
                in = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            } else {
                // 读取错误响应
                in = new BufferedReader(new InputStreamReader(((HttpURLConnection) connection).getErrorStream(), StandardCharsets.UTF_8));
            }

            String line;
            while ((line = in.readLine()) != null) {
                if (isHttps) {
                    line = new String(line.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
                }
                result.append(line);
            }
        } catch (Exception e) {
            log.error("调用HttpsUtil.sendHttp Exception, method=" + method + ", url=" + url + ",param=" + param);
            throw new RuntimeException(e);
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (IOException ex) {
                log.error("调用in.close Exception, method=" + method + ", url=" + url + ",param=" + param, ex);
            }
        }
        return result.toString();
    }


    private static class TrustAnyTrustManager implements X509TrustManager
    {
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType)
        {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType)
        {
        }

        @Override
        public X509Certificate[] getAcceptedIssuers()
        {
            return new X509Certificate[] {};
        }
    }

    private static class TrustAnyHostnameVerifier implements HostnameVerifier
    {
        @Override
        public boolean verify(String hostname, SSLSession session)
        {
            return true;
        }
    }
}