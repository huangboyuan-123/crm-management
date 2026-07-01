new Vue({
    el:"#app",
    data:{
        logList:[],
        pageNum:1,
        pageSize:10,
        total:0,
        pageSizes:[5,10,15,20,30,50],
        searchForm:{
            operator:'',
            module:'',
            action:''
        }
    },
    created(){
        this.getLogsByPage();
    },
    methods:{
        getLogsByPage:function(){
            axios({
                url:"/log/getLogsByPage.do",
                method:"POST",
                params:{
                    pageNum:this.pageNum,
                    pageSize:this.pageSize,
                    operator:this.searchForm.operator,
                    module:this.searchForm.module,
                    action:this.searchForm.action
                }
            }).then((result)=>{
                this.logList = result.data.data;
                this.total = result.data.total;
            })
        },
        searchLogs:function(){
            this.pageNum = 1;
            this.getLogsByPage();
        },
        resetSearch:function(){
            this.searchForm = {operator:'',module:'',action:''};
            this.pageNum = 1;
            this.getLogsByPage();
        },
        currentChange:function(newPageNum){
            this.pageNum = newPageNum;
            this.getLogsByPage();
        },
        sizeChange:function(newPageSize){
            this.pageSize = newPageSize;
            this.getLogsByPage();
        }
    }
})
