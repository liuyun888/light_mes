package cn.c2p.mes.module.mes.service.procedure;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.procedure.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 工序定义 Service 接口
 *
 * @author QQ
 */
public interface ProcedureService {

    /**
     * 创建工序定义
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcedure(@Valid ProcedureSaveReqVO createReqVO);

    /**
     * 更新工序定义
     *
     * @param updateReqVO 更新信息
     */
    void updateProcedure(@Valid ProcedureSaveReqVO updateReqVO);

    /**
     * 删除工序定义
     *
     * @param id 编号
     */
    void deleteProcedure(Long id);

    /**
     * 获得工序定义
     *
     * @param id 编号
     * @return 工序定义
     */
    ProcedureDO getProcedure(Long id);

    /**
     * 获得工序定义分页
     *
     * @param pageReqVO 分页查询
     * @return 工序定义分页
     */
    PageResult<ProcedureDO> getProcedurePage(ProcedurePageReqVO pageReqVO);

}