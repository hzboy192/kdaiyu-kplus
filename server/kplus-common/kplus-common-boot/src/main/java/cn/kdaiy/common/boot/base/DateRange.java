package cn.kdaiy.common.boot.base;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 日期区间数据类
 *
 * @author: PengHao
 * @date: 2026/4/2 09:13:16
 * @version: v1.0
 */
@Data
public class DateRange implements Serializable {
    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 开始
     */
    private String start;

    /**
     * 结束
     */
    private String end;
}
