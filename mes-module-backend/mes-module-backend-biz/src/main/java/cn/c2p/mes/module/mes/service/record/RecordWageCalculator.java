package cn.c2p.mes.module.mes.service.record;

import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.dal.dataobject.wageconfig.WageConfigDO;
import cn.c2p.mes.module.mes.dal.mysql.wageconfig.WageConfigMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 报工工资计算：按工价配置维度匹配单价后计算
 */
@Component
public class RecordWageCalculator {

    @Resource
    private WageConfigMapper wageConfigMapper;

    public BigDecimal calculate(Long productId, Long procedureId, Long userId, Integer pricingType,
                                BigDecimal actualGoodQty, Integer workMinutes) {
        if (procedureId == null || pricingType == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal unit = resolveUnitPrice(productId, procedureId, userId, pricingType);
        if (unit == null || unit.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (pricingType == 1) {
            BigDecimal g = actualGoodQty != null ? actualGoodQty : BigDecimal.ZERO;
            return g.multiply(unit).setScale(2, RoundingMode.HALF_UP);
        }
        if (pricingType == 2) {
            if (workMinutes == null || workMinutes <= 0) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            return BigDecimal.valueOf(workMinutes)
                    .divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP)
                    .multiply(unit)
                    .setScale(2, RoundingMode.HALF_UP);
        }
        // 混合：有良品按件，否则按工时
        if (actualGoodQty != null && actualGoodQty.compareTo(BigDecimal.ZERO) > 0) {
            return actualGoodQty.multiply(unit).setScale(2, RoundingMode.HALF_UP);
        }
        if (workMinutes != null && workMinutes > 0) {
            return BigDecimal.valueOf(workMinutes)
                    .divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP)
                    .multiply(unit)
                    .setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveUnitPrice(Long productId, Long procedureId, Long userId, Integer pricingType) {
        WageConfigDO c = tryMatch(productId, procedureId, userId, pricingType);
        if (c != null && c.getUnitPrice() != null) {
            return c.getUnitPrice();
        }
        c = tryMatch(productId, procedureId, null, pricingType);
        if (c != null && c.getUnitPrice() != null) {
            return c.getUnitPrice();
        }
        c = tryMatch(null, procedureId, userId, pricingType);
        if (c != null && c.getUnitPrice() != null) {
            return c.getUnitPrice();
        }
        c = tryMatch(null, procedureId, null, pricingType);
        return c != null ? c.getUnitPrice() : null;
    }

    private WageConfigDO tryMatch(Long productId, Long procedureId, Long userId, Integer pricingType) {
        return wageConfigMapper.selectOne(new LambdaQueryWrapperX<WageConfigDO>()
                .eq(WageConfigDO::getProcedureId, procedureId)
                .eq(WageConfigDO::getPricingType, pricingType)
                .eq(productId != null, WageConfigDO::getProductId, productId)
                .isNull(productId == null, WageConfigDO::getProductId)
                .eq(userId != null, WageConfigDO::getUserId, userId)
                .isNull(userId == null, WageConfigDO::getUserId)
                .last("LIMIT 1"));
    }
}
