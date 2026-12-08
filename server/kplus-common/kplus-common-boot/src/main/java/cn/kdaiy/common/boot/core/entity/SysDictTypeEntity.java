package cn.kdaiy.common.boot.core.entity;

import cn.kdaiy.common.boot.base.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"dictId"}, callSuper = false)
@Table(value = "sys_dict_type")
public class SysDictTypeEntity extends BaseEntity {

    /**
     * 字典主键
     */
    @Id(keyType = KeyType.Auto)
    private Long dictId;

    /**
     * 字典名称
     */
    @Column(value = "dict_name")
    private String dictName;

    /**
     * 字典类型
     */
    @Column(value = "dict_type")
    private String dictType;

    /**
     * 状态（0正常 1停用）
     */
    @Column(value = "status")
    private String status;

}
