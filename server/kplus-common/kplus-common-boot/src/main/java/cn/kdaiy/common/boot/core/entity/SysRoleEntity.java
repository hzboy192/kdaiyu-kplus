package cn.kdaiy.common.boot.core.entity;

import cn.kdaiy.common.boot.base.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * 角色信息表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"roleId"}, callSuper = false)
@Table(value = "sys_role")
public class SysRoleEntity extends BaseEntity {

    /**
     * 角色ID
     */
    @Id(keyType = KeyType.Auto)
    private Long roleId;

    /**
     * 角色名称
     */
    @Column(value = "role_name")
    private String roleName;

    /**
     * 角色权限字符串
     */
    @Column(value = "role_key")
    private String roleKey;

    /**
     * 显示顺序
     */
    @Column(value = "role_sort")
    private Integer roleSort;

    /**
     * 数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）
     */
    @Column(value = "data_scope")
    private String dataScope;

    /**
     * 菜单树选择项是否关联显示
     */
    @Column(value = "menu_check_strictly")
    private Boolean menuCheckStrictly;

    /**
     * 部门树选择项是否关联显示
     */
    @Column(value = "dept_check_strictly")
    private Boolean deptCheckStrictly;

    /**
     * 角色状态（0正常 1停用）
     */
    @Column(value = "status")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @Column(value = "del_flag")
    private String delFlag;

    /** 用户是否存在此角色标识 默认不存在 */
    @Column(ignore = true)
    private boolean flag = false;

    /** 菜单组 */
    @Column(ignore = true)
    private Long[] menuIds;

    /** 部门组（数据权限） */
    @Column(ignore = true)
    private Long[] deptIds;

    /** 角色菜单权限 */
    @Column(ignore = true)
    private Set<String> permissions;

    public boolean isAdmin() {
        return isAdmin(this.roleId);
    }

    public static boolean isAdmin(Long roleId) {
        return roleId != null && 1L == roleId;
    }

    public SysRoleEntity() {
    }

    public SysRoleEntity(Long roleId) {
        this.roleId = roleId;
    }
}
