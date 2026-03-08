package cn.c2p.mes.module.backend.common.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 增强版Excel工具类
 * 在原有ExcelUtils基础上增加数据预处理功能
 */
@Slf4j
public class EnhancedExcelUtils {

    /**
     * 读取Excel并自动清理数据中的空格
     *
     * @param file Excel文件
     * @param clazz 数据类型
     * @param <T> 泛型
     * @return 清理后的数据列表
     */
    public static <T> List<T> readWithAutoClean(MultipartFile file, Class<T> clazz) throws IOException {
        return readWithAutoClean(file.getInputStream(), clazz);
    }

    /**
     * 读取Excel并自动清理数据中的空格
     *
     * @param inputStream 输入流
     * @param clazz 数据类型
     * @param <T> 泛型
     * @return 清理后的数据列表
     */
    public static <T> List<T> readWithAutoClean(InputStream inputStream, Class<T> clazz) {
        List<T> resultList = new ArrayList<>();

        EasyExcel.read(inputStream, clazz, new AnalysisEventListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                // 在数据读取后，立即清理所有String字段中的空格
                cleanObjectFields(data);
                resultList.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                log.info("Excel数据读取完成，共{}条记录", resultList.size());
            }
        }).sheet().doRead();

        return resultList;
    }

    /**
     * 清理对象中所有String字段的空格
     * 这个方法会在数据读取后、返回给业务层之前执行
     */
    private static void cleanObjectFields(Object obj) {
        if (obj == null) {
            return;
        }

        Class<?> clazz = obj.getClass();

        // 处理当前类的字段
        processClassFields(obj, clazz);

        // 处理父类的字段
        Class<?> superClass = clazz.getSuperclass();
        while (superClass != null && superClass != Object.class) {
            processClassFields(obj, superClass);
            superClass = superClass.getSuperclass();
        }
    }

    /**
     * 处理指定类的所有字段
     */
    private static void processClassFields(Object obj, Class<?> clazz) {
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(obj);

                if (value == null) {
                    continue;
                }

                // 处理String类型字段
                if (value instanceof String) {
                    String stringValue = (String) value;
                    String cleanedValue = cleanStringValue(stringValue, field.getName());
                    if (!stringValue.equals(cleanedValue)) {
                        field.set(obj, cleanedValue);
                        log.debug("字段 {} 清理: '{}' -> '{}'", field.getName(), stringValue, cleanedValue);
                    }
                }
                // BigDecimal字段不需要处理，因为有转换器
                // LocalDate字段不需要处理，因为有转换器
                // Integer字段不需要处理，因为有转换器

            } catch (IllegalAccessException e) {
                log.warn("清理字段 {} 时出错: {}", field.getName(), e.getMessage());
            }
        }
    }

    /**
     * 清理字符串值
     * 根据字段名判断是否需要去除所有空格还是只去除前后空格
     */
    private static String cleanStringValue(String value, String fieldName) {
        if (StrUtil.isBlank(value)) {
            return value;
        }

        // 需要去除所有空格的关键字段（包括中间空格）
        boolean isKeyField = isKeyField(fieldName);

        if (isKeyField) {
            // 去除所有空格（包括全角空格、不间断空格等）
            return value.replaceAll("[\\s\\u3000\\u00A0]+", "");
        } else {
            // 只去除前后空格
            return value.trim();
        }
    }

    /**
     * 判断是否是关键字段（需要去除所有空格）
     */
    private static boolean isKeyField(String fieldName) {
        return true;
//        if (fieldName == null) {
//            return false;
//        }
//
//        String lowerFieldName = fieldName.toLowerCase();


        // 这些字段需要去除所有空格
//        return lowerFieldName.contains("policyno")      // 保单号
//                || lowerFieldName.contains("phone")      // 手机号
//                || lowerFieldName.contains("mobile")     // 手机号
//                || lowerFieldName.contains("idcard")     // 身份证
//                || lowerFieldName.contains("cardnumber") // 银行卡号
//                || lowerFieldName.contains("plateno")    // 车牌号
//                || lowerFieldName.contains("vin")        // 车架号
//                || lowerFieldName.contains("payee")      // 收款人姓名
//                || lowerFieldName.contains("holder")     // 投保人
//                || lowerFieldName.contains("insured");   // 被保人
    }
}