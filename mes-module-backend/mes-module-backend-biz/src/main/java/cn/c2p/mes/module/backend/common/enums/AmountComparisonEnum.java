package cn.c2p.mes.module.backend.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * 金额比较关系枚举
 * 用于配置化校验权益金额的比较规则
 *
 * @author architect
 */
@Getter
@AllArgsConstructor
public enum AmountComparisonEnum {

    /**
     * 大于
     */
    GREATER_THAN("GT", "大于") {
        @Override
        public boolean compare(BigDecimal actual, BigDecimal expected) {
            return actual.compareTo(expected) > 0;
        }
    },

    /**
     * 大于等于
     */
    GREATER_THAN_OR_EQUAL("GTE", "大于等于") {
        @Override
        public boolean compare(BigDecimal actual, BigDecimal expected) {
            return actual.compareTo(expected) >= 0;
        }
    },

    /**
     * 等于
     */
    EQUAL("EQ", "等于") {
        @Override
        public boolean compare(BigDecimal actual, BigDecimal expected) {
            return actual.compareTo(expected) == 0;
        }
    },

    /**
     * 小于等于
     */
    LESS_THAN_OR_EQUAL("LTE", "小于等于") {
        @Override
        public boolean compare(BigDecimal actual, BigDecimal expected) {
            return actual.compareTo(expected) <= 0;
        }
    },

    /**
     * 小于
     */
    LESS_THAN("LT", "小于") {
        @Override
        public boolean compare(BigDecimal actual, BigDecimal expected) {
            return actual.compareTo(expected) < 0;
        }
    };

    /**
     * 枚举编码
     */
    private final String code;

    /**
     * 枚举描述
     */
    private final String description;

    /**
     * 比较方法 - 由各枚举值具体实现
     * @param actual 实际值（权益金额）
     * @param expected 期望值（配置的校验金额）
     * @return 比较结果
     */
    public abstract boolean compare(BigDecimal actual, BigDecimal expected);

    /**
     * 根据编码获取枚举
     */
    public static AmountComparisonEnum getByCode(String code) {
        for (AmountComparisonEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}