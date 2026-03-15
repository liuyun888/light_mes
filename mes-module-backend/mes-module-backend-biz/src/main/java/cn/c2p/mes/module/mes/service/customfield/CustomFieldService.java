package cn.c2p.mes.module.mes.service.customfield;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.customfield.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customfield.CustomFieldDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 自定义字段配置（各模块扩展字段定义） Service 接口
 *
 * @author QQ
 */
public interface CustomFieldService {

    /**
     * 创建自定义字段配置（各模块扩展字段定义）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomField(@Valid CustomFieldSaveReqVO createReqVO);

    /**
     * 更新自定义字段配置（各模块扩展字段定义）
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomField(@Valid CustomFieldSaveReqVO updateReqVO);

    /**
     * 删除自定义字段配置（各模块扩展字段定义）
     *
     * @param id 编号
     */
    void deleteCustomField(Long id);

    /**
     * 获得自定义字段配置（各模块扩展字段定义）
     *
     * @param id 编号
     * @return 自定义字段配置（各模块扩展字段定义）
     */
    CustomFieldDO getCustomField(Long id);

    /**
     * 获得自定义字段配置（各模块扩展字段定义）分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义字段配置（各模块扩展字段定义）分页
     */
    PageResult<CustomFieldDO> getCustomFieldPage(CustomFieldPageReqVO pageReqVO);

}