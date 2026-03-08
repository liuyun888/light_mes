package cn.c2p.mes.framework.excel.core.util;

import cn.hutool.core.util.StrUtil;
import cn.c2p.mes.framework.common.exception.ServiceException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.converters.longconverter.LongStringConverter;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelAnalysisException;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Excel 工具类
 *
 * @author lyk
 */
@Log4j2
public class ExcelUtils {

    /**
     * 将列表以 Excel 响应给前端
     *
     * @param response  响应
     * @param filename  文件名
     * @param sheetName Excel sheet 名
     * @param head      Excel head 头
     * @param data      数据列表哦
     * @param <T>       泛型，保证 head 和 data 类型的一致性
     * @throws IOException 写入失败的情况
     */
    public static <T> void write(HttpServletResponse response, String filename, String sheetName,
                                 Class<T> head, List<T> data) throws IOException {

        // 设置 Excel 样式，包括列宽和自动换行
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        headWriteCellStyle.setWrapped(false); // 禁用自动换行
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER); // 居中对齐

        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        contentWriteCellStyle.setWrapped(false); // 禁用自动换行
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT); // 左对齐

        HorizontalCellStyleStrategy horizontalCellStyleStrategy =
                new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);

        // 通过 `SimpleColumnWidthStyleStrategy` 设置列宽（单位是字符数）
        SimpleColumnWidthStyleStrategy columnWidthStrategy = new SimpleColumnWidthStyleStrategy(30);

        // 输出 Excel
        EasyExcel.write(response.getOutputStream(), head)
//                .registerConverter(new BillStatusConverter()) // 注册转换器
                .autoCloseStream(false) // 不要自动关闭，交给 Servlet 自己处理
                .registerWriteHandler(columnWidthStrategy) // 设置列宽
                .registerWriteHandler(horizontalCellStyleStrategy) // 设置单元格样式
                .registerConverter(new LongStringConverter()) // 避免 Long 类型丢失精度
                .sheet(sheetName).doWrite(data);

        // 设置 header 和 contentType。写在最后的原因是，避免报错时，响应 contentType 已经被修改了
        response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8.name()));
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");

//
//        // 输出 Excel
//        EasyExcel.write(response.getOutputStream(), head)
//                .autoCloseStream(false) // 不要自动关闭，交给 Servlet 自己处理
//                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()) // 基于 column 长度，自动适配。最大 255 宽度
//                .registerWriteHandler(new SelectSheetWriteHandler(head)) // 基于固定 sheet 实现下拉框
//                .registerConverter(new LongStringConverter()) // 避免 Long 类型丢失精度
//                .sheet(sheetName).doWrite(data);
//        // 设置 header 和 contentType。写在最后的原因是，避免报错时，响应 contentType 已经被修改了
//        response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8.name()));
//        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
    }

    public static <T> List<T> read(MultipartFile file, Class<T> head) throws IOException {
        // 打印 Excel 文件信息
        log.info("[Excel 读取] 开始读取 Excel 文件：fileName={}, fileSize={}",
                file.getOriginalFilename(), file.getSize());

        List<T> list = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        try {
            EasyExcel.read(file.getInputStream(), head, new AnalysisEventListener<T>() {
                // 记录当前行号
                private int rowIndex = 1;

                // 读取表头
                @Override
                public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
                    log.info("[Excel 读取] 解析到表头：{}", headMap);
                }

                // 读取每一行数据
                @Override
                public void invoke(T data, AnalysisContext context) {
                    rowIndex++;
                    log.debug("[Excel 读取] 解析第 {} 行数据：{}", rowIndex, data);

                    // 检查该行是否全部为空
                    if (isAllFieldNull(data)) {
                        log.warn("[Excel 读取] 第 {} 行全部为空，已跳过", rowIndex);
                        return;
                    }

                    list.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext analysisContext) {
                    log.info("[Excel 读取] 解析完成，共读取到 {} 条数据", list.size());
                }

                // 处理异常
                @Override
                public void onException(Exception exception, AnalysisContext context) throws Exception {
                    log.error("[Excel 读取] 第 {} 行解析异常", rowIndex, exception);
                    errorMessages.add(StrUtil.format("第 {} 行解析失败：{}", rowIndex, exception.getMessage()));
                    // 不抛出异常，继续读取下一行
                    // super.onException(exception, context);
                }
            }).sheet().doRead();

            // 如果有错误，抛出异常
            if (!errorMessages.isEmpty()) {
                throw new ServiceException(400, "Excel 解析失败：\n" + String.join("\n", errorMessages));
            }

            return list;
        } catch (ExcelAnalysisException e) {
            log.error("[Excel 读取] Excel 解析异常", e);
            throw new ServiceException(400, "Excel 格式不正确：" + e.getMessage());
        } catch (Exception e) {
            log.error("[Excel 读取] 发生未知异常", e);
            throw new ServiceException(500, "Excel 读取失败：" + e.getMessage());
        }
    }

    /**
     * 判断对象的所有字段是否都为 null
     */
    private static boolean isAllFieldNull(Object obj) {
        if (obj == null) {
            return true;
        }
        try {
            for (java.lang.reflect.Field field : obj.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                if (field.get(obj) != null) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log.error("[Excel 读取] 检查字段是否为空时发生异常", e);
            return true;
        }
    }

    /**
     * 优化的Excel读取工具方法
     */
    public static <T> List<T> readExcelWithBatchProcessing(MultipartFile file, Class<T> clazz) throws IOException {
        // 设置为不自动关闭输入流，以便异步处理
        ExcelReaderBuilder readerBuilder = EasyExcel.read(file.getInputStream())
                .autoCloseStream(false)
                .registerConverter(new LocalDateConverter()) // 自定义日期转换器
                .registerConverter(new CustomBigDecimalConverter()) // 自定义数字转换器
                .headRowNumber(1); // 设置表头行数

        // 使用更高效的异步监听器
        AsyncExcelListener<T> listener = new AsyncExcelListener<>(clazz);
        readerBuilder.registerReadListener(listener)
                .head(clazz)
                .sheet()
                .doRead();

        return listener.getDataList();
    }

}
