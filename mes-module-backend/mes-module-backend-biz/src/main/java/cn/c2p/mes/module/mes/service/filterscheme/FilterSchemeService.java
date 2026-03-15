package cn.c2p.mes.module.mes.service.filterscheme;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.filterscheme.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.filterscheme.FilterSchemeDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 筛选方案（APP端数据可见范围控制） Service 接口
 *
 * @author QQ
 */
public interface FilterSchemeService {

    /**
     * 创建筛选方案（APP端数据可见范围控制）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFilterScheme(@Valid FilterSchemeSaveReqVO createReqVO);

    /**
     * 更新筛选方案（APP端数据可见范围控制）
     *
     * @param updateReqVO 更新信息
     */
    void updateFilterScheme(@Valid FilterSchemeSaveReqVO updateReqVO);

    /**
     * 删除筛选方案（APP端数据可见范围控制）
     *
     * @param id 编号
     */
    void deleteFilterScheme(Long id);

    /**
     * 获得筛选方案（APP端数据可见范围控制）
     *
     * @param id 编号
     * @return 筛选方案（APP端数据可见范围控制）
     */
    FilterSchemeDO getFilterScheme(Long id);

    /**
     * 获得筛选方案（APP端数据可见范围控制）分页
     *
     * @param pageReqVO 分页查询
     * @return 筛选方案（APP端数据可见范围控制）分页
     */
    PageResult<FilterSchemeDO> getFilterSchemePage(FilterSchemePageReqVO pageReqVO);

}