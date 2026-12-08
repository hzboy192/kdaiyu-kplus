package cn.kdaiy.common.boot.core.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 模板数据 实体类。
 *
 * @author hzboy192
 * @since v1
 */

@Data
@EqualsAndHashCode(of = {"tplKey"}, callSuper = false)
@Table(value = "sys_templates")
public class SysTemplatesEntity {

    /**
     * 主键自增
     */
    @Id(keyType = KeyType.Auto)
    private Integer id;

    /**
     * 模板key
     */
    @Column(value = "tpl_key")
    private String tplKey;

    /**
     * 模板标题或主题
     */
    @Column(value = "title")
    private String title;

    /**
     * 模板语言
     */
    @Column(value = "tpl_lang")
    private String tplLang;

    /**
     * 模板内容
     */
    @Column(value = "tpl_content")
    private String tplContent;

    /**
     * 启用状态：Y.启用, N.禁用
     */
    @Column(value = "enabled")
    private String enabled;

    /**
     * 备注
     */
    @Column(value = "remark")
    private String remark;

    /**
     * 更新时间
     */
    @Column(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 渲染后的模板内容
     */
    @Column(ignore = true)
    @JsonIgnore
    private String renderContent;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Column(ignore = true)
    private Map<String, Object> params;

    public Map<String, Object> getParams() {
        if (params == null) {
            params = new HashMap<>();
        }
        return params;
    }

}
