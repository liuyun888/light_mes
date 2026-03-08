package cn.c2p.mes.module.backend.service.adminupload;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.c2p.mes.framework.common.exception.ServiceException;
import cn.c2p.mes.framework.common.util.upload.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.lang.*;

@Service
@Slf4j
public class AdminFileService {

    @Value("${upload.path}")
    private String uploadPath;

//    @Value("${upload.max-size:10485760}")
//    private long maxFileSize;

    /**
     * 上传文件
     *
     * @param file 上传文件
     * @return 文件信息
     */
    public Map<String, Object> upload(MultipartFile file) {
        // 校验文件
        validateFile(file);

        try {
            // 生成存储路径
            String dateDir = DateUtil.format(new Date(), "yyyyMMdd");
            String fileName = generateFileName(file.getOriginalFilename());
            String relativePath = dateDir + "/" + fileName;
            String fullPath = uploadPath + "/" + relativePath;

            // 确保目录存在
            FileUtil.mkdir(FileUtil.getParent(fullPath));

            // 保存文件
            file.transferTo(new File(fullPath));

            // 返回文件信息
            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("name", file.getOriginalFilename());
            fileInfo.put("extension", FileUtil.getExtension(file.getOriginalFilename()));
            fileInfo.put("size", file.getSize());
            fileInfo.put("url", relativePath);

            return fileInfo;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new ServiceException(500, "文件上传失败");
        }
    }

    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException(500, "文件不能为空");
        }
//        if (file.getSize() > maxFileSize) {
//            throw new ServiceException(500, "文件大小超过限制");
//        }
        if (!FileUtil.isAllowedExtension(file.getOriginalFilename())) {
            throw new ServiceException(500, "不支持的文件类型");
        }
    }

    /**
     * 生成文件名
     */
    private String generateFileName(String originalFilename) {
        return DateUtil.format(new Date(), "HHmmss") +
                RandomUtil.randomNumbers(4) + "." +
                FileUtil.getExtension(originalFilename);
    }



    /**
     * 删除文件
     *
     * @param fileUrl 文件URL路径
     * @return 删除是否成功
     */
    public boolean deleteFile(String fileUrl) {
        if (StringUtils.isBlank(fileUrl)) {
            log.warn("文件URL为空");
            return false;
        }

        try {
            // 规范化文件路径
            String normalizedUrl = fileUrl.replace("\\", "/");
            String fullPath = uploadPath + "/" + normalizedUrl;
            log.info("尝试删除文件: {}", fullPath);

            File file = new File(fullPath);

            if (!file.exists()) {
                log.warn("文件不存在: {}", fullPath);
                return true;
            }

            if (!file.isFile()) {
                log.error("路径不是文件: {}", fullPath);
                return false;
            }

            // 检查文件权限
            if (!file.canWrite()) {
                log.error("文件没有写入权限: {}", fullPath);
                file.setWritable(true);
            }

            // 尝试多种删除策略
            boolean deleted = file.delete();
            if (!deleted) {
                // 强制垃圾回收以释放系统资源
                System.gc();

                // 短暂延迟后第二次尝试
                Thread.sleep(100);
                deleted = file.delete();

                if (!deleted) {
                    // 最后的方案：安排在JVM退出时删除
                    file.deleteOnExit();
                    log.warn("文件删除已推迟到JVM退出时执行: {}", fullPath);
                    return false;
                }
            }

            // 验证删除结果
            boolean stillExists = file.exists();
            if (stillExists) {
                log.error("删除尝试后文件仍然存在: {}", fullPath);
                return false;
            }

            log.info("文件删除成功: {}", fullPath);
            return true;

        } catch (Exception e) {
            log.error("删除文件时发生异常: {} - {}", fileUrl, e.getMessage(), e);
            return false;
        }
    }
}
