package com.ruiyi.mapper;

import com.ruiyi.domain.PaymentPlan;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface PaymentPlanMapper {

    @Select("select pp.*, u.username as customerName, oi.total_amount as orderTotalAmount " +
            "from payment_plan pp inner join order_info oi on pp.order_id = oi.id " +
            "inner join user u on oi.user_id = u.id order by pp.create_time desc")
    List<PaymentPlan> selectAll();

    @Insert("insert into payment_plan (order_id, planned_amount, actual_amount, " +
            "planned_date, paid_date, status, remark, create_time) " +
            "values (#{orderId}, #{plannedAmount}, #{actualAmount}, " +
            "#{plannedDate}, #{paidDate}, #{status}, #{remark}, NOW())")
    int insert(PaymentPlan plan);

    @Update("update payment_plan set actual_amount=#{actualAmount}, paid_date=#{paidDate}, " +
            "status=#{status}, remark=#{remark} where id=#{id}")
    int update(PaymentPlan plan);

    @Delete("delete from payment_plan where id=#{id}")
    int delete(Long id);

    @Select("select pp.*, u.username as customerName, oi.total_amount as orderTotalAmount " +
            "from payment_plan pp inner join order_info oi on pp.order_id = oi.id " +
            "inner join user u on oi.user_id = u.id " +
            "where pp.planned_date < CURDATE() and pp.status = '未回款' order by pp.planned_date")
    List<PaymentPlan> selectOverdue();

    // ========== 数据分析 ==========

    // 回款状态金额汇总
    @Select("select status as name, COALESCE(sum(planned_amount),0) as value from payment_plan group by status")
    List<com.ruiyi.domain.TranVO> sumByStatus();
}
