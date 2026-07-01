new Vue({
    el: "#app",
    data: {},
    mounted() { this.initAll(); },
    methods: {
        initAll: function () {
            axios({ url: "/report/getReportData.do", method: "POST" }).then(function (res) {
                var d = res.data.data;

                // 1. 客户等级分布（柱状图）
                var level = d.level || [];
                echarts.init(document.getElementById('chart_level')).setOption({
                    title: { text: '客户等级分布', left: 'center' },
                    tooltip: {}, grid: { top: 50, bottom: 30 },
                    xAxis: { data: level.map(function(v){return v.name;}) },
                    yAxis: {},
                    series: [{ name: '数量', type: 'bar', data: level.map(function(v){return v.value;}),
                        itemStyle: { color: function(p){ return ['#F56C6C','#E6A23C','#67C23A','#909399'][p.dataIndex]; } } }]
                });

                // 2. 客户来源分布（饼图）
                var source = d.source || [];
                echarts.init(document.getElementById('chart_source')).setOption({
                    title: { text: '客户来源分布', left: 'center' },
                    tooltip: { trigger: 'item' },
                    series: [{ name: '来源', type: 'pie', radius: ['35%','65%'], center: ['50%','55%'],
                        data: source.map(function(v){ return {value:v.value, name:v.name}; }) }]
                });

                // 3. 跟进状态分布（饼图）
                var follow = d.followStatus || [];
                echarts.init(document.getElementById('chart_follow')).setOption({
                    title: { text: '跟进状态分布', left: 'center' },
                    tooltip: { trigger: 'item' },
                    series: [{ name: '状态', type: 'pie', radius: '60%', center: ['50%','55%'],
                        data: follow.map(function(v){ return {value:v.value, name:v.name}; }) }]
                });

                // 4. 月度新增客户趋势（折线图）
                var month = d.month || [];
                echarts.init(document.getElementById('chart_month')).setOption({
                    title: { text: '月度新增客户趋势', left: 'center' },
                    tooltip: {}, grid: { top: 50, bottom: 40 },
                    xAxis: { data: month.map(function(v){return v.name;}), axisLabel:{rotate:30} },
                    yAxis: {},
                    series: [{ name: '新增', type: 'line', smooth: true,
                        data: month.map(function(v){return v.value;}), areaStyle: {opacity:0.3} }]
                });

                // 5. 月度销售额趋势（折线图）
                var orderMonth = d.orderMonth || [];
                echarts.init(document.getElementById('chart_orderMonth')).setOption({
                    title: { text: '月度销售额(元)', left: 'center' },
                    tooltip: {}, grid: { top: 50, bottom: 40 },
                    xAxis: { data: orderMonth.map(function(v){return v.name;}), axisLabel:{rotate:30} },
                    yAxis: {},
                    series: [{ name: '销售额', type: 'line', smooth: true,
                        data: orderMonth.map(function(v){return v.value;}), areaStyle: {opacity:0.3} }]
                });

                // 6. 订单状态分布（柱状图）
                var orderStatus = d.orderStatus || [];
                echarts.init(document.getElementById('chart_orderStatus')).setOption({
                    title: { text: '订单状态分布', left: 'center' },
                    tooltip: {}, grid: { top: 50, bottom: 30 },
                    xAxis: { data: orderStatus.map(function(v){return v.name;}) },
                    yAxis: {},
                    series: [{ name: '数量', type: 'bar',
                        data: orderStatus.map(function(v){return v.value;}) }]
                });

                // 7. 销售漏斗（柱状图）
                var funnel = d.funnel || [];
                echarts.init(document.getElementById('chart_funnel')).setOption({
                    title: { text: '销售漏斗', left: 'center' },
                    tooltip: {}, grid: { top: 50, bottom: 40 },
                    xAxis: { data: funnel.map(function(v){return v.name;}), axisLabel:{rotate:30} },
                    yAxis: {},
                    series: [{ name: '数量', type: 'bar',
                        data: funnel.map(function(v){return v.value;}) }]
                });

                // 8. 部门客户分布（柱状图）
                var dept = d.dept || [];
                echarts.init(document.getElementById('chart_dept')).setOption({
                    title: { text: '部门客户分布', left: 'center' },
                    tooltip: {}, grid: { top: 50, bottom: 40 },
                    xAxis: { data: dept.map(function(v){return v.name;}), axisLabel:{rotate:30} },
                    yAxis: {},
                    series: [{ name: '客户数', type: 'bar',
                        data: dept.map(function(v){return v.value;}) }]
                });

                // 9. 回款概览（柱状图）
                var payment = d.payment || [];
                echarts.init(document.getElementById('chart_payment')).setOption({
                    title: { text: '回款概览(元)', left: 'center' },
                    tooltip: {}, grid: { top: 50, bottom: 30 },
                    xAxis: { data: payment.map(function(v){return v.name;}) },
                    yAxis: {},
                    series: [{ name: '金额', type: 'bar',
                        data: payment.map(function(v){return v.value;}) }]
                });

                // 10. 产品销量排行（横向柱状图）
                var productRank = d.productRank || [];
                echarts.init(document.getElementById('chart_product')).setOption({
                    title: { text: '产品销量排行', left: 'center' },
                    tooltip: {}, grid: { top: 40, bottom: 20, left: 120, right: 40 },
                    xAxis: {},
                    yAxis: { type: 'category',
                        data: productRank.map(function(v){return v.name;}).reverse() },
                    series: [{ name: '销量', type: 'bar',
                        data: productRank.map(function(v){return v.value;}).reverse(),
                        label: { show: true, position: 'right' } }]
                });
            });
        }
    }
})
