package cn.c2p.mes.module.mes.service.record;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.record.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.record.RecordDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 报工记录 Service 接口
 *
 * @author QQ
 */
public interface RecordService {

    /**
     * 创建报工记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRecord(@Valid RecordSaveReqVO createReqVO);

    /**
     * 更新报工记录
     *
     * @param updateReqVO 更新信息
     */
    void updateRecord(@Valid RecordSaveReqVO updateReqVO);

    /**
     * 删除报工记录
     *
     * @param id 编号
     */
    void deleteRecord(Long id);

    /**
     * 获得报工记录
     *
     * @param id 编号
     * @return 报工记录
     */
    RecordDO getRecord(Long id);

    /**
     * 获得报工记录分页
     *
     * @param pageReqVO 分页查询
     * @return 报工记录分页
     */
    PageResult<RecordDO> getRecordPage(RecordPageReqVO pageReqVO);

}