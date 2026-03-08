package cn.c2p.mes.module.backend.service.taxconfig;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.taxconfig.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.taxconfig.TaxConfigDO;

import java.util.List;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.taxconfig.TaxConfigMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 轻MES-个税配置 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class TaxConfigServiceImpl implements TaxConfigService {

    @Resource
    private TaxConfigMapper taxConfigMapper;

    @Override
    public Long createTaxConfig(TaxConfigSaveReqVO createReqVO) {
        // 插入
        TaxConfigDO taxConfig = BeanUtils.toBean(createReqVO, TaxConfigDO.class);
        taxConfigMapper.insert(taxConfig);
        // 返回
        return taxConfig.getId();
    }

    @Override
    public void updateTaxConfig(TaxConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateTaxConfigExists(updateReqVO.getId());
        // 更新
        TaxConfigDO updateObj = BeanUtils.toBean(updateReqVO, TaxConfigDO.class);
        taxConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteTaxConfig(Long id) {
        // 校验存在
        validateTaxConfigExists(id);
        // 删除
        taxConfigMapper.deleteById(id);
    }

    private void validateTaxConfigExists(Long id) {
        if (taxConfigMapper.selectById(id) == null) {
            throw exception(TAX_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public TaxConfigDO getTaxConfig(Long id) {
        return taxConfigMapper.selectById(id);
    }

    @Override
    public PageResult<TaxConfigDO> getTaxConfigPage(TaxConfigPageReqVO pageReqVO) {
        return taxConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public TaxConfigDO getTaxConfigForAmount(BigDecimal amount, LocalDate date) {
        return taxConfigMapper.selectByAmountAndDate(amount, date);
    }

    @Override
    public BigDecimal calcTaxAmount(BigDecimal taxableAmount, TaxConfigDO config) {
        if (taxableAmount == null || taxableAmount.compareTo(BigDecimal.ZERO) <= 0 || config == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal rate = config.getTaxRate() != null ? config.getTaxRate() : BigDecimal.ZERO;
        // 税额 = 应纳税所得额 * 税率/100（不含速算扣除数）
        BigDecimal tax = taxableAmount.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return tax.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : tax;
    }

    @Override
    public BigDecimal calcTaxableAmount(BigDecimal cumulativeAmount, int month) {
        if (cumulativeAmount == null || cumulativeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        // 应纳税所得额 = 累计金额 * (1-20%) - 累计减除费用(5000*月份数)
        BigDecimal deductibleRate = BigDecimal.valueOf(0.8); // 1-20% = 0.8
        BigDecimal cumulativeDeduction = BigDecimal.valueOf(5000).multiply(BigDecimal.valueOf(month));
        BigDecimal taxableAmount = cumulativeAmount.multiply(deductibleRate).subtract(cumulativeDeduction);
        return taxableAmount.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : taxableAmount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importTaxConfigList(List<TaxConfigImportExcelVO> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (TaxConfigImportExcelVO row : list) {
            if (row.getMinAmount() == null || row.getTaxRate() == null || row.getQuickDeduction() == null) {
                continue;
            }
            TaxConfigDO entity = BeanUtils.toBean(row, TaxConfigDO.class);
            taxConfigMapper.insert(entity);
            count++;
        }
        return count;
    }

}