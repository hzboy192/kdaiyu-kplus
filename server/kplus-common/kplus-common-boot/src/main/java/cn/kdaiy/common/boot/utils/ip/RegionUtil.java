package cn.kdaiy.common.boot.utils.ip;

import cn.kdaiy.common.basic.utils.StringUtils;
import org.lionsoul.ip2region.xdb.Searcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 根据ip离线查询地址
 *
 * @author PengHao
 */
public class RegionUtil
{
    private static final Logger log = LoggerFactory.getLogger(RegionUtil.class);

    static Searcher searcher = null;

    static byte[] vIndex;

    /**
     * 初始化IP库,项目启动后初始化
     */
    public static void init(String ip2regionDbPath) {
        try{
            // 因为jar无法读取文件,复制创建临时文件
            // String dbPath = Objects.requireNonNull(RegionUtil.class.getResource("/ip2region/ip2region.db")).getPath();
            vIndex = Searcher.loadVectorIndexFromFile(ip2regionDbPath);
            searcher = Searcher.newWithVectorIndex(ip2regionDbPath, vIndex);
        }
        catch (Exception e)
        {
            log.error(">> init ip region error:{}", e.getMessage());
        }
    }

    /**
     * 解析IP
     *
     * @param ip ip地址
     */
    public static String getRegion(String ip)
    {
        try
        {
            if (searcher == null || StringUtils.isEmpty(ip))
            {
                log.error("DbSearcher is null");
                return null;
            }
            return searcher.search(ip);
        }
        catch (Exception e)
        {
            log.error("error:{}", e.getMessage());
        }
        return null;
    }
}