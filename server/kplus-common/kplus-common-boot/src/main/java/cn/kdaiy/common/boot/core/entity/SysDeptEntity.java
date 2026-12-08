package cn.kdaiy.common.boot.core.entity;

import cn.kdaiy.common.boot.base.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"deptId"}, callSuper = false)
@Table(value = "sys_dept")
public class SysDeptEntity extends BaseEntity {

    /**
     * 部门id
     */
    @Id(keyType = KeyType.Auto)
    private Long deptId;

    /**
     * 父部门id
     */
    @Column(value = "parent_id")
    private Long parentId;

    /**
     * 祖级列表
     */
    @Column(value = "ancestors")
    private String ancestors;

    /**
     * 部门名称
     */
    @Column(value = "dept_name")
    private String deptName;

    /**
     * 显示顺序
     */
    @Column(value = "order_num")
    private Integer orderNum;

    /**
     * 负责人
     */
    @Column(value = "leader")
    private String leader;

    /**
     * 联系电话
     */
    @Column(value = "phone")
    private String phone;

    /**
     * 邮箱
     */
    @Column(value = "email")
    private String email;

    /**
     * 部门状态（0正常 1停用）
     */
    @Column(value = "status")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @Column(value = "del_flag")
    private String delFlag;

    /** 子部门 */
    @Column(ignore = true)
    private List<SysDeptEntity> children = new ArrayList<SysDeptEntity>();
}
