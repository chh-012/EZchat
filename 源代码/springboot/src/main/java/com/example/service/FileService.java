package com.example.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.Files;
import com.example.mapper.FileMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 文件业务层
 */
@Service
public class FileService {
    @Resource
    FileMapper fileMapper;
    // 下载路径
    private String fileUploadPath = System.getProperty("user.dir") +  "/files/";

    /**
     * 文件上传
     */
    public String upload(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();  //获取文件名字
        String type = FileUtil.extName(originalFilename);      //获取文件类型
        long size = file.getSize();                            //获取文件大小

        // 定义一个文件唯一的标识码   完整的文件存储路径就是fileUploadPath + fileUUID
        String fileUUID = IdUtil.fastSimpleUUID() + StrUtil.DOT + type;
        File uploadFile = new File(fileUploadPath + fileUUID);

        // 判断配置的文件目录是否存在，若不存在则创建一个新的文件目录
        File parentFile = uploadFile.getParentFile();
        if(!parentFile.exists()) {
            parentFile.mkdirs();
        }
        String url;
        // 获取文件的md5
        String md5 = SecureUtil.md5(file.getInputStream());
        // 判断文件是否存在
        Files dbFiles = getFileByMd5(md5);
        if (dbFiles != null) {
            url = dbFiles.getUrl();
        } else {
            // 上传文件到磁盘
            file.transferTo(uploadFile);
            url = "http://localhost:9090/files/" + fileUUID;
            // 存储数据库
            Files saveFile = new Files();
            saveFile.setName(originalFilename);
            saveFile.setType(type);
            saveFile.setSize(size/1024); // 单位 kb
            saveFile.setUrl(url);
            saveFile.setMd5(md5);
            fileMapper.insert(saveFile);
        }
        return url;
    }


    /**
     * 文件下载
     */
    public void download(String fileUUID, HttpServletResponse response) throws IOException {
        // 根据文件的唯一标识码获取文件
        File uploadFile = new File(fileUploadPath + fileUUID);
        // 设置输出流的格式  通过流的方式下载
        ServletOutputStream os = response.getOutputStream();
        response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileUUID, "UTF-8"));
        response.setContentType("application/octet-stream");

        // 读取文件的字节流
        os.write(FileUtil.readBytes(uploadFile));
        os.flush();
        os.close();
    }


    /**
     * 根据MD5查询文件
     */
    private Files getFileByMd5(String md5) {
        // 查询文件的md5是否存在
        List<Files> filesList = fileMapper.selectList(Wrappers.<Files>lambdaQuery().eq(Files::getMd5,md5));
        return filesList.size() == 0 ? null : filesList.get(0);
    }

    /**
     * 更新文件信息
     */
    public int updateById(Files files) {
        return fileMapper.updateById(files);
    }

    /**
     * 根据ID查询文件
     */
    public Files getById(Integer id) {
        return fileMapper.selectById(id);
    }

    /**
     * 逻辑删除文件
     */
    public int updateIsDeleteById( Integer id) {
        Files files = new Files();
        files.setId(id);
        files.setIsDelete(true);
        int row = fileMapper.updateById(files);
        return row;
    }
    /**
     * 批量逻辑删除文件
     */
    public int updateIsDeleteBatch(List<Integer> ids) {
        Files files = new Files();
        files.setIsDelete(true);
        int rows = fileMapper.update(files, Wrappers.<Files>lambdaQuery().in(Files::getId, ids));
        return rows;
    }

    /**
     * 分页查询文件
     */
    public Page<Files> getByPage(String name , Integer currentPage, Integer pageSize) {

        LambdaQueryWrapper<Files> queryWrapper = Wrappers.<Files>lambdaQuery();
        // 查询未删除的记录
        queryWrapper.eq(Files::getIsDelete, false)
                .orderByDesc(Files::getId);
        if (StringUtils.isNotBlank(name)) {
            queryWrapper.like(Files::getName, name);
        }
        return fileMapper.selectPage(new Page<>(currentPage, pageSize), queryWrapper);
    }
}
