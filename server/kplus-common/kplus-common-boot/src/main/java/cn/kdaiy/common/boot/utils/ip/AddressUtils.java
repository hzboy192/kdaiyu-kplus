package cn.kdaiy.common.boot.utils.ip;

import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.config.AppConfig;
import cn.kdaiy.common.boot.utils.http.HttpUtils;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * 获取地址类
 */
@Slf4j
public class AddressUtils
{
    // IP地址查询
    public static final String IP_URL = "http://whois.pconline.com.cn/ipJson.jsp";

    // 未知地址
    public static final String UNKNOWN = "XX XX";

    public static String getRealAddressByIP(String ip)
    {
        // 内网不查询
        if (IpUtils.internalIp(ip))
        {
            return "内网IP";
        }
        if (AppConfig.addressEnabled) {
            try {
                return getIpaddrFromDb(ip);
            } catch (Exception e) {
                log.error("获取地理位置异常 {}", ip);
            }
        }
        return UNKNOWN;
    }

    public static String getIpaddrFromWhois(String ip) {
        String url = "http://whois.pconline.com.cn/ipJson.jsp";
        String rspStr = HttpUtils.sendGet(IP_URL, "ip=" + ip + "&json=true");
        if (StringUtils.isEmpty(rspStr)) {
            log.error("Get ip {} location from whois error!", ip);
            return UNKNOWN;
        }
        JSONObject obj = JSON.parseObject(rspStr);
        String region = obj.getString("pro");
        String city = obj.getString("city");
        return String.format("%s %s", region, city);
    }

    public static String getIpaddrFrom77(String ip) {
        String url = "https://api.ip77.net/ip2/v4/";
        Map<String, String> headers = new java.util.HashMap<>();
        headers.put("content-type", "application/x-www-form-urlencoded");
        headers.put("referer", "  https://uutool.cn/");
        String rspStr = HttpUtils.sendPost(url, "ip=" + ip, headers);
        if (StringUtils.isEmpty(rspStr)) {
            log.error("Get ip {} location from tool.lu error!", ip);
            return UNKNOWN;
        }
        JSONObject obj = JSON.parseObject(rspStr);
        if (obj.getInteger("code") == 0) {
            JSONObject result = obj.getJSONObject("data");
            return result.getString("location");
        }
        return UNKNOWN;
    }

    /**
     * 从IP数据库中获取
     * @param ip ip
     */
    public static String getIpaddrFromDb(String ip) {
        // 内网不查询
        String rspStr = RegionUtil.getRegion(ip);
        if (StringUtils.isEmpty(rspStr)) {
            log.error("获取地理位置异常! {}", ip);
            return UNKNOWN;
        }
        String[] obj = StringUtils.split(rspStr, "\\|");
        if (obj == null || obj.length < 3) {
            return UNKNOWN;
        }
        return String.format("%s%s", obj[2], obj[3]);
    }
}
