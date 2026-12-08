package cn.kdaiy.common.boot.core.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 角色和菜单关联表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@Table(value = "sys_role_menu")
public class SysRoleMenuEntity {

    /**
     * 角色ID
     */
    @Id(keyType = KeyType.Auto)
    private Long roleId;

    /**
     * 菜单ID
     */
    @Id(keyType = KeyType.Auto)
    private Long menuId;


}
