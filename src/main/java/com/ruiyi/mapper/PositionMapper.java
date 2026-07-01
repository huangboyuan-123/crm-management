package com.ruiyi.mapper;

import com.ruiyi.domain.Position;
import com.ruiyi.dto.PositionDto;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PositionMapper {

    List<Position> selectPositionsByPage();

    @Select("SELECT COUNT(*) FROM position WHERE name = #{name} AND dept_id = #{deptId}")
    int selectPositionIsExist(PositionDto positionDto);

    int insertPosition(PositionDto positionDto);

    int updatePosition(PositionDto positionDto);

    @Delete("DELETE FROM position WHERE id = #{id}")
    int deletePosition(Long id);

    @Select("SELECT * FROM position WHERE dept_id = #{deptId} ORDER BY sort_order")
    List<Position> selectPositionsByDeptId(Long deptId);
}
