package com.github.jianlu8023.dynamicdatasourceexample.web.db2.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.github.jianlu8023.dynamicdatasourceexample.web.db2.entity.File;
import com.github.jianlu8023.dynamicdatasourceexample.web.db2.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 从库（slave / dynamic_slave）接口示例。
 * 通过 @DS("slave") 显式切换数据源，演示 dynamic-datasource 的多数据源路由能力：
 * 写入与查询都落在 dynamic_slave 库，与主库 dynamic_master 互不影响。
 */
@RestController
@RequestMapping("/db2")
@DS("slave")
public class FileController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FileService fileService;

    @Autowired
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * 插入文件记录（slave 数据源）
     * POST /db2/files?count=3
     */
    @PostMapping("/files")
    public Map<String, Object> insert(@RequestParam(defaultValue = "3") int count) {
        boolean ok = fileService.saveBatch(createTestData(count));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("datasource", "slave(dynamic_slave)");
        result.put("inserted", ok ? count : 0);
        return result;
    }

    /**
     * 查询全部文件记录（slave 数据源）
     * GET /db2/files
     */
    @GetMapping("/files")
    public Map<String, Object> list() {
        List<File> files = fileService.list();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("datasource", "slave(dynamic_slave)");
        result.put("total", files.size());
        result.put("records", files);
        return result;
    }

    private List<File> createTestData(int count) {
        String now = LocalDateTime.now().format(TIME_FORMAT);
        List<File> result = new ArrayList<>(count);
        Random random = new Random();
        String[] types = {"pdf", "docx", "png", "mp4", "zip"};
        for (int i = 0; i < count; i++) {
            File file = new File();
            file.setFileName("file-" + UUID.randomUUID().toString().substring(0, 8));
            file.setFileDescribe("示例文件-" + i);
            file.setFileSize(1024L * (1 + random.nextInt(10240)));
            file.setFileUploadTime(now);
            file.setFileType(types[random.nextInt(types.length)]);
            file.setIsArchive(0);
            file.setIsDelete(0);
            result.add(file);
        }
        return result;
    }
}