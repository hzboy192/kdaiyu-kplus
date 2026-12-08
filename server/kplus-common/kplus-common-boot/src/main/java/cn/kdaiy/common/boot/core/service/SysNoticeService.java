package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.boot.core.entity.SysNoticeEntity;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 通知公告表 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysNoticeService extends IService<SysNoticeEntity> {
    /**
     * 查询通知公告表 列表
     */
    default List<SysNoticeEntity> queryList(SysNoticeEntity entity) {
        QueryWrapper query = QueryWrapper.create(entity).from(SysNoticeEntity.class);
        return this.list(query);
    }

    Page<SysNoticeEntity> selectListByPage(Page<SysNoticeEntity> page, SysNoticeEntity notice);

    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    public SysNoticeEntity selectNoticeById(Long noticeId);

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    public List<SysNoticeEntity> selectNoticeList(SysNoticeEntity notice);

    /**
     * 新增公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int insertNotice(SysNoticeEntity notice);

    /**
     * 修改公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int updateNotice(SysNoticeEntity notice);

    /**
     * 删除公告信息
     *
     * @param noticeId 公告ID
     * @return 结果
     */
    public int deleteNoticeById(Long noticeId);

    /**
     * 批量删除公告信息
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    public int deleteNoticeByIds(Long[] noticeIds);
}