package cn.c2p.mes.module.backend.common.util;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 增强版EasyExcel转换器集合
 * 处理各种奇葩的Excel格式问题
 *
 * 修复说明：支持数字和字符串两种单元格类型
 */
public class EnhancedTrimConverters {

    /**
     * 增强版 BigDecimal 转换器
     * 能处理各种奇葩格式：
     * - "50 000"      → 50000
     * - "0. 01"       → 0.01
     * - "1 2 3 . 4 5" → 123.45
     * - "50,000.50"   → 50000.50
     * - "　50000　"   → 50000 (全角空格)
     * - 0.01          → 0.01 (正常数字)
     */
    @Slf4j
    public static class TrimBigDecimalConverter implements Converter<BigDecimal> {

        @Override
        public Class<?> supportJavaTypeKey() {
            return BigDecimal.class;
        }

        @Override
        public CellDataTypeEnum supportExcelTypeKey() {
            // 不限制类型，支持所有类型
            return null;
        }

        @Override
        public BigDecimal convertToJavaData(ReadCellData<?> cellData,
                                            ExcelContentProperty contentProperty,
                                            GlobalConfiguration globalConfiguration) {

            // 处理不同类型的单元格
            CellDataTypeEnum cellType = cellData.getType();

            // 如果是数字类型，直接获取数字值
            if (cellType == CellDataTypeEnum.NUMBER) {
                try {
                    return cellData.getNumberValue();
                } catch (Exception e) {
                    log.warn("数字类型单元格转换失败，尝试字符串方式: {}", e.getMessage());
                    // 如果失败，继续使用字符串方式处理
                }
            }

            // 如果是空值
            if (cellType == CellDataTypeEnum.EMPTY) {
                return null;
            }

            // 处理字符串类型或数字转换失败的情况
            String stringValue = cellData.getStringValue();

            if (StrUtil.isBlank(stringValue)) {
                return null;
            }

            try {
                // 记录原始值用于调试
                String originalValue = stringValue;

                // 步骤1: 去除所有类型的空白字符（包括全角空格）
                stringValue = stringValue.replaceAll("[\\s\\u3000\\u00A0]+", "");

                // 步骤2: 去除千位分隔符
                stringValue = stringValue.replace(",", "");
                stringValue = stringValue.replace("，", ""); // 中文逗号

                // 步骤3: 替换中文小数点为英文小数点
                stringValue = stringValue.replace("。", ".");

                // 步骤4: 去除可能的货币符号
                stringValue = stringValue.replace("￥", "");
                stringValue = stringValue.replace("¥", "");
                stringValue = stringValue.replace("$", "");
                stringValue = stringValue.replace("€", "");

                // 步骤5: 去除百分号
                if (stringValue.endsWith("%")) {
                    stringValue = stringValue.substring(0, stringValue.length() - 1);
                    BigDecimal result = new BigDecimal(stringValue);
                    result = result.divide(new BigDecimal("100"));
                    log.debug("BigDecimal转换成功(百分比) - 原始值: '{}', 清理后: '{}', 结果: {}, 字段: {}",
                            originalValue, stringValue, result,
                            contentProperty != null ? contentProperty.getField().getName() : "unknown");
                    return result;
                }

                // 步骤6: 最终转换
                BigDecimal result = new BigDecimal(stringValue);

                // 调试日志
                if (log.isDebugEnabled() && !originalValue.equals(stringValue)) {
                    log.debug("BigDecimal转换成功 - 原始值: '{}', 清理后: '{}', 结果: {}, 字段: {}",
                            originalValue, stringValue, result,
                            contentProperty != null ? contentProperty.getField().getName() : "unknown");
                }

                return result;

            } catch (Exception e) {
                String fieldName = contentProperty != null ? contentProperty.getField().getName() : "unknown";
                log.error("BigDecimal转换失败 - 原始值: '{}', 类型: {}, 字段: {}, 错误: {}",
                        stringValue, cellType, fieldName, e.getMessage());

                throw new IllegalArgumentException(
                        String.format("无法将 '%s' 转换为数字（字段：%s）。请检查数值格式是否正确。",
                                cellData.getStringValue(), fieldName), e);
            }
        }

        @Override
        public WriteCellData<?> convertToExcelData(BigDecimal value,
                                                   ExcelContentProperty contentProperty,
                                                   GlobalConfiguration globalConfiguration) {
            if (value == null) {
                return new WriteCellData<>("");
            }
            return new WriteCellData<>(value.toString());
        }
    }

    /**
     * 增强版 Integer 转换器
     */
    @Slf4j
    public static class TrimIntegerConverter implements Converter<Integer> {

        @Override
        public Class<?> supportJavaTypeKey() {
            return Integer.class;
        }

        @Override
        public CellDataTypeEnum supportExcelTypeKey() {
            // 不限制类型，支持所有类型
            return null;
        }

        @Override
        public Integer convertToJavaData(ReadCellData<?> cellData,
                                         ExcelContentProperty contentProperty,
                                         GlobalConfiguration globalConfiguration) {

            // 处理不同类型的单元格
            CellDataTypeEnum cellType = cellData.getType();

            // 如果是数字类型，直接获取数字值
            if (cellType == CellDataTypeEnum.NUMBER) {
                try {
                    return cellData.getNumberValue().intValue();
                } catch (Exception e) {
                    log.warn("数字类型单元格转换失败，尝试字符串方式: {}", e.getMessage());
                }
            }

            // 如果是空值
            if (cellType == CellDataTypeEnum.EMPTY) {
                return null;
            }

            // 处理字符串类型
            String stringValue = cellData.getStringValue();

            if (StrUtil.isBlank(stringValue)) {
                return null;
            }

            try {
                String originalValue = stringValue;

                // 去除所有空白字符和全角空格
                stringValue = stringValue.replaceAll("[\\s\\u3000\\u00A0]+", "");

                // 去除千位分隔符
                stringValue = stringValue.replace(",", "");
                stringValue = stringValue.replace("，", "");

                // 如果包含小数点，只取整数部分
                if (stringValue.contains(".")) {
                    stringValue = stringValue.substring(0, stringValue.indexOf("."));
                }

                Integer result = Integer.parseInt(stringValue);

                if (log.isDebugEnabled() && !originalValue.equals(stringValue)) {
                    log.debug("Integer转换成功 - 原始值: '{}', 清理后: '{}', 结果: {}, 字段: {}",
                            originalValue, stringValue, result,
                            contentProperty != null ? contentProperty.getField().getName() : "unknown");
                }

                return result;

            } catch (Exception e) {
                String fieldName = contentProperty != null ? contentProperty.getField().getName() : "unknown";
                log.error("Integer转换失败 - 原始值: '{}', 类型: {}, 字段: {}, 错误: {}",
                        stringValue, cellType, fieldName, e.getMessage());
                throw new IllegalArgumentException(
                        String.format("无法将 '%s' 转换为整数（字段：%s）",
                                cellData.getStringValue(), fieldName), e);
            }
        }

        @Override
        public WriteCellData<?> convertToExcelData(Integer value,
                                                   ExcelContentProperty contentProperty,
                                                   GlobalConfiguration globalConfiguration) {
            if (value == null) {
                return new WriteCellData<>("");
            }
            return new WriteCellData<>(value.toString());
        }
    }

    /**
     * 增强版 LocalDate 转换器
     */
    @Slf4j
    public static class TrimLocalDateConverter implements Converter<LocalDate> {

        private static final DateTimeFormatter[] FORMATTERS = {
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("yyyy/MM/dd"),
                DateTimeFormatter.ofPattern("yyyy年MM月dd日"),
                DateTimeFormatter.ofPattern("yyyyMMdd"),
                DateTimeFormatter.ofPattern("yyyy.MM.dd"),
                DateTimeFormatter.ofPattern("yyyy-M-d"),
                DateTimeFormatter.ofPattern("yyyy/M/d"),
        };

        @Override
        public Class<?> supportJavaTypeKey() {
            return LocalDate.class;
        }

        @Override
        public CellDataTypeEnum supportExcelTypeKey() {
            // 不限制类型，支持所有类型
            return null;
        }

        @Override
        public LocalDate convertToJavaData(ReadCellData<?> cellData,
                                           ExcelContentProperty contentProperty,
                                           GlobalConfiguration globalConfiguration) {

            // 处理不同类型的单元格
            CellDataTypeEnum cellType = cellData.getType();

            // 如果是空值
            if (cellType == CellDataTypeEnum.EMPTY) {
                return null;
            }

            // 处理字符串类型
            String stringValue = cellData.getStringValue();

            if (StrUtil.isBlank(stringValue)) {
                return null;
            }

            try {
                String originalValue = stringValue;

                // 去除所有空白字符
                stringValue = stringValue.replaceAll("[\\s\\u3000\\u00A0]+", "");

                // 尝试各种格式解析
                for (DateTimeFormatter formatter : FORMATTERS) {
                    try {
                        LocalDate result = LocalDate.parse(stringValue, formatter);
                        if (log.isDebugEnabled() && !originalValue.equals(stringValue)) {
                            log.debug("LocalDate转换成功 - 原始值: '{}', 清理后: '{}', 结果: {}, 字段: {}",
                                    originalValue, stringValue, result,
                                    contentProperty != null ? contentProperty.getField().getName() : "unknown");
                        }
                        return result;
                    } catch (DateTimeParseException e) {
                        // 继续尝试下一个格式
                    }
                }

                // 所有格式都失败
                throw new DateTimeParseException("无法解析日期", stringValue, 0);

            } catch (Exception e) {
                String fieldName = contentProperty != null ? contentProperty.getField().getName() : "unknown";
                log.error("LocalDate转换失败 - 原始值: '{}', 类型: {}, 字段: {}, 错误: {}",
                        stringValue, cellType, fieldName, e.getMessage());
                throw new IllegalArgumentException(
                        String.format("无法将 '%s' 转换为日期，支持格式：yyyy-MM-dd, yyyy/MM/dd等（字段：%s）",
                                cellData.getStringValue(), fieldName), e);
            }
        }

        @Override
        public WriteCellData<?> convertToExcelData(LocalDate value,
                                                   ExcelContentProperty contentProperty,
                                                   GlobalConfiguration globalConfiguration) {
            if (value == null) {
                return new WriteCellData<>("");
            }
            return new WriteCellData<>(value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
    }
}