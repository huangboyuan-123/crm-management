new Vue({
    el: "#app",
    data: {
        userList: [],
        deptList: [],
        pageNum: 1,
        pageSize: 10,
        total: 0,
        pageSizes: [5, 10, 15, 20, 30, 50],
        searchFormData: {
            username: undefined,
            tel: undefined,
            deptName: undefined,
            sex: undefined
        }
    },
    created() {
        this.doSearch();
        this.getAllDepts();
    },
    methods: {
        doSearch: function () {
            var params = Object.assign({}, this.searchFormData,
                {pageNum: this.pageNum, pageSize: this.pageSize});
            axios({
                url: "/user/getUsersBySearch.do",
                method: "POST",
                params: params
            }).then((result) => {
                if (result.data.code == 200) {
                    this.userList = result.data.data;
                    this.total = result.data.total;
                } else {
                    this.$notify({ title: "温馨提示", message: result.data.msg, type: "danger" });
                }
            })
        },
        // 搜索按钮（重置到第一页）
        searchUsers: function () {
            this.pageNum = 1;
            this.doSearch();
        },
        getAllDepts: function () {
            axios({
                url: "/dept/getDeptsByPage.do",
                method: "POST",
                params: { pageNum: 1, pageSize: 100 }
            }).then((result) => { this.deptList = result.data.data; })
        },
        currentChange: function (v) { this.pageNum = v; this.doSearch(); },
        sizeChange: function (v) { this.pageSize = v; this.pageNum = 1; this.doSearch(); },
        sexFmt: function (row) { return row.sex == '1' ? '男' : '女'; },
        salFmt: function (row) { return '￥' + row.sal; },
        professionFmt: function (row) {
            var p = ""; switch (row.profession) { case "1": p = "攻城狮"; break; case "2": p = "程序猿"; break; case "3": p = "码龙"; break; } return p;
        }
    }
})
