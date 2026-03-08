package cn.c2p.mes.framework.excel.core.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * LocalDate转换器
 */
public class LocalDateConverter implements Converter<LocalDate> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return LocalDate.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public LocalDate convertToJavaData(ReadConverterContext<?> context) {
        String dateStr = context.getReadCellData().getStringValue();
        if (dateStr == null) {
            return null;
        }
        // 支持多种日期格式
        String[] patterns = {"yyyy/MM/dd", "yyyy-MM-dd", "yyyyMMdd"};
        for (String pattern : patterns) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<LocalDate> context) {
        LocalDate date = context.getValue();
        if (date == null) {
            return new WriteCellData<>("");
        }
        return new WriteCellData<>(date.format(DateTimeFormatter.ofPattern("yyyy/MM/dd")));
    }
}
