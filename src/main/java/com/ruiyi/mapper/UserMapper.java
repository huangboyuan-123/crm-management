package com.ruiyi.mapper;

import com.ruiyi.domain.TranVO;
import com.ruiyi.domain.User;
import com.ruiyi.dto.UserDto;
import com.ruiyi.dto.UserSearchDto;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface UserMapper {

    //分页查询（含负责人姓名）
    @Select("select u.*, u.dept_id as deptId, u.owner_id as ownerId, " +
            "u.create_time as createTime, u.update_time as updateTime, " +
            "u.follow_status as followStatus, " +
            "d.name, d.loc, a.username as ownerName " +
            "from user u left join dept d on u.dept_id = d.id " +
            "left join account a on u.owner_id = a.id")
    List<User> selectUsersByPage();

    //添加客户信息
    int insertUser(UserDto userDto);

    //查询要添加的用户信息数据库表里面是否已经存在了
    @Select("select count(*) from user where username = #{username} and tel = #{tel}")
    int selectUsersIsExist(UserDto userDto);

    //按手机号查重
    @Select("select * from user where tel = #{tel}")
    List<User> selectByPhone(String tel);

    //按姓名查重
    @Select("select * from user where username = #{username}")
    List<User> selectByUsername(String username);

    //添加的过程中去判断部门是否存在
    @Select("select count(*) from dept where id = #{deptId}")
    int selectDeptIsExist(UserDto userDto);

    //批量删除
    @Delete("delete from user where id in(${arg0})")
    int deleteManyUser(String id);

    //搜索客户信息
    List<User> selectUsersBySearch(UserSearchDto userSearchDto);

    //单个删除
    @Delete("delete from user where id = #{arg0}")
    int deleteOneUser(Long id);

    //修改客户信息
    int updateUser(UserDto userDto);

    //分配负责人
    @Update("update user set owner_id = #{ownerId}, follow_status = '跟进中' where id = #{userId}")
    int assignOwner(Long userId, Long ownerId);

    //批量分配
    @Update("update user set owner_id = #{ownerId} where id in(${userIds})")
    int batchAssignOwner(Long ownerId, String userIds);

    //公海客户(无负责人)
    @Select("select u.*, u.dept_id as deptId, u.owner_id as ownerId, " +
            "u.create_time as createTime, u.update_time as updateTime, " +
            "u.follow_status as followStatus, " +
            "d.name, d.loc, a.username as ownerName " +
            "from user u left join dept d on u.dept_id = d.id " +
            "left join account a on u.owner_id = a.id " +
            "where u.owner_id is null")
    List<User> selectPublicPoolUsers();

    //释放到公海
    @Update("update user set owner_id = null, follow_status = '未跟进' where id = #{id}")
    int releaseToPool(Long id);

    //查询负责人当前客户数
    @Select("select count(*) from user where owner_id = #{ownerId}")
    int countByOwnerId(Long ownerId);

    //批量插入（Excel导入）
    int batchInsertUsers(List<UserDto> list);

    //查询所有客户（Excel导出）
    List<User> selectAllUsers(UserSearchDto searchDto);

    //更新跟进状态
    @Update("update user set follow_status = #{status} where id = #{id}")
    int updateFollowStatus(Long id, String status);

    //查询客户的标签
    @Select("select t.id, t.name from tag t inner join user_tag ut on t.id = ut.tag_id where ut.user_id = #{userId}")
    List<com.ruiyi.domain.Tag> selectTagsByUserId(Long userId);

    //保存客户标签
    @Insert("insert into user_tag (user_id, tag_id) values (#{userId}, #{tagId})")
    int insertUserTag(Long userId, Long tagId);

    //删除客户标签
    @Delete("delete from user_tag where user_id = #{userId}")
    int deleteUserTags(Long userId);

    // ========== 数据分析 ==========

    // 客户等级分布
    @Select("select level as name, count(*) as value from user where level is not null group by level")
    List<com.ruiyi.domain.TranVO> countByLevel();

    // 客户来源分布
    @Select("select source as name, count(*) as value from user where source is not null and source != '' group by source")
    List<com.ruiyi.domain.TranVO> countBySource();

    // 月度新增趋势
    @Select("select date_format(create_time, '%Y-%m') as name, count(*) as value from user where create_time is not null group by date_format(create_time, '%Y-%m') order by name")
    List<TranVO> countByMonth();

    // 跟进状态分布
    @Select("select follow_status as name, count(*) as value from user group by follow_status")
    List<TranVO> countByFollowStatus();

    // 部门客户分布
    @Select("select d.name, count(*) as value from user u inner join dept d on u.dept_id = d.id group by d.name")
    List<TranVO> countByDept();
}
