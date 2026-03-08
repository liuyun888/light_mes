package cn.c2p.mes.framework.excel.core.config;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.function.Function;

/**
 * 导入参数配置
 */
@Data
@Builder
public class ImportConfig<T> {
    /** 是否支持更新现有数据 */
    private boolean updateSupport;

    /** 单次导入最大条数 */
    private int maxCount;

    /** 字段校验器集合 */
    private List<FieldValidator<T>> fieldValidators;

    /** 业务校验器集合 */
    private List<BusinessValidator<T>> businessValidators;

    /** 唯一性检查器 */
    private Function<T, String> uniqueKeyExtractor;

    /** 重复性检查器 */
    private Function<String, Boolean> duplicateChecker;

    /** 数据转换器 */
    private Function<T, Object> dataConverter;

    /** 数据保存处理器 */
    private Function<List<Object>, Boolean> batchSaveHandler;
}
