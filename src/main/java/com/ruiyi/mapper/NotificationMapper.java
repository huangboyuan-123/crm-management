package com.ruiyi.mapper;

import com.ruiyi.domain.Notification;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface NotificationMapper {

    @Select("select * from notification where user_id = #{userId} order by create_time desc")
    List<Notification> selectByUserId(Long userId);

    @Select("select count(*) from notification where user_id = #{userId} and is_read = 0")
    int countUnread(Long userId);

    @Insert("insert into notification (user_id, title, content, type, is_read, create_time) " +
            "values (#{userId}, #{title}, #{content}, #{type}, 0, NOW())")
    int insert(Notification notification);

    @Update("update notification set is_read = 1 where id = #{id}")
    int markAsRead(Long id);

    @Update("update notification set is_read = 1 where user_id = #{userId}")
    int markAllAsRead(Long userId);
}
