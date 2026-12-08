package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.boot.core.entity.SysDictDataEntity;
import cn.kdaiy.common.boot.core.mapper.SysDictDataMapper;
import cn.kdaiy.common.boot.core.service.SysDictDataService;
import cn.kdaiy.common.boot.utils.DictUtils;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.kdaiy.common.boot.core.entity.table.SysDictDataEntityTableDef.SYS_DICT_DATA_ENTITY;

/**
 * 字典数据表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictDataEntity> implements SysDictDataService {

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_DICT_DATA_ENTITY);
    }

    @Override
    public Page<SysDictDataEntity> selectListByPage(Page<SysDictDataEntity> page, SysDictDataEntity dictData) {
        SqlOperators sqlOperators = SqlOperators.of(SysDictDataEntity::getDictLabel, SqlOperator.LIKE);
        QueryWrapper queryWrapper = QueryWrapper.create(dictData, sqlOperators).from(SysDictDataEntity.class);
        queryWrapper.orderBy(SysDictDataEntity::getDictSort);
        return page(page, queryWrapper);
    }

    /**
     * 根据条件分页查询字典数据
     *
     * @param dictData 字典数据信息
     * @return 字典数据集合信息
     */
    @Override
    public List<SysDictDataEntity> selectDictDataList(SysDictDataEntity dictData) {
        return mapper.selectDictDataList(dictData);
    }

    /**
     * 根据字典类型和字典键值查询字典数据信息
     *
     * @param dictType 字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    @Override
    public String selectDictLabel(String dictType, String dictValue) {
        return mapper.selectDictLabel(dictType, dictValue);
    }

    /**
     * 根据字典数据ID查询信息
     *
     * @param dictCode 字典数据ID
     * @return 字典数据
     */
    @Override
    public SysDictDataEntity selectDictDataById(Long dictCode) {
        return mapper.selectDictDataById(dictCode);
    }

    /**
     * 批量删除字典数据信息
     *
     * @param dictCodes 需要删除的字典数据ID
     */
    @Override
    public void deleteDictDataByIds(Long[] dictCodes) {
        for (Long dictCode : dictCodes) {
            SysDictDataEntity data = selectDictDataById(dictCode);
            mapper.deleteDictDataById(dictCode);
            List<SysDictDataEntity> dictDatas = mapper.selectDictDataByType(data.getDictType());
            DictUtils.setDictCache(data.getDictType(), dictDatas);
        }
    }

    /**
     * 新增保存字典数据信息
     *
     * @param data 字典数据信息
     * @return 结果
     */
    @Override
    public int insertDictData(SysDictDataEntity data) {
        int row = mapper.insertDictData(data);
        if (row > 0) {
            List<SysDictDataEntity> dictDatas = mapper.selectDictDataByType(data.getDictType());
            DictUtils.setDictCache(data.getDictType(), dictDatas);
        }
        return row;
    }

    /**
     * 修改保存字典数据信息
     *
     * @param data 字典数据信息
     * @return 结果
     */
    @Override
    public int updateDictData(SysDictDataEntity data) {
        int row = mapper.updateDictData(data);
        if (row > 0) {
            List<SysDictDataEntity> dictDatas = mapper.selectDictDataByType(data.getDictType());
            DictUtils.setDictCache(data.getDictType(), dictDatas);
        }
        return row;
    }
}