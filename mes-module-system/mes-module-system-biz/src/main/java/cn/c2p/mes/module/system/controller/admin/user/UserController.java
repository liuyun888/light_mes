package cn.c2p.mes.module.system.controller.admin.user;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum;
import cn.c2p.mes.framework.common.enums.CommonStatusEnum;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.excel.core.util.ExcelUtils;
import cn.c2p.mes.module.system.controller.admin.user.vo.UserPersonalInfoRespVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.user.DeptSalesmanRespVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.user.*;
import cn.c2p.mes.module.system.convert.user.UserConvert;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import cn.c2p.mes.module.system.enums.common.SexEnum;
import cn.c2p.mes.module.system.service.dept.DeptService;
import cn.c2p.mes.module.system.service.permission.PermissionService;
import cn.c2p.mes.module.system.service.user.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.common.util.collection.CollectionUtils.convertList;

@Tag(name = "管理后台 - 用户")
@RestController
@RequestMapping("/system/user")
@Validated
public class UserController {

    @Resource
    private AdminUserService userService;
    @Resource
    private DeptService deptService;
    @Resource
    private PermissionService permissionService;

    @PostMapping("/create")
    @Operation(summary = "新增用户")
    // @PreAuthorize("@ss.hasPermission('system:user:create')")
    public CommonResult<Long> createUser(@Valid @RequestBody UserSaveReqVO reqVO) {
        Long id = userService.createUser(reqVO);
        return success(id);
    }

    @PutMapping("update")
    @Operation(summary = "修改用户")
    // @PreAuthorize("@ss.hasPermission('system:user:update')")
    public CommonResult<Boolean> updateUser(@Valid @RequestBody UserSaveReqVO reqVO) {
        userService.updateUser(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('system:user:delete')")
    public CommonResult<Boolean> deleteUser(@RequestParam("id") Long id) {
        userService.deleteUser(id);
        return success(true);
    }


    @DeleteMapping("/delete/batch")
    @Operation(summary = "批量删除删除用户")
    // @PreAuthorize("@ss.hasPermission('backend:cx-pay-channel:delete')")
    public CommonResult<Boolean> deleteCxPayChannel(@RequestBody UserBatchReqVO reqVO) {

        userService.deleteUserBatch(reqVO.getIds());

        return success(true);
    }

    @PutMapping("/update-password")
    @Operation(summary = "重置用户密码")
    // @PreAuthorize("@ss.hasPermission('system:user:update-password')")
    public CommonResult<Boolean> updateUserPassword(@Valid @RequestBody UserUpdatePasswordReqVO reqVO) {
        userService.updateUserPassword(reqVO.getId(), reqVO.getPassword());
        return success(true);
    }

    @PutMapping("/update-current-password")
    @Operation(summary = "修改当前用户密码")
    // @PreAuthorize("@ss.hasPermission('system:user:update-password')")
    public CommonResult<Boolean> updateCurrentUserPassword(@Valid @RequestBody UserCurrentUpdatePasswordReqVO reqVO) {
        userService.updateCurrentUserPassword(reqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "修改用户状态")
    // @PreAuthorize("@ss.hasPermission('system:user:update')")
    public CommonResult<Boolean> updateUserStatus(@Valid @RequestBody UserUpdateStatusReqVO reqVO) {
        userService.updateUserStatus(reqVO.getId(), reqVO.getStatus());
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户分页列表")
    // @PreAuthorize("@ss.hasPermission('system:user:list')")
    public CommonResult<PageResult<UserRespVO>> getUserPage(@Valid UserPageReqVO pageReqVO) {
        // 获得用户分页列表
//        PageResult<AdminUserDO> pageResult = userService.getUserPage(pageReqVO);
//        if (CollUtil.isEmpty(pageResult.getList())) {
//            return success(new PageResult<>(pageResult.getTotal()));
//        }
//        // 拼接数据
//        Map<Long, DeptDO> deptMap = deptService.getDeptMap(
//                convertList(pageResult.getList(), AdminUserDO::getDeptId));
//
//        Map<Long, List<RoleDO>> roleMap = permissionService.getRoleMap(
//                convertList(pageResult.getList(), AdminUserDO::getId));
//        List<UserRespVO> userRespVOList = UserConvert.INSTANCE.convertList(pageResult.getList(), deptMap);
//
//        return success(new PageResult<>(UserConvert.INSTANCE.convertRoleList(userRespVOList, roleMap),
//                pageResult.getTotal()));
//

        return userService.getUserPageVo(pageReqVO);
    }

    @GetMapping({"/list-all-simple", "/simple-list"})
    @Operation(summary = "获取用户精简信息列表", description = "只包含被开启的用户，主要用于前端的下拉选项")
    public CommonResult<List<UserSimpleRespVO>> getSimpleUserList() {
        List<AdminUserDO> list = userService.getUserListByStatus(CommonStatusEnum.ENABLE.getStatus());
        // 拼接数据
        Map<Long, DeptDO> deptMap = deptService.getDeptMap(
                convertList(list, AdminUserDO::getDeptId));

        return success(UserConvert.INSTANCE.convertSimpleList(list, deptMap));
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
//    @PreAuthorize("@ss.hasPermission('system:user:query')")
    public CommonResult<UserRespVO> getUser(@RequestParam("id") Long id) {
        AdminUserDO user = userService.getUser(id);
        if (user == null) {
            return success(null);
        }
        // 拼接数据
        DeptDO dept = deptService.getDept(user.getDeptId());
        UserRespVO userRespVO = UserConvert.INSTANCE.convert(user, dept);

        // 1.2 获得角色列表
        Set<Long> roleIds = permissionService.getUserRoleIdListByUserId(user.getId());
        userRespVO.setRoleIds(roleIds);
        return success(userRespVO);
    }

    @GetMapping("/export")
    @Operation(summary = "导出用户")
    // @PreAuthorize("@ss.hasPermission('system:user:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUserList(@Validated UserPageReqVO exportReqVO,
                               HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AdminUserDO> list = userService.getUserPage(exportReqVO).getList();
        // 输出 Excel
        Map<Long, DeptDO> deptMap = deptService.getDeptMap(
                convertList(list, AdminUserDO::getDeptId));
        ExcelUtils.write(response, "用户数据.xls", "数据", UserRespVO.class,
                UserConvert.INSTANCE.convertList(list, deptMap));
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得导入用户模板")
    public void importTemplate(HttpServletResponse response) throws IOException {
        // 手动创建导出 demo
        List<UserImportExcelVO> list = Arrays.asList(
                UserImportExcelVO.builder().username("yunai").deptId(1L).email("yunai@iocoder.cn").mobile("15601691300")
                        .nickname("青民").status(CommonStatusEnum.ENABLE.getStatus()).sex(SexEnum.MALE.getSex()).build(),
                UserImportExcelVO.builder().username("yuanma").deptId(2L).email("yuanma@iocoder.cn").mobile("15601701300")
                        .nickname("源码").status(CommonStatusEnum.DISABLE.getStatus()).sex(SexEnum.FEMALE.getSex()).build()
        );
        // 输出
        ExcelUtils.write(response, "用户导入模板.xls", "用户列表", UserImportExcelVO.class, list);
    }

    @PostMapping("/import")
    @Operation(summary = "导入用户")
    @Parameters({
            @Parameter(name = "file", description = "Excel 文件", required = true),
            @Parameter(name = "updateSupport", description = "是否支持更新，默认为 false", example = "true")
    })
    // @PreAuthorize("@ss.hasPermission('system:user:import')")
    public CommonResult<UserImportRespVO> importExcel(@RequestParam("file") MultipartFile file,
                                                      @RequestParam(value = "updateSupport", required = false, defaultValue = "false") Boolean updateSupport) throws Exception {
        List<UserImportExcelVO> list = ExcelUtils.read(file, UserImportExcelVO.class);
        return success(userService.importUserList(list, updateSupport));
    }

    @PostMapping(value = "/relatedRoles")
    @Operation(summary = "关联角色")
    public CommonResult<Boolean> relatedRoles(@RequestBody @Valid UserRelatedRoleReqVO reqVO) {
        userService.relatedRoles(reqVO);
        return success(true);
    }

    @GetMapping(value = "/userSelect")
    @Operation(summary = "用户下拉框")
    public CommonResult<PageResult<UserSelectRespVO>> userSelect(UserSelectReqVO userSelectReqVO) {
        PageResult<UserSelectRespVO> pageResult = userService.userSelect(userSelectReqVO);
        return success(pageResult);
    }

    @GetMapping("/getSalesman")
    @Operation(summary = "获得部门业务员")
    public CommonResult<PageResult<DeptSalesmanRespVO>> getSalesman(@RequestParam("pageSize") Integer pageSize, @RequestParam("pageNo") Integer pageNo, @RequestParam("id") Long id) {
        return success(userService.getSalesman(pageSize, pageNo, id));
    }

    @DeleteMapping(value = "/removeSalesman")
    @Operation(summary = "移除部门业务员")
    public CommonResult<Boolean> removeSalesman(@RequestParam("id") Long id) {
        userService.removeSalesman(id);
        return success(true);
    }

    @PostMapping(value = "/addSalesman")
    @Operation(summary = "添加部门业务员")
    public CommonResult<Boolean> addSalesman(@RequestBody UserBatchReqVO reqVO) {
        userService.addSalesman(reqVO);
        return success(true);
    }

    @PostMapping(value = "/updateSalesman")
    @Operation(summary = "更新部门业务员")
    public CommonResult<Boolean> updateSalesman(@RequestBody UserBatchReqVO reqVO) {
        userService.updateSalesman(reqVO);
        return success(true);
    }

    @GetMapping("/get-personal-info")
    @Operation(summary = "获取个人信息")
    @ApiAccessLog(operateType = OperateTypeEnum.GET)
    public CommonResult<UserPersonalInfoRespVO> getPersonalInfo() {
        return success(userService.getPersonalInfo());
    }
}
