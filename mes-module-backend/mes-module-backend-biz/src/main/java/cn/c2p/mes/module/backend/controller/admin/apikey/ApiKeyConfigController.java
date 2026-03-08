package cn.c2p.mes.module.backend.controller.admin.apikey;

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

import cn.c2p.mes.module.backend.controller.admin.apikey.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.apikey.ApiKeyConfigDO;
import cn.c2p.mes.module.backend.service.apikey.ApiKeyConfigService;

/**
 * API密钥配置管理控制器
 *
 * 重构后的控制器更加专注和简洁：
 * - 核心功能：一站式创建API密钥
 * - 管理功能：查询、重置、启用/禁用
 * - 维护功能：更新、删除、导出
 */
@Tag(name = "管理后台 - API密钥配置")
@RestController
@RequestMapping("/backend/api-key-config")
@Validated
public class ApiKeyConfigController {

    @Resource
    private ApiKeyConfigService apiKeyConfigService;

    // === 核心功能：一站式创建 ===

    @PostMapping("/create-onestop")
    @Operation(summary = "一站式创建API密钥",
            description = "提供客户基本信息，系统自动生成完整的API密钥配置，无需审核，即创建即可用")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:create')")
    @ApiAccessLog(operateType = CREATE)
    public CommonResult<ApiKeyCreateRespVO> createApiKeyOneStop(@Valid @RequestBody ApiKeyCreateReqVO createReqVO) {

        // 这是最重要的接口，实现一站式密钥创建
        // 客户只需要提供业务信息，技术细节全部自动生成
        ApiKeyCreateRespVO result = apiKeyConfigService.createApiKeyOneStop(createReqVO);

        return success(result);
    }

    // === 管理功能 ===

    @PostMapping("/reset/{id}")
    @Operation(summary = "重置API密钥",
            description = "重新生成指定配置的API密钥和密文，旧密钥立即失效")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:reset')")
    @ApiAccessLog(operateType = UPDATE)
    public CommonResult<ApiKeyCreateRespVO> resetApiKey(@PathVariable("id") Long id) {

        ApiKeyCreateRespVO result = apiKeyConfigService.resetApiKey(id);
        return success(result);
    }

    @PostMapping("/enable/{id}")
    @Operation(summary = "启用API密钥", description = "激活指定的API密钥配置")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:update')")
    @ApiAccessLog(operateType = UPDATE)
    public CommonResult<Boolean> enableApiKey(@PathVariable("id") Long id) {

        apiKeyConfigService.updateApiKeyStatus(id, 1);
        return success(true);
    }

    @PostMapping("/disable/{id}")
    @Operation(summary = "禁用API密钥", description = "停用指定的API密钥配置，停用后无法进行API调用")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:update')")
    @ApiAccessLog(operateType = UPDATE)
    public CommonResult<Boolean> disableApiKey(@PathVariable("id") Long id) {

        apiKeyConfigService.updateApiKeyStatus(id, 0);
        return success(true);
    }

    // === 查询功能 ===

    @GetMapping("/get")
    @Operation(summary = "获取API密钥配置详情", description = "根据ID查询API密钥配置的详细信息")
    @Parameter(name = "id", description = "配置ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:query')")
    public CommonResult<ApiKeyConfigRespVO> getApiKeyConfig(@RequestParam("id") Long id) {

        ApiKeyConfigDO apiKeyConfig = apiKeyConfigService.getApiKeyConfig(id);
        return success(BeanUtils.toBean(apiKeyConfig, ApiKeyConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询API密钥配置", description = "分页获取API密钥配置列表，支持条件筛选")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:query')")
    public CommonResult<PageResult<ApiKeyConfigRespVO>> getApiKeyConfigPage(@Valid ApiKeyConfigPageReqVO pageReqVO) {

        PageResult<ApiKeyConfigDO> pageResult = apiKeyConfigService.getApiKeyConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ApiKeyConfigRespVO.class));
    }

    // === 维护功能（保留用于特殊需求） ===

    @PostMapping("/create")
    @Operation(summary = "手动创建API密钥配置", description = "管理员手动创建，需要手动指定所有参数")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:create')")
    @ApiAccessLog(operateType = CREATE)
    public CommonResult<Long> createApiKeyConfig(@Valid @RequestBody ApiKeyConfigSaveReqVO createReqVO) {

        // 保留原有的手动创建功能，用于特殊情况
        return success(apiKeyConfigService.createApiKeyConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新API密钥配置", description = "更新API密钥配置信息（不包含密钥本身）")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:update')")
    @ApiAccessLog(operateType = UPDATE)
    public CommonResult<Boolean> updateApiKeyConfig(@Valid @RequestBody ApiKeyConfigSaveReqVO updateReqVO) {

        apiKeyConfigService.updateApiKeyConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除API密钥配置", description = "永久删除API密钥配置，请谨慎操作")
    @Parameter(name = "id", description = "配置ID", required = true)
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:delete')")
    @ApiAccessLog(operateType = DELETE)
    public CommonResult<Boolean> deleteApiKeyConfig(@RequestParam("id") Long id) {

        apiKeyConfigService.deleteApiKeyConfig(id);
        return success(true);
    }

    // === 工具功能 ===

    @GetMapping("/check-client-id")
    @Operation(summary = "检查客户ID是否可用", description = "验证指定的客户ID是否已被使用")
    @Parameter(name = "clientId", description = "要检查的客户ID", required = true)
    public CommonResult<Boolean> checkClientIdUnique(@RequestParam("clientId") String clientId) {

        boolean isUnique = apiKeyConfigService.isClientIdUnique(clientId);
        return success(isUnique);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出API密钥配置Excel", description = "导出API密钥配置列表到Excel文件")
    @PreAuthorize("@ss.hasPermission('backend:api-key-config:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportApiKeyConfigExcel(@Valid ApiKeyConfigPageReqVO pageReqVO,
                                        HttpServletResponse response) throws IOException {

        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ApiKeyConfigDO> list = apiKeyConfigService.getApiKeyConfigPage(pageReqVO).getList();

        ExcelUtils.write(response, "API密钥配置.xls", "数据", ApiKeyConfigRespVO.class,
                BeanUtils.toBean(list, ApiKeyConfigRespVO.class));
    }
}