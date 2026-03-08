package cn.c2p.mes.module.infra.api.file;

import cn.c2p.mes.module.infra.service.file.FileService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

import java.io.InputStream;

/**
 * 文件 API 实现类
 *
 * @author lyk
 */
@Service
@Validated
public class FileApiImpl implements FileApi {

    @Resource
    private FileService fileService;

    @Override
    public String createFile(String name, String path, byte[] content) {
        return fileService.createFile(name, path, content);
    }

    @Override
    public String createFile(String name, String path, InputStream inputStream) {
        return fileService.createFile(name, path, inputStream);
    }
}
