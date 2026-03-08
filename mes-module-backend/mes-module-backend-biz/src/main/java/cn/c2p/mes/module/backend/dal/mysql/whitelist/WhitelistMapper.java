package cn.c2p.mes.module.backend.dal.mysql.whitelist;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.whitelist.WhitelistDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.whitelist.vo.*;
import org.apache.ibatis.annotations.Select;

/**
 * ip白名单 Mapper
 *
 * @author QQ
 */
@Mapper
public interface WhitelistMapper extends BaseMapperX<WhitelistDO> {

    default PageResult<WhitelistDO> selectPage(WhitelistPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WhitelistDO>()
                .eqIfPresent(WhitelistDO::getIp, reqVO.getIp())
                .eqIfPresent(WhitelistDO::getSecretKey, reqVO.getSecretKey())
                .betweenIfPresent(WhitelistDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WhitelistDO::getId));
    }

    @Select("SELECT DATE(create_time) as date, COUNT(*) as count FROM system_users WHERE create_time >= #{oneMonthAgo} GROUP BY date")
    List<UserDateCountVO> countNewUsersByRange(String oneMonthAgo);

    @Select("SELECT DATE(create_time) as date, COUNT(*) as count FROM backend_cx_car_policy WHERE create_time >= #{oneMonthAgo} and claim_status = 1 GROUP BY date")
    List<UserDateCountVO> countPolicyByRange(String string);
}