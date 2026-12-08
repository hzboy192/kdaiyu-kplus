package cn.kdaiy.common.boot.core.entity;

import cn.kdaiy.common.boot.base.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知公告表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"noticeId"}, callSuper = false)
@Table(value = "sys_notice")
public class SysNoticeEntity extends BaseEntity {

    /**
     * 公告ID
     */
    @Column(value = "notice_id")
    private Long noticeId;

    /**
     * 公告标题
     */
    @Column(value = "notice_title")
    private String noticeTitle;

    /**
     * 公告类型（1通知 2公告）
     */
    @Column(value = "notice_type")
    private String noticeType;

    /**
     * 公告内容
     */
    @Column(value = "notice_content")
    private String noticeContent;

    /**
     * 公告状态（0正常 1关闭）
     */
    @Column(value = "status")
    private String status;

}
