package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.boot.core.entity.SysPostEntity;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 岗位信息表 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysPostService extends IService<SysPostEntity> {

    default Page<SysPostEntity> selectListByPage(Page<SysPostEntity> page, SysPostEntity post) {
        SqlOperators sqlOperators = SqlOperators.of(SysPostEntity::getPostCode, SqlOperator.LIKE)
                .set(SysPostEntity::getPostName, SqlOperator.LIKE);
        QueryWrapper queryWrapper = QueryWrapper.create(post, sqlOperators).from(SysPostEntity.class);
        return this.page(page, queryWrapper);
    }
    /**
     * 查询岗位信息集合
     *
     * @param post 岗位信息
     * @return 岗位列表
     */
    public List<SysPostEntity> selectPostList(SysPostEntity post);

    /**
     * 查询所有岗位
     *
     * @return 岗位列表
     */
    public List<SysPostEntity> selectPostAll();

    /**
     * 通过岗位ID查询岗位信息
     *
     * @param postId 岗位ID
     * @return 角色对象信息
     */
    public SysPostEntity selectPostById(Long postId);

    /**
     * 根据用户ID获取岗位选择框列表
     *
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    public List<Long> selectPostListByUserId(Long userId);

    /**
     * 校验岗位名称
     *
     * @param post 岗位信息
     * @return 结果
     */
    public boolean checkPostNameUnique(SysPostEntity post);

    /**
     * 校验岗位编码
     *
     * @param post 岗位信息
     * @return 结果
     */
    public boolean checkPostCodeUnique(SysPostEntity post);

    /**
     * 通过岗位ID查询岗位使用数量
     *
     * @param postId 岗位ID
     * @return 结果
     */
    public int countUserPostById(Long postId);

    /**
     * 删除岗位信息
     *
     * @param postId 岗位ID
     * @return 结果
     */
    public int deletePostById(Long postId);

    /**
     * 批量删除岗位信息
     *
     * @param postIds 需要删除的岗位ID
     * @return 结果
     */
    public int deletePostByIds(Long[] postIds);

    /**
     * 新增保存岗位信息
     *
     * @param post 岗位信息
     * @return 结果
     */
    public int insertPost(SysPostEntity post);

    /**
     * 修改保存岗位信息
     *
     * @param post 岗位信息
     * @return 结果
     */
    public int updatePost(SysPostEntity post);

}