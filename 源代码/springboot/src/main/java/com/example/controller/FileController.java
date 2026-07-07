package com.example.controller;
import com.example.common.Result;
import com.example.config.AuthAccess;
import com.example.entity.Files;
import com.example.service.FileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 文件控制器
 */
@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    private FileService fileService;

    /**
     * 文件上传
     */
    @AuthAccess
    @PostMapping("/upload")
    public Result upload(@RequestParam MultipartFile file) throws IOException {
        return Result.success((Object)fileService.upload(file)); //url作为data部分
    }

    /**
     * 文件下载
     */
    @AuthAccess
    @GetMapping("/{fileUUID}")
    public void download(@PathVariable String fileUUID, HttpServletResponse response) throws IOException {
        fileService.download(fileUUID,response);
    }

    /**
     * 更新文件信息
     */
    @PutMapping
    public Result updateById(@RequestBody Files files) {
        return Result.success(fileService.updateById(files));
    }

    /**
     * 根据ID查询文件
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(fileService.getById(id));
    }

    /**
     * 逻辑删除文件
     */
    @PutMapping("/{id}/isDelete")
    public Result updateIsDeleteById(@PathVariable Integer id) {
        return Result.success(fileService.updateIsDeleteById(id));
    }

    /**
     * 批量逻辑删除文件
     */
    @PutMapping("/batch")
    public Result updateIsDeleteBatch(@RequestBody List<Integer> ids) {
       return Result.success(fileService.updateIsDeleteBatch(ids));
    }

    /**
     * 分页查询文件
     */
    @GetMapping("/page")
    public Result getByPage(@RequestParam(defaultValue = "") String name,
                            @RequestParam Integer currentPage,
                            @RequestParam Integer pageSize) {
        return Result.success(fileService.getByPage(name,currentPage,pageSize));
    }
}
