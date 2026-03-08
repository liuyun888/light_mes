package cn.c2p.mes.module.infra.service.file;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.io.FileUtils;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.infra.framework.file.core.client.FileClient;
import cn.c2p.mes.module.infra.framework.file.core.client.s3.FilePresignedUrlRespDTO;
import cn.c2p.mes.module.infra.framework.file.core.utils.FileTypeUtils;
import cn.c2p.mes.module.infra.controller.admin.file.vo.file.FileCreateReqVO;
import cn.c2p.mes.module.infra.controller.admin.file.vo.file.FilePageReqVO;
import cn.c2p.mes.module.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import cn.c2p.mes.module.infra.dal.dataobject.file.FileDO;
import cn.c2p.mes.module.infra.dal.mysql.file.FileMapper;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.infra.enums.ErrorCodeConstants.FILE_NOT_EXISTS;

/**
 * 文件 Service 实现类
 *
 * @author lyk
 */
@Service
public class FileServiceImpl implements FileService {

    @Resource
    private FileConfigService fileConfigService;

    @Resource
    private FileMapper fileMapper;

    @Override
    public PageResult<FileDO> getFilePage(FilePageReqVO pageReqVO) {
        return fileMapper.selectPage(pageReqVO);
    }

    @Override
    @SneakyThrows
    public String createFile(String name, String path, byte[] content) {
        // 计算默认的 path 名
        String type = FileTypeUtils.getMineType(content, name);
        if (StrUtil.isEmpty(path)) {
            path = FileUtils.generatePath(content, name.trim());
        }
        // 如果 name 为空，则使用 path 填充
        if (StrUtil.isEmpty(name)) {
            name = path;
        }

        // 上传到文件存储器
        FileClient client = fileConfigService.getMasterFileClient();
        Assert.notNull(client, "客户端(master) 不能为空");
        String url = client.upload(content, path, type);

        // 保存到数据库
        FileDO file = new FileDO();
        file.setConfigId(client.getId());
        file.setName(name);
        file.setPath(path);
        file.setUrl(url);
        file.setType(type);
        file.setSize(content.length);
        fileMapper.insert(file);
        return url;
    }

    @Override
    public Long createFile(FileCreateReqVO createReqVO) {
        FileDO file = BeanUtils.toBean(createReqVO, FileDO.class);
        fileMapper.insert(file);
        return file.getId();
    }

    @Override
    public void deleteFile(Long id) throws Exception {
        // 校验存在
        FileDO file = validateFileExists(id);

        // 从文件存储器中删除
        FileClient client = fileConfigService.getFileClient(file.getConfigId());
        Assert.notNull(client, "客户端({}) 不能为空", file.getConfigId());
        client.delete(file.getPath());

        // 删除记录
        fileMapper.deleteById(id);
    }

    private FileDO validateFileExists(Long id) {
        FileDO fileDO = fileMapper.selectById(id);
        if (fileDO == null) {
            throw exception(FILE_NOT_EXISTS);
        }
        return fileDO;
    }

    @Override
    public byte[] getFileContent(Long configId, String path) throws Exception {
        FileClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, "客户端({}) 不能为空", configId);
        return client.getContent(path);
    }

    @Override
    public FilePresignedUrlRespVO getFilePresignedUrl(String path) throws Exception {
        FileClient fileClient = fileConfigService.getMasterFileClient();
        FilePresignedUrlRespDTO presignedObjectUrl = fileClient.getPresignedObjectUrl(path);
        return BeanUtils.toBean(presignedObjectUrl, FilePresignedUrlRespVO.class,
                object -> object.setConfigId(fileClient.getId()));
    }

    @Override
    @SneakyThrows
    public String createFile(String name, String path, byte[] content, Long configId, Integer storage) {
        // 计算默认的 path 名
        String type = FileTypeUtils.getMineType(content, name);
        if (StrUtil.isEmpty(path)) {
            path = FileUtils.generatePath(content, name);
        }
        // 如果 name 为空，则使用 path 填充
        if (StrUtil.isEmpty(name)) {
            name = path;
        }

        // 根据策略获取文件存储客户端
        FileClient client = fileConfigService.getFileClientWithStrategy(configId, storage, false);
        Assert.notNull(client, "无法获取可用的文件客户端");

        String url = client.upload(content, path, type);

        // 保存到数据库
        FileDO file = new FileDO();
        file.setConfigId(client.getId());
        file.setName(name);
        file.setPath(path);
        file.setUrl(url);
        file.setType(type);
        file.setSize(content.length);
        fileMapper.insert(file);
        return url;
    }



    @Override
    @SneakyThrows
    public String createFile(String name, String path, InputStream inputStream) {

        Assert.notNull(inputStream, "inputStream 不能为空");

        // 1. 包装成可重复读取的临时流（防止 FileClient 需要 size / type）
        //    这里仍然是“流式 + 小缓冲”，不是 byte[]
        ByteArrayOutputStream bos = new ByteArrayOutputStream(16 * 1024);
        byte[] buffer = new byte[8192];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            bos.write(buffer, 0, len);
        }
        byte[] content = bos.toByteArray();

        // 2. 识别文件类型（你现在的工具链强依赖 byte[]）
        String type = FileTypeUtils.getMineType(content, name);

        // 3. 生成 path
        if (StrUtil.isEmpty(path)) {
            path = FileUtils.generatePath(content, name);
        }

        if (StrUtil.isEmpty(name)) {
            name = path;
        }

        // 4. 上传
        FileClient client = fileConfigService.getMasterFileClient();
        Assert.notNull(client, "客户端(master) 不能为空");

        String url = client.upload(content, path, type);

        // 5. 保存 DB
        FileDO file = new FileDO();
        file.setConfigId(client.getId());
        file.setName(name);
        file.setPath(path);
        file.setUrl(url);
        file.setType(type);
        file.setSize(content.length);
        fileMapper.insert(file);

        return url;
    }

}
