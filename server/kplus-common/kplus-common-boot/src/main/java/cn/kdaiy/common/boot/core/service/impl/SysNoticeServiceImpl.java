package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.boot.core.entity.SysNoticeEntity;
import cn.kdaiy.common.boot.core.mapper.SysNoticeMapper;
import cn.kdaiy.common.boot.core.service.SysNoticeService;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 通知公告表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysNoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNoticeEntity> implements SysNoticeService {

    @Override
    public Page<SysNoticeEntity> selectListByPage(Page<SysNoticeEntity> page, SysNoticeEntity notice) {
        SqlOperators sqlOperators = SqlOperators.of(SysNoticeEntity::getNoticeTitle, SqlOperator.LIKE)
                .set(SysNoticeEntity::getCreateBy, SqlOperator.LIKE);

        QueryWrapper queryWrapper = QueryWrapper.create(notice, sqlOperators).from(SysNoticeEntity.class);

        return this.page(page, queryWrapper);
    }

    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    @Override
    public SysNoticeEntity selectNoticeById(Long noticeId)
    {
        return mapper.selectNoticeById(noticeId);
    }

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    @Override
    public List<SysNoticeEntity> selectNoticeList(SysNoticeEntity notice)
    {
        return mapper.selectNoticeList(notice);
    }

    /**
     * 新增公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    public int insertNotice(SysNoticeEntity notice)
    {
        return mapper.insertNotice(notice);
    }

    /**
     * 修改公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    public int updateNotice(SysNoticeEntity notice)
    {
        return mapper.updateNotice(notice);
    }

    /**
     * 删除公告对象
     *
     * @param noticeId 公告ID
     * @return 结果
     */
    @Override
    public int deleteNoticeById(Long noticeId)
    {
        return mapper.deleteNoticeById(noticeId);
    }

    /**
     * 批量删除公告信息
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    @Override
    public int deleteNoticeByIds(Long[] noticeIds)
    {
        return mapper.deleteNoticeByIds(noticeIds);
    }
}