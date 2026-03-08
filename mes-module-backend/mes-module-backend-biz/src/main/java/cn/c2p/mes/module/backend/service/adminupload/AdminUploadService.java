package cn.c2p.mes.module.backend.service.adminupload;

import java.io.IOException;
import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.adminupload.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminupload.AdminUploadDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传 Service 接口
 *
 * @author QQ
 */
public interface AdminUploadService {

    /**
     * 创建文件上传
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createAdminUpload(@Valid AdminUploadSaveReqVO createReqVO);

    /**
     * 更新文件上传
     *
     * @param updateReqVO 更新信息
     */
    void updateAdminUpload(@Valid AdminUploadSaveReqVO updateReqVO);

    /**
     * 删除文件上传
     *
     * @param id 编号
     */
    void deleteAdminUpload(Integer id);

    /**
     * 获得文件上传
     *
     * @param id 编号
     * @return 文件上传
     */
    AdminUploadDO getAdminUpload(Integer id);

    /**
     * 获得文件上传分页
     *
     * @param pageReqVO 分页查询
     * @return 文件上传分页
     */
    PageResult<AdminUploadDO> getAdminUploadPage(AdminUploadPageReqVO pageReqVO);

    void updateBatchById(List<AdminUploadDO> collect);

    Map<String, Object> uploadFile(MultipartFile file, AdminUploadSaveReqVO reqVO) throws IOException;

    PageResult<AdminUploadDO> getBrowserPage(AdminUploadPageReqVO pageReqVO);

    void deleteFiles(List<Long> ids);
}