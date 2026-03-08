package cn.c2p.mes.framework.excel.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author A
 */

@Getter
@AllArgsConstructor
public enum ConfirmStatusEnum {
    ONE("00", "未审核"),
    TWO("01", "审核通过"),
    THREE("02", "审核不通过");

    private final String code;
    private final String desc;

    public static String getDescByCode(String code) {
        for (ConfirmStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status.getDesc();
            }
        }
        // 如果没有匹配到，返回默认值
        return code;
    }
}
