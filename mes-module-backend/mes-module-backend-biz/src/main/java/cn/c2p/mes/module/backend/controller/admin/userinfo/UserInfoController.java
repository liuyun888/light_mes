package cn.c2p.mes.module.backend.controller.admin.userinfo;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.c2p.mes.framework.mybatis.core.type.EncryptTypeHandler;
import cn.c2p.mes.module.backend.controller.admin.userinfo.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.service.userinfo.UserInfoService;

@Tag(name = "管理后台 - 轻MES-人员信息")
@RestController
@RequestMapping("/backend/user-info")
@Validated
public class UserInfoController {

    @Resource
    private UserInfoService userInfoService;

    @PostMapping("/create")
    @Operation(summary = "创建轻MES-人员信息")
    @PreAuthorize("@ss.hasPermission('backend:user-info:create')")
    public CommonResult<Long> createUserInfo(@Valid @RequestBody UserInfoSaveReqVO createReqVO) {
        return success(userInfoService.createUserInfo(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新轻MES-人员信息")
    @PreAuthorize("@ss.hasPermission('backend:user-info:update')")
    public CommonResult<Boolean> updateUserInfo(@Valid @RequestBody UserInfoSaveReqVO updateReqVO) {
        userInfoService.updateUserInfo(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除轻MES-人员信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('backend:user-info:delete')")
    public CommonResult<Boolean> deleteUserInfo(@RequestParam("id") Long id) {
        userInfoService.deleteUserInfo(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得轻MES-人员信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:user-info:query')")
    public CommonResult<UserInfoRespVO> getUserInfo(@RequestParam("id") Long id) {
        UserInfoDO userInfo = userInfoService.getUserInfo(id);
        UserInfoRespVO vo = BeanUtils.toBean(userInfo, UserInfoRespVO.class);
        fillDecryptedSensitiveFields(vo);
        return success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "获得轻MES-人员信息分页")
    @PreAuthorize("@ss.hasPermission('backend:user-info:query')")
    public CommonResult<PageResult<UserInfoRespVO>> getUserInfoPage(@Valid UserInfoPageReqVO pageReqVO) {
        PageResult<UserInfoDO> pageResult = userInfoService.getUserInfoPage(pageReqVO);
        PageResult<UserInfoRespVO> result = BeanUtils.toBean(pageResult, UserInfoRespVO.class);
        result.getList().forEach(this::fillDecryptedSensitiveFields);
        return success(result);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出轻MES-人员信息 Excel")
    @PreAuthorize("@ss.hasPermission('backend:user-info:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUserInfoExcel(@Valid UserInfoPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<UserInfoDO> list = userInfoService.getUserInfoPage(pageReqVO).getList();
        List<UserInfoRespVO> voList = BeanUtils.toBean(list, UserInfoRespVO.class);
        voList.forEach(this::fillDecryptedSensitiveFields);
        ExcelUtils.write(response, "轻MES-人员信息.xls", "数据", UserInfoRespVO.class, voList);
    }

    /**
     * 将 VO 中库内加密的敏感字段解密为明文，便于列表/详情/导出展示。
     */
    private void fillDecryptedSensitiveFields(UserInfoRespVO vo) {
        if (vo == null) {
            return;
        }
        if (vo.getMobile() != null) {
            vo.setMobile(EncryptTypeHandler.decryptValue(vo.getMobile()));
        }
        if (vo.getRealName() != null) {
            vo.setRealName(EncryptTypeHandler.decryptValue(vo.getRealName()));
        }
        if (vo.getIdCardNumber() != null) {
            vo.setIdCardNumber(EncryptTypeHandler.decryptValue(vo.getIdCardNumber()));
        }
        if (vo.getBankCardNo() != null) {
            vo.setBankCardNo(EncryptTypeHandler.decryptValue(vo.getBankCardNo()));
        }
    }

}