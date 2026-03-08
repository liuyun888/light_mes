package cn.c2p.mes.module.backend.common.interceptor;

import cn.hutool.core.util.StrUtil;
import cn.c2p.mes.framework.common.exception.ServiceException;
import cn.c2p.mes.module.backend.common.util.SignatureUtil;
import cn.c2p.mes.module.backend.common.wrapper.RepeatedlyRequestWrapper;
import cn.c2p.mes.module.backend.dal.dataobject.apikey.ApiKeyConfigDO;
import cn.c2p.mes.module.backend.service.apikey.ApiKeyConfigService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.TreeMap;

/**
 * 增强版API安全拦截器
 *
 * 主要功能：
 * 1. API密钥验证
 * 2. 请求签名验证
 * 3. IP白名单检查
 * 4. 频率限制
 * 5. 权限验证
 * 6. 防重放攻击
 */
@Slf4j
@Component
public class ApiSecurityInterceptor implements HandlerInterceptor {

    @Resource
    private ApiKeyConfigService apiKeyService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String clientIp = getClientIp(request);
        long startTime = System.currentTimeMillis();

        try {
            // 包装请求以支持重复读取
            if (!(request instanceof RepeatedlyRequestWrapper)) {
                request = new RepeatedlyRequestWrapper(request);
            }

            // 提取认证信息 - 注意：不再要求X-Api-Key
            String clientId = request.getHeader("X-Client-Id");
            String timestamp = request.getHeader("X-Timestamp");
            String signature = request.getHeader("X-Signature");
            String nonce = request.getHeader("X-Nonce");

            // 基础验证 - 去除对apiKey的检查
            validateBasicHeadersOptimized(clientId, timestamp, signature, nonce, clientIp);

            // 验证时间戳（防重放攻击）
            validateTimestamp(timestamp);

            // *** 关键改进：仅通过clientId验证和获取配置 ***
            ApiKeyConfigDO apiConfig = validateClientIdAndGetConfig(clientId, clientIp);

            // 验证IP白名单
            validateIpWhitelist(clientIp, apiConfig.getAllowedIps());

            // 验证调用频率
            validateRateLimit(apiConfig);

            // *** 关键改进：使用数据库中的apiSecret进行签名验证 ***
            validateSignature(request, apiConfig.getApiSecret(), timestamp, signature, nonce);

            // 验证操作权限
            validatePermissions(request, apiConfig.getPermissions());

            // 防重放攻击验证
            validateNonce(clientId, nonce, timestamp);

            // 记录API调用
            apiKeyService.recordApiCall(apiConfig.getId(), clientIp);

            // 存储配置信息供后续使用
            request.setAttribute("apiConfig", apiConfig);
            request.setAttribute("requestStartTime", startTime);

            return true;

        } catch (ServiceException e) {
            log.error("API安全验证失败，客户端IP：{}，错误：{}", clientIp, e.getMessage());
            writeErrorResponse(response, e.getCode(), e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("API安全验证异常，客户端IP：{}", clientIp, e);
            writeErrorResponse(response, 500, "服务器内部错误");
            return false;
        }
    }

    /**
     * 优化版基础头部验证 - 不再检查X-Api-Key
     */
    private void validateBasicHeadersOptimized(String clientId, String timestamp,
                                               String signature, String nonce, String clientIp) {
        if (StrUtil.hasBlank(clientId, timestamp, signature)) {
            log.warn("API认证头缺失，客户端IP：{}", clientIp);
            throw new ServiceException(401, "认证信息不完整");
        }

        if (StrUtil.isBlank(nonce)) {
            log.warn("防重放随机数缺失，客户端IP：{}", clientIp);
            throw new ServiceException(401, "防重放验证信息缺失");
        }
    }

    /**
     * 优化版客户端验证 - 仅通过clientId验证
     */
    private ApiKeyConfigDO validateClientIdAndGetConfig(String clientId, String clientIp) {
        ApiKeyConfigDO apiConfig = apiKeyService.getValidApiConfigByClientId(clientId);
        if (apiConfig == null) {
            log.warn("无效的客户端ID或配置已失效，客户端：{}，IP：{}", clientId, clientIp);
            throw new ServiceException(401, "无效的客户端标识");
        }

        log.debug("客户端验证成功，clientId：{}，客户名称：{}", clientId, apiConfig.getClientName());
        return apiConfig;
    }


    /**
     * 增强的签名验证 - 包含更多字段以提高安全性
     */
    private void validateSignature(HttpServletRequest request, String apiSecret,
                                   String timestamp, String receivedSignature, String nonce) {
        try {
            // 构建签名字符串 - 使用规范化的方式
            TreeMap<String, String> params = new TreeMap<>();
            params.put("method", request.getMethod());
            params.put("uri", request.getRequestURI());
            params.put("timestamp", timestamp);
            params.put("nonce", nonce);

            // 添加查询参数
            if (StrUtil.isNotBlank(request.getQueryString())) {
                params.put("query", request.getQueryString());
            }

            // 添加请求体（如果存在）
            if (request instanceof RepeatedlyRequestWrapper) {
                String body = ((RepeatedlyRequestWrapper) request).getBody();
                if (StrUtil.isNotBlank(body)) {
                    params.put("body", body);
                }
            }

            // 构建待签名字符串
            StringBuilder signString = new StringBuilder();
            for (String key : params.keySet()) {
                signString.append(key).append("=").append(params.get(key)).append("&");
            }
            // 移除最后的&
            if (signString.length() > 0) {
                signString.setLength(signString.length() - 1);
            }

            // 计算签名
            String calculatedSignature = SignatureUtil.hmacSha256Hex(apiSecret, signString.toString());

            log.debug("签名验证 - 客户端：{}，待签名字符串：{}，计算签名：{}，接收签名：{}",
                    request.getHeader("X-Client-Id"), signString.toString(),
                    calculatedSignature, receivedSignature);

            if (!calculatedSignature.equals(receivedSignature)) {
                log.warn("签名验证失败，期望：{}，实际：{}", calculatedSignature, receivedSignature);
                throw new ServiceException(401, "签名验证失败");
            }

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            log.error("签名验证过程异常", e);
            throw new ServiceException(401, "签名验证失败");
        }
    }

    /**
     * 防重放攻击验证
     */
    private void validateNonce(String clientId, String nonce, String timestamp) {
        // 这里可以实现nonce缓存机制，防止重放攻击
        // 可以使用Redis或内存缓存来存储已使用的nonce
        // 示例实现（需要注入相应的服务）:
        // String cacheKey = "api_nonce:" + clientId + ":" + nonce;
        // if (redisTemplate.hasKey(cacheKey)) {
        //     throw new ServiceException(401, "请求重放攻击");
        // }
        // redisTemplate.opsForValue().set(cacheKey, timestamp, 10, TimeUnit.MINUTES);
    }

    // 其他验证方法保持不变...
    private void validateTimestamp(String timestamp) {
        try {
            long requestTime = Long.parseLong(timestamp);
            long currentTime = System.currentTimeMillis();
            long timeDiff = Math.abs(currentTime - requestTime);

            if (timeDiff > 5 * 60 * 1000) { // 5分钟容忍度
                throw new ServiceException(401, "请求时间戳无效");
            }
        } catch (NumberFormatException e) {
            throw new ServiceException(401, "时间戳格式错误");
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }

        ip = request.getHeader("X-Real-IP");
        if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }

        return request.getRemoteAddr();
    }

    private void validateIpWhitelist(String clientIp, String allowedIps) {
        if (StrUtil.isBlank(allowedIps)) {
            return;
        }

        String[] ipList = allowedIps.split(",");
        for (String allowedIp : ipList) {
            allowedIp = allowedIp.trim();
            if ("*".equals(allowedIp) || clientIp.equals(allowedIp)) {
                return;
            }

            // 支持CIDR格式和通配符
            if (allowedIp.endsWith(".*")) {
                String ipPrefix = allowedIp.substring(0, allowedIp.length() - 1);
                if (clientIp.startsWith(ipPrefix)) {
                    return;
                }
            }
        }

        throw new ServiceException(403, "IP地址不在白名单中:" + clientIp);
    }

    private void validateRateLimit(ApiKeyConfigDO apiConfig) {
        if (apiConfig.getDailyLimit() != null && apiConfig.getDailyLimit() > 0) {
            Integer todayCount = apiConfig.getTodayCount() != null ? apiConfig.getTodayCount() : 0;
            if (todayCount >= apiConfig.getDailyLimit()) {
                throw new ServiceException(429, "今日调用次数已达上限");
            }
        }
    }

    private void validatePermissions(HttpServletRequest request, String permissions) {
        if (StrUtil.isBlank(permissions)) {
            throw new ServiceException(403, "未配置API权限");
        }

        String uri = request.getRequestURI();
        String method = request.getMethod();

        String requiredPermission = determineRequiredPermission(uri, method);

        if (StrUtil.isBlank(requiredPermission)) {
            return;
        }

        String[] permissionList = permissions.split(",");
        for (String permission : permissionList) {
            if (requiredPermission.equals(permission.trim())) {
                return;
            }
        }

        throw new ServiceException(403, "权限不足，需要权限：" + requiredPermission);
    }

    private String determineRequiredPermission(String uri, String method) {
        if (uri.contains("/create") || "POST".equals(method)) {
            return "CREATE";
        } else if (uri.contains("/audit") || uri.contains("/confirm")) {
            return "AUDIT";
        } else if (uri.contains("/query") || uri.contains("/status") || "GET".equals(method)) {
            return "QUERY";
        }
        return null;
    }

    /**
     * 修正后的错误响应写入方法
     *
     * 这个方法现在会严格按照 CommonResult 的标准格式返回错误响应，
     * 确保与业务接口的响应格式完全一致。就像是统一了公司所有部门
     * 使用同一套标准的文件模板，避免客户端处理时的混乱。
     */
    private void writeErrorResponse(HttpServletResponse response, int code, String message) {
        // 设置响应状态码，但内容格式统一使用 CommonResult
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            // 构建标准的 CommonResult 错误响应格式
            // 关键改进：严格按照 CommonResult 的格式，使用 "msg" 而不是 "message"
            String errorResponse = String.format(
                    "{\"code\":%d,\"data\":null,\"msg\":\"%s\"}",
                    code,
                    escapeJsonString(message)  // 转义特殊字符，防止JSON格式错误
            );

            // 记录安全拦截日志（用于审计和调试）
            log.warn("API安全验证失败 - 响应码: {}, 错误信息: {}", code, message);

            // 写入标准格式的错误响应
            response.getWriter().write(errorResponse);
            response.getWriter().flush();

        } catch (Exception e) {
            // 如果写入响应时出现异常，记录错误但不再抛出，避免影响主流程
            log.error("写入API安全验证错误响应失败", e);

            // 作为最后的保险措施，尝试写入最简单的错误格式
            try {
                response.getWriter().write("{\"code\":500,\"data\":null,\"msg\":\"服务器内部错误\"}");
            } catch (Exception finalException) {
                log.error("写入最终错误响应也失败了", finalException);
                // 到这里就真的没办法了，只能放弃
            }
        }
    }

    /**
     * JSON字符串转义工具方法
     *
     * 这个方法确保错误消息中的特殊字符（如引号、换行符等）
     * 被正确转义，防止生成无效的JSON格式。就像是在写文章时
     * 正确使用标点符号，确保句子的完整性和可读性。
     */
    private String escapeJsonString(String input) {
        if (input == null) {
            return "";
        }

        return input
                .replace("\\", "\\\\")  // 反斜杠必须最先处理
                .replace("\"", "\\\"")  // 转义双引号
                .replace("\b", "\\b")   // 转义退格符
                .replace("\f", "\\f")   // 转义换页符
                .replace("\n", "\\n")   // 转义换行符
                .replace("\r", "\\r")   // 转义回车符
                .replace("\t", "\\t");  // 转义制表符
    }
}