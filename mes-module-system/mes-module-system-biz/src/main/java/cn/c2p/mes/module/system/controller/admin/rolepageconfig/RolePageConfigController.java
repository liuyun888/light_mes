package cn.c2p.mes.module.system.controller.admin.rolepageconfig;

import org.apache.commons.lang3.StringUtils;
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

import cn.c2p.mes.module.system.controller.admin.rolepageconfig.vo.*;
import cn.c2p.mes.module.system.dal.dataobject.rolepageconfig.RolePageConfigDO;
import cn.c2p.mes.module.system.service.rolepageconfig.RolePageConfigService;

/**
 * @author liuyun
 */
@Tag(name = "管理后台 - 角色页面配置")
@RestController
@RequestMapping("/system/role-page-config")
@Validated
public class RolePageConfigController {

    @Resource
    private RolePageConfigService rolePageConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建角色页面配置")
    public CommonResult<Long> createRolePageConfig(@Valid @RequestBody RolePageConfigSaveReqVO createReqVO) {
        return success(rolePageConfigService.createRolePageConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新角色页面配置")
    public CommonResult<Boolean> updateRolePageConfig(@Valid @RequestBody RolePageConfigSaveReqVO updateReqVO) {
        rolePageConfigService.updateRolePageConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除角色页面配置")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> deleteRolePageConfig(@RequestParam("id") Long id) {
        rolePageConfigService.deleteRolePageConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得角色页面配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<RolePageConfigRespVO> getRolePageConfig(@RequestParam("id") Long id) {
        RolePageConfigDO rolePageConfig = rolePageConfigService.getRolePageConfig(id);
        return success(BeanUtils.toBean(rolePageConfig, RolePageConfigRespVO.class));
    }

    /**
     * 根据角色ID和页面路由获取配置
     * 这是前端页面渲染时调用的核心接口
     * 前端传入当前用户的角色ID和当前页面的路由,后端返回该角色在该页面的配置
     *
     * @param roleIds 角色IDs
     * @param pageRoute 页面路由
     * @return 角色页面配置
     */
    @GetMapping("/get-by-role-and-route")
    @Operation(summary = "根据角色和路由获取页面配置",
            description = "前端根据当前角色ID和页面路由获取该页面的展示配置,用于动态渲染列表字段和搜索条件")
    @Parameter(name = "roleId", description = "角色ID", required = true, example = "1")
    @Parameter(name = "pageRoute", description = "页面路由", required = true, example = "/system/user")
    public CommonResult<RolePageConfigRespVO> getByRoleAndRoute(
            @RequestParam("roleIds") @NotNull(message = "角色ID不能为空,逗号拼接的") String roleIds,
            @RequestParam("pageRoute") @NotBlank(message = "页面路由不能为空") String pageRoute) {

        String[] list = StringUtils.split(roleIds, ',');
        for(String roleIdStr:list){
            RolePageConfigDO config = rolePageConfigService.getByRoleIdAndPageRoute(Long.parseLong(roleIdStr), pageRoute);
            if(null != config){
                return success(BeanUtils.toBean(config, RolePageConfigRespVO.class));
            }
        }

        return success(null);
    }

    /**
     * 保存或更新角色页面配置
     * 如果该角色在该页面已有配置则更新,否则创建
     * 这是一个便捷接口,前端不需要判断是新增还是更新,直接调用即可
     *
     * @param saveReqVO 保存信息(不需要传ID)
     * @return 配置ID
     */
    @PostMapping("/save-or-update")
    @Operation(summary = "保存或更新角色页面配置",
            description = "智能保存接口:如果该角色在该页面已有配置则更新,否则创建新配置")
    public CommonResult<Long> saveOrUpdate(@Valid @RequestBody RolePageConfigSaveReqVO saveReqVO) {
        return success(rolePageConfigService.saveOrUpdate(saveReqVO));
    }

    @GetMapping("/page")
    @Operation(summary = "获得角色页面配置分页")
    public CommonResult<PageResult<RolePageConfigRespVO>> getRolePageConfigPage(@Valid RolePageConfigPageReqVO pageReqVO) {
        PageResult<RolePageConfigDO> pageResult = rolePageConfigService.getRolePageConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, RolePageConfigRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出角色页面配置 Excel")
    @ApiAccessLog(operateType = EXPORT)
    public void exportRolePageConfigExcel(@Valid RolePageConfigPageReqVO pageReqVO,
                                          HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RolePageConfigDO> list = rolePageConfigService.getRolePageConfigPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "角色页面配置.xls", "数据", RolePageConfigRespVO.class,
                BeanUtils.toBean(list, RolePageConfigRespVO.class));
    }

}