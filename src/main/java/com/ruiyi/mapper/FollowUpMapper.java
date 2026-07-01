package com.ruiyi.mapper;

import com.ruiyi.domain.FollowUp;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface FollowUpMapper {

    @Select("select f.*, u.username as customerName, a.username as createByName " +
            "from follow_up f inner join user u on f.user_id = u.id " +
            "left join account a on f.create_by = a.id order by f.create_time desc")
    List<FollowUp> selectAll();

    @Select("select f.*, u.username as customerName, a.username as createByName " +
            "from follow_up f inner join user u on f.user_id = u.id " +
            "left join account a on f.create_by = a.id " +
            "where f.user_id = #{userId} order by f.create_time desc")
    List<FollowUp> selectByUserId(Long userId);

    @Insert("insert into follow_up (user_id, method, content, next_time, create_by, create_time) " +
            "values (#{userId}, #{method}, #{content}, #{nextTime}, #{createBy}, NOW())")
    int insert(FollowUp followUp);

    @Delete("delete from follow_up where id = #{id}")
    int delete(Long id);

    @Select("select count(*) from follow_up where user_id = #{userId} and create_time > DATE_SUB(NOW(), INTERVAL 30 DAY)")
    int countRecentByUserId(Long userId);
}
