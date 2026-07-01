package com.ruiyi.mapper;

import com.ruiyi.domain.OrderInfo;
import com.ruiyi.domain.OrderItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface OrderMapper {

    @Select("select o.*, u.username as customerName, a.username as createByName " +
            "from order_info o inner join user u on o.user_id = u.id " +
            "left join account a on o.create_by = a.id order by o.create_time desc")
    List<OrderInfo> selectAll();

    @Select("select o.*, u.username as customerName, a.username as createByName " +
            "from order_info o inner join user u on o.user_id = u.id " +
            "left join account a on o.create_by = a.id where o.id = #{id}")
    OrderInfo selectById(Long id);

    @Insert("insert into order_info (user_id, total_amount, status, attachment, create_by, create_time) " +
            "values (#{userId}, #{totalAmount}, #{status}, #{attachment}, #{createBy}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderInfo order);

    @Update("update order_info set status=#{status}, update_time=NOW() where id=#{id}")
    int updateStatus(Long id, String status);

    @Insert("insert into order_item (order_id, product_id, quantity, price) " +
            "values (#{orderId}, #{productId}, #{quantity}, #{price})")
    int insertItem(OrderItem item);

    @Select("select oi.*, p.name as productName from order_item oi " +
            "inner join product p on oi.product_id = p.id where oi.order_id = #{orderId}")
    List<OrderItem> selectItemsByOrderId(Long orderId);

    @Delete("delete from order_item where order_id = #{orderId}")
    int deleteItems(Long orderId);

    @Delete("delete from order_info where id = #{id}")
    int delete(Long id);

    // 统计个人销售
    @Select("select COALESCE(sum(total_amount),0) from order_info " +
            "where create_by = #{userId} and status = '已完成'")
    java.math.BigDecimal sumByUserId(Long userId);

    // 统计全部销售
    @Select("select COALESCE(sum(total_amount),0) from order_info where status = '已完成'")
    java.math.BigDecimal sumAll();

    // ========== 数据分析 ==========

    // 订单状态分布
    @Select("select status as name, count(*) as value from order_info group by status")
    List<com.ruiyi.domain.TranVO> countByStatus();

    // 月度销售额趋势
    @Select("select date_format(create_time, '%Y-%m') as name, COALESCE(sum(total_amount),0) as value from order_info group by date_format(create_time, '%Y-%m') order by name")
    List<com.ruiyi.domain.TranVO> sumByMonth();

    // 产品销售排行
    @Select("select p.name, COALESCE(sum(oi.quantity),0) as value from order_item oi inner join product p on oi.product_id = p.id group by p.name order by value desc")
    List<com.ruiyi.domain.TranVO> rankByProduct();
}
