package cn.c2p.mes.module.backend.dal.mysql.adminuploadgroup;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.adminuploadgroup.AdminUploadGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo.*;

/**
 * 文件上传分组 Mapper
 *
 * @author QQ
 */
@Mapper
public interface AdminUploadGroupMapper extends BaseMapperX<AdminUploadGroupDO> {

    default PageResult<AdminUploadGroupDO> selectPage(AdminUploadGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AdminUploadGroupDO>()
                .eqIfPresent(AdminUploadGroupDO::getAid, reqVO.getAid())
                .eqIfPresent(AdminUploadGroupDO::getUid, reqVO.getUid())
                .likeIfPresent(AdminUploadGroupDO::getName, reqVO.getName())
                .betweenIfPresent(AdminUploadGroupDO::getCreatetime, reqVO.getCreatetime())
                .eqIfPresent(AdminUploadGroupDO::getSort, reqVO.getSort())
                .orderByDesc(AdminUploadGroupDO::getId));
    }

}