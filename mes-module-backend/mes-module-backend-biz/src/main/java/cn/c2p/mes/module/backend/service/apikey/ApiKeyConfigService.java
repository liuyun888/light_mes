package cn.c2p.mes.module.backend.service.apikey;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.apikey.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.apikey.ApiKeyConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;

/**
 * API密钥配置服务接口
 *
 * 重构后的接口更加简洁明了：
 * - 主要方法：一站式创建密钥
 * - 管理方法：查询、更新、删除、重置
 * - 验证方法：密钥验证、记录调用
 */
public interface ApiKeyConfigService {

    /**
     * 一站式创建API密钥配置
     *
     * 这是核心方法，完成以下操作：
     * 1. 自动生成客户ID、API密钥、密钥密文
     * 2. 设置默认配置（状态、有效期等）
     * 3. 保存到数据库
     * 4. 返回完整的密钥信息
     *
     * @param createReqVO 创建请求参数
     * @return 包含完整密钥信息的响应
     */
    ApiKeyCreateRespVO createApiKeyOneStop(@Valid ApiKeyCreateReqVO createReqVO);

    /**
     * 管理员手动创建API密钥配置（保留原功能，用于特殊需求）
     */
    Long createApiKeyConfig(@Valid ApiKeyConfigSaveReqVO createReqVO);

    /**
     * 更新API密钥配置
     */
    void updateApiKeyConfig(@Valid ApiKeyConfigSaveReqVO updateReqVO);

    /**
     * 删除API密钥配置
     */
    void deleteApiKeyConfig(Long id);

    /**
     * 重置API密钥（重新生成apiKey和apiSecret）
     */
    ApiKeyCreateRespVO resetApiKey(Long configId);

    /**
     * 启用/禁用API密钥
     */
    void updateApiKeyStatus(Long configId, Integer status);

    /**
     * 获得API密钥配置详情
     */
    ApiKeyConfigDO getApiKeyConfig(Long id);

    /**
     * 获得API密钥配置分页列表
     */
    PageResult<ApiKeyConfigDO> getApiKeyConfigPage(ApiKeyConfigPageReqVO pageReqVO);

    /**
     * 验证API密钥有效性（供拦截器使用）
     */
    ApiKeyConfigDO getValidApiConfig(String clientId, String apiKey);

    /**
     * 记录API调用（供拦截器使用）
     */
    void recordApiCall(Long configId, String clientIp);

    /**
     * 检查客户ID是否唯一
     */
    boolean isClientIdUnique(String clientId);

    /**
     * 通过客户端ID获取有效的API配置（优化版本 - 仅需clientId）
     *
     * 这个方法体现了"客户端不传输密钥"的安全原则：
     * - 客户端只需提供身份标识(clientId)
     * - 服务端从数据库查找对应的完整配置
     * - 避免了密钥在网络传输中的暴露风险
     *
     * @param clientId 客户端唯一标识
     * @return 有效的API配置，如果不存在或已失效则返回null
     */
    ApiKeyConfigDO getValidApiConfigByClientId(String clientId);
}