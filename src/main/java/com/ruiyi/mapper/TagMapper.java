package com.ruiyi.mapper;

import com.ruiyi.domain.Tag;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface TagMapper {

    @Select("select * from tag order by create_time desc")
    List<Tag> selectAll();

    @Select("select * from tag where id = #{id}")
    Tag selectById(Long id);

    @Insert("insert into tag (name, type, create_time) values (#{name}, #{type}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Tag tag);

    @Update("update tag set name = #{name}, type = #{type} where id = #{id}")
    int update(Tag tag);

    @Delete("delete from tag where id = #{id}")
    int delete(Long id);

    @Select("select count(*) from tag where name = #{name}")
    int selectByName(String name);
}
