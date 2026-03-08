package cn.c2p.mes.module.infra.service.file;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.infra.framework.file.core.client.FileClient;
import cn.c2p.mes.module.infra.controller.admin.file.vo.config.FileConfigPageReqVO;
import cn.c2p.mes.module.infra.controller.admin.file.vo.config.FileConfigSaveReqVO;
import cn.c2p.mes.module.infra.dal.dataobject.file.FileConfigDO;

import jakarta.validation.Valid;

/**
 * 文件配置 Service 接口
 *
 * @author lyk
 */
public interface FileConfigService {

    /**
     * 创建文件配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFileConfig(@Valid FileConfigSaveReqVO createReqVO);

    /**
     * 更新文件配置
     *
     * @param updateReqVO 更新信息
     */
    void updateFileConfig(@Valid FileConfigSaveReqVO updateReqVO);

    /**
     * 更新文件配置为 Master
     *
     * @param id 编号
     */
    void updateFileConfigMaster(Long id);

    /**
     * 删除文件配置
     *
     * @param id 编号
     */
    void deleteFileConfig(Long id);

    /**
     * 获得文件配置
     *
     * @param id 编号
     * @return 文件配置
     */
    FileConfigDO getFileConfig(Long id);

    /**
     * 获得文件配置分页
     *
     * @param pageReqVO 分页查询
     * @return 文件配置分页
     */
    PageResult<FileConfigDO> getFileConfigPage(FileConfigPageReqVO pageReqVO);

    /**
     * 测试文件配置是否正确，通过上传文件
     *
     * @param id 编号
     * @return 文件 URL
     */
    String testFileConfig(Long id) throws Exception;

    /**
     * 获得指定编号的文件客户端
     *
     * @param id 配置编号
     * @return 文件客户端
     */
    FileClient getFileClient(Long id);

    /**
     * 获得 Master 文件客户端
     *
     * @return 文件客户端
     */
    FileClient getMasterFileClient();

    /**
     * 根据存储类型获取文件客户端
     * 如果指定存储类型的客户端不存在，则返回主客户端
     *
     * @param storage 存储类型 (参考 FileStorageEnum)
     * @return 文件客户端
     */
    FileClient getFileClientByStorage(Integer storage);

    /**
     * 获取文件客户端（支持多种选择方式）
     *
     * @param configId  配置ID（可选，为null时忽略）
     * @param storage   存储类型（可选，为null时忽略）
     * @param useMaster 是否强制使用主配置（为true时忽略其他参数）
     * @return 文件客户端
     */
    FileClient getFileClientWithStrategy(Long configId, Integer storage, Boolean useMaster);


}
