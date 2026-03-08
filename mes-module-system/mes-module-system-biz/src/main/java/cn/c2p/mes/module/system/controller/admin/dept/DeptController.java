package cn.c2p.mes.module.system.controller.admin.dept;

import cn.hutool.core.collection.CollUtil;
import cn.c2p.mes.framework.common.enums.CommonStatusEnum;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.system.controller.admin.dept.vo.dept.*;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import cn.c2p.mes.module.system.service.dept.DeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 部门")
@RestController
@RequestMapping("/system/dept")
@Validated
public class DeptController {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private DeptService deptService;

    @PostMapping("create")
    @Operation(summary = "创建机构")
    // @PreAuthorize("@ss.hasPermission('system:dept:create')")
    public CommonResult<Long> createDept(@Valid @RequestBody DeptSaveReqVO createReqVO) {
        Long deptId = deptService.createDept(createReqVO);
        return success(deptId);
    }

    @PutMapping("update")
    @Operation(summary = "更新部门")
    // @PreAuthorize("@ss.hasPermission('system:dept:update')")
    public CommonResult<Boolean> updateDept(@Valid @RequestBody DeptSaveReqVO updateReqVO) {
        deptService.updateDept(updateReqVO);
        return success(true);
    }

    @DeleteMapping("delete")
    @Operation(summary = "删除部门")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('system:dept:delete')")
    public CommonResult<Boolean> deleteDept(@RequestParam("id") Long id) {
        deptService.deleteDept(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获取部门列表")
//    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<List<DeptRespVO>> getDeptList(DeptListReqVO reqVO) {
        List<DeptDO> list = deptService.getDeptList(reqVO);
        return success(BeanUtils.toBean(list, DeptRespVO.class));
    }

    @GetMapping(value = {"/list-all-simple", "/simple-list"})
    @Operation(summary = "获取部门精简信息列表", description = "只包含被开启的部门，主要用于前端的下拉选项")
    public CommonResult<List<DeptSimpleRespVO>> getSimpleDeptList() {
        List<DeptDO> list = deptService.getDeptList(
                new DeptListReqVO().setStatus(CommonStatusEnum.ENABLE.getStatus()));
        return success(BeanUtils.toBean(list, DeptSimpleRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得部门信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
//    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<DeptRespVO> getDept(@RequestParam("id") Long id) {
        DeptDO dept = deptService.getDept(id);
        return success(BeanUtils.toBean(dept, DeptRespVO.class));
    }

    @GetMapping("/getDeptCode")
    @Operation(summary = "获得部门编号")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
//    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<String> getDeptCode() {
        return success(deptService.getDeptCode());
    }

    //------------------------部门相关接口开始-------------------------------
    @PostMapping("/createDept")
    @Operation(summary = "创建部门")
    public CommonResult<Boolean> createDeptSon(@Validated @RequestBody DeptSonSaveReqVO createReqVO) {
        deptService.createDeptSon(createReqVO);
        return success(true);
    }

    @PostMapping("/updateDept")
    @Operation(summary = "更新部门")
    public CommonResult<Boolean> updateDeptSon(@Validated @RequestBody DeptSonSaveReqVO updateReqVO) {
        deptService.updateDeptSon(updateReqVO);
        return success(true);
    }


    //------------------------部门相关接口结束-------------------------------

    @PostMapping("/generate-secret")
    @Operation(summary = "生成部门应用密钥")
    @Parameter(name = "id", description = "部门ID", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('system:dept:update')")
    public CommonResult<String> generateAppSecret(@RequestParam("id") Long id) {
        String appSecret = deptService.generateAppSecret(id);
        return success(appSecret);
    }

    @GetMapping("/get-user")
    @Operation(summary = "获得登录用户部门信息")
//    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<DeptRespVO> getUserDept() {
        DeptDO dept = deptService.getUserDept();
        return success(BeanUtils.toBean(dept, DeptRespVO.class));
    }


    @GetMapping("/get-month-limit")
    @Operation(summary = "获得部门月度限制")
//    @PreAuthorize("@ss.hasPermission('system:dept:adjustlimit')")
    public CommonResult<String> getMonthLimit() {
        return success(String.valueOf(stringRedisTemplate.opsForHash().get("org_monthly_limit_amount", "0")));
    }

    @GetMapping("/set-month-limit")
    @Operation(summary = "设置部门月度限制")
//    @PreAuthorize("@ss.hasPermission('system:dept:adjustlimit')")
    public CommonResult<Boolean> setMonthLimit(@RequestParam("amount") String amount) {
        // 设置 org_monthly_limit_status 的值
        stringRedisTemplate.opsForHash().put("org_monthly_limit_status", "0", "1");

        // 设置 org_monthly_limit_amount 的值
        stringRedisTemplate.opsForHash().put("org_monthly_limit_amount", "0", amount);
        return success(true);
    }

    @GetMapping("/drop-list")
    @Operation(summary = "当前登录人部门列表")
//    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<List<DeptSimpleRespVO>> getCurrentDeptList() {
        List<DeptDO> list = deptService.getCurrentDeptList();
        List<DeptSimpleRespVO> voList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            for (DeptDO deptDO : list) {
                DeptSimpleRespVO deptSimpleRespVO = new DeptSimpleRespVO();
                BeanUtils.copyProperties(deptDO, deptSimpleRespVO);
                deptSimpleRespVO.setName(deptDO.getOrgShortname());
                voList.add(deptSimpleRespVO);
            }
        }
        return success(voList);
    }

    @GetMapping("/drop-list-level")
    @Operation(summary = "当前登录人部门列表余额信息")
    public CommonResult<List<DeptLevelRespVO>> getCurrentDeptLevelList() {
        List<DeptDO> list = deptService.getCurrentDeptLevelList();
        return success(BeanUtils.toBean(list, DeptLevelRespVO.class));
    }

    @Operation(summary = "三级机构还款给二级机构")
    @PostMapping("/repaymentToSecondOrganization")
    public String repaymentToSecondOrganization(@RequestParam("id") Long id) {
        return deptService.repaymentToSecondOrganization(id);
    }

    @PutMapping("/update-status")
    @Operation(summary = "修改机构状态")
    @Parameter(name = "id", description = "机构编号", required = true, example = "1024")
    @Parameter(name = "status", description = "机构状态", required = true, example = "1")
    // @PreAuthorize("@ss.hasPermission('system:dept:update')")
    public CommonResult<Boolean> updateDeptStatus(@RequestParam("id") Long id,
                                                  @RequestParam("status") Integer status) {
        deptService.updateDeptStatus(id, status);
        return success(true);
    }


    @GetMapping("/new-get-month-limit")
    @Operation(summary = "获得部门月度限制-新")
    public CommonResult<DeptLimitVO> getMonthLimit(@RequestParam("id") Long id) {
        return success(deptService.getMonthLimit(id));
    }

    @PostMapping("/new-set-month-limit")
    @Operation(summary = "设置部门月度限制-新")
    public CommonResult<Boolean> updateMonthLimit(@Validated @RequestBody DeptLimitVO deptLimitVO) {
        deptService.updateMonthLimit(deptLimitVO);
        return success(true);
    }

    @GetMapping("/get-dept-name")
    @Operation(summary = "获得部门简称by域名")
    @PermitAll
    public CommonResult<DeptNameVO> getDeptName(@RequestParam("url") String url) {
        return success(deptService.getDeptName(url));
    }
}
