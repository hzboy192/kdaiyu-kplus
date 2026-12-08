package cn.kdaiy.common.boot.core.service.impl;


import cn.hutool.core.convert.Convert;
import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.UserConstants;
import cn.kdaiy.common.basic.enums.DataSourceType;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.annotation.DataSource;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.entity.SysConfigEntity;
import cn.kdaiy.common.boot.core.entity.table.SysConfigEntityTableDef;
import cn.kdaiy.common.boot.core.mapper.SysConfigMapper;
import cn.kdaiy.common.boot.core.service.SysConfigService;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

import static cn.kdaiy.common.boot.core.entity.table.SysConfigEntityTableDef.SYS_CONFIG_ENTITY;

/**
 * 参数配置表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
@Slf4j
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfigEntity> implements SysConfigService {

    private final static SysConfigEntityTableDef t = SYS_CONFIG_ENTITY;
    
    @Resource
    private RedisCache redisCache;

    @PostConstruct
    public void init(){
        loadingConfigCache();
    }

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_CONFIG_ENTITY);
    }

    @Override
    public Page<SysConfigEntity> selectListByPage(Page<SysConfigEntity> page, SysConfigEntity config) {
        SqlOperators sqlOperators = SqlOperators.of(SysConfigEntity::getConfigName, SqlOperator.LIKE)
                .set(SysConfigEntity::getConfigKey, SqlOperator.LIKE);

        QueryWrapper queryWrapper = QueryWrapper.create(config, sqlOperators).from(SysConfigEntity.class);
        queryWrapper.where(t.CREATE_TIME.ge(DateUtils.parseDate(config.getParams().get("beginTime"))))
                .and(t.CREATE_TIME.le(DateUtils.parseDate(config.getParams().get("endTime"))))
                .orderBy(t.CONFIG_TYPE.desc(), t.CONFIG_KEY.asc());
        return this.page(page, queryWrapper);
    }

    @Override
    public SysConfigEntity getConfigByKey(String key) {
        return this.getOne(this.query().where(SYS_CONFIG_ENTITY.CONFIG_KEY.eq(key)));
    }

    @Override
    public String selectConfigByKey(String key) {
        String cacheValue = redisCache.get(CacheConstants.SYS_CONFIG_KEY+key);
        if (StringUtils.isNotEmpty(cacheValue)){
            return cacheValue;
        }
        SysConfigEntity entity = this.getConfigByKey(key);
        if (entity != null){
            return entity.getConfigValue();
        }
        return null;
    }

    @Override
    public Boolean selectRegisterEnabled() {
        return selectBooleanConfig("sys.account.registerUser");
    }


    @Override
    public Boolean selectBooleanConfig(String key) {
        String captchaEnabled = selectConfigByKey(key);
        if (StringUtils.isEmpty(captchaEnabled)) {
            return true;
        }
        return Convert.toBool(captchaEnabled);
    }

    /**
     * 加载参数缓存数据
     */
    @Override
    public void loadingConfigCache()
    {
        List<SysConfigEntity> configsList = this.list();
        for (SysConfigEntity config : configsList)
        {
            redisCache.put(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        log.info("=> load system config data finish, size ：{}", configsList.size());
    }

    /**
     * 设置cache key
     *
     * @param configKey 参数键
     * @return 缓存键key
     */
    private String getCacheKey(String configKey)
    {
        return CacheConstants.SYS_CONFIG_KEY + configKey;
    }


    @Override
    @DataSource(DataSourceType.MASTER)
    public SysConfigEntity selectConfigById(Long configId) {
        SysConfigEntity config = new SysConfigEntity();
        config.setConfigId(configId);
        return mapper.selectConfig(config);
    }


    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    @Override
    public List<SysConfigEntity> selectConfigList(SysConfigEntity config) {
        return mapper.selectConfigList(config);
    }

    /**
     * 新增参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int insertConfig(SysConfigEntity config) {
        int row = mapper.insertConfig(config);
        if (row > 0) {
            redisCache.put(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 修改参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int updateConfig(SysConfigEntity config) {
        SysConfigEntity temp = mapper.selectConfigById(config.getConfigId());
        if (!StringUtils.equals(temp.getConfigKey(), config.getConfigKey())) {
            redisCache.delete(getCacheKey(temp.getConfigKey()));
        }

        int row = mapper.updateConfig(config);
        if (row > 0) {
            redisCache.put(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 批量删除参数信息
     *
     * @param configIds 需要删除的参数ID
     */
    @Override
    public void deleteConfigByIds(Long[] configIds) {
        for (Long configId : configIds) {
            SysConfigEntity config = selectConfigById(configId);
            if (StringUtils.equals(UserConstants.YES, config.getConfigType())) {
                throw new BizException(String.format("内置参数【%1$s】不能删除 ", config.getConfigKey()));
            }
            mapper.deleteConfigById(configId);
            redisCache.delete(getCacheKey(config.getConfigKey()));
        }
    }

    /**
     * 清空参数缓存数据
     */
    @Override
    public void clearConfigCache() {
        Collection<String> keys = redisCache.keys(CacheConstants.SYS_CONFIG_KEY + "*");
        redisCache.delete(keys);
    }

    /**
     * 重置参数缓存数据
     */
    @Override
    public void resetConfigCache() {
        clearConfigCache();
        loadingConfigCache();
    }

    /**
     * 校验参数键名是否唯一
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public boolean checkConfigKeyUnique(SysConfigEntity config) {
        long configId = StringUtils.isNull(config.getConfigId()) ? -1L : config.getConfigId();
        SysConfigEntity info = mapper.checkConfigKeyUnique(config.getConfigKey());
        if (StringUtils.isNotNull(info) && info.getConfigId() != configId) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }
}