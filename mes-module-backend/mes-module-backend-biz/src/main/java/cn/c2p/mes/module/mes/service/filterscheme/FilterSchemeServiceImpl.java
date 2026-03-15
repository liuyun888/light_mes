package cn.c2p.mes.module.mes.service.filterscheme;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.filterscheme.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.filterscheme.FilterSchemeDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.filterscheme.FilterSchemeMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 筛选方案（APP端数据可见范围控制） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class FilterSchemeServiceImpl implements FilterSchemeService {

    @Resource
    private FilterSchemeMapper filterSchemeMapper;

    @Override
    public Long createFilterScheme(FilterSchemeSaveReqVO createReqVO) {
        // 插入
        FilterSchemeDO filterScheme = BeanUtils.toBean(createReqVO, FilterSchemeDO.class);
        filterSchemeMapper.insert(filterScheme);
        // 返回
        return filterScheme.getId();
    }

    @Override
    public void updateFilterScheme(FilterSchemeSaveReqVO updateReqVO) {
        // 校验存在
        validateFilterSchemeExists(updateReqVO.getId());
        // 更新
        FilterSchemeDO updateObj = BeanUtils.toBean(updateReqVO, FilterSchemeDO.class);
        filterSchemeMapper.updateById(updateObj);
    }

    @Override
    public void deleteFilterScheme(Long id) {
        // 校验存在
        validateFilterSchemeExists(id);
        // 删除
        filterSchemeMapper.deleteById(id);
    }

    private void validateFilterSchemeExists(Long id) {
        if (filterSchemeMapper.selectById(id) == null) {
            throw exception(FILTER_SCHEME_NOT_EXISTS);
        }
    }

    @Override
    public FilterSchemeDO getFilterScheme(Long id) {
        return filterSchemeMapper.selectById(id);
    }

    @Override
    public PageResult<FilterSchemeDO> getFilterSchemePage(FilterSchemePageReqVO pageReqVO) {
        return filterSchemeMapper.selectPage(pageReqVO);
    }

}