package com.example.wechatassistant.mapper;

import com.example.wechatassistant.entity.PushLogEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface PushLogMapper {

    @Insert("insert into push_log (user_id, push_type, push_content, push_time, result) " +
            "values (#{userId}, #{pushType}, #{pushContent}, #{pushTime}, #{result})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(PushLogEntity pushLogEntity);
}
