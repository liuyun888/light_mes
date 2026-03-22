package cn.c2p.mes.module.backend.common.interceptor;

import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.dal.dataobject.userext.UserExtDO;
import cn.c2p.mes.module.mes.dal.mysql.userext.UserExtMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.USER_VIRTUAL_NOT_LOGIN;

/**
 * 小程序 MES 接口：虚拟用户禁止访问
 */
@Component
public class MesAppVirtualUserInterceptor implements HandlerInterceptor {

    @Resource
    private UserExtMapper userExtMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        if (uri == null || !uri.contains("/app-api/mes/")) {
            return true;
        }
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return true;
        }
        UserExtDO ext = userExtMapper.selectByUserId(userId);
        if (ext != null && Boolean.TRUE.equals(ext.getIsVirtual())) {
            throw exception(USER_VIRTUAL_NOT_LOGIN);
        }
        return true;
    }
}
