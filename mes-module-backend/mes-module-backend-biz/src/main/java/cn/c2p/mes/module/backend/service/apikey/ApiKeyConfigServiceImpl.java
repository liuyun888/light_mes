package cn.c2p.mes.module.backend.service.apikey;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.apikey.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.apikey.ApiKeyConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.common.exception.ServiceException;

import cn.c2p.mes.module.backend.dal.mysql.apikey.ApiKeyConfigMapper;

/**
 * API密钥配置服务实现类
 */
@Service
@Validated
@Slf4j
public class ApiKeyConfigServiceImpl implements ApiKeyConfigService {

    @Resource
    private ApiKeyConfigMapper apiKeyConfigMapper;

    /**
     * 一站式创建API密钥配置
     *
     * 这个方法的设计理念是"智能自动化"：
     * 1. 自动生成所有技术字段
     * 2. 应用合理的默认值
     * 3. 提供完整的反馈信息
     */
    @Override
    @Transactional
    public ApiKeyCreateRespVO createApiKeyOneStop(ApiKeyCreateReqVO createReqVO) {
        try {
            log.info("开始一站式创建API密钥，客户：{}", createReqVO.getClientName());

            // 第一步：生成唯一的客户ID
            String clientId = generateUniqueClientId(createReqVO.getClientName());
            log.debug("生成客户ID：{}", clientId);

            // 第二步：生成API密钥和密文
            String apiKey = generateApiKey();
            String apiSecret = generateApiSecret(clientId, apiKey);
            log.debug("生成API密钥，长度：{}", apiKey.length());

            // 第三步：构建联系人信息
            String contactInfo = buildContactInfo(createReqVO);

            // 第四步：计算有效期
            LocalDateTime expireTime = LocalDateTime.now().plusDays(createReqVO.getValidityDays());

            // 第五步：创建数据库记录
            ApiKeyConfigDO configDO = new ApiKeyConfigDO();
            configDO.setClientId(clientId);
            configDO.setApiKey(apiKey);
            configDO.setApiSecret(apiSecret);
            configDO.setClientName(createReqVO.getClientName());
            configDO.setContactInfo(contactInfo);
            configDO.setAllowedIps(createReqVO.getAllowedIps());
            configDO.setPermissions(createReqVO.getPermissions());
            configDO.setDailyLimit(createReqVO.getDailyLimit());
            configDO.setStatus(1); // 直接启用
            configDO.setExpireTime(expireTime);
            configDO.setTodayCount(0);

            // 保存到数据库
            apiKeyConfigMapper.insert(configDO);
            log.info("API密钥配置创建成功，ID：{}，客户：{}", configDO.getId(), clientId);

            // 第六步：构建响应结果
            return buildCreateResponse(configDO, createReqVO);

        } catch (Exception e) {
            log.error("一站式创建API密钥失败，客户：{}", createReqVO.getClientName(), e);
            throw new ServiceException(500, "创建API密钥失败：" + e.getMessage());
        }
    }

    /**
     * 生成唯一的客户ID
     *
     * 生成规则：
     * 1. 提取客户名称的关键字符
     * 2. 添加时间戳确保唯一性
     * 3. 检查重复，必要时添加后缀
     */
    private String generateUniqueClientId(String clientName) {
        // 提取客户名称的前缀（去除常见的公司后缀）
        String prefix = extractClientPrefix(clientName);

        // 基础ID：前缀 + 时间戳
        String baseId = prefix + "_" + System.currentTimeMillis();

        // 确保唯一性
        String clientId = baseId;
        int suffix = 1;
        while (!isClientIdUnique(clientId)) {
            clientId = baseId + "_" + suffix;
            suffix++;

            // 防止无限循环
            if (suffix > 100) {
                throw new ServiceException(500, "生成客户ID失败，请重试");
            }
        }

        return clientId;
    }

    /**
     * 从客户名称中提取前缀
     */
    /**
     * 从客户名称中提取前缀 - 改进版本，确保只生成ASCII字符
     */
    private String extractClientPrefix(String clientName) {
        if (StrUtil.isBlank(clientName)) {
            return "client";
        }

        // 将中文转换为拼音或使用固定前缀
        String prefix = "client"; // 默认前缀

        // 如果是纯英文名称，可以使用前几个字符
        if (clientName.matches("[a-zA-Z0-9\\s]+")) {
            String cleaned = clientName.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
            prefix = cleaned.length() > 6 ? cleaned.substring(0, 6) : cleaned;
        }

        // 如果包含中文或其他字符，使用公司类型前缀
        if (clientName.contains("科技")) {
            prefix = "tech";
        } else if (clientName.contains("金融") || clientName.contains("银行")) {
            prefix = "finance";
        } else if (clientName.contains("保险")) {
            prefix = "mes";
        } else if (clientName.contains("贸易")) {
            prefix = "trade";
        }

        return prefix;
    }

    /**
     * 生成API密钥
     *
     * 格式：ak_ + 24位随机字符
     * 这样的格式便于识别和管理
     */
    private String generateApiKey() {
        return "ak_" + IdUtil.fastSimpleUUID().substring(0, 24);
    }

    /**
     * 生成API密钥密文
     *
     * 使用多重因子确保安全性：
     * 1. 客户ID（身份标识）
     * 2. API密钥（认证凭据）
     * 3. 时间戳（时间因子）
     * 4. 随机盐（增加复杂度）
     */
    private String generateApiSecret(String clientId, String apiKey) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String salt = IdUtil.fastSimpleUUID().substring(0, 8);
        String rawString = clientId + "_" + apiKey + "_" + timestamp + "_" + salt;

        return DigestUtil.sha256Hex(rawString);
    }

    /**
     * 构建联系人信息字符串
     */
    private String buildContactInfo(ApiKeyCreateReqVO createReqVO) {
        return String.format("联系人：%s，电话：%s，邮箱：%s，用途：%s",
                createReqVO.getContactName(),
                createReqVO.getContactPhone(),
                createReqVO.getContactEmail(),
                createReqVO.getBusinessPurpose());
    }

    /**
     * 构建创建成功的响应结果
     */
    private ApiKeyCreateRespVO buildCreateResponse(ApiKeyConfigDO configDO, ApiKeyCreateReqVO createReqVO) {
        String importantNotice = "重要提醒：\n" +
                "1. 请妥善保管您的API密钥信息，特别是apiSecret\n" +
                "2. apiSecret用于签名计算，泄露后请立即重置\n" +
                "3. 建议在代码中通过环境变量或配置文件管理密钥\n" +
                "4. 密钥有效期至：" + configDO.getExpireTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        return ApiKeyCreateRespVO.builder()
                .configId(configDO.getId())
                .clientId(configDO.getClientId())
                .apiKey(configDO.getApiKey())
                .apiSecret(configDO.getApiSecret())
                .clientName(configDO.getClientName())
                .permissions(configDO.getPermissions())
                .allowedIps(configDO.getAllowedIps())
                .dailyLimit(configDO.getDailyLimit())
                .status(configDO.getStatus())
                .expireTime(configDO.getExpireTime())
                .createTime(configDO.getCreateTime())
                .importantNotice(importantNotice)
                .documentUrl("/doc/api-integration-guide.html") // 可以提供API文档链接
                .build();
    }

    /**
     * 重置API密钥
     */
    @Override
    @Transactional
    public ApiKeyCreateRespVO resetApiKey(Long configId) {
        ApiKeyConfigDO config = getApiKeyConfig(configId);
        if (config == null) {
            throw new ServiceException(404, "API配置不存在");
        }

        // 生成新的密钥
        String newApiKey = generateApiKey();
        String newApiSecret = generateApiSecret(config.getClientId(), newApiKey);

        // 更新数据库
        ApiKeyConfigDO updateObj = new ApiKeyConfigDO();
        updateObj.setId(configId);
        updateObj.setApiKey(newApiKey);
        updateObj.setApiSecret(newApiSecret);
        updateObj.setTodayCount(0); // 重置调用次数
        updateObj.setUpdateTime(LocalDateTime.now());

        apiKeyConfigMapper.updateById(updateObj);

        // 重新查询最新数据
        ApiKeyConfigDO updatedConfig = getApiKeyConfig(configId);

        log.info("API密钥重置成功，客户ID：{}", config.getClientId());

        // 构建响应
        String importantNotice = "密钥重置成功！\n" +
                "旧密钥已失效，请使用新密钥进行API调用。\n" +
                "重置时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        return ApiKeyCreateRespVO.builder()
                .configId(updatedConfig.getId())
                .clientId(updatedConfig.getClientId())
                .apiKey(updatedConfig.getApiKey())
                .apiSecret(updatedConfig.getApiSecret())
                .clientName(updatedConfig.getClientName())
                .permissions(updatedConfig.getPermissions())
                .allowedIps(updatedConfig.getAllowedIps())
                .dailyLimit(updatedConfig.getDailyLimit())
                .status(updatedConfig.getStatus())
                .expireTime(updatedConfig.getExpireTime())
                .createTime(updatedConfig.getCreateTime())
                .importantNotice(importantNotice)
                .documentUrl("/doc/api-integration-guide.html")
                .build();
    }

    // 其他原有方法保持不变...
    @Override
    public Long createApiKeyConfig(ApiKeyConfigSaveReqVO createReqVO) {
        ApiKeyConfigDO apiKeyConfig = BeanUtils.toBean(createReqVO, ApiKeyConfigDO.class);
        apiKeyConfigMapper.insert(apiKeyConfig);
        return apiKeyConfig.getId();
    }

    @Override
    public void updateApiKeyConfig(ApiKeyConfigSaveReqVO updateReqVO) {
        validateApiKeyConfigExists(updateReqVO.getId());
        ApiKeyConfigDO updateObj = BeanUtils.toBean(updateReqVO, ApiKeyConfigDO.class);
        apiKeyConfigMapper.updateById(updateObj);
    }

    @Override
    public void updateApiKeyStatus(Long configId, Integer status) {
        validateApiKeyConfigExists(configId);

        ApiKeyConfigDO updateObj = new ApiKeyConfigDO();
        updateObj.setId(configId);
        updateObj.setStatus(status);
        updateObj.setUpdateTime(LocalDateTime.now());

        apiKeyConfigMapper.updateById(updateObj);
        log.info("API密钥状态更新成功，ID：{}，新状态：{}", configId, status);
    }

    @Override
    public void deleteApiKeyConfig(Long id) {
        validateApiKeyConfigExists(id);
        apiKeyConfigMapper.deleteById(id);
    }

    @Override
    public ApiKeyConfigDO getApiKeyConfig(Long id) {
        return apiKeyConfigMapper.selectById(id);
    }

    @Override
    public PageResult<ApiKeyConfigDO> getApiKeyConfigPage(ApiKeyConfigPageReqVO pageReqVO) {
        return apiKeyConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public boolean isClientIdUnique(String clientId) {
        LambdaQueryWrapper<ApiKeyConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApiKeyConfigDO::getClientId, clientId);
        return apiKeyConfigMapper.selectCount(queryWrapper) == 0;
    }

    @Override
    public ApiKeyConfigDO getValidApiConfigByClientId(String clientId) {
        if (StrUtil.isBlank(clientId)) {
            return null;
        }

        // 构建查询条件：仅通过clientId查找，不需要apiKey
        LambdaQueryWrapper<ApiKeyConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApiKeyConfigDO::getClientId, clientId);
        queryWrapper.eq(ApiKeyConfigDO::getStatus, 1); // 必须是启用状态
        queryWrapper.gt(ApiKeyConfigDO::getExpireTime, LocalDateTime.now()); // 必须未过期

        return apiKeyConfigMapper.selectOne(queryWrapper);
    }

    @Override
    public ApiKeyConfigDO getValidApiConfig(String clientId, String apiKey) {
        if (StrUtil.hasBlank(clientId, apiKey)) {
            return null;
        }

        LambdaQueryWrapper<ApiKeyConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApiKeyConfigDO::getClientId, clientId);
        queryWrapper.eq(ApiKeyConfigDO::getApiKey, apiKey);
        queryWrapper.eq(ApiKeyConfigDO::getStatus, 1); // 启用状态
        queryWrapper.gt(ApiKeyConfigDO::getExpireTime, LocalDateTime.now()); // 未过期

        return apiKeyConfigMapper.selectOne(queryWrapper);
    }

    @Override
    public void recordApiCall(Long configId, String clientIp) {
        try {
            UpdateWrapper<ApiKeyConfigDO> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", configId);

            ApiKeyConfigDO currentConfig = apiKeyConfigMapper.selectById(configId);
            if (currentConfig != null && currentConfig.getLastCallTime() != null) {
                LocalDate lastCallDate = currentConfig.getLastCallTime().toLocalDate();
                LocalDate today = LocalDate.now();

                if (!lastCallDate.equals(today)) {
                    updateWrapper.set("today_count", 1);
                } else {
                    updateWrapper.setSql("today_count = today_count + 1");
                }
            } else {
                updateWrapper.set("today_count", 1);
            }

            updateWrapper.set("last_call_time", LocalDateTime.now());
            updateWrapper.set("update_time", LocalDateTime.now());

            apiKeyConfigMapper.update(null, updateWrapper);

        } catch (Exception e) {
            log.error("记录API调用失败，配置ID：{}", configId, e);
        }
    }

    private void validateApiKeyConfigExists(Long id) {
        if (apiKeyConfigMapper.selectById(id) == null) {
            throw new ServiceException(404, "API密钥配置不存在");
        }
    }
}