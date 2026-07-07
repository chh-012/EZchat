package com.example.dto;

import lombok.Data;

/**
 * 用户密码修改DTO
 */
@Data
public class UserPasswordDTO {
    /**
     * 原密码
     */
    private String oldPassword;

    /**
     * 新密码
     */
    private String newPassword;
}
