package cn.c2p.mes.module.mes.service.record;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.record.vo.*;
import cn.c2p.mes.module.mes.controller.app.record.vo.AppRecordCreateRespVO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;

/**
 * 报工记录 Service
 */
public interface RecordService {

    Long createRecord(@Valid RecordSaveReqVO createReqVO);

    void updateRecord(@Valid RecordSaveReqVO updateReqVO);

    void deleteRecord(Long id);

    void approveRecord(Long id, String remark);

    void rejectRecord(Long id, String remark);

    void cancelApproveRecord(Long id);

    RecordBatchApproveResultVO batchApproveRecord(List<Long> ids);

    BigDecimal calculateWagePreview(@Valid RecordSaveReqVO previewReqVO);

    PageResult<RecordRespVO> getRecordPage(RecordPageReqVO pageReqVO);

    RecordDetailRespVO getRecordDetail(Long id);

    List<RecordRespVO> exportRecord(RecordPageReqVO pageReqVO);

    RecordImportResultVO batchImportRecord(@Valid List<RecordImportRowVO> rows);

    /**
     * 小程序创建：跳过 PC 端登录人对工序的编辑权限模型，仍校验工单/任务/报工人权限
     */
    AppRecordCreateRespVO createRecordForApp(@Valid RecordSaveReqVO createReqVO, Long loginUserId);

    /**
     * 小程序修改自己的待审批报工
     */
    void updateRecordForApp(@Valid RecordSaveReqVO updateReqVO, Long loginUserId);

    PageResult<RecordRespVO> getMyRecordPage(RecordPageReqVO pageReqVO, Long loginUserId);
}
