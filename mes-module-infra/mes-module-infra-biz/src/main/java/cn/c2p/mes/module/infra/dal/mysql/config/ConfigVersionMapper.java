package cn.c2p.mes.module.infra.dal.mysql.config;

import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigVersionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ConfigVersionMapper extends BaseMapperX<ConfigVersionDO> {

    default List<ConfigVersionDO> selectByConfigId(Long configId) {
        return selectList(ConfigVersionDO::getConfigId, configId);
    }

    default ConfigVersionDO selectByConfigIdAndVersion(Long configId, String version) {
        return selectOne(ConfigVersionDO::getConfigId, configId, ConfigVersionDO::getVersion, version);
    }

    default ConfigVersionDO selectCurrentVersion(Long configId) {
        return selectOne(ConfigVersionDO::getConfigId, configId, ConfigVersionDO::getIsCurrent, true);
    }

}
