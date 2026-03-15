package cn.c2p.mes.module.mes.service.customformitem;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.customformitem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customformitem.CustomFormItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 自定义表单明细（每行对应一个工单） Service 接口
 *
 * @author QQ
 */
public interface CustomFormItemService {

    /**
     * 创建自定义表单明细（每行对应一个工单）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomFormItem(@Valid CustomFormItemSaveReqVO createReqVO);

    /**
     * 更新自定义表单明细（每行对应一个工单）
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomFormItem(@Valid CustomFormItemSaveReqVO updateReqVO);

    /**
     * 删除自定义表单明细（每行对应一个工单）
     *
     * @param id 编号
     */
    void deleteCustomFormItem(Long id);

    /**
     * 获得自定义表单明细（每行对应一个工单）
     *
     * @param id 编号
     * @return 自定义表单明细（每行对应一个工单）
     */
    CustomFormItemDO getCustomFormItem(Long id);

    /**
     * 获得自定义表单明细（每行对应一个工单）分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义表单明细（每行对应一个工单）分页
     */
    PageResult<CustomFormItemDO> getCustomFormItemPage(CustomFormItemPageReqVO pageReqVO);

}