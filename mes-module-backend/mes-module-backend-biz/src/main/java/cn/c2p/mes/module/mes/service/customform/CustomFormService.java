package cn.c2p.mes.module.mes.service.customform;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.customform.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customform.CustomFormDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 自定义表单单据（批量工单来源） Service 接口
 *
 * @author QQ
 */
public interface CustomFormService {

    /**
     * 创建自定义表单单据（批量工单来源）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomForm(@Valid CustomFormSaveReqVO createReqVO);

    /**
     * 更新自定义表单单据（批量工单来源）
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomForm(@Valid CustomFormSaveReqVO updateReqVO);

    /**
     * 删除自定义表单单据（批量工单来源）
     *
     * @param id 编号
     */
    void deleteCustomForm(Long id);

    /**
     * 获得自定义表单单据（批量工单来源）
     *
     * @param id 编号
     * @return 自定义表单单据（批量工单来源）
     */
    CustomFormDO getCustomForm(Long id);

    /**
     * 获得自定义表单单据（批量工单来源）分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义表单单据（批量工单来源）分页
     */
    PageResult<CustomFormDO> getCustomFormPage(CustomFormPageReqVO pageReqVO);

}