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
 * 菜单权限表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"menuId"}, callSuper = false)
@Table(value = "sys_menu")
public class SysMenuEntity extends BaseEntity {

    /**
     * 菜单ID
     */
    @Id(keyType = KeyType.Auto)
    private Long menuId;

    /**
     * 菜单名称
     */
    @Column(value = "menu_name")
    private String menuName;

    /**
     * 父菜单ID
     */
    @Column(value = "parent_id")
    private Long parentId;

    /**
     * 显示顺序
     */
    @Column(value = "order_num")
    private Integer orderNum;

    /**
     * 路由地址
     */
    @Column(value = "path")
    private String path;

    /**
     * 组件路径
     */
    @Column(value = "component")
    private String component;

    /**
     * 路由参数
     */
    @Column(value = "query")
    private String query;

    /**
     * 路由名称
     */
    
    @Column(value = "route_name")
    private String routeName;

    /**
     * 是否为外链（0是 1否）
     */
    @Column(value = "is_frame")
    private Integer isFrame;

    /**
     * 是否缓存（0缓存 1不缓存）
     */
    @Column(value = "is_cache")
    private Integer isCache;

    /**
     * 菜单类型（M目录 C菜单 F按钮）
     */
    @Column(value = "menu_type")
    private String menuType;

    /**
     * 菜单状态（0显示 1隐藏）
     */
    @Column(value = "visible")
    private String visible;

    /**
     * 菜单状态（0正常 1停用）
     */
    @Column(value = "status")
    private String status;

    /**
     * 权限标识
     */
    @Column(value = "perms")
    private String perms;

    /**
     * 菜单图标
     */
    @Column(value = "icon")
    private String icon;

    /** 子菜单 */
    @Column(ignore = true)
    private List<SysMenuEntity> children = new ArrayList<SysMenuEntity>();

}
