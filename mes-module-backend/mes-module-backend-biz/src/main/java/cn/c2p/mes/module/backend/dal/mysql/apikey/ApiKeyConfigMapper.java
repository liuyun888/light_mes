package cn.c2p.mes.module.backend.dal.mysql.apikey;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.apikey.ApiKeyConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.apikey.vo.*;

/**
 * API密钥配置 Mapper
 *
 * @author QQ
 */
@Mapper
public interface ApiKeyConfigMapper extends BaseMapperX<ApiKeyConfigDO> {

    default PageResult<ApiKeyConfigDO> selectPage(ApiKeyConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ApiKeyConfigDO>()
                .eqIfPresent(ApiKeyConfigDO::getClientId, reqVO.getClientId())
                .eqIfPresent(ApiKeyConfigDO::getApiKey, reqVO.getApiKey())
                .eqIfPresent(ApiKeyConfigDO::getApiSecret, reqVO.getApiSecret())
                .eqIfPresent(ApiKeyConfigDO::getAllowedIps, reqVO.getAllowedIps())
                .eqIfPresent(ApiKeyConfigDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ApiKeyConfigDO::getExpireTime, reqVO.getExpireTime())
                .eqIfPresent(ApiKeyConfigDO::getDailyLimit, reqVO.getDailyLimit())
                .eqIfPresent(ApiKeyConfigDO::getTodayCount, reqVO.getTodayCount())
                .betweenIfPresent(ApiKeyConfigDO::getLastCallTime, reqVO.getLastCallTime())
                .eqIfPresent(ApiKeyConfigDO::getPermissions, reqVO.getPermissions())
                .likeIfPresent(ApiKeyConfigDO::getClientName, reqVO.getClientName())
                .eqIfPresent(ApiKeyConfigDO::getContactInfo, reqVO.getContactInfo())
                .betweenIfPresent(ApiKeyConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ApiKeyConfigDO::getId));
    }

}