package cn.kdaiy.common.boot.base;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mybatisflex.annotation.Column;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 基础查询信息
 *
 * @author: PengHao
 * @date: 2026/4/2 09:06:18
 * @version: v1.0
 */
@Data
public class BaseQuery {
    /**
     * 模糊搜索内容
     */
    @JsonIgnore
    @Column(ignore = true)
    private String searchValue;

    /**
     * 时间区间
     */
    @JsonIgnore
    @Column(ignore = true)
    private DateRange dateRange;

    /**
     * 分页大小
     */
    @JsonIgnore
    @Column(ignore = true)
    private Integer pageSize;

    /**
     * 分页下标
     */
    @JsonIgnore
    @Column(ignore = true)
    private Integer pageNum;

    /**
     * 扩展参数
     */
    @JsonIgnore
    @Column(ignore = true)
    private Map<String, Object> params;

    public Map<String, Object> getParams()
    {
        if (params == null)
        {
            params = new HashMap<>();
        }
        return params;
    }

    public String getDataScopeSql(boolean withAnd) {
        Object dataScope = this.params == null ? null : this.params.get("dataScope");
        if (dataScope == null || StringUtils.isBlank(dataScope.toString()))
            return StringUtils.EMPTY;
        return withAnd ? dataScope.toString() : StringUtils.substringAfter(dataScope.toString(), "AND");
    }

    public String getDataScopeSql() {
        return getDataScopeSql(false);
    }
}
