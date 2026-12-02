package com.ctts.service;

import com.ctts.dto.UserRegisterDTO;
import com.ctts.entity.User;

/**
 * 用户业务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    void register(UserRegisterDTO dto);

    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);

    /**
     * 校验明文密码与密文是否匹配
     */
    boolean checkPassword(String rawPassword, String encodedPassword);
}
