package cn.c2p.mes.module.mes.service.wageconfig;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.WageConfigBatchImportResultVO;
import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.WageConfigPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.WageConfigSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import cn.c2p.mes.module.mes.dal.dataobject.wageconfig.WageConfigDO;
import cn.c2p.mes.module.mes.dal.dataobject.wagerule.WageRuleDO;
import cn.c2p.mes.module.mes.dal.mysql.product.ProductMapper;
import cn.c2p.mes.module.mes.dal.mysql.procedure.ProcedureMapper;
import cn.c2p.mes.module.mes.dal.mysql.wageconfig.WageConfigMapper;
import cn.c2p.mes.module.mes.service.wagerule.WageRuleService;
import cn.c2p.mes.module.system.api.user.AdminUserApi;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.BAD_REQUEST;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 绩效工资配置（工价明细） Service 实现类
 */
@Service
@Validated
public class WageConfigServiceImpl implements WageConfigService {

    @Resource
    private WageConfigMapper wageConfigMapper;
    @Resource
    private WageRuleService wageRuleService;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private ProcedureMapper procedureMapper;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createWageConfig(WageConfigSaveReqVO createReqVO) {
        WageRuleDO active = wageRuleService.getActiveRule();
        if (active == null) {
            throw exception(WAGE_RULE_NOT_ACTIVE);
        }
        List<String> dims = WageConfigDimensionHelper.parseDimensions(active);
        WageConfigSaveReqVO vo = BeanUtils.toBean(createReqVO, WageConfigSaveReqVO.class);
        WageConfigDimensionHelper.applyDimensionNulls(vo, dims);
        validateDimensionRefs(vo, dims);
        validateUnitPrice(vo);
        if (wageConfigMapper.selectCountByDimensions(vo.getProductId(), vo.getProcedureId(), vo.getUserId(), null) > 0) {
            throw exception(WAGE_CONFIG_DUPLICATE);
        }
        WageConfigDO wageConfig = BeanUtils.toBean(vo, WageConfigDO.class);
        wageConfigMapper.insert(wageConfig);
        return wageConfig.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWageConfig(WageConfigSaveReqVO updateReqVO) {
        validateWageConfigExists(updateReqVO.getId());
        WageRuleDO active = wageRuleService.getActiveRule();
        if (active == null) {
            throw exception(WAGE_RULE_NOT_ACTIVE);
        }
        List<String> dims = WageConfigDimensionHelper.parseDimensions(active);
        WageConfigSaveReqVO vo = BeanUtils.toBean(updateReqVO, WageConfigSaveReqVO.class);
        WageConfigDimensionHelper.applyDimensionNulls(vo, dims);
        validateDimensionRefs(vo, dims);
        validateUnitPrice(vo);
        if (wageConfigMapper.selectCountByDimensions(vo.getProductId(), vo.getProcedureId(), vo.getUserId(), vo.getId()) > 0) {
            throw exception(WAGE_CONFIG_DUPLICATE);
        }
        WageConfigDO updateObj = BeanUtils.toBean(vo, WageConfigDO.class);
        wageConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteWageConfig(Long id) {
        validateWageConfigExists(id);
        wageConfigMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAllWageConfig() {
        wageConfigMapper.delete(new LambdaQueryWrapperX<WageConfigDO>());
    }

    @Override
    public WageConfigBatchImportResultVO batchImportWageConfig(List<WageConfigSaveReqVO> rows) {
        if (rows == null || rows.isEmpty()) {
            return WageConfigBatchImportResultVO.empty();
        }
        int ok = 0;
        List<String> fails = new ArrayList<>();
        int line = 0;
        for (WageConfigSaveReqVO row : rows) {
            line++;
            try {
                row.setId(null);
                createWageConfig(row);
                ok++;
            } catch (Exception e) {
                fails.add("第" + line + "行：" + e.getMessage());
            }
        }
        return WageConfigBatchImportResultVO.builder()
                .successCount(ok)
                .failCount(fails.size())
                .failList(fails)
                .build();
    }

    private void validateUnitPrice(WageConfigSaveReqVO vo) {
        if (vo.getUnitPrice() == null || vo.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(BAD_REQUEST);
        }
    }

    private void validateDimensionRefs(WageConfigSaveReqVO vo, List<String> dims) {
        if (dims.contains("product")) {
            if (vo.getProductId() == null) {
                throw exception(BAD_REQUEST);
            }
            ProductDO p = productMapper.selectById(vo.getProductId());
            if (p == null) {
                throw exception(PRODUCT_NOT_EXISTS);
            }
        }
        if (dims.contains("procedure")) {
            if (vo.getProcedureId() == null) {
                throw exception(BAD_REQUEST);
            }
            ProcedureDO proc = procedureMapper.selectById(vo.getProcedureId());
            if (proc == null) {
                throw exception(PROCEDURE_NOT_EXISTS);
            }
        }
        if (dims.contains("user")) {
            if (vo.getUserId() == null) {
                throw exception(BAD_REQUEST);
            }
            adminUserApi.validateUserList(java.util.Collections.singleton(vo.getUserId()));
        }
    }

    private void validateWageConfigExists(Long id) {
        if (wageConfigMapper.selectById(id) == null) {
            throw exception(WAGE_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public WageConfigDO getWageConfig(Long id) {
        return wageConfigMapper.selectById(id);
    }

    @Override
    public PageResult<WageConfigDO> getWageConfigPage(WageConfigPageReqVO pageReqVO) {
        return wageConfigMapper.selectPage(pageReqVO);
    }

}
