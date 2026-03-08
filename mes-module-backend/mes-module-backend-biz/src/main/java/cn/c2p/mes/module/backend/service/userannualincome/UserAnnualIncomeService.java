package cn.c2p.mes.module.backend.service.userannualincome;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 轻MES-用户年度累计收入统计 Service 接口
 *
 * @author QQ
 */
public interface UserAnnualIncomeService {

    /**
     * 根据用户ID和日期查询该日期所在年份的累计收入
     * 用于计算个税时的累计收入查询
     *
     * @param userId 用户ID
     * @param date 日期
     * @return 累计收入金额
     */
    BigDecimal getCumulativeAmountByUserIdAndDate(Long userId, LocalDate date);

    /**
     * 增加用户年度累计收入
     * 如果记录不存在则创建，存在则累加
     *
     * @param userId 用户ID
     * @param date 日期（用于确定年份）
     * @param amount 要增加的金额
     */
    void addCumulativeAmount(Long userId, LocalDate date, BigDecimal amount);

}
