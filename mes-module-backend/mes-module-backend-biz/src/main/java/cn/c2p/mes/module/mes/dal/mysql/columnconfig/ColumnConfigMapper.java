package cn.c2p.mes.module.mes.dal.mysql.columnconfig;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.columnconfig.ColumnConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.columnconfig.vo.*;

/**
 * 列配置（用户级别） Mapper
 *
 * @author QQ
 */
@Mapper
public interface ColumnConfigMapper extends BaseMapperX<ColumnConfigDO> {

    default PageResult<ColumnConfigDO> selectPage(ColumnConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ColumnConfigDO>()
                .eqIfPresent(ColumnConfigDO::getUserId, reqVO.getUserId())
                .eqIfPresent(ColumnConfigDO::getPageCode, reqVO.getPageCode())
                .eqIfPresent(ColumnConfigDO::getConfig, reqVO.getConfig())
                .betweenIfPresent(ColumnConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ColumnConfigDO::getId));
    }

    /**
     * 根据用户与页面编码获取列配置
     */
    default ColumnConfigDO selectByUserAndPage(Long userId, String pageCode) {
        return selectOne(new LambdaQueryWrapperX<ColumnConfigDO>()
                .eq(ColumnConfigDO::getUserId, userId)
                .eq(ColumnConfigDO::getPageCode, pageCode)
                .last("LIMIT 1"));
    }

}