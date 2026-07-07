package com.example.service;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.RoleEnum;
import com.example.dto.UserPasswordDTO;
import com.example.entity.Menu;
import com.example.entity.User;
import com.example.exception.ServiceException;
import com.example.mapper.RoleMapper;
import com.example.mapper.RoleMenuMapper;
import com.example.mapper.UserMapper;
import com.example.util.TokenUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户业务层
 */
@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private MenuService menuService;

    /**
     * 用户登录
     */
    public User login(User user){
        LambdaQueryWrapper<User> queryWrapper = Wrappers.<User>lambdaQuery();
        queryWrapper.eq(User::getUsername, user.getUsername());
        User one = userMapper.selectOne(queryWrapper);
        if(one==null)
            throw new ServiceException("用户不存在");
        if(one.getStatus().equals(0))
            throw new ServiceException("账号被禁用");
        if(!BCrypt.checkpw(user.getPassword(),one.getPassword()))
            throw new ServiceException("密码错误");
        String token = TokenUtils.genToken(one.getId().toString(), one.getPassword());
        one.setToken(token);
        // 设置用户的菜单列表
        String role = one.getRole();
        List<Menu> roleMenus = getRoleMenus(role);
        one.setMenus(roleMenus);
        return one;
    }

    /**
     * 用户注册
     */
    public User register(User user) {
        User one;
        one = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername,user.getUsername()));
        if(one != null)
            throw new ServiceException("用户已注册");
        one = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getEmail,user.getEmail()));
        if(one != null)
            throw new ServiceException("邮箱已注册");
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        user.setNickname(user.getUsername());
        user.setRole(RoleEnum.ROLE_USER.toString());
        user.setStatus(1);
        userMapper.insert(user);//插入后mybatis自动回填主键（设置了@TableId）
        return userMapper.selectById(user.getId());
    }

    /**
     * 新增用户
     */
    public int create(User user) {
        User one;
        one = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername,user.getUsername()));
        if(one != null)
            throw new ServiceException("用户已注册");
        one = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getEmail,user.getEmail()));
        if(one != null)
            throw new ServiceException("邮箱已注册");
        //管理员新增用户默认密码123456
        user.setPassword(BCrypt.hashpw("123456"));
        return userMapper.insert(user);
    }

    /**
     * 更新用户信息
     */
    public int updateById(User user) {
        User one;
        one = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername,user.getUsername())
                .ne(User::getId,user.getId()));//排除当前用户
        if(one != null)
            throw new ServiceException("用户已注册");
        one = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getEmail,user.getEmail())
                .ne(User::getId,user.getId()));//排除当前用户
        if(one != null)
            throw new ServiceException("邮箱已注册");
        return userMapper.updateById(user);
    }

    /**
     * 根据ID删除用户
     */
    public int deleteById(int id) {
        return userMapper.deleteById(id);
    }

    /**
     * 批量删除用户
     */
    public int deleteBatch(List<Integer> ids) {
        return userMapper.deleteBatchIds(ids);
    }


    /**
     * 查询所有用户
     */
    public List<User> getAll() {
        return userMapper.selectList(null);
    }

    /**
     * 根据ID查询用户
     */
    public User getById(Integer id) {
        return userMapper.selectById(id);
    }

    /**
     * 对外展示的用户信息（不含密码、token、菜单）
     */
    public User getPublicProfile(Integer id) {
        User u = userMapper.selectById(id);
        if (u != null) {
            u.setPassword(null);
            u.setToken(null);
            u.setMenus(null);
        }
        return u;
    }

    /**
     * 分页查询用户
     */
    public Page<User> getByPage(String username, String email, String address, Integer status, Integer currentPage, Integer pageSize) {
        LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(username)) {
            queryWrapper.like(User::getUsername, username);
        }
        if (StringUtils.isNotBlank(email)) {
            queryWrapper.like(User::getEmail, email);
        }
        if (StringUtils.isNotBlank(address)) {
            queryWrapper.eq(User::getAddress, address);
        }
        if (status != null) {
            queryWrapper.eq(User::getStatus, status);
        }
        return userMapper.selectPage(new Page<>(currentPage, pageSize), queryWrapper);
    }

    /**
     * 更新用户状态
     */
    public int updateStatusById(Integer id, Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        return userMapper.updateById(user);
    }

    /**
     * 修改用户密码
     */
    public int updatePasswordById(Integer id, UserPasswordDTO userPasswordDTO) {
        User user = userMapper.selectById(id);
        if(!BCrypt.checkpw(userPasswordDTO.getOldPassword(),user.getPassword()))
            throw new ServiceException("原密码错误");
        User temp = new User();
        temp.setId(id);
        temp.setPassword(BCrypt.hashpw(userPasswordDTO.getNewPassword()));
        return userMapper.updateById(temp);
    }

    /**
     * 批量保存用户
     */
    public int saveBatch(List<User> users) {
        if (users == null || users.isEmpty()) {
            return 0;
        }
        int successCount = 0;
        for (User user : users) {
            try {
                int result = create(user);
                if (result > 0) {
                    successCount++;
                }
            } catch (Exception e) {
                // 记录错误但继续处理其他用户
                System.err.println("插入用户失败: " + user.getUsername() + ", 错误: " + e.getMessage());
            }
        }
        return successCount;
    }

    /**
     * 根据角色标识获取角色菜单列表
     */
    private List<Menu> getRoleMenus(String roleFlag) {
    Integer roleId = roleMapper.selectByFlag(roleFlag);
    // 当前角色的所有菜单id集合
    List<Integer> menuIds = roleMenuMapper.selectByRoleId(roleId);

    // 查出系统所有的菜单(树形)
    List<Menu> menus = menuService.getAll("");
    // new一个最后筛选完成之后的list
    List<Menu> roleMenus = new ArrayList<>();
    // 筛选当前用户角色的菜单
    for (Menu menu : menus) {
        if (menuIds.contains(menu.getId())) {
            roleMenus.add(menu);
        }
        List<Menu> children = menu.getChildren();
        // removeIf()  移除 children 里面不在 menuIds集合中的 元素
        children.removeIf(child -> !menuIds.contains(child.getId()));
    }
    return roleMenus;
    }

}
