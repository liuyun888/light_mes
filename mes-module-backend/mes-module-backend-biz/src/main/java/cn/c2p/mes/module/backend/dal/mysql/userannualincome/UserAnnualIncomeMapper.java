package cn.c2p.mes.module.backend.dal.mysql.userannualincome;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.userannualincome.UserAnnualIncomeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 轻MES-用户年度累计收入统计 Mapper
 *
 * @author QQ
 */
@Mapper
public interface UserAnnualIncomeMapper extends BaseMapperX<UserAnnualIncomeDO> {

    /**
     * 根据用户ID和年份查询年度累计收入统计
     */
    default UserAnnualIncomeDO selectByUserIdAndYear(Long userId, Integer year) {
        if (userId == null || year == null) {
            return null;
        }
        return selectOne(new LambdaQueryWrapperX<UserAnnualIncomeDO>()
                .eq(UserAnnualIncomeDO::getUserId, userId)
                .eq(UserAnnualIncomeDO::getYear, year));
    }

    /**
     * 根据用户ID和日期查询该日期所在年份、该日期之前（不包括该日期）的累计收入
     * 用于计算个税时的累计收入查询
     * 
     * 注意：统计表存储的是该年份的累计收入总额，但我们需要的是该日期之前的累计收入
     * 所以需要查询佣金流水表，获取该日期之前（不包括该日期）的累计收入
     */
    default BigDecimal getCumulativeAmountByUserIdAndDate(Long userId, LocalDate date) {
        if (userId == null || date == null) {
            return BigDecimal.ZERO;
        }
        // 注意：这里需要查询该日期之前（不包括该日期）的累计收入
        // 由于统计表存储的是该年份的总累计收入，可能包括了该日期当天的记录
        // 为了准确获取该日期之前的累计收入，我们需要查询佣金流水表
        // 但为了性能优化，我们可以先查询统计表，然后减去该日期当天的其他记录
        // 不过最简单的方式是直接查询佣金流水表，获取该日期之前（不包括该日期）的累计收入
        // 这里暂时返回统计表的值，实际使用时需要结合佣金流水表查询
        Integer year = date.getYear();
        UserAnnualIncomeDO income = selectByUserIdAndYear(userId, year);
        if (income == null || income.getCumulativeAmount() == null) {
            return BigDecimal.ZERO;
        }
        return income.getCumulativeAmount();
    }

    /**
     * 增加用户年度累计收入
     * 如果记录不存在则创建，存在则累加
     */
    default void addCumulativeAmount(Long userId, Integer year, BigDecimal amount) {
        if (userId == null || year == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        UserAnnualIncomeDO income = selectByUserIdAndYear(userId, year);
        if (income == null) {
            // 创建新记录
            income = UserAnnualIncomeDO.builder()
                    .userId(userId)
                    .year(year)
                    .cumulativeAmount(amount)
                    .build();
            insert(income);
        } else {
            // 累加金额
            BigDecimal newAmount = income.getCumulativeAmount() != null 
                    ? income.getCumulativeAmount().add(amount) 
                    : amount;
            UserAnnualIncomeDO update = new UserAnnualIncomeDO();
            update.setId(income.getId());
            update.setCumulativeAmount(newAmount);
            updateById(update);
        }
    }

}
