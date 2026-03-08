package cn.c2p.mes.module.backend.dal.mysql.adminupload;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.backend.controller.admin.adminupload.vo.AdminUploadPageReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.adminupload.AdminUploadDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件上传 Mapper
 *
 * @author QQ
 */
@Mapper
public interface AdminUploadMapper extends BaseMapperX<AdminUploadDO> {

    default PageResult<AdminUploadDO> selectPage(AdminUploadPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AdminUploadDO>()
                .eqIfPresent(AdminUploadDO::getAid, reqVO.getAid())
                .eqIfPresent(AdminUploadDO::getUid, reqVO.getUid())
                .likeIfPresent(AdminUploadDO::getName, reqVO.getName())
                .eqIfPresent(AdminUploadDO::getDir, reqVO.getDir())
                .eqIfPresent(AdminUploadDO::getUrl, reqVO.getUrl())
                .eqIfPresent(AdminUploadDO::getType, reqVO.getType())
                .eqIfPresent(AdminUploadDO::getSize, reqVO.getSize())
                .eqIfPresent(AdminUploadDO::getBsize, reqVO.getBsize())
                .eqIfPresent(AdminUploadDO::getWidth, reqVO.getWidth())
                .eqIfPresent(AdminUploadDO::getHeight, reqVO.getHeight())
                .betweenIfPresent(AdminUploadDO::getCreatetime, reqVO.getCreatetime())
                .eqIfPresent(AdminUploadDO::getPlatform, reqVO.getPlatform())
                .eqIfPresent(AdminUploadDO::getIsdel, reqVO.getIsdel())
                .eqIfPresent(AdminUploadDO::getGid, reqVO.getGid())
                .orderByDesc(AdminUploadDO::getId));
    }

}