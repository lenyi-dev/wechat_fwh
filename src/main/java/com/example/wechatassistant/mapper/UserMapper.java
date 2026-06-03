package com.example.wechatassistant.mapper;

import com.example.wechatassistant.entity.UserEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserMapper {

    @Insert("insert into `user` (openid, nickname, city, create_time) " +
            "values (#{openid}, #{nickname}, #{city}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(UserEntity userEntity);

    @Select("select id, openid, nickname, city, create_time from `user` where id = #{id}")
    UserEntity selectById(@Param("id") Long id);

    @Select("select id, openid, nickname, city, create_time from `user` where openid = #{openid} limit 1")
    UserEntity selectByOpenid(@Param("openid") String openid);

    @Select("select id, openid, nickname, city, create_time from `user` order by id asc")
    List<UserEntity> selectAll();

    @Update("update `user` set nickname = #{nickname}, city = #{city} where id = #{id}")
    int update(UserEntity userEntity);
}
