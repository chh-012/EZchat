package com.example.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.poi.excel.ExcelReader;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.dto.UserPasswordDTO;
import com.example.entity.User;
import com.example.service.UserService;
import com.example.util.ExcelUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
/*
    请求 - 地址 - url - 后端接口（api）
    前台发送修改用户信息的请求：http://localhost:9090/user/   请求方式为:put
        get - 查询
        post - 增加
        put - 修改
        delete - 删除
    http - 网络传输协议，一套规则规范
    localhost - ip地址，现在是本机（翻译为127.0.0.1）
    9090 - 端口号，区分一台计算机上不同的服务。例如前端端口8080，后端9090，数据库3306
    /user - 匹配用户模块
* */
/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody User user) {
        return Result.success(userService.login(user));
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        return Result.success(userService.register(user));
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result create(@RequestBody User user) {
        return Result.success(userService.create(user));
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public Result updateById(@RequestBody User user) {
        return Result.success(userService.updateById(user));
    }

    /**
     * 根据ID删除用户
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable int id) {
        return Result.success(userService.deleteById(id));
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(userService.deleteBatch(ids));
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 公开资料（聊天/朋友圈主页，不含敏感字段）
     */
    @GetMapping("/public/{id}")
    public Result<?> getPublicProfile(@PathVariable Integer id) {
        return Result.success(userService.getPublicProfile(id));
    }

    /**
     * 查询所有用户
     */
    @GetMapping
    public Result<?> getAll() {
        return Result.success(userService.getAll());
    }

    /**
     * 分页查询用户
     */
    @GetMapping("/page")
    public Result<?> getByPage(@RequestParam(defaultValue = "") String username,
                               @RequestParam(defaultValue = "") String email,
                               @RequestParam(defaultValue = "") String address,
                               @RequestParam(required = false) Integer status, //前端设status为null可能没接受
                               @RequestParam Integer currentPage,
                               @RequestParam Integer pageSize) {
        Page<User> page = userService.getByPage(username, email, address, status, currentPage, pageSize);
        return Result.success(page);
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/{id}/status")
    public Result<?> updateStatusById(@PathVariable Integer id, @RequestBody Integer status) {
        return Result.success(userService.updateStatusById(id, status));
    }

    /**
     * 修改用户密码
     */
    @PutMapping("/{id}/password")
    public Result<?> updatePasswordById(@PathVariable Integer id, @RequestBody UserPasswordDTO userPasswordDTO) {
        return Result.success(userService.updatePasswordById(id, userPasswordDTO));
    }

    /**
     * 导出用户数据到Excel
     */
    @GetMapping("/export")
    public void exportExcel(HttpServletResponse response) throws Exception {
        // 从数据库查询出所有的数据
        List<User> list = userService.getAll();
        Map<String, String> headerMap = new LinkedHashMap<>();
        headerMap.put("id", "ID");
        headerMap.put("username", "用户名");
        headerMap.put("role", "角色");
        headerMap.put("nickname", "昵称");
        headerMap.put("email", "邮箱");
        headerMap.put("phone", "电话");
        headerMap.put("address", "地址");
        headerMap.put("status", "状态");
        ExcelUtil.exportExcel(list, headerMap, "所有用户信息.xlsx",response);
    }
    /**
     * 从Excel导入用户数据
     */
    @PostMapping("/import")
    public Result importExcel(MultipartFile file) throws Exception {
        List<List<Object>> excelData = ExcelUtil.importExcel(file);
        List<User> users = CollUtil.newArrayList();
        for (List<Object> row : excelData) {
            User user = new User();
            //user.setId(Integer.valueOf(row.get(0).toString()));
            user.setUsername(row.get(1).toString());
            user.setRole(row.get(2).toString());
            user.setNickname(row.get(3).toString());
            user.setEmail(row.get(4).toString());
            user.setPhone(row.get(5).toString());
            user.setAddress(row.get(6).toString());
            user.setStatus(Integer.valueOf(row.get(7).toString()));
            users.add(user);
        }
        int successCount = userService.saveBatch(users);
        String message = String.format("批量导入完成！总共处理 %d 条记录，成功导入 %d 条记录", users.size(), successCount);
        return Result.success(message);
    }
}
