package com.example.util;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelWriter;
import org.springframework.web.multipart.MultipartFile;


import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

/**
 * Excel工具类
 */
public class ExcelUtil {


    /**
     * 导出Excel到响应流
     */
    public static <T> void exportExcel(List<T> data,
                                  Map<String, String> headerMap,
                                  String fileName,
                                  HttpServletResponse response) throws IOException {

        try (ExcelWriter writer = cn.hutool.poi.excel.ExcelUtil.getWriter(true)) {
            // 设置表头别名
            headerMap.forEach(writer::addHeaderAlias);
            // 设置只导出指定的字段
            writer.setOnlyAlias(true);
            // 写入数据
            writer.write(data, true);

            // 配置浏览器响应
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName);
            // 输出到响应流
            try (ServletOutputStream out = response.getOutputStream()) {
                writer.flush(out, true);
            }
        }
    }

    /**
     * 导出Excel到文件
     */
    public static <T> void exportExcel(List<T> data,
                                  Map<String, String> headerMap,
                                  String fileName,
                                  String filePath) throws IOException {

        String fullPath = filePath + fileName;
        try (ExcelWriter writer = cn.hutool.poi.excel.ExcelUtil.getWriter(fullPath)) {
            // 设置表头别名
            headerMap.forEach(writer::addHeaderAlias);
            // 设置只导出指定的字段
            writer.setOnlyAlias(true);
            // 写入数据
            writer.write(data, true);
        }
    }
    /**
     * 导入Excel文件
     */
    public static <T> List<List<Object>> importExcel(MultipartFile file) throws IOException {
        InputStream inputStream = file.getInputStream();
        ExcelReader reader = cn.hutool.poi.excel.ExcelUtil.getReader(inputStream);
        // 忽略表头的中文，直接读取表的内容
        List<List<Object>> excelData  = reader.read(1);
        return  excelData;
    }
}
