package com.example.wechatassistant.mapper;

import com.example.wechatassistant.entity.ReminderEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReminderMapper {

    @Insert("insert into reminder (user_id, content, remind_time, status, create_time) " +
            "values (#{userId}, #{content}, #{remindTime}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(ReminderEntity reminderEntity);

    @Select("select id, user_id, content, remind_time, status, create_time from reminder where id = #{id}")
    ReminderEntity selectById(@Param("id") Long id);

    @Select("select id, user_id, content, remind_time, status, create_time from reminder " +
            "where user_id = #{userId} and status = 0 order by remind_time asc")
    List<ReminderEntity> selectPendingByUserId(@Param("userId") Long userId);

    @Select("select id, user_id, content, remind_time, status, create_time from reminder " +
            "where user_id = #{userId} and status = 0 and remind_time >= #{startTime} and remind_time < #{endTime} " +
            "order by remind_time asc")
    List<ReminderEntity> selectTodayPendingByUserId(@Param("userId") Long userId,
                                                    @Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);

    @Select("select id, user_id, content, remind_time, status, create_time from reminder " +
            "where status = 0 and remind_time <= #{now} order by remind_time asc")
    List<ReminderEntity> selectDueReminders(@Param("now") LocalDateTime now);

    @Delete("delete from reminder where id = #{id} and user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("update reminder set status = 1 where id = #{id} and status = 0")
    int markAsSent(@Param("id") Long id);
}
