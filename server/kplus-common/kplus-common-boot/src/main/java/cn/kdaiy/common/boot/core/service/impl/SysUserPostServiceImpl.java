package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.boot.core.entity.SysUserPostEntity;
import cn.kdaiy.common.boot.core.mapper.SysUserPostMapper;
import cn.kdaiy.common.boot.core.service.SysUserPostService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import static cn.kdaiy.common.boot.core.entity.table.SysUserPostEntityTableDef.SYS_USER_POST_ENTITY;

/**
 * 用户与岗位关联表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysUserPostServiceImpl extends ServiceImpl<SysUserPostMapper, SysUserPostEntity> implements SysUserPostService {

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_USER_POST_ENTITY);
    }
}