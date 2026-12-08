package cn.kdaiy.common.boot.core.mapper;

import cn.kdaiy.common.boot.core.entity.SysNoticeEntity;
import cn.kdaiy.common.boot.core.entity.table.SysNoticeEntityTableDef;
import com.mybatisflex.core.BaseMapper;
import com.mybatisflex.core.query.QueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

import static cn.kdaiy.common.boot.core.entity.table.SysNoticeEntityTableDef.SYS_NOTICE_ENTITY;

/**
 * 通知公告表 映射层。
 *
 * @author hzboy192
 * @since v1
 */
@Mapper
public interface SysNoticeMapper extends BaseMapper<SysNoticeEntity> {

    SysNoticeEntityTableDef t = SYS_NOTICE_ENTITY.as("t");

    default QueryWrapper query() {
        return QueryWrapper.create().from(t);
    }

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
     * 批量删除公告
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
