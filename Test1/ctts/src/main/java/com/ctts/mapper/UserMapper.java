package com.ctts.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ctts.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper，继承 BaseMapper 获得通用 CRUD 能力
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
