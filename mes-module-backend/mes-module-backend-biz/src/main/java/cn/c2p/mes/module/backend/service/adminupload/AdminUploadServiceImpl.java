package cn.c2p.mes.module.backend.service.adminupload;

import cn.hutool.core.io.IoUtil;
import cn.c2p.mes.framework.common.exception.ServiceException;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.common.util.upload.FileUtil;
import cn.c2p.mes.module.backend.controller.admin.adminupload.vo.AdminUploadPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.adminupload.vo.AdminUploadSaveReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.adminupload.AdminUploadDO;
import cn.c2p.mes.module.backend.dal.mysql.adminupload.AdminUploadMapper;
import cn.c2p.mes.module.backend.service.adminuploadgroup.AdminUploadGroupService;
import cn.c2p.mes.module.infra.dal.dataobject.file.FileDO;
import cn.c2p.mes.module.infra.dal.mysql.file.FileMapper;
import cn.c2p.mes.module.infra.service.file.FileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.ADMIN_UPLOAD_NOT_EXISTS;

/**
 * 文件上传 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
@Slf4j
public class AdminUploadServiceImpl implements AdminUploadService {

    @Resource
    private FileService fileService;
    @Resource
    private FileMapper fileMapper;
    @Resource
    private AdminUploadMapper adminUploadMapper;

    @Resource
    private AdminFileService adminFileService;

    @Resource
    private AdminUploadGroupService adminUploadGroupService;

    @Override
    public Integer createAdminUpload(AdminUploadSaveReqVO createReqVO) {
        // 插入
        AdminUploadDO adminUpload = BeanUtils.toBean(createReqVO, AdminUploadDO.class);
        adminUploadMapper.insert(adminUpload);
        // 返回
        return adminUpload.getId();
    }

    @Override
    public void updateAdminUpload(AdminUploadSaveReqVO updateReqVO) {
        // 校验存在
        validateAdminUploadExists(updateReqVO.getId());
        // 更新
        AdminUploadDO updateObj = BeanUtils.toBean(updateReqVO, AdminUploadDO.class);
        adminUploadMapper.updateById(updateObj);
    }

    @Override
    public void deleteAdminUpload(Integer id) {
        // 校验存在
        validateAdminUploadExists(id);
        // 删除
        adminUploadMapper.deleteById(id);
    }

    private void validateAdminUploadExists(Integer id) {
        if (adminUploadMapper.selectById(id) == null) {
            throw exception(ADMIN_UPLOAD_NOT_EXISTS);
        }
    }

    @Override
    public AdminUploadDO getAdminUpload(Integer id) {
        return adminUploadMapper.selectById(id);
    }

    @Override
    public PageResult<AdminUploadDO> getAdminUploadPage(AdminUploadPageReqVO pageReqVO) {
        return adminUploadMapper.selectPage(pageReqVO);
    }


    @Override
    public void updateBatchById(List<AdminUploadDO> collect) {
        adminUploadMapper.updateBatch(collect);
    }

    @Override
    public Map<String, Object> uploadFile(MultipartFile file, AdminUploadSaveReqVO reqVO) throws IOException {
        // 检查分组是否存在
        if (reqVO.getGid() != null && reqVO.getGid() > 0) {
            adminUploadGroupService.validateGroupExists(reqVO.getGid());
        }

        // 上传文件并获取文件信息
//        Map<String, Object> fileInfo = adminFileService.upload(file);

        String url = fileService.createFile(file.getOriginalFilename(), "", IoUtil.readBytes(file.getInputStream()));

        // 保存文件记录
        AdminUploadDO uploadDO = new AdminUploadDO();
        uploadDO.setName(file.getOriginalFilename());
        uploadDO.setUrl(url);
        uploadDO.setType(FileUtil.getExtension(file.getOriginalFilename()));
        uploadDO.setSize(String.valueOf(file.getSize()));
        uploadDO.setGid(reqVO.getGid());
        uploadDO.setCreateTime(LocalDateTime.now());
        adminUploadMapper.insert(uploadDO);

        // 添加文件ID到返回信息
        Map<String, Object> fileInfo = new HashMap<>();
        fileInfo.put("name", file.getOriginalFilename());
        fileInfo.put("extension", FileUtil.getExtension(file.getOriginalFilename()));
        fileInfo.put("size", file.getSize());
        fileInfo.put("url", url);
        fileInfo.put("id", uploadDO.getId());
        return fileInfo;
    }

    /**
     * 校验文件类型
     */
    private void validateFileType(MultipartFile file) {
        String extension = FileUtil.getExtension(file.getOriginalFilename());
        if (!FileUtil.isAllowedExtension(extension)) {
            throw new ServiceException(500, "不支持的文件类型");
        }
    }

    @Override
    public PageResult<AdminUploadDO> getBrowserPage(AdminUploadPageReqVO pageReqVO) {
        // 构建查询条件
        LambdaQueryWrapper<AdminUploadDO> wrapper = Wrappers.<AdminUploadDO>lambdaQuery()
                .eq(pageReqVO.getGid() != null && pageReqVO.getGid() != 0,
                        AdminUploadDO::getGid, pageReqVO.getGid())
                .eq(pageReqVO.getGid() == null,
                        AdminUploadDO::getGid, 0)
                .like(StringUtils.hasText(pageReqVO.getName()),
                        AdminUploadDO::getName, pageReqVO.getName())
                .eq(AdminUploadDO::getDeleted, false);
        if (StringUtils.hasText(pageReqVO.getType()) && pageReqVO.getType().equals("image")) {
            wrapper.in(AdminUploadDO::getType, "jpg", "jpeg", "png", "gif", "bmp", "webp");
        }

        // 设置排序
        if (pageReqVO.getSortOrder() != null) {
            switch (pageReqVO.getSortOrder()) {
                case 1:
                    wrapper.orderByAsc(AdminUploadDO::getCreateTime);
                    break;
                case 3:
                    wrapper.orderByAsc(AdminUploadDO::getName);
                    break;
                case 4:
                    wrapper.orderByDesc(AdminUploadDO::getName);
                    break;
                default:
                    wrapper.orderByDesc(AdminUploadDO::getCreateTime);
            }
        }

        // 执行分页查询
        Page<AdminUploadDO> page = adminUploadMapper.selectPage(
                new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize()),
                wrapper);

        return new PageResult<>(page.getRecords(), page.getTotal());
    }

    @Override
    public void deleteFiles(List<Long> ids) {
        // 查询文件记录
        List<AdminUploadDO> adminUploadDOList = adminUploadMapper.selectBatchIds(ids);

        // 删除文件
        for (AdminUploadDO adminUploadDO : adminUploadDOList) {
            QueryWrapper<FileDO> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("url", adminUploadDO.getUrl());
            List<FileDO> fileDOList = fileMapper.selectList(queryWrapper);
            for (FileDO fileDO : fileDOList) {
                // 删除物理文件
                try {
                    fileService.deleteFile(fileDO.getId());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            // 更新数据库记录
            adminUploadMapper.deleteById(adminUploadDO);
        }
    }

}