new Vue({
    el:"#app",
    data:{
        positionList:[],
        deptList:[],
        pageNum:1,
        pageSize:10,
        total:0,
        pageSizes:[5,10,15,20,30,50],
        addWinOpenStatus:false,
        addFormData:{
            name:undefined,
            deptId:undefined,
            sortOrder:0
        },
        formRules:{
            name:[
                {required:true,message:"职位名称必须填写!",trigger:"blur"},
                {min:2,max:20,message:"职位名称长度为2-20位字符!",trigger:"blur"}
            ],
            deptId:[
                {required:true,message:"部门必须选择!",trigger:"change"}
            ]
        },
        delIdArray:[],
        editWinOpenStatus:false,
        editFormData:{
            id:undefined,
            name:undefined,
            deptId:undefined,
            sortOrder:0
        }
    },
    created(){
        this.getPositionsByPage();
        this.getAllDepts();
    },
    methods:{
        getPositionsByPage:function(){
            axios({
                url:"/position/getPositionsByPage.do",
                method:"POST",
                params:{pageNum:this.pageNum,pageSize:this.pageSize}
            }).then((result)=>{
                this.positionList = result.data.data;
                this.total = result.data.total;
            })
        },
        getAllDepts:function(){
            axios({
                url:"/dept/getDeptsByPage.do",
                method:"POST",
                params:{pageNum:1,pageSize:100}
            }).then((result)=>{
                this.deptList = result.data.data;
            })
        },
        currentChange:function(newPageNum){
            this.pageNum = newPageNum;
            this.getPositionsByPage();
        },
        sizeChange:function(newPageSize){
            this.pageSize = newPageSize;
            this.getPositionsByPage();
        },
        selectAll:function(params){
            this.delIdArray = [];
            params.filter((item)=>{this.delIdArray.push(item.id);});
        },
        selectOne:function(params){
            this.delIdArray = [];
            params.filter((item)=>{this.delIdArray.push(item.id);});
        },
        openAddWin:function(){
            this.addWinOpenStatus = !this.addWinOpenStatus;
        },
        addWinClose:function(){
            this.$refs['addWinRef'].resetFields();
        },
        addCancel:function(){
            this.$refs['addWinRef'].resetFields();
        },
        addOk:function(){
            this.$refs['addWinRef'].validate((valid)=>{
                if(valid){
                    axios({
                        url:"/position/addPosition.do",
                        method:"POST",
                        params:this.addFormData
                    }).then((result)=>{
                        let code = result.data.code;
                        if(code == 200){
                            this.addWinOpenStatus = false;
                            this.getPositionsByPage();
                            this.$notify({title:"温馨提示",message:"成功添加了一条记录!",type:"success"});
                        } else {
                            let msg = result.data.msg;
                            this.$notify({title:"温馨提示",message:msg + ",添加失败!",type:"error"});
                        }
                    });
                }
            });
        },
        delMany:function(){
            let len = this.delIdArray.length;
            if(len == 0){
                this.$alert("请至少选中一条记录!","温馨提示");
            } else {
                this.$confirm("你确定要删除这些记录吗?","温馨提示").then(()=>{
                    axios({
                        url:"/position/cutPosition.do",
                        method:"POST",
                        params:{id:this.delIdArray.join(",")}
                    }).then((result)=>{
                        let code = result.data.code;
                        if(code == 200){
                            this.getPositionsByPage();
                            this.$notify({title:"温馨提示",message:"成功删除了一批记录!",type:"success"});
                        } else {
                            let msg = result.data.msg;
                            this.$notify({title:"温馨提示",message:msg + ",删除失败!",type:"error"});
                        }
                    })
                })
            }
        },
        delOne:function(row){
            this.$confirm("你确定要删除本条记录吗?","温馨提示").then(()=>{
                axios({
                    url:"/position/cutPosition.do",
                    method:"POST",
                    params:{id:row.id}
                }).then((result)=>{
                    let code = result.data.code;
                    if(code == 200){
                        this.getPositionsByPage();
                        this.$notify({title:"温馨提示",message:"成功删除了一条记录!",type:"success"});
                    } else {
                        let msg = result.data.msg;
                        this.$notify({title:"温馨提示",message:msg + ",删除失败!",type:"error"});
                    }
                })
            })
        },
        openEditWin:function(row){
            this.editWinOpenStatus = !this.editWinOpenStatus;
            this.editFormData = Object.assign({},row);
        },
        editWinClose:function(){
            this.$refs['editWinRef'].resetFields();
        },
        editCancel:function(){
            this.$refs['editWinRef'].resetFields();
        },
        editOk:function(){
            this.$refs['editWinRef'].validate((valid)=>{
                if(valid){
                    axios({
                        url:"/position/editPosition.do",
                        method:"POST",
                        params:this.editFormData
                    }).then((result)=>{
                        let code = result.data.code;
                        if(code == 200){
                            this.editWinOpenStatus = false;
                            this.getPositionsByPage();
                            this.$notify({title:"温馨提示",message:"成功修改了一条记录!",type:"success"});
                        } else {
                            let msg = result.data.msg;
                            this.$notify({title:"温馨提示",message:msg + ",修改失败!",type:"error"});
                        }
                    })
                }
            });
        }
    }
})
