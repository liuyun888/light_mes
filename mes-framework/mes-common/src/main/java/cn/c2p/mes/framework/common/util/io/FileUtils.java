package cn.c2p.mes.framework.common.util.io;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.SneakyThrows;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * 文件工具类
 *
 * @author lyk
 */
public class FileUtils {

    /**
     * 创建临时文件
     * 该文件会在 JVM 退出时，进行删除
     *
     * @param data 文件内容
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile(String data) {
        File file = createTempFile();
        // 写入内容
        FileUtil.writeUtf8String(data, file);
        return file;
    }

    /**
     * 创建临时文件
     * 该文件会在 JVM 退出时，进行删除
     *
     * @param data 文件内容
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile(byte[] data) {
        File file = createTempFile();
        // 写入内容
        FileUtil.writeBytes(data, file);
        return file;
    }

    /**
     * 创建临时文件，无内容
     * 该文件会在 JVM 退出时，进行删除
     *
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile() {
        // 创建文件，通过 UUID 保证唯一
        File file = File.createTempFile(IdUtil.simpleUUID(), null);
        // 标记 JVM 退出时，自动删除
        file.deleteOnExit();
        return file;
    }

//    /**
//     * 生成文件路径
//     *
//     * @param content      文件内容
//     * @param originalName 原始文件名
//     * @return path，唯一不可重复
//     */
//    public static String generatePath(byte[] content, String originalName) {
//        String sha256Hex = DigestUtil.sha256Hex(content);
//        // 情况一：如果存在 name，则优先使用 name 的后缀
//        if (StrUtil.isNotBlank(originalName)) {
//            String extName = FileNameUtil.extName(originalName);
////            return StrUtil.isBlank(extName) ? sha256Hex : sha256Hex + "." + extName;
//            String currentYearMonth = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
//
//            return StrUtil.isBlank(extName) ? currentYearMonth + "/" + FileNameUtil.mainName(originalName) + "_" + sha256Hex : currentYearMonth + "/" + FileNameUtil.mainName(originalName) + "_" + sha256Hex + "." + extName;
//        }
//        // 情况二：基于 content 计算
//        return sha256Hex + '.' + FileTypeUtil.getType(new ByteArrayInputStream(content));
//    }

    /**
     * 生成文件路径（确保使用Unix风格分隔符）
     *
     * @param content      文件内容
     * @param originalName 原始文件名
     * @return path，唯一不可重复，使用Unix风格路径分隔符
     */
    public static String generatePath(byte[] content, String originalName) {
        String sha256Hex = DigestUtil.sha256Hex(content);

        if (StrUtil.isNotBlank(originalName)) {
            String extName = FileNameUtil.extName(originalName);
            String currentYearMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

            if ("zip".equals(extName)) {
                String fileName = FileNameUtil.mainName(originalName).replaceAll("\\s+", "") + "_" + sha256Hex + "." + extName;

                // 重要：确保使用Unix风格的路径分隔符
                return "batch/" + currentYearMonth + "/" + fileName;
            } else {
                String fileName = StrUtil.isBlank(extName) ?
                        FileNameUtil.mainName(originalName).replaceAll("\\s+", "") + "_" + sha256Hex :
                        FileNameUtil.mainName(originalName).replaceAll("\\s+", "") + "_" + sha256Hex + "." + extName;

                // 重要：确保使用Unix风格的路径分隔符
                return currentYearMonth + "/" + fileName;
            }

        }

        // 情况二：基于 content 计算
        return sha256Hex + '.' + FileTypeUtil.getType(new ByteArrayInputStream(content));
    }

}
