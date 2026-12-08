package cn.kdaiy.common.boot.core.entity;

import cn.kdaiy.common.boot.base.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 参数配置表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@Table(value = "sys_config")
public class SysConfigEntity extends BaseEntity {

    /**
     * 参数主键
     */
    @Id(keyType = KeyType.Auto)
    private Long configId;

    /**
     * 参数名称
     */
    @Column(value = "config_name")
    private String configName;

    /**
     * 参数键名
     */
    @Column(value = "config_key")
    private String configKey;

    /**
     * 参数键值
     */
    @Column(value = "config_value")
    private String configValue;

    /**
     * 系统内置（Y是 N否）
     */
    @Column(value = "config_type")
    private String configType;


}
