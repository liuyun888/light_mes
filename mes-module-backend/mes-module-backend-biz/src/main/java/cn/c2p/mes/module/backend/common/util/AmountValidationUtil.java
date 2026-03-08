package cn.c2p.mes.module.backend.common.util;

import cn.c2p.mes.module.backend.common.enums.AmountComparisonEnum;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 金额校验工具类
 * 用于根据部门配置的动态规则进行权益金额校验
 *
 * 设计思想：
 * 这个工具类的作用是将校验逻辑集中管理，所有涉及权益金额校验的地方都使用这个工具类，
 * 这样做的好处是：
 * 1. 避免重复代码
 * 2. 便于维护 - 修改规则只需改一个地方
 * 3. 便于测试 - 可以单独对工具类进行单元测试
 *
 * @author architect
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AmountValidationUtil {

    /**
     * 默认校验金额限制
     */
    private static final BigDecimal DEFAULT_LIMIT = new BigDecimal("500");

    /**
     * 默认校验关系
     */
    private static final String DEFAULT_COMPARISON = "LTE";

    /**
     * 根据部门配置校验权益金额是否满足条件
     *
     * 使用场景：
     * - 权益金额小于500时需要校验手机号信息
     * - 权益金额大于10000时需要额外审核
     * - 根据不同部门有不同的阈值
     *
     * @param rightAmount 权益金额（实际值）
     * @param dept 部门配置信息
     * @return true 表示满足条件（需要触发相应业务逻辑），false 表示不满足
     */
    public static boolean validateAmountByDeptConfig(BigDecimal rightAmount, DeptDO dept) {
        if (rightAmount == null) {
            return false;
        }

        // 获取部门配置的校验金额
        BigDecimal limitAmount = dept.getCostLimitAmount();
        if (limitAmount == null) {
            limitAmount = DEFAULT_LIMIT;
        }

        // 获取部门配置的校验关系
        String comparison = dept.getCostLimitComparison();
        if (comparison == null) {
            comparison = DEFAULT_COMPARISON;
        }

        // 根据配置的比较关系进行校验
        return validateAmountByComparison(rightAmount, limitAmount, comparison);
    }

    /**
     * 根据比较关系进行金额校验
     *
     * @param actual 实际金额
     * @param expected 期望金额（阈值）
     * @param comparisonCode 比较关系编码
     * @return 校验结果
     */
    public static boolean validateAmountByComparison(BigDecimal actual, BigDecimal expected, String comparisonCode) {
        AmountComparisonEnum comparison = AmountComparisonEnum.getByCode(comparisonCode);
        if (comparison == null) {
            // 如果编码不合法，使用默认的 LTE 关系
            comparison = AmountComparisonEnum.LESS_THAN_OR_EQUAL;
        }
        return comparison.compare(actual, expected);
    }

    /**
     * 校验部门配置是否有效
     * 在更新部门配置时调用，确保数据的合法性
     *
     * @param limitAmount 限制金额
     * @param comparisonCode 比较关系编码
     * @return true 表示配置有效，false 表示配置无效
     */
    public static boolean validateDeptAmountConfig(BigDecimal limitAmount, String comparisonCode) {
        if (limitAmount == null || limitAmount.signum() < 0) {
            return false; // 金额不能为负
        }

        if (AmountComparisonEnum.getByCode(comparisonCode) == null) {
            return false; // 比较关系必须合法
        }

        return true;
    }
}