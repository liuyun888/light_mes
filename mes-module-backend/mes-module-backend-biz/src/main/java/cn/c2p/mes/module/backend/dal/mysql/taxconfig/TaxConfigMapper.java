package cn.c2p.mes.module.backend.dal.mysql.taxconfig;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.taxconfig.TaxConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.taxconfig.vo.*;

/**
 * 轻MES-个税配置 Mapper
 *
 * @author QQ
 */
@Mapper
public interface TaxConfigMapper extends BaseMapperX<TaxConfigDO> {

    default PageResult<TaxConfigDO> selectPage(TaxConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TaxConfigDO>()
                .eqIfPresent(TaxConfigDO::getMinAmount, reqVO.getMinAmount())
                .eqIfPresent(TaxConfigDO::getMaxAmount, reqVO.getMaxAmount())
                .eqIfPresent(TaxConfigDO::getTaxRate, reqVO.getTaxRate())
                .eqIfPresent(TaxConfigDO::getQuickDeduction, reqVO.getQuickDeduction())
                .betweenIfPresent(TaxConfigDO::getEffectiveDate, reqVO.getEffectiveDate())
                .betweenIfPresent(TaxConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TaxConfigDO::getId));
    }

    /**
     * 按金额与生效日期查询适用的个税配置：effectiveDate <= date，且 minAmount <= amount < maxAmount（maxAmount 为空表示无穷大）
     * 根据金额区间选择税率等级：选择 minAmount 最大的配置（即最匹配的税率区间）
     */
    default TaxConfigDO selectByAmountAndDate(BigDecimal amount, LocalDate date) {
        if (amount == null || date == null) {
            return null;
        }
        return selectOne(new LambdaQueryWrapperX<TaxConfigDO>()
                .le(TaxConfigDO::getEffectiveDate, date)
                .le(TaxConfigDO::getMinAmount, amount)
                .and(w -> w.isNull(TaxConfigDO::getMaxAmount).or().gt(TaxConfigDO::getMaxAmount, amount))
                .orderByDesc(TaxConfigDO::getMinAmount)  // 根据金额区间选择：选择 minAmount 最大的（最匹配的税率区间）
                .last("LIMIT 1"));
    }

}