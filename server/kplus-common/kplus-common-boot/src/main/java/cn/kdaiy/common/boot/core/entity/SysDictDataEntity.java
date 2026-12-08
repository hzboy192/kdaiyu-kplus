package cn.kdaiy.common.boot.core.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.sql.Date;

/**
 * 字典数据表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@Table(value = "sys_dict_data")
public class SysDictDataEntity {

    /**
     * 字典编码
     */
    @Id(keyType = KeyType.Auto)
    private Long dictCode;

    /**
     * 字典排序
     */
    @Column(value = "dict_sort")
    private Integer dictSort;

    /**
     * 字典标签
     */
    @Column(value = "dict_label")
    private String dictLabel;

    /**
     * 字典键值
     */
    @Column(value = "dict_value")
    private String dictValue;

    /**
     * 字典类型
     */
    @Column(value = "dict_type")
    private String dictType;

    /**
     * 样式属性（其他样式扩展）
     */
    @Column(value = "css_class")
    private String cssClass;

    /**
     * 表格回显样式
     */
    @Column(value = "list_class")
    private String listClass;

    /**
     * 是否默认（Y是 N否）
     */
    @Column(value = "is_default")
    private String isDefault;

    /**
     * 状态（0正常 1停用）
     */
    @Column(value = "status")
    private String status;

    /**
     * 创建者
     */
    @Column(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @Column(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者
     */
    @Column(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @Column(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注
     */
    @Column(value = "remark")
    private String remark;


}
