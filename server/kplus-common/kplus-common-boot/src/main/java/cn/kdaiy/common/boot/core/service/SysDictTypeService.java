package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.boot.core.entity.SysDictDataEntity;
import cn.kdaiy.common.boot.core.entity.SysDictTypeEntity;
import cn.kdaiy.common.boot.core.entity.table.SysDictTypeEntityTableDef;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 字典类型表 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysDictTypeService extends IService<SysDictTypeEntity> {

    SysDictTypeEntityTableDef t = SysDictTypeEntityTableDef.SYS_DICT_TYPE_ENTITY;

    default List<SysDictTypeEntity> queryList(SysDictTypeEntity entity) {
        QueryWrapper query = QueryWrapper.create(entity).from(SysDictTypeEntity.class);
        return this.list(query);
    }

    default Page<SysDictTypeEntity> selectListByPage(Page<SysDictTypeEntity> page, SysDictTypeEntity entity) {
        SqlOperators sqlOperators = SqlOperators.of(SysDictTypeEntity::getDictName, SqlOperator.LIKE)
                .set(SysDictTypeEntity::getDictType, SqlOperator.LIKE);

        QueryWrapper query = QueryWrapper.create(entity, sqlOperators).from(SysDictTypeEntity.class);

        query.where(t.CREATE_TIME.ge(DateUtils.parseDate(entity.getParams().get("beginTime"))))
                .and(t.CREATE_TIME.lt(DateUtils.parseDate(entity.getParams().get("endTime"))));
        
        return this.page(page, query);
    }

    /**
     * 根据条件分页查询字典类型
     *
     * @param dictType 字典类型信息
     * @return 字典类型集合信息
     */
    public List<SysDictTypeEntity> selectDictTypeList(SysDictTypeEntity dictType);

    /**
     * 根据所有字典类型
     *
     * @return 字典类型集合信息
     */
    public List<SysDictTypeEntity> selectDictTypeAll();

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    public List<SysDictDataEntity> selectDictDataByType(String dictType);

    /**
     * 根据字典类型ID查询信息
     *
     * @param dictId 字典类型ID
     * @return 字典类型
     */
    public SysDictTypeEntity selectDictTypeById(Long dictId);

    /**
     * 根据字典类型查询信息
     *
     * @param dictType 字典类型
     * @return 字典类型
     */
    public SysDictTypeEntity selectDictTypeByType(String dictType);

    /**
     * 批量删除字典信息
     *
     * @param dictIds 需要删除的字典ID
     */
    public void deleteDictTypeByIds(Long[] dictIds);

    /**
     * 加载字典缓存数据
     */
    public void loadingDictCache();

    /**
     * 清空字典缓存数据
     */
    public void clearDictCache();

    /**
     * 重置字典缓存数据
     */
    public void resetDictCache();

    /**
     * 新增保存字典类型信息
     *
     * @param dictType 字典类型信息
     * @return 结果
     */
    public int insertDictType(SysDictTypeEntity dictType);

    /**
     * 修改保存字典类型信息
     *
     * @param dictType 字典类型信息
     * @return 结果
     */
    public int updateDictType(SysDictTypeEntity dictType);

    /**
     * 校验字典类型称是否唯一
     *
     * @param dictType 字典类型
     * @return 结果
     */
    public boolean checkDictTypeUnique(SysDictTypeEntity dictType);
}