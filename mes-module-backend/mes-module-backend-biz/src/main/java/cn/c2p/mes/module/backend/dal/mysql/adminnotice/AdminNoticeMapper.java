package cn.c2p.mes.module.backend.dal.mysql.adminnotice;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.web.core.util.WebFrameworkUtils;
import cn.c2p.mes.module.backend.controller.admin.adminnotice.vo.AdminNoticePageReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.adminnotice.AdminNoticeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息通知 Mapper
 *
 * @author QQ
 */
@Mapper
public interface AdminNoticeMapper extends BaseMapperX<AdminNoticeDO> {

    default PageResult<AdminNoticeDO> selectPage(AdminNoticePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AdminNoticeDO>()
                .eqIfPresent(AdminNoticeDO::getAid, reqVO.getAid())
                .eqIfPresent(AdminNoticeDO::getBid, reqVO.getBid())
                .eqIfPresent(AdminNoticeDO::getUid, WebFrameworkUtils.getLoginUserId().intValue())
                .likeIfPresent(AdminNoticeDO::getTitle, reqVO.getTitle())
                .eqIfPresent(AdminNoticeDO::getContent, reqVO.getContent())
                .betweenIfPresent(AdminNoticeDO::getCreatetime, reqVO.getCreatetime())
                .eqIfPresent(AdminNoticeDO::getIsread, reqVO.getIsread())
                .betweenIfPresent(AdminNoticeDO::getReadtime, reqVO.getReadtime())
                .eqIfPresent(AdminNoticeDO::getType, reqVO.getType())
                .eqIfPresent(AdminNoticeDO::getOrgId, reqVO.getOrgId())
                .eqIfPresent(AdminNoticeDO::getCreateAdmin, reqVO.getCreateAdmin())
                .eqIfPresent(AdminNoticeDO::getPolicyNo, reqVO.getPolicyNo())
                .orderByDesc(AdminNoticeDO::getId));
    }

}