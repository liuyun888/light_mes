package cn.c2p.mes.module.backend.common.aspect;

import cn.c2p.mes.module.backend.common.annotation.IpWhitelistCheck;
import cn.c2p.mes.module.backend.dal.dataobject.whitelist.WhitelistDO;
import cn.c2p.mes.module.backend.dal.mysql.whitelist.WhitelistMapper;
import cn.c2p.mes.module.backend.service.whitelist.WhitelistService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.ADMIN_ERROR;

/**
 * @author A
 */
@Aspect
@Component
public class IpWhitelistAspect {

    @Resource
    private WhitelistMapper whitelistMapper;
    @Resource
    private WhitelistService whitelistService;

    @Resource
    private HttpServletRequest request;

    @Before("@annotation(ipWhitelistCheck)")
    public void checkIp(JoinPoint joinPoint, IpWhitelistCheck ipWhitelistCheck) {
        String secretKey = whitelistService.generateSecretKey(getClientIp(request));

        // 根据实际情况调整查询条件
        List<WhitelistDO> whitelist = whitelistMapper.selectList(new QueryWrapper<>());

        boolean isAllowed = whitelist.stream()
                .anyMatch(entry -> entry.getSecretKey().equals(secretKey));

        if (!isAllowed) {
            throw exception(ADMIN_ERROR);
        }

    }

    /**
     * 获取客户端 IP 地址
     */
    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }


}

