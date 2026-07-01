package com.ruiyi.controller;

import com.ruiyi.common.Result;
import com.ruiyi.domain.TranVO;
import com.ruiyi.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/report")
public class ReportController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private TranMapper tranMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private PaymentPlanMapper paymentPlanMapper;

    /**
     * 获取全部数据分析数据（10个图表）
     */
    @RequestMapping("/getReportData.do")
    public Result getReportData() {
        Map<String, Object> data = new HashMap<>();

        // 1. 客户等级分布
        data.put("level", safeQuery(() -> userMapper.countByLevel()));
        // 2. 客户来源分布
        data.put("source", safeQuery(() -> userMapper.countBySource()));
        // 3. 月度新增趋势
        data.put("month", safeQuery(() -> userMapper.countByMonth()));
        // 4. 销售漏斗
        data.put("funnel", safeQuery(() -> tranMapper.selectByStage()));
        // 5. 跟进状态分布
        data.put("followStatus", safeQuery(() -> userMapper.countByFollowStatus()));
        // 6. 部门客户分布
        data.put("dept", safeQuery(() -> userMapper.countByDept()));
        // 7. 订单状态分布
        data.put("orderStatus", safeQuery(() -> orderMapper.countByStatus()));
        // 8. 月度销售额
        data.put("orderMonth", safeQuery(() -> orderMapper.sumByMonth()));
        // 9. 回款概览
        data.put("payment", safeQuery(() -> paymentPlanMapper.sumByStatus()));
        // 10. 产品销量排行
        data.put("productRank", safeQuery(() -> orderMapper.rankByProduct()));

        Result result = new Result();
        result.setData(data);
        return result;
    }

    private List<TranVO> safeQuery(java.util.function.Supplier<List<TranVO>> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
