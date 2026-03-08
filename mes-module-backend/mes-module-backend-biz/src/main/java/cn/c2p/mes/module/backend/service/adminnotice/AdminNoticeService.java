package cn.c2p.mes.module.backend.service.adminnotice;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.adminnotice.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminnotice.AdminNoticeDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 消息通知 Service 接口
 *
 * @author QQ
 */
public interface AdminNoticeService {

    /**
     * 创建消息通知
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createAdminNotice(@Valid AdminNoticeSaveReqVO createReqVO);

    /**
     * 更新消息通知
     *
     * @param updateReqVO 更新信息
     */
    void updateAdminNotice(@Valid AdminNoticeSaveReqVO updateReqVO);

    /**
     * 删除消息通知
     *
     * @param id 编号
     */
    void deleteAdminNotice(Integer id);

    /**
     * 获得消息通知
     *
     * @param id 编号
     * @return 消息通知
     */
    AdminNoticeDO getAdminNotice(Integer id);

    /**
     * 获得消息通知分页
     *
     * @param pageReqVO 分页查询
     * @return 消息通知分页
     */
    PageResult<AdminNoticeDO> getAdminNoticePage(AdminNoticePageReqVO pageReqVO);

    void updateAll();

    void deleteAll(String ids);

}