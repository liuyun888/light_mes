package cn.c2p.mes.module.mes.service.defectitem;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.defectitem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.defectitem.DefectItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 不良品项 Service 接口
 *
 * @author QQ
 */
public interface DefectItemService {

    /**
     * 创建不良品项
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDefectItem(@Valid DefectItemSaveReqVO createReqVO);

    /**
     * 更新不良品项
     *
     * @param updateReqVO 更新信息
     */
    void updateDefectItem(@Valid DefectItemSaveReqVO updateReqVO);

    /**
     * 删除不良品项
     *
     * @param id 编号
     */
    void deleteDefectItem(Long id);

    /**
     * 获得不良品项
     *
     * @param id 编号
     * @return 不良品项
     */
    DefectItemDO getDefectItem(Long id);

    /**
     * 获得不良品项分页
     *
     * @param pageReqVO 分页查询
     * @return 不良品项分页
     */
    PageResult<DefectItemDO> getDefectItemPage(DefectItemPageReqVO pageReqVO);

}