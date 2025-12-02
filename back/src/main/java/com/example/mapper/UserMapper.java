package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pojo.User;
// 移除未使用的导入语句 org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT COUNT(*) FROM user")
    Integer countUsers();


    @Select("SELECT * FROM user WHERE username = #{username}")
    User selectByUsername(String username);
}
