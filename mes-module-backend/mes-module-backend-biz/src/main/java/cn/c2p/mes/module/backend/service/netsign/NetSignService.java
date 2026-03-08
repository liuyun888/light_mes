package cn.c2p.mes.module.backend.service.netsign;

import cn.c2p.mes.module.backend.controller.admin.member.vo.netsign.*;

/**
 * 电子签章服务接口
 */
public interface NetSignService {

    /**
     * 添加个人用户（完成身份证上传）
     *
     * @param reqVO 添加用户请求
     * @return 印章编号
     */
    String addPersonalUser(AddPersonalUserReqVO reqVO);

    /**
     * 创建待签署文件
     *
     * @param reqVO 创建合同请求
     * @return 合同预览链接
     */
    String createContract(CreateContractReqVO reqVO);

    /**
     * 添加签署方
     *
     * @param reqVO 添加签署方请求
     * @return 签署链接
     */
    String addSigner(AddSignerReqVO reqVO);

    /**
     * 下载合同
     *
     * @param contractNo 合同编号
     * @return 合同文件base64数据
     */
    String downloadContract(String contractNo);

    /**
     * 完成签约流程（包含：添加用户、创建合同、添加签署方）
     *
     * @param userId 用户ID
     * @return 签署链接
     */
    String completeSignFlow(Long userId);

    /**
     * 完成签约流程（支持爱签平台认证模式：传入实名认证流水号）
     *
     * @param userId 用户ID
     * @param serialNo 爱签实名认证流水号（测试环境通常必传：先调爱签实名认证接口完成认证后获得）
     * @return 签署链接
     */
    String completeSignFlow(Long userId, String serialNo);

    /**
     * 个人人脸活体认证：获取爱签人脸认证 H5 链接与流水号（微信小程序 faceAuthMode=4）
     *
     * @param realName 真实姓名
     * @param idCardNo 身份证号
     * @return [faceUrl, serialNo]，serialNo 用于后续添加个人用户（V2）
     */
    PersonFaceAuthResult getPersonFaceAuthUrl(String realName, String idCardNo);

    /**
     * 凭实名认证流水号添加个人用户（V2），并可选更新本系统用户实名信息
     *
     * @param userId 用户ID
     * @param serialNo 爱签人脸活体认证返回的流水号
     * @param realName 可选，更新到本系统用户表
     * @param idCardNumber 可选，更新到本系统用户表
     * @param mobile 可选，更新到本系统用户表
     * @param bankCardNo 可选，更新到本系统用户表（加密存储）
     * @param openBank 可选，开户行，更新到本系统用户表
     */
    void addPersonalUserBySerial(Long userId, String serialNo, String realName, String idCardNumber, String mobile, String bankCardNo, String openBank);

    /**
     * 下载合同并上传到S3，保存URL到用户表
     *
     * @param userId 用户ID
     * @return S3文件URL
     */
    String downloadAndUploadContract(Long userId);
}
