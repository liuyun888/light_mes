package cn.c2p.mes.module.infra.framework.file.core.client.sftp;

import cn.hutool.core.io.FileUtil;
import cn.c2p.mes.framework.common.util.io.FileUtils;
import cn.c2p.mes.module.infra.framework.file.core.client.AbstractFileClient;
import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 线程安全的SFTP文件客户端
 * 解决路径分隔符和并发访问问题
 */
@Slf4j
public class SftpFileClient extends AbstractFileClient<SftpFileClientConfig> {

    // 为每个线程维护独立的SFTP连接
    private final ThreadLocal<SftpConnection> connectionThreadLocal = new ThreadLocal<>();
    private final ConcurrentHashMap<Long, SftpConnection> connectionPool = new ConcurrentHashMap<>();
    private final ReentrantLock poolLock = new ReentrantLock();

    // 连接配置
    private static final int CONNECT_TIMEOUT = 30000;
    private static final int SESSION_TIMEOUT = 60000;
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final int MAX_POOL_SIZE = 10;

    public SftpFileClient(Long id, SftpFileClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
        // 确保basePath使用正确的Unix路径分隔符
        String basePath = config.getBasePath();
        if (basePath != null) {
            // 统一转换为Unix风格的路径分隔符
            basePath = basePath.replace('\\', '/');
            // 确保以/结尾
            if (!basePath.endsWith("/")) {
                basePath = basePath + "/";
            }
            config.setBasePath(basePath);
        }

        log.info("SFTP客户端初始化完成，basePath: {}", config.getBasePath());
    }

    /**
     * SFTP连接封装类
     */
    private static class SftpConnection {
        private Session session;
        private ChannelSftp sftpChannel;
        private long lastUsed;

        public SftpConnection(Session session, ChannelSftp sftpChannel) {
            this.session = session;
            this.sftpChannel = sftpChannel;
            this.lastUsed = System.currentTimeMillis();
        }

        public boolean isValid() {
            return session != null && session.isConnected() &&
                   sftpChannel != null && sftpChannel.isConnected() &&
                   !sftpChannel.isClosed();
        }

        public void close() {
            try {
                if (sftpChannel != null && sftpChannel.isConnected()) {
                    sftpChannel.disconnect();
                }
            } catch (Exception e) {
                log.warn("关闭SFTP通道异常", e);
            }

            try {
                if (session != null && session.isConnected()) {
                    session.disconnect();
                }
            } catch (Exception e) {
                log.warn("关闭SSH会话异常", e);
            }
        }
    }

    /**
     * 获取SFTP连接（每个线程使用独立连接）
     */
    private SftpConnection getSftpConnection() {
        SftpConnection connection = connectionThreadLocal.get();

        if (connection != null && connection.isValid()) {
            connection.lastUsed = System.currentTimeMillis();
            return connection;
        }

        connection = createNewConnection();
        connectionThreadLocal.set(connection);
        return connection;
    }

    /**
     * 创建新的SFTP连接
     */
    private SftpConnection createNewConnection() {
        int attempts = 0;
        Exception lastException = null;

        while (attempts < MAX_RETRY_ATTEMPTS) {
            try {
                attempts++;
                log.debug("创建SFTP连接 (第{}次): {}:{}", attempts, config.getHost(), config.getPort());

                JSch jsch = new JSch();
                Session session = jsch.getSession(config.getUsername(), config.getHost(), config.getPort());
                session.setPassword(config.getPassword());

                Properties sessionConfig = new Properties();
                sessionConfig.put("StrictHostKeyChecking", "no");
                sessionConfig.put("UserKnownHostsFile", "/dev/null");
                sessionConfig.put("PreferredAuthentications", "password");
                session.setConfig(sessionConfig);
                session.setTimeout(SESSION_TIMEOUT);

                session.connect(CONNECT_TIMEOUT);

                if (!session.isConnected()) {
                    throw new RuntimeException("SSH会话连接失败");
                }

                Channel channel = session.openChannel("sftp");
                channel.connect(CONNECT_TIMEOUT);

                if (!channel.isConnected()) {
                    session.disconnect();
                    throw new RuntimeException("SFTP通道连接失败");
                }

                ChannelSftp sftpChannel = (ChannelSftp) channel;
                sftpChannel.pwd(); // 测试连接

                log.debug("SFTP连接创建成功: {}:{}", config.getHost(), config.getPort());
                return new SftpConnection(session, sftpChannel);

            } catch (Exception e) {
                lastException = e;
                log.warn("SFTP连接创建失败 (第{}次尝试): {}", attempts, e.getMessage());

                if (attempts < MAX_RETRY_ATTEMPTS) {
                    try {
                        Thread.sleep(1000 * attempts);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        throw new RuntimeException("SFTP连接创建失败", lastException);
    }

    @Override
    public String upload(byte[] content, String path, String type) {
        return executeWithRetry(() -> {
            // 标准化路径
            String normalizedPath = normalizePath(path);
            String filePath = buildFilePath(normalizedPath);

            // 记录上传路径信息
            log.info("上传文件: 原始路径=[{}], 标准化路径=[{}], 最终路径=[{}]",
                    path, normalizedPath, filePath);

            File tempFile = FileUtils.createTempFile(content);

            try {
                SftpConnection connection = getSftpConnection();

                // 确保目录存在
                ensureDirectoryExists(connection.sftpChannel, filePath);

                // 执行上传
                try (FileInputStream fis = new FileInputStream(tempFile)) {
                    connection.sftpChannel.put(fis, filePath, ChannelSftp.OVERWRITE);
                }

                // 验证文件是否上传成功
                if (!fileExists(connection.sftpChannel, filePath)) {
                    throw new RuntimeException("文件上传后验证失败，文件不存在: " + filePath);
                }

                log.info("文件上传成功: {}", filePath);
                return super.formatFileUrl(config.getDomain(), normalizedPath);

            } finally {
                if (tempFile.exists()) {
                    tempFile.delete();
                }
            }
        }, "上传文件", path);
    }

    @Override
    public void delete(String path) {
        executeWithRetry(() -> {
            String normalizedPath = normalizePath(path);
            String filePath = buildFilePath(normalizedPath);

            log.info("删除文件: 原始路径=[{}], 标准化路径=[{}], 最终路径=[{}]",
                    path, normalizedPath, filePath);

            SftpConnection connection = getSftpConnection();

            try {
                connection.sftpChannel.rm(filePath);
                log.info("文件删除成功: {}", filePath);
            } catch (SftpException e) {
                if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                    log.warn("要删除的文件不存在: {}", filePath);
                } else {
                    throw e;
                }
            }

            return null;
        }, "删除文件", path);
    }

    @Override
    public byte[] getContent(String path) {
        return executeWithRetry(() -> {
            String normalizedPath = normalizePath(path);
            String filePath = buildFilePath(normalizedPath);

            log.info("下载文件: 原始路径=[{}], 标准化路径=[{}], 最终路径=[{}]",
                    path, normalizedPath, filePath);

            SftpConnection connection = getSftpConnection();

            // 先检查文件是否存在
            if (!fileExists(connection.sftpChannel, filePath)) {
                log.error("文件不存在: {}", filePath);

                // 尝试列出父目录内容进行调试
                String parentDir = getParentDirectory(filePath);
                if (parentDir != null) {
                    listDirectoryContents(connection.sftpChannel, parentDir);
                }

                throw new RuntimeException("文件不存在: " + filePath);
            }

            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                connection.sftpChannel.get(filePath, baos);
                log.info("文件下载成功: {}", filePath);
                return baos.toByteArray();
            } catch (IOException e) {
                throw new RuntimeException("读取文件内容失败", e);
            }
        }, "下载文件", path);
    }

    /**
     * 标准化路径 - 核心方法！
     */
    private String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }

        // 1. 将所有反斜杠转换为正斜杠
        String normalized = path.replace('\\', '/');

        // 2. 移除开头的斜杠（如果有的话）
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }

        // 3. 处理连续的斜杠
        normalized = normalized.replaceAll("/+", "/");

        return normalized;
    }

    /**
     * 构建完整的文件路径
     */
    private String buildFilePath(String normalizedPath) {
        if (normalizedPath == null || normalizedPath.isEmpty()) {
            return config.getBasePath();
        }

        String basePath = config.getBasePath();
        if (basePath == null || basePath.isEmpty()) {
            basePath = "/";
        }

        // 确保basePath以/结尾
        if (!basePath.endsWith("/")) {
            basePath = basePath + "/";
        }

        return basePath + normalizedPath;
    }

    /**
     * 检查文件是否存在
     */
    private boolean fileExists(ChannelSftp channel, String filePath) {
        try {
            SftpATTRS attrs = channel.stat(filePath);
            return attrs != null && !attrs.isDir();
        } catch (SftpException e) {
            return false;
        }
    }

    /**
     * 获取父目录路径
     */
    private String getParentDirectory(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return null;
        }

        int lastSlash = filePath.lastIndexOf('/');
        if (lastSlash > 0) {
            return filePath.substring(0, lastSlash);
        }

        return null;
    }

    /**
     * 列出目录内容（用于调试）
     */
    private void listDirectoryContents(ChannelSftp channel, String directory) {
        try {
            log.info("列出目录内容: {}", directory);
            java.util.Vector<ChannelSftp.LsEntry> files = channel.ls(directory);
            for (ChannelSftp.LsEntry file : files) {
                log.info("  - {}", file.getFilename());
            }
        } catch (Exception e) {
            log.warn("无法列出目录内容: {}", directory, e);
        }
    }

    /**
     * 确保目录存在
     */
    private void ensureDirectoryExists(ChannelSftp channel, String filePath) {
        try {
            String directory = getParentDirectory(filePath);
            if (directory != null && !directory.isEmpty()) {
                createDirectoryRecursively(channel, directory);
            }
        } catch (Exception e) {
            log.warn("创建目录时发生异常: {}", filePath, e);
        }
    }

    /**
     * 递归创建目录
     */
    private void createDirectoryRecursively(ChannelSftp channel, String directory) {
        try {
            // 标准化目录路径
            directory = directory.replace('\\', '/');

            // 尝试切换到目录，如果成功说明目录存在
            String currentDir = channel.pwd();
            try {
                channel.cd(directory);
                channel.cd(currentDir); // 切换回原目录
                return; // 目录存在
            } catch (SftpException e) {
                // 目录不存在，需要创建
            }

            // 递归创建父目录
            String parent = getParentDirectory(directory);
            if (parent != null && !parent.isEmpty()) {
                createDirectoryRecursively(channel, parent);
            }

            // 创建当前目录
            try {
                channel.mkdir(directory);
                log.debug("创建目录成功: {}", directory);
            } catch (SftpException e) {
                if (e.id != 11) { // 不是"文件已存在"错误时才记录警告
                    log.warn("创建目录失败: {} 错误: {}", directory, e.getMessage());
                }
            }

        } catch (Exception e) {
            log.warn("递归创建目录失败: {}", directory, e);
        }
    }

    /**
     * 带重试机制的执行方法
     */
    private <T> T executeWithRetry(SupplierWithException<T> supplier, String operation, String path) {
        int maxRetries = 2;
        Exception lastException = null;

        for (int i = 0; i < maxRetries; i++) {
            try {
                return supplier.get();
            } catch (Exception e) {
                lastException = e;
                log.warn("{}操作失败 [{}]，第{}次重试", operation, path, i + 1, e);

                if (i < maxRetries - 1) {
                    cleanupThreadConnection();
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        throw new RuntimeException(operation + "操作最终失败: " + path, lastException);
    }

    /**
     * 清理当前线程的连接
     */
    private void cleanupThreadConnection() {
        SftpConnection connection = connectionThreadLocal.get();
        if (connection != null) {
            connection.close();
            connectionThreadLocal.remove();
        }
    }

    /**
     * 关闭客户端，清理所有连接
     */
    public void close() {
        cleanupThreadConnection();
        poolLock.lock();
        try {
            connectionPool.values().forEach(SftpConnection::close);
            connectionPool.clear();
        } finally {
            poolLock.unlock();
        }
        log.info("SFTP客户端已关闭");
    }

    @FunctionalInterface
    private interface SupplierWithException<T> {
        T get() throws Exception;
    }
}