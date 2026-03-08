package cn.c2p.mes.module.backend.service.displaycolumns;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import cn.c2p.mes.framework.security.core.LoginUser;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsRespVO;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsSaveReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.displaycolumns.DisplayColumnsDO;
import cn.c2p.mes.module.backend.dal.mysql.displaycolumns.DisplayColumnsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.DISPLAY_COLUMNS_NOT_EXISTS;

/**
 * 用户显示列设置 Service 实现类
 *
 * @author ZYQ
 */
@Service
@Validated
public class DisplayColumnsServiceImpl implements DisplayColumnsService {

    @Resource
    private DisplayColumnsMapper displayColumnsMapper;

    @Override
    public Long createDisplayColumns(DisplayColumnsSaveReqVO createReqVO) {
        // 插入
        DisplayColumnsDO displayColumns = BeanUtils.toBean(createReqVO, DisplayColumnsDO.class);
        displayColumnsMapper.insert(displayColumns);
        // 返回
        return displayColumns.getId();
    }

    @Override
    public void updateDisplayColumns(DisplayColumnsSaveReqVO updateReqVO) {
        // 校验存在
        validateDisplayColumnsExists(updateReqVO.getId());
        // 更新
        DisplayColumnsDO updateObj = BeanUtils.toBean(updateReqVO, DisplayColumnsDO.class);
        displayColumnsMapper.updateById(updateObj);
    }

    @Override
    public void deleteDisplayColumns(Long id) {
        // 校验存在
        validateDisplayColumnsExists(id);
        // 删除
        displayColumnsMapper.deleteById(id);
    }

    private void validateDisplayColumnsExists(Long id) {
        if (displayColumnsMapper.selectById(id) == null) {
            throw exception(DISPLAY_COLUMNS_NOT_EXISTS);
        }
    }

    @Override
    public DisplayColumnsDO getDisplayColumns(Long id) {
        return displayColumnsMapper.selectById(id);
    }

    @Override
    public PageResult<DisplayColumnsDO> getDisplayColumnsPage(DisplayColumnsPageReqVO pageReqVO) {
        return displayColumnsMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDisplayColumns(DisplayColumnsSaveReqVO createReqVO) {
        // 获取当前登录用户
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        // 根据当前登录用户查询列表设置
        DisplayColumnsDO displayColumns = displayColumnsMapper.selectOne(new LambdaQueryWrapper<DisplayColumnsDO>()
                .eq(DisplayColumnsDO::getApiKey, createReqVO.getApiKey()).eq(BaseDO::getUpdater, loginUser.getId()).last("limit 1"));
        if (displayColumns != null) {
            displayColumns.setContent(createReqVO.getContent());
            displayColumnsMapper.updateById(displayColumns);
        } else if (displayColumns == null) {
            DisplayColumnsDO displayColumnsDO = BeanUtils.toBean(createReqVO, DisplayColumnsDO.class);
            displayColumnsMapper.insert(displayColumnsDO);
        }
    }

    @Override
    public DisplayColumnsRespVO getDisplayColumnsByKey(String apiKey) {
        // 获取当前登录用户
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        DisplayColumnsDO displayColumns = displayColumnsMapper.selectOne(new LambdaQueryWrapper<DisplayColumnsDO>()
                .eq(DisplayColumnsDO::getApiKey, apiKey).eq(BaseDO::getUpdater, loginUser.getId()).last("limit 1"));
        if (displayColumns != null) {
            return BeanUtils.toBean(displayColumns, DisplayColumnsRespVO.class);
        }
        return null;
    }
}