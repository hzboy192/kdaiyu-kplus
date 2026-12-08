package cn.kdaiy.common.boot.core.entity;

import cn.kdaiy.common.boot.annotation.Excel;
import cn.kdaiy.common.boot.base.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位信息表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"postId"}, callSuper = false)
@Table(value = "sys_post")
public class SysPostEntity extends BaseEntity {

    /**
     * 岗位ID
     */
    @Id(keyType = KeyType.Auto)
    @Excel(name = "岗位序号", cellType = Excel.ColumnType.NUMERIC)
    private Long postId;

    /**
     * 岗位编码
     */
    @Column(value = "post_code")
    @Excel(name = "岗位编码")
    private String postCode;

    /**
     * 岗位名称
     */
    @Column(value = "post_name")
    @Excel(name = "岗位名称")
    private String postName;

    /**
     * 显示顺序
     */
    @Column(value = "post_sort")
    @Excel(name = "岗位排序")
    private Integer postSort;

    /**
     * 状态（0正常 1停用）
     */
    @Column(value = "status")
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

}
