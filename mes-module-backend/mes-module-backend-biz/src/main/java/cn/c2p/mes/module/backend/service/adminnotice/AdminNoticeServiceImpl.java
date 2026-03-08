package cn.c2p.mes.module.backend.service.adminnotice;

import cn.c2p.mes.framework.web.core.util.WebFrameworkUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import cn.c2p.mes.module.backend.controller.admin.adminnotice.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminnotice.AdminNoticeDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.adminnotice.AdminNoticeMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 消息通知 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class AdminNoticeServiceImpl implements AdminNoticeService {

    @Resource
    private AdminNoticeMapper adminNoticeMapper;

    @Override
    public Integer createAdminNotice(AdminNoticeSaveReqVO createReqVO) {
        // 插入
        AdminNoticeDO adminNotice = BeanUtils.toBean(createReqVO, AdminNoticeDO.class);
        adminNoticeMapper.insert(adminNotice);
        // 返回
        return adminNotice.getId();
    }

    @Override
    public void updateAdminNotice(AdminNoticeSaveReqVO updateReqVO) {
        // 校验存在
        validateAdminNoticeExists(updateReqVO.getId());
        // 更新
        AdminNoticeDO updateObj = BeanUtils.toBean(updateReqVO, AdminNoticeDO.class);
        adminNoticeMapper.updateById(updateObj);
    }

    @Override
    public void deleteAdminNotice(Integer id) {
        // 校验存在
        validateAdminNoticeExists(id);
        // 删除
        adminNoticeMapper.deleteById(id);
    }

    private void validateAdminNoticeExists(Integer id) {
        if (adminNoticeMapper.selectById(id) == null) {
            throw exception(ADMIN_NOTICE_NOT_EXISTS);
        }
    }

    @Override
    public AdminNoticeDO getAdminNotice(Integer id) {
        return adminNoticeMapper.selectById(id);
    }

    @Override
    public PageResult<AdminNoticeDO> getAdminNoticePage(AdminNoticePageReqVO pageReqVO) {
        if(null == WebFrameworkUtils.getLoginUserId()){
            return null;
        }

        return adminNoticeMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateAll() {
        UpdateWrapper<AdminNoticeDO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("uid", WebFrameworkUtils.getLoginUserId().intValue());
        updateWrapper.set("isread", 1);
        adminNoticeMapper.update(updateWrapper);
    }

    @Override
    public void deleteAll(String ids) {
        // 使用 split() 方法按逗号分割字符串
        String[] strArray = ids.split(",");

        // 将数组转换为列表
        List<String> list = Arrays.asList(strArray);
        adminNoticeMapper.deleteByIds(list);
    }

}