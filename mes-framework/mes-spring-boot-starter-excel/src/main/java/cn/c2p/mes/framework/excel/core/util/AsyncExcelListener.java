package cn.c2p.mes.framework.excel.core.util;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 异步Excel读取监听器，提高大文件读取性能
 */
public class AsyncExcelListener<T> extends AnalysisEventListener<T> {
    private final List<T> dataList = new CopyOnWriteArrayList<>();
    private final Class<T> clazz;

    public AsyncExcelListener(Class<T> clazz) {
        this.clazz = clazz;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        dataList.add(data);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 完成处理
    }

    public List<T> getDataList() {
        return dataList;
    }
}
