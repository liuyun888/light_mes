package cn.c2p.mes.module.infra.framework.file.core.client.sftp;

/**
 * SFTP错误代码工具类
 */
public class SftpErrorCodes {
    public static final int SSH_FX_OK = 0;                    // 成功
    public static final int SSH_FX_NO_SUCH_FILE = 2;         // 文件不存在
    public static final int SSH_FX_PERMISSION_DENIED = 3;    // 权限被拒绝
    public static final int SSH_FX_FAILURE = 4;              // 一般性失败
    public static final int SSH_FX_BAD_MESSAGE = 5;          // 消息格式错误
    public static final int SSH_FX_FILE_ALREADY_EXISTS = 11; // 文件已存在

    public static String getErrorDescription(int errorCode) {
        switch (errorCode) {
            case SSH_FX_OK:
                return "操作成功";
            case SSH_FX_NO_SUCH_FILE:
                return "文件或目录不存在";
            case SSH_FX_PERMISSION_DENIED:
                return "权限被拒绝";
            case SSH_FX_FAILURE:
                return "一般性失败";
            case SSH_FX_BAD_MESSAGE:
                return "消息格式错误（通常是路径格式问题）";
            case SSH_FX_FILE_ALREADY_EXISTS:
                return "文件已存在";
            default:
                return "未知错误代码: " + errorCode;
        }
    }
}