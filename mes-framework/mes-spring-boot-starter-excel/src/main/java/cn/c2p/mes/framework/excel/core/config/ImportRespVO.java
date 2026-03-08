package cn.c2p.mes.framework.excel.core.config;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 通用导入响应对象
 */
@Data
@Builder
public class ImportRespVO<T> {
    /** 成功导入的数据 */
    private List<T> successList;

    /** 失败的数据及原因 */
    private List<FailureItem<T>> failureList;

    /** 总处理数据条数 */
    private int total;

    /** 成功条数 */
    private int successCount;

    /** 失败条数 */
    private int failCount;

    @Data
    @Builder
    public static class FailureItem<T> {
        /** 失败的数据项 */
        private T item;

        /** 失败原因 */
        private String reason;
    }
}