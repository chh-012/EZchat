package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 轮播图实体类
 */
@Data
@TableName("sys_carousel")
public class Carousel{

    /**
     * 轮播图ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 图片URL
     */
    private String url;

    /**
     * 跳转链接
     */
    private String link;
}
