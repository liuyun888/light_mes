package cn.c2p.mes.framework.common.util.upload;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.util.IdUtil;
import cn.c2p.mes.framework.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

/**
 * 文件工具类
 */
@Slf4j
public class FileUtil {

    /**
     * 允许上传的文件类型
     */
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp",
            "mp4", "avi", "mov",
            "mp3", "wav",
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "pdf",
            "zip", "rar", "7z"
    );

    /**
     * 创建目录
     *
     * @param dirPath 目录路径
     * @return 目录路径
     */
    public static String mkdir(String dirPath) {
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dirPath;
    }

    /**
     * 获取文件扩展名
     *
     * @param fileName 文件名
     * @return 扩展名
     */
    public static String getExtension(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf(".");
        return (dotIndex == -1) ? "" : fileName.substring(dotIndex + 1).toLowerCase();
    }

    /**
     * 检查文件类型是否允许
     *
     * @param fileName 文件名
     * @return 是否允许
     */
    public static boolean isAllowedExtension(String fileName) {
        String extension = getExtension(fileName);
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    /**
     * 生成唯一文件名
     *
     * @param originalFilename 原始文件名
     * @return 新文件名
     */
    public static String generateUniqueFileName(String originalFilename) {
        String extension = getExtension(originalFilename);
        return IdUtil.fastSimpleUUID() + (StringUtils.isNotBlank(extension) ? "." + extension : "");
    }

    /**
     * 保存文件
     *
     * @param file 上传的文件
     * @param path 保存路径
     * @return 文件路径
     */
    public static String saveFile(MultipartFile file, String path) {
        try {
            // 检查文件类型
            if (!isAllowedExtension(file.getOriginalFilename())) {
                throw new ServiceException(500, "不支持的文件类型");
            }

            // 创建目录
            mkdir(path);

            // 生成唯一文件名
            String fileName = generateUniqueFileName(file.getOriginalFilename());
            String filePath = path + File.separator + fileName;

            // 保存文件
            file.transferTo(new File(filePath));
            return fileName;
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new ServiceException(500, "文件保存失败");
        }
    }

    /**
     * 删除文件
     *
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    public static boolean deleteFile(String filePath) {
        if (StringUtils.isBlank(filePath)) {
            return false;
        }
        try {
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("文件删除失败", e);
            return false;
        }
    }

    /**
     * 获取文件大小的可读性表示
     *
     * @param size 文件大小（字节）
     * @return 可读性的文件大小
     */
    public static String getReadableFileSize(long size) {
        if (size <= 0) {
            return "0 B";
        }
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format("%.2f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    /**
     * 获取真实文件类型
     *
     * @param file 文件
     * @return 文件类型
     */
    public static String getRealFileType(MultipartFile file) {
        try {
            return FileTypeUtil.getType(file.getInputStream());
        } catch (IOException e) {
            log.error("获取文件类型失败", e);
            return "";
        }
    }

    /**
     * 获取文件的绝对路径
     *
     * @param relativePath 相对路径
     * @return 绝对路径
     */
    public static String getAbsolutePath(String relativePath) {
        if (StringUtils.isBlank(relativePath)) {
            return "";
        }
        try {
            File file = new File(relativePath);
            return file.getCanonicalPath();
        } catch (IOException e) {
            log.error("获取文件绝对路径失败", e);
            return "";
        }
    }

    /**
     * 获取父目录
     *
     * @param path 文件路径
     * @return 父目录路径
     */
    public static String getParent(String path) {
        if (StringUtils.isBlank(path)) {
            return "";
        }
        File file = new File(path);
        File parent = file.getParentFile();
        return parent != null ? parent.getPath() : "";
    }

    /**
     * 检查文件是否存在
     *
     * @param path 文件路径
     * @return 是否存在
     */
    public static boolean exists(String path) {
        if (StringUtils.isBlank(path)) {
            return false;
        }
        return new File(path).exists();
    }
}