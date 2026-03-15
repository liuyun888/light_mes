package cn.c2p.mes.module.mes.service.customformconfig;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.customformconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customformconfig.CustomFormConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 自定义表单配置（功能开关） Service 接口
 *
 * @author QQ
 */
public interface CustomFormConfigService {

    /**
     * 创建自定义表单配置（功能开关）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomFormConfig(@Valid CustomFormConfigSaveReqVO createReqVO);

    /**
     * 更新自定义表单配置（功能开关）
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomFormConfig(@Valid CustomFormConfigSaveReqVO updateReqVO);

    /**
     * 删除自定义表单配置（功能开关）
     *
     * @param id 编号
     */
    void deleteCustomFormConfig(Long id);

    /**
     * 获得自定义表单配置（功能开关）
     *
     * @param id 编号
     * @return 自定义表单配置（功能开关）
     */
    CustomFormConfigDO getCustomFormConfig(Long id);

    /**
     * 获得自定义表单配置（功能开关）分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义表单配置（功能开关）分页
     */
    PageResult<CustomFormConfigDO> getCustomFormConfigPage(CustomFormConfigPageReqVO pageReqVO);

}