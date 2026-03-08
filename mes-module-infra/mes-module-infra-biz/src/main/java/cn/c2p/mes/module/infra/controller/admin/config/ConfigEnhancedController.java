package cn.c2p.mes.module.infra.controller.admin.config;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigAuditLogDO;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigDO;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigVersionDO;
import cn.c2p.mes.module.infra.service.config.ConfigEnhancedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

/**
 * 参数配置增强功能 Controller
 *
 * @author lyk
 */
@Tag(name = "管理后台 - 参数配置增强功能")
@RestController
@RequestMapping("/infra/config/enhanced")
@Validated
public class ConfigEnhancedController {

    @Resource
    private ConfigEnhancedService configEnhancedService;

    @PostMapping("/rollback")
    @Operation(summary = "回滚配置到指定版本")
    public CommonResult<Boolean> rollbackConfig(
            @RequestParam("configId") Long configId,
            @RequestParam("version") String version,
            HttpServletRequest request) {
        Long operatorId = getCurrentUserId();
        String operatorName = getCurrentUserName();
        String operatorIp = getClientIp(request);
        configEnhancedService.rollbackConfig(configId, version, operatorId, operatorName, operatorIp);
        return success(true);
    }

    @GetMapping("/versions")
    @Operation(summary = "获取配置的版本列表")
    @Parameter(name = "configId", description = "配置ID", required = true)
    public CommonResult<List<ConfigVersionDO>> getConfigVersions(@RequestParam("configId") Long configId) {
        return success(configEnhancedService.getConfigVersions(configId));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "获取配置的审计日志")
    public CommonResult<PageResult<ConfigAuditLogDO>> getConfigAuditLogs(
            @RequestParam(value = "configId", required = false) Long configId,
            @RequestParam(value = "operationType", required = false) String operationType,
            @RequestParam(value = "startTime", required = false) LocalDateTime startTime,
            @RequestParam(value = "endTime", required = false) LocalDateTime endTime,
            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return success(configEnhancedService.getConfigAuditLogs(configId, operationType, 
                startTime, endTime, pageNo, pageSize));
    }

    @PostMapping("/hot-reload")
    @Operation(summary = "热更新配置")
    public CommonResult<Boolean> hotReloadConfig(
            @RequestParam("configKey") String configKey,
            @RequestParam("configValue") String configValue) {
        configEnhancedService.hotReloadConfig(configKey, configValue);
        return success(true);
    }

    @GetMapping("/by-group")
    @Operation(summary = "根据分组获取配置列表")
    @Parameter(name = "groupCode", description = "分组代码", required = true)
    public CommonResult<List<ConfigDO>> getConfigsByGroup(@RequestParam("groupCode") String groupCode) {
        return success(configEnhancedService.getConfigsByGroup(groupCode));
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        // TODO: 从SecurityContext获取
        return 1L;
    }

    /**
     * 获取当前用户名
     */
    private String getCurrentUserName() {
        // TODO: 从SecurityContext获取
        return "admin";
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

}
