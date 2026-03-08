package cn.c2p.mes.module.backend.service.userannualincome;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import cn.c2p.mes.module.backend.dal.mysql.userannualincome.UserAnnualIncomeMapper;

/**
 * 轻MES-用户年度累计收入统计 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
@Slf4j
public class UserAnnualIncomeServiceImpl implements UserAnnualIncomeService {

    @Resource
    private UserAnnualIncomeMapper userAnnualIncomeMapper;

    @Override
    public BigDecimal getCumulativeAmountByUserIdAndDate(Long userId, LocalDate date) {
        return userAnnualIncomeMapper.getCumulativeAmountByUserIdAndDate(userId, date);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCumulativeAmount(Long userId, LocalDate date, BigDecimal amount) {
        if (userId == null || date == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Integer year = date.getYear();
        userAnnualIncomeMapper.addCumulativeAmount(userId, year, amount);
        log.debug("用户 {} 在 {} 年的累计收入增加了 {}", userId, year, amount);
    }

}
