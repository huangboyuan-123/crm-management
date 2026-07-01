var user = window.localStorage.getItem("user");
var userObj = JSON.parse(user);
var isRoot = userObj.role == 1;

new Vue({
    el:"#app",
    data:{
        userList:[],
        deptList:[],
        accountList:[],
        pageNum:1, pageSize:10, total:0,
        pageSizes:[5,10,15,20,30,50],
        addWinOpenStatus:false,
        addUserFormData:{
            username:undefined, birthday:undefined, sex:undefined, tel:undefined,
            profession:undefined, sal:undefined, address:undefined, remark:undefined,
            deptId:undefined, source:undefined, level:undefined, email:undefined
        },
        formRules:{
            username:[{required:true,message:"客户姓名必须填写!",trigger:"blur"},{min:2,max:10,message:"客户姓名为2-10位的简体中文!",trigger:"blur"}],
            birthday:[{required:true,message:"生日必须填写!",trigger:"blur"}],
            sex:[{required:true,message:"性别必须填写!",trigger:"change"}],
            tel:[{required:true,message:"手机号必须填写!",trigger:"blur"},{min:11,max:11,message:"手机号格式错误!",trigger:"blur"}],
            profession:[{required:true,message:"职业必须填写!",trigger:"change"}],
            sal:[{required:true,message:"薪资必须填写!",trigger:"blur"}],
            address:[{required:true,message:"地址必须填写!",trigger:"blur"},{min:6,max:20,message:"地址长度为6-20位字符!",trigger:"blur"}],
            deptId:[{required:true,message:"部门必须填写!",trigger:"change"}]
        },
        delIdArray:[],
        editWinOpenStatus:false,
        editUserFormData:{id:undefined,username:undefined,birthday:undefined,sex:undefined,tel:undefined,profession:undefined,sal:undefined,address:undefined,remark:undefined,deptId:undefined,source:undefined,level:undefined,email:undefined},
        searchForm:{username:'',tel:'',level:'',followStatus:''},
        isRoot:isRoot,
        // 分配
        assignWinOpenStatus:false,
        assignFormData:{userId:undefined,username:'',ownerId:undefined},
        // 公海
        poolWinOpenStatus:false,
        publicPoolList:[],
        poolPageNum:1, poolPageSize:10, poolTotal:0
    },
    created(){
        this.getUsersByPage();
        this.getAllDepts();
        this.getAllAccounts();
    },
    methods:{
        getUsersByPage:function(){
            axios({url:"/user/getUsersByPage.do",method:"POST",
                params:{pageNum:this.pageNum,pageSize:this.pageSize}
            }).then((result)=>{
                this.userList = result.data.data;
                this.total = result.data.total;
            })
        },
        getAllDepts:function(){
            axios({url:"/dept/getDeptsByPage.do",method:"POST",
                params:{pageNum:1,pageSize:100}
            }).then((result)=>{this.deptList = result.data.data;})
        },
        getAllAccounts:function(){
            axios({url:"/account/getAccountsByPage.do",method:"POST",
                params:{pageNum:1,pageSize:100}
            }).then((result)=>{this.accountList = result.data.data;})
        },
        searchUsers:function(){
            this.pageNum = 1;
            axios({url:"/user/getUsersBySearch.do",method:"POST",
                params:{
                    pageNum:this.pageNum,pageSize:this.pageSize,
                    username:this.searchForm.username,tel:this.searchForm.tel,
                    level:this.searchForm.level,followStatus:this.searchForm.followStatus
                }
            }).then((result)=>{
                this.userList = result.data.data;
                this.total = result.data.total;
            })
        },
        currentChange:function(v){this.pageNum=v;this.getUsersByPage();},
        sizeChange:function(v){this.pageSize=v;this.getUsersByPage();},
        sexFmt:function(row){return row.sex == '1'?'男':'女';},
        salFmt:function(row){return '￥'+row.sal;},
        professionFmt:function(row){
            var p="";switch(row.profession){case "1":p="攻城狮";break;case "2":p="程序猿";break;case "3":p="码龙";break;}return p;
        },
        selectAll:function(params){this.delIdArray=[];params.filter(item => {this.delIdArray.push(item.id);});},
        selectOne:function(params){this.delIdArray=[];params.filter(item => {this.delIdArray.push(item.id);});},
        openAddWin:function(){this.addWinOpenStatus=!this.addWinOpenStatus;},
        addWinClose:function(){this.$refs['addWinRef'].resetFields();},
        addUserCancel:function(){this.$refs['addWinRef'].resetFields();},
        addUserOk:function(){
            this.$refs['addWinRef'].validate((valid)=>{
                if(valid){
                    axios({url:"/user/addUsers.do",method:"POST",params:this.addUserFormData}).then((result)=>{
                        if(result.data.code==200){
                            this.addWinOpenStatus=false;this.getUsersByPage();
                            this.$notify({title:"温馨提示",message:"成功添加了一条记录!",type:"success"});
                        }else{
                            this.$notify({title:"温馨提示",message:result.data.msg+",添加失败!",type:"error"});
                        }
                    });
                }
            });
        },
        delMany:function(){
            if(this.delIdArray.length==0){this.$alert("请至少选中一条记录!","温馨提示");return;}
            this.$confirm("你确定要删除这些记录吗?","温馨提示").then(()=>{
                axios({url:"/user/cutManyUser.do",method:"POST",params:{id:this.delIdArray.join(",")}}).then((result)=>{
                    if(result.data.code==200){
                        this.getUsersByPage();
                        this.$notify({title:"温馨提示",message:"成功删除了一批记录!",type:"success"});
                    }else{
                        this.$notify({title:"温馨提示",message:result.data.msg+",删除失败!",type:"error"});
                    }
                })
            })
        },
        delOne:function(row){
            this.$confirm("你确定要删除本条记录吗?","温馨提示").then(()=>{
                axios({url:"/user/cutOneUser.do",method:"POST",params:{id:row.id}}).then((result)=>{
                    if(result.data.code==200){
                        this.getUsersByPage();
                        this.$notify({title:"温馨提示",message:"成功删除了一条记录!",type:"success"});
                    }else{
                        this.$notify({title:"温馨提示",message:result.data.msg+",删除失败!",type:"error"});
                    }
                })
            })
        },
        openEditWin:function(row){
            this.editWinOpenStatus=!this.editWinOpenStatus;
            this.editUserFormData = Object.assign({},row);
        },
        editWinClose:function(){this.$refs['editWinRef'].resetFields();},
        editUserCancel:function(){this.$refs['editWinRef'].resetFields();},
        editUserOk:function(){
            this.$refs['editWinRef'].validate((valid)=>{
                if(valid){
                    axios({url:"/user/editUser.do",method:"POST",params:this.editUserFormData}).then((result)=>{
                        if(result.data.code==200){
                            this.editWinOpenStatus=false;this.getUsersByPage();
                            this.$notify({title:"温馨提示",message:"成功修改了一条记录!",type:"success"});
                        }else{
                            this.$notify({title:"温馨提示",message:result.data.msg+",修改失败!",type:"error"});
                        }
                    })
                }
            });
        },
        // 分配负责人
        openAssignWin:function(row){
            this.assignWinOpenStatus=!this.assignWinOpenStatus;
            this.assignFormData.userId=row.id;
            this.assignFormData.username=row.username;
        },
        assignWinClose:function(){this.$refs['assignWinRef'].resetFields();},
        assignCancel:function(){this.assignWinOpenStatus=false;},
        assignOk:function(){
            if(!this.assignFormData.ownerId){this.$notify({title:"温馨提示",message:"请选择负责人",type:"warning"});return;}
            axios({url:"/user/assignOwner.do",method:"POST",
                params:{userId:this.assignFormData.userId,ownerId:this.assignFormData.ownerId}
            }).then((result)=>{
                if(result.data.code==200){
                    this.assignWinOpenStatus=false;this.getUsersByPage();
                    this.$notify({title:"温馨提示",message:"分配成功",type:"success"});
                }else{
                    this.$notify({title:"温馨提示",message:result.data.msg+",分配失败",type:"error"});
                }
            })
        },
        // 领取
        claimOne:function(row){
            this.$confirm("你确定要领取该客户吗?","温馨提示").then(()=>{
                axios({url:"/user/claimFromPool.do",method:"POST",params:{userId:row.id}}).then((result)=>{
                    if(result.data.code==200){
                        this.getUsersByPage();
                        this.$notify({title:"温馨提示",message:"领取成功",type:"success"});
                    }else{
                        this.$notify({title:"温馨提示",message:result.data.msg+",领取失败",type:"error"});
                    }
                })
            })
        },
        // 公海
        showPublicPool:function(){
            this.poolWinOpenStatus=true;
            this.getPublicPoolUsers();
        },
        poolWinClose:function(){this.poolWinOpenStatus=false;},
        getPublicPoolUsers:function(){
            axios({url:"/user/getPublicPoolUsers.do",method:"POST",
                params:{pageNum:this.poolPageNum,pageSize:this.poolPageSize}
            }).then((result)=>{
                this.publicPoolList=result.data.data;
                this.poolTotal=result.data.total;
            })
        },
        poolCurrentChange:function(v){this.poolPageNum=v;this.getPublicPoolUsers();},
        claimFromPool:function(row){
            this.$confirm("你确定要领取该客户吗?","温馨提示").then(()=>{
                axios({url:"/user/claimFromPool.do",method:"POST",params:{userId:row.id}}).then((result)=>{
                    if(result.data.code==200){
                        this.getPublicPoolUsers();this.getUsersByPage();
                        this.$notify({title:"温馨提示",message:"领取成功",type:"success"});
                    }else{
                        this.$notify({title:"温馨提示",message:result.data.msg+",领取失败",type:"error"});
                    }
                })
            })
        },
        // Excel导入导出
        importSuccess:function(response){
            if(response.code==200){
                this.getUsersByPage();
                this.$notify({title:"温馨提示",message:response.data,type:"success"});
            }else{
                this.$notify({title:"温馨提示",message:response.msg,type:"error"});
            }
        },
        importError:function(){this.$notify({title:"温馨提示",message:"导入失败",type:"error"});},
        exportExcel:function(){
            window.open("/user/exportExcel.do?username="+(this.searchForm.username||'')+
                "&tel="+(this.searchForm.tel||'')+"&level="+(this.searchForm.level||'')+
                "&followStatus="+(this.searchForm.followStatus||''));
        }
    }
})
