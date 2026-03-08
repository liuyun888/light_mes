package cn.c2p.mes.framework.excel.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author A
 */

@Getter
@AllArgsConstructor
public enum BillStatusEnum {
    UNPAID("00", "未到账"),
    PAID("01", "已到账"),
    REFUNDED("02", "处理中"),
    CANCELLED("03", "转账失败"),
    ONE("04", "对账中"),
    TWO("05", "对账完毕");

    private final String code;
    private final String desc;

    public static String getDescByCode(String code) {
        for (BillStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status.getDesc();
            }
        }
        // 如果没有匹配到，返回默认值
        return code;
    }
}
