package cn.c2p.mes.module.mes.service.wageconfig;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.WageConfigBatchImportResultVO;
import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.wageconfig.WageConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 绩效工资配置（工价明细） Service 接口
 *
 * @author QQ
 */
public interface WageConfigService {

    /**
     * 创建绩效工资配置（工价明细）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWageConfig(@Valid WageConfigSaveReqVO createReqVO);

    /**
     * 更新绩效工资配置（工价明细）
     *
     * @param updateReqVO 更新信息
     */
    void updateWageConfig(@Valid WageConfigSaveReqVO updateReqVO);

    /**
     * 删除绩效工资配置（工价明细）
     *
     * @param id 编号
     */
    void deleteWageConfig(Long id);

    /**
     * 获得绩效工资配置（工价明细）
     *
     * @param id 编号
     * @return 绩效工资配置（工价明细）
     */
    WageConfigDO getWageConfig(Long id);

    /**
     * 获得绩效工资配置（工价明细）分页
     *
     * @param pageReqVO 分页查询
     * @return 绩效工资配置（工价明细）分页
     */
    PageResult<WageConfigDO> getWageConfigPage(WageConfigPageReqVO pageReqVO);

    /**
     * 清空当前租户全部工价配置（逻辑删除，与规则维度变更联动）
     */
    void deleteAllWageConfig();

    /**
     * 批量导入：逐条调用创建逻辑，失败行记入结果（不覆盖已存在组合）
     */
    WageConfigBatchImportResultVO batchImportWageConfig(@Valid List<WageConfigSaveReqVO> rows);

}