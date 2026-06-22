package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

@Mapper
public interface UserMapper {

    /**
     * 根据openid查询用户
     * @param openid
     * @return
     */
    @Select("SELECT * from user where openid = #{openid}")
    User getByOpenid(String openid);

    /**
     * 新增用户
     * @param user
     */
     void insert(User user);

    /**
     * 根据用户id
     * @param userId
     * @return
     */
    @Select("SELECT * from user where id = #{id}")
    User getById(Long userId);

    /**
     * 根据日期查询之前注册的人
     * @param endTime
     * @return
     */
    @Select("SELECT count(*) from user where create_time < #{endTime}")
    Integer getByEndTime(LocalDateTime endTime);
}
