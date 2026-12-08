package cn.kdaiy.common.boot.core.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 角色和部门关联表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@Table(value = "sys_role_dept")
public class SysRoleDeptEntity {

    /**
     * 角色ID
     */
    @Id(keyType = KeyType.Auto)
    private Long roleId;

    /**
     * 部门ID
     */
    @Id(keyType = KeyType.Auto)
    private Long deptId;


}
