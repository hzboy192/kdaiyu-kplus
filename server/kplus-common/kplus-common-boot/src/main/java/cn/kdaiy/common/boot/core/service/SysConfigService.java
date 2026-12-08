package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.boot.core.entity.SysConfigEntity;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 参数配置表 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysConfigService extends IService<SysConfigEntity> {

   Page<SysConfigEntity> selectListByPage(Page<SysConfigEntity> page, SysConfigEntity config);

   SysConfigEntity getConfigByKey(String key);

   Boolean selectRegisterEnabled();

   Boolean selectBooleanConfig(String key);

   /**
    * 查询参数配置信息
    *
    * @param configId 参数配置ID
    * @return 参数配置信息
    */
   public SysConfigEntity selectConfigById(Long configId);

   /**
    * 根据键名查询参数配置信息
    *
    * @param configKey 参数键名
    * @return 参数键值
    */
   public String selectConfigByKey(String configKey);

   /**
    * 查询参数配置列表
    *
    * @param config 参数配置信息
    * @return 参数配置集合
    */
   public List<SysConfigEntity> selectConfigList(SysConfigEntity config);

   /**
    * 新增参数配置
    *
    * @param config 参数配置信息
    * @return 结果
    */
   public int insertConfig(SysConfigEntity config);

   /**
    * 修改参数配置
    *
    * @param config 参数配置信息
    * @return 结果
    */
   public int updateConfig(SysConfigEntity config);

   /**
    * 批量删除参数信息
    *
    * @param configIds 需要删除的参数ID
    */
   public void deleteConfigByIds(Long[] configIds);

   /**
    * 加载参数缓存数据
    */
   public void loadingConfigCache();

   /**
    * 清空参数缓存数据
    */
   public void clearConfigCache();

   /**
    * 重置参数缓存数据
    */
   public void resetConfigCache();

   /**
    * 校验参数键名是否唯一
    *
    * @param config 参数信息
    * @return 结果
    */
   public boolean checkConfigKeyUnique(SysConfigEntity config);
}