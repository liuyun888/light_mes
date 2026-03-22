package cn.c2p.mes.module.mes.controller.app.user;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.app.user.vo.AppMesUserProfileRespVO;
import cn.c2p.mes.module.mes.controller.app.user.vo.AppMesUserUpdatePasswordReqVO;
import cn.c2p.mes.module.system.api.user.AdminUserApi;
import cn.c2p.mes.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.USER_PASSWORD_NOT_MATCH;

@Tag(name = "用户 App - MES 个人信息")
@RestController
@RequestMapping("/mes/user")
@Validated
public class AppMesUserController {

    @Resource
    private AdminUserApi adminUserApi;

    @GetMapping("/profile")
    @Operation(summary = "个人信息")
    public CommonResult<AppMesUserProfileRespVO> profile() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        AdminUserRespDTO u = adminUserApi.getUser(userId);
        return success(BeanUtils.toBean(u, AppMesUserProfileRespVO.class));
    }

    @PutMapping("/update-password")
    @Operation(summary = "修改密码")
    public CommonResult<Boolean> updatePassword(@Valid @RequestBody AppMesUserUpdatePasswordReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        if (!reqVO.getNewPassword().equals(reqVO.getConfirmPassword())) {
            throw exception(USER_PASSWORD_NOT_MATCH);
        }
        adminUserApi.updateUserPasswordWithOld(userId, reqVO.getOldPassword(), reqVO.getNewPassword());
        return success(true);
    }
}
