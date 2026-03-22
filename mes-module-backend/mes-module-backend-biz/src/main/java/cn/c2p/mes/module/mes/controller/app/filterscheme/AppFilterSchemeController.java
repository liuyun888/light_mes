package cn.c2p.mes.module.mes.controller.app.filterscheme;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.filterscheme.vo.FilterSchemeRespVO;
import cn.c2p.mes.module.mes.dal.dataobject.filterscheme.FilterSchemeDO;
import cn.c2p.mes.module.mes.dal.mysql.filterscheme.FilterSchemeMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 筛选方案")
@RestController
@RequestMapping("/mes/filter-scheme")
@Validated
public class AppFilterSchemeController {

    @Resource
    private FilterSchemeMapper filterSchemeMapper;

    @GetMapping("/my-schemes")
    @Operation(summary = "适用于当前登录用户的筛选方案")
    public CommonResult<List<FilterSchemeRespVO>> mySchemes() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        List<FilterSchemeDO> list = filterSchemeMapper.selectApplicableForUser(userId);
        return success(BeanUtils.toBean(list, FilterSchemeRespVO.class));
    }
}
