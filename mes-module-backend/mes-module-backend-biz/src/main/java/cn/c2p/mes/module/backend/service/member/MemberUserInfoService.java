package cn.c2p.mes.module.backend.service.member;

import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberUserInfoRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberUserInfoUpdateReqVO;

/**
 * 会员端用户信息 Service 接口
 */
public interface MemberUserInfoService {

    /**
     * 根据用户ID获取当前用户信息（会员端）
     *
     * @param userId 用户ID
     * @return 用户信息，不存在返回 null
     */
    MemberUserInfoRespVO getCurrentUserInfo(Long userId);

    /**
     * 更新用户信息
     *
     * @param reqVO 更新请求
     */
    void updateUserInfo(MemberUserInfoUpdateReqVO reqVO);

    /**
     * 人脸识别校验失败时，将当前用户的签约状态、人脸状态置为未签约、未人脸
     *
     * @param userId 用户ID
     */
    void resetFaceAndContractStatus(Long userId);
}
