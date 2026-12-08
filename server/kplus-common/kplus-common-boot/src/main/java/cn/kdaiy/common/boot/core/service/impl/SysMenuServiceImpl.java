package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.UserConstants;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.base.TreeSelect;
import cn.kdaiy.common.boot.core.entity.SysMenuEntity;
import cn.kdaiy.common.boot.core.entity.SysRoleEntity;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.entity.table.SysMenuEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysRoleEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysRoleMenuEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysUserEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysUserRoleEntityTableDef;
import cn.kdaiy.common.boot.core.mapper.SysMenuMapper;
import cn.kdaiy.common.boot.core.mapper.SysRoleMapper;
import cn.kdaiy.common.boot.core.mapper.SysRoleMenuMapper;
import cn.kdaiy.common.boot.core.service.SysMenuService;
import cn.kdaiy.common.boot.core.vo.MetaVo;
import cn.kdaiy.common.boot.core.vo.RouterVo;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.kdaiy.common.boot.core.entity.table.SysMenuEntityTableDef.SYS_MENU_ENTITY;
import static cn.kdaiy.common.boot.core.entity.table.SysRoleEntityTableDef.SYS_ROLE_ENTITY;
import static cn.kdaiy.common.boot.core.entity.table.SysRoleMenuEntityTableDef.SYS_ROLE_MENU_ENTITY;
import static cn.kdaiy.common.boot.core.entity.table.SysUserEntityTableDef.SYS_USER_ENTITY;
import static cn.kdaiy.common.boot.core.entity.table.SysUserRoleEntityTableDef.SYS_USER_ROLE_ENTITY;
import static cn.kdaiy.common.boot.ext.flex.MyQueryMethods.DlIfNull;
import static cn.kdaiy.common.boot.ext.flex.MyQueryMethods.coalesce;
import static com.mybatisflex.core.query.QueryMethods.distinct;
import static com.mybatisflex.core.query.QueryMethods.string;

/**
 * 菜单权限表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenuEntity> implements SysMenuService {
    private final SysUserEntityTableDef u = SYS_USER_ENTITY.as("u");
    private final SysMenuEntityTableDef m = SYS_MENU_ENTITY.as("m");
    private final SysRoleEntityTableDef r = SYS_ROLE_ENTITY.as("r");
    private final SysRoleMenuEntityTableDef rm = SYS_ROLE_MENU_ENTITY.as("rm");
    private final SysUserRoleEntityTableDef ur = SYS_USER_ROLE_ENTITY.as("ur");

    public static final String PREMISSION_STRING = "perms[\"{0}\"]";

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    @Override
    public QueryWrapper query() {
        return super.query().from(m);
    }
    /* 
    select distinct m.perms
    from sys_menu m
    left join sys_role_menu rm on m.menu_id = rm.menu_id
    where m.status = '0' and rm.role_id = #{roleId} 
    */
    @Override
    public Set<String> selectMenuPermsByRoleId(Long roleId) {
        QueryWrapper query = query().select(distinct(m.PERMS))
                .leftJoin(rm).on(m.MENU_ID.eq(rm.MENU_ID))
                .where(m.STATUS.eq(Constants.FLAG_FALSE))
                .and(rm.ROLE_ID.eq(roleId));
        return getUserPerms(query);
    }

    /* 
    select distinct m.perms
    from sys_menu m
    left join sys_role_menu rm on m.menu_id = rm.menu_id
    left join sys_user_role ur on rm.role_id = ur.role_id
    left join sys_role r on r.role_id = ur.role_id
    where m.status = '0' and r.status = '0' and ur.user_id = #{userId} 
    */
    @Override
    public Set<String> selectMenuPermsByUserId(Long userId) {
        QueryWrapper query = query().select(distinct(m.PERMS))
                .leftJoin(rm).on(rm.ROLE_ID.eq(m.MENU_ID))
                .leftJoin(ur).on(rm.ROLE_ID.eq(ur.ROLE_ID))
                .leftJoin(r).on(r.ROLE_ID.eq(ur.ROLE_ID))
                .where(m.STATUS.eq(Constants.FLAG_FALSE))
                    .and(r.STATUS.eq(Constants.FLAG_FALSE))
                    .and(ur.USER_ID.eq(userId));
        return getUserPerms(query);
    }

    @Override
    public List<SysMenuEntity> selectMenuTreeByUserId(Long userId) {
        List<SysMenuEntity> menus = null;
        if (SecurityUtils.isAdmin(userId))
        {
            menus = this.selectMenuTreeAll();
        }
        else
        {
            menus = this._selectMenuTreeByUserId(userId);
        }
        return getChildPerms(menus, 0);
    }

    @Override
    public List<RouterVo> buildMenus(List<SysMenuEntity> menus) {
        List<RouterVo> routers = new LinkedList<RouterVo>();
        for (SysMenuEntity menu : menus) {
            RouterVo router = new RouterVo();
            router.setHidden("1".equals(menu.getVisible()));
            router.setName(getRouteName(menu));
            router.setPath(getRouterPath(menu));
            router.setComponent(getComponent(menu));
            router.setQuery(menu.getQuery());
            router.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), 1 == menu.getIsCache(), menu.getPath()));
            List<SysMenuEntity> cMenus = menu.getChildren();
            if (StringUtils.isNotEmpty(cMenus) && UserConstants.TYPE_DIR.equals(menu.getMenuType())) {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(buildMenus(cMenus));
            } else if (isMenuFrame(menu)) {
                router.setMeta(null);
                List<RouterVo> childrenList = new ArrayList<RouterVo>();
                RouterVo children = new RouterVo();
                children.setPath(menu.getPath());
                children.setComponent(menu.getComponent());
                children.setName(getRouteName(menu.getRouteName(), menu.getPath()));
                children.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), 1 == menu.getIsCache(), menu.getPath()));
                children.setQuery(menu.getQuery());
                childrenList.add(children);
                router.setChildren(childrenList);
            } else if (menu.getParentId().intValue() == 0 && isInnerLink(menu)) {
                router.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon()));
                router.setPath("/");
                List<RouterVo> childrenList = new ArrayList<RouterVo>();
                RouterVo children = new RouterVo();
                String routerPath = innerLinkReplaceEach(menu.getPath());
                children.setPath(routerPath);
                children.setComponent(UserConstants.INNER_LINK);
                children.setName(getRouteName(menu.getRouteName(), routerPath));
                children.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), menu.getPath()));
                childrenList.add(children);
                router.setChildren(childrenList);
            }
            routers.add(router);
        }
        return routers;
    }

    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list 分类表
     * @param parentId 传入的父节点ID
     * @return String
     */
    public List<SysMenuEntity> getChildPerms(List<SysMenuEntity> list, int parentId)
    {
        List<SysMenuEntity> returnList = new ArrayList<SysMenuEntity>();
        for (SysMenuEntity t : list) {
            // 一、根据传入的某个父节点ID,遍历该父节点的所有子节点
            if (t.getParentId() == parentId) {
                recursionFn(list, t);
                returnList.add(t);
            }
        }
        return returnList;
    }
    
    private Set<String> getUserPerms(QueryWrapper query){
        List<String> perms = mapper.selectListByQueryAs(query, String.class);
        Set<String> permsSet = new HashSet<>();
        for (String perm : perms)
        {
            if (StringUtils.isNotEmpty(perm))
            {
                permsSet.addAll(Arrays.asList(perm.trim().split(",")));
            }
        }
        return permsSet;
    }

    /* 
    select distinct m.menu_id, m.parent_id, m.menu_name, m.path, m.component, m.`query`, m.route_name, m.visible, m.status, 
    ifnull(m.perms,'') as perms, m.is_frame, m.is_cache, m.menu_type, m.icon, m.order_num, m.create_time
    from sys_menu m where m.menu_type in ('M', 'C') and m.status = 0
    order by m.parent_id, m.order_num 
    */
    private List<SysMenuEntity> selectMenuTreeAll(){
        QueryWrapper query = query().select(distinct(m.MENU_ID, m.PARENT_ID, m.MENU_NAME, m.PATH, m.COMPONENT, m.QUERY, m.ROUTE_NAME,
                        m.VISIBLE, coalesce(m.PERMS, string("")).as("perms"), m.IS_FRAME, m.IS_CACHE, m.MENU_TYPE, m.ICON, m.ORDER_NUM, m.CREATE_TIME))
                .where(m.MENU_TYPE.in("M","C")).and(m.STATUS.eq(Constants.FLAG_FALSE))
            .orderBy(m.PARENT_ID.asc(), m.ORDER_NUM.asc());
        return this.mapper.selectListByQuery(query);
    }

    /* 
    select distinct m.menu_id, m.parent_id, m.menu_name, m.path, m.component, m.`query`, m.route_name, m.visible, m.status, ifnull(m.perms,'') as perms, m.is_frame, m.is_cache, m.menu_type, m.icon, m.order_num, m.create_time
    from sys_menu m
    left join sys_role_menu rm on m.menu_id = rm.menu_id
    left join sys_user_role ur on rm.role_id = ur.role_id
    left join sys_role ro on ur.role_id = ro.role_id
    left join sys_user u on ur.user_id = u.user_id
    where u.user_id = #{userId} and m.menu_type in ('M', 'C') and m.status = 0  AND ro.status = 0
    order by m.parent_id, m.order_num 
    */
    private List<SysMenuEntity> _selectMenuTreeByUserId(Long userId){
        QueryWrapper query = query().select(distinct(m.MENU_ID, m.PARENT_ID, m.MENU_NAME, m.PATH, m.COMPONENT, m.QUERY, m.ROUTE_NAME,
                        m.VISIBLE, DlIfNull(m.PERMS, string("")).as("perms"), m.IS_FRAME, m.IS_CACHE, m.MENU_TYPE, m.ICON, m.ORDER_NUM, m.CREATE_TIME))
                .from(m)
                .leftJoin(rm).on(rm.MENU_ID.eq(m.MENU_ID))
                .leftJoin(ur).on(rm.ROLE_ID.eq(ur.ROLE_ID))
                .leftJoin(r).on(ur.ROLE_ID.eq(r.ROLE_ID))
                .leftJoin(u).on(ur.USER_ID.eq(u.USER_ID))
                .where(u.USER_ID.eq(userId))
                .and(m.MENU_TYPE.in("M","C"))
                .and(m.STATUS.eq(Constants.FLAG_FALSE))
                .and(r.STATUS.eq(Constants.FLAG_FALSE).when(userId != null))
                .orderBy(m.PARENT_ID.asc(), m.ORDER_NUM.asc());
        return this.mapper.selectListByQuery(query);
    }

    /**
     * 得到子节点列表
     */
    private List<SysMenuEntity> getChildList(List<SysMenuEntity> list, SysMenuEntity t)
    {
        List<SysMenuEntity> tlist = new ArrayList<SysMenuEntity>();
        for (SysMenuEntity n : list) {
            if (n.getParentId().equals(t.getMenuId())) {
                tlist.add(n);
            }
        }
        return tlist;
    }
    
    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<SysMenuEntity> list, SysMenuEntity t)
    {
        return !getChildList(list, t).isEmpty();
    }


    /**
     * 获取路由名称
     *
     * @param menu 菜单信息
     * @return 路由名称
     */
    public String getRouteName(SysMenuEntity menu) {
        // 非外链并且是一级目录（类型为目录）
        if (isMenuFrame(menu)) {
            return StringUtils.EMPTY;
        }
        return getRouteName(menu.getRouteName(), menu.getPath());
    }

    /**
     * 获取路由名称，如没有配置路由名称则取路由地址
     *
     * @param name 路由名称
     * @param path 路由地址
     * @return 路由名称（驼峰格式）
     */
    public String getRouteName(String name, String path) {
        String routerName = StringUtils.isNotEmpty(name) ? name : path;
        return StringUtils.capitalize(routerName);
    }

    /**
     * 获取路由地址
     *
     * @param menu 菜单信息
     * @return 路由地址
     */
    public String getRouterPath(SysMenuEntity menu) {
        String routerPath = menu.getPath();
        // 内链打开外网方式
        if (menu.getParentId().intValue() != 0 && isInnerLink(menu)) {
            routerPath = innerLinkReplaceEach(routerPath);
        }
        // 非外链并且是一级目录（类型为目录）
        if (0 == menu.getParentId().intValue() && UserConstants.TYPE_DIR.equals(menu.getMenuType())
                && UserConstants.NO_FRAME.equals(menu.getIsFrame())) {
            routerPath = "/" + menu.getPath();
        }
        // 非外链并且是一级目录（类型为菜单）
        else if (isMenuFrame(menu)) {
            routerPath = "/";
        }
        return routerPath;
    }

    /**
     * 获取组件信息
     *
     * @param menu 菜单信息
     * @return 组件信息
     */
    public String getComponent(SysMenuEntity menu) {
        String component = UserConstants.LAYOUT;
        if (StringUtils.isNotEmpty(menu.getComponent()) && !isMenuFrame(menu)) {
            component = menu.getComponent();
        } else if (StringUtils.isEmpty(menu.getComponent()) && menu.getParentId().intValue() != 0 && isInnerLink(menu)) {
            component = UserConstants.INNER_LINK;
        } else if (StringUtils.isEmpty(menu.getComponent()) && isParentView(menu)) {
            component = UserConstants.PARENT_VIEW;
        }
        return component;
    }

    /**
     * 是否为菜单内部跳转
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isMenuFrame(SysMenuEntity menu) {
        return menu.getParentId().intValue() == 0 && UserConstants.TYPE_MENU.equals(menu.getMenuType())
                && menu.getIsFrame().equals(UserConstants.NO_FRAME);
    }

    /**
     * 是否为内链组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isInnerLink(SysMenuEntity menu) {
        return menu.getIsFrame().equals(UserConstants.NO_FRAME) && StringUtils.ishttp(menu.getPath());
    }

    /**
     * 是否为parent_view组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isParentView(SysMenuEntity menu) {
        return menu.getParentId().intValue() != 0 && UserConstants.TYPE_DIR.equals(menu.getMenuType());
    }


    /**
     * 递归列表
     *
     * @param list 分类表
     * @param t 子节点
     */
    private void recursionFn(List<SysMenuEntity> list, SysMenuEntity t) {
        // 得到子节点列表
        List<SysMenuEntity> childList = getChildList(list, t);
        t.setChildren(childList);
        for (SysMenuEntity tChild : childList) {
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 内链域名特殊字符替换
     *
     * @return 替换后的内链域名
     */
    public String innerLinkReplaceEach(String path) {
        return StringUtils.replaceEach(path, new String[]{Constants.HTTP, Constants.HTTPS, Constants.WWW, ".", ":"},
                new String[]{"", "", "", "/", "/"});
    }

    /**
     * 根据用户查询系统菜单列表
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    @Override
    public List<SysMenuEntity> selectMenuList(Long userId) {
        return selectMenuList(new SysMenuEntity(), userId);
    }

    /**
     * 查询系统菜单列表
     *
     * @param menu 菜单信息
     * @return 菜单列表
     */
    @Override
    public List<SysMenuEntity> selectMenuList(SysMenuEntity menu, Long userId) {
        List<SysMenuEntity> menuList = null;
        // 管理员显示所有菜单信息
        if (SysUserEntity.isAdmin(userId)) {
            menuList = mapper.selectMenuList(menu);
        } else {
            menu.getParams().put("userId", userId);
            menuList = mapper.selectMenuListByUserId(menu);
        }
        return menuList;
    }


    /**
     * 根据角色ID查询菜单树信息
     *
     * @param roleId 角色ID
     * @return 选中菜单列表
     */
    @Override
    public List<Long> selectMenuListByRoleId(Long roleId) {
        SysRoleEntity role = roleMapper.selectRoleById(roleId);
        return mapper.selectMenuListByRoleId(roleId, role.getMenuCheckStrictly());
    }

    /**
     * 构建前端所需要树结构
     *
     * @param menus 菜单列表
     * @return 树结构列表
     */
    @Override
    public List<SysMenuEntity> buildMenuTree(List<SysMenuEntity> menus) {
        List<SysMenuEntity> returnList = new ArrayList<SysMenuEntity>();
        List<Long> tempList = menus.stream().map(SysMenuEntity::getMenuId).collect(Collectors.toList());
        for (Iterator<SysMenuEntity> iterator = menus.iterator(); iterator.hasNext(); ) {
            SysMenuEntity menu = (SysMenuEntity) iterator.next();
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(menu.getParentId())) {
                recursionFn(menus, menu);
                returnList.add(menu);
            }
        }
        if (returnList.isEmpty()) {
            returnList = menus;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param menus 菜单列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildMenuTreeSelect(List<SysMenuEntity> menus) {
        List<SysMenuEntity> menuTrees = buildMenuTree(menus);
        return menuTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
    }

    /**
     * 根据菜单ID查询信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    @Override
    public SysMenuEntity selectMenuById(Long menuId) {
        return mapper.selectMenuById(menuId);
    }

    /**
     * 是否存在菜单子节点
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public boolean hasChildByMenuId(Long menuId) {
        int result = mapper.hasChildByMenuId(menuId);
        return result > 0;
    }

    /**
     * 查询菜单使用数量
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public boolean checkMenuExistRole(Long menuId) {
        int result = roleMenuMapper.checkMenuExistRole(menuId);
        return result > 0;
    }

    /**
     * 新增保存菜单信息
     *
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public int insertMenu(SysMenuEntity menu) {
        return mapper.insertMenu(menu);
    }

    /**
     * 修改保存菜单信息
     *
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public int updateMenu(SysMenuEntity menu) {
        return mapper.updateMenu(menu);
    }

    /**
     * 删除菜单管理信息
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public int deleteMenuById(Long menuId) {
        return mapper.deleteMenuById(menuId);
    }

    /**
     * 校验菜单名称是否唯一
     *
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public boolean checkMenuNameUnique(SysMenuEntity menu) {
        Long menuId = StringUtils.isNull(menu.getMenuId()) ? -1L : menu.getMenuId();
        SysMenuEntity info = mapper.checkMenuNameUnique(menu.getMenuName(), menu.getParentId());
        if (StringUtils.isNotNull(info) && info.getMenuId().longValue() != menuId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }
}