package cn.kdaiy.common.boot.core.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 用户与岗位关联表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@Table(value = "sys_user_post")
public class SysUserPostEntity {

    /**
     * 用户ID
     */
    @Id(keyType = KeyType.Auto)
    private Long userId;

    /**
     * 岗位ID
     */
    @Id(keyType = KeyType.Auto)
    private Long postId;


}
