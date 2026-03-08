package cn.c2p.mes.module.backend.service.taxconfig;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.taxconfig.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.taxconfig.TaxConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 轻MES-个税配置 Service 接口
 *
 * @author QQ
 */
public interface TaxConfigService {

    /**
     * 创建轻MES-个税配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTaxConfig(@Valid TaxConfigSaveReqVO createReqVO);

    /**
     * 更新轻MES-个税配置
     *
     * @param updateReqVO 更新信息
     */
    void updateTaxConfig(@Valid TaxConfigSaveReqVO updateReqVO);

    /**
     * 删除轻MES-个税配置
     *
     * @param id 编号
     */
    void deleteTaxConfig(Long id);

    /**
     * 获得轻MES-个税配置
     *
     * @param id 编号
     * @return 轻MES-个税配置
     */
    TaxConfigDO getTaxConfig(Long id);

    /**
     * 获得轻MES-个税配置分页
     *
     * @param pageReqVO 分页查询
     * @return 轻MES-个税配置分页
     */
    PageResult<TaxConfigDO> getTaxConfigPage(TaxConfigPageReqVO pageReqVO);

    /**
     * 按应发金额与生效日期查询适用的个税配置（用于计算税额）
     *
     * @param amount 应发金额
     * @param date   生效日期（一般为完成日期或当前日期）
     * @return 个税配置，无匹配时返回 null
     */
    TaxConfigDO getTaxConfigForAmount(BigDecimal amount, LocalDate date);

    /**
     * 根据个税配置计算税额：税额 = 应纳税所得额 * 税率/100（不含速算扣除数），小于 0 取 0
     *
     * @param taxableAmount 应纳税所得额
     * @param config 个税配置，为 null 时税额为 0
     * @return 税额
     */
    BigDecimal calcTaxAmount(BigDecimal taxableAmount, TaxConfigDO config);

    /**
     * 计算应纳税所得额：应纳税所得额 = 累计金额 * (1-20%) - 累计减除费用(5000*月份数)
     *
     * @param cumulativeAmount 累计金额（累计税前佣金金额）
     * @param month 月份（1-12）
     * @return 应纳税所得额
     */
    BigDecimal calcTaxableAmount(BigDecimal cumulativeAmount, int month);

    /**
     * 从 Excel 导入个税配置
     *
     * @param list 导入行数据
     * @return 成功导入条数
     */
    int importTaxConfigList(List<TaxConfigImportExcelVO> list);
}