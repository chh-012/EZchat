package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.common.Constants;
import com.example.entity.Dict;
import com.example.mapper.DictMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 字典业务层
 */
@Service
public class DictService {
    @Resource
    DictMapper dictMapper;


    /**
     * 获取所有图标
     */
    public List<Dict> getAllIcons() {
        LambdaQueryWrapper<Dict> queryWrapper = Wrappers.<Dict>lambdaQuery();
        queryWrapper.eq(Dict::getType, Constants.DICT_TYPE_ICON);
        return dictMapper.selectList((queryWrapper));
    }
}
