package cn.kdaiy.common.boot.core.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 用户和角色关联表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@Table(value = "sys_user_role")
public class SysUserRoleEntity {

    /**
     * 用户ID
     */
    @Id(keyType = KeyType.None)
    private Long userId;

    /**
     * 角色ID
     */
    @Id(keyType = KeyType.None)
    private Long roleId;


}
