package cn.kdaiy.common.boot.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mybatisflex.annotation.Column;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: hzboy192@126.com
 * @date: 2024/9/10 10:59:36
 * @version: v1.0
 */
@Data
public class BaseEntity {
    /** 搜索值 */
    @JsonIgnore
    @Column(ignore = true)
    private String searchValue;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 备注 */
    private String remark;

    /** 分页大小 */
    @JsonIgnore
    @Column(ignore = true)
    private Integer pageSize;

    /** 分页页码 */
    @JsonIgnore
    @Column(ignore = true)
    private Integer pageNum;

    /** 请求参数 */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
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
