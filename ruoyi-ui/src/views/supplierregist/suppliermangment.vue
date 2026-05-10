<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="用户账号" prop="userName">
        <el-input v-model="queryParams.userName" placeholder="请输入用户账号" clearable style="width: 150px"
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="公司名称" prop="companyName">
        <el-input v-model="queryParams.companyName" placeholder="请输入公司名称" clearable style="width: 150px"
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="联系人" prop="contactPerson">
        <el-input v-model="queryParams.contactPerson" placeholder="请输入联系人" clearable style="width: 150px"
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号码" prop="phonenumber">
        <el-input v-model="queryParams.phonenumber" placeholder="请输入手机号码" clearable style="width: 150px"
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="账号状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
          <el-option label="正常" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间">
        <el-date-picker v-model="dateRange" style="width: 240px" value-format="yyyy-MM-dd HH:mm:ss" type="daterange"
          range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"
          :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['supplier:mange:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['supplier:mange:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['supplier:mange:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" :columns="columns"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="用户编号" align="center" key="userId" prop="userId" v-if="columns.userId.visible"
        width="100" />
      <el-table-column label="用户账号" align="center" key="userName" prop="userName" v-if="columns.userName.visible"
        :show-overflow-tooltip="true" width="120" />
      <el-table-column label="公司名称" align="center" key="companyName" prop="companyName"
        v-if="columns.companyName.visible" :show-overflow-tooltip="true" min-width="150" />
      <el-table-column label="联系人" align="center" key="contactPerson" prop="contactPerson"
        v-if="columns.contactPerson.visible" width="100" />
      <el-table-column label="手机号码" align="center" key="phonenumber" prop="phonenumber"
        v-if="columns.phonenumber.visible" width="130" />
      <el-table-column label="账号状态" align="center" key="status" prop="status" v-if="columns.status.visible" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'" size="small">
            {{ scope.row.status === '0' ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录时间" align="center" key="loginDate" prop="loginDate" v-if="columns.loginDate.visible"
        width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.loginDate) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建者" align="center" key="createBy" prop="createBy" v-if="columns.createBy.visible"
        width="100" :show-overflow-tooltip="true" />
      <el-table-column label="创建时间" align="center" key="createTime" prop="createTime" v-if="columns.createTime.visible"
        width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)"
            v-hasPermi="['supplier:mange:query']">查看</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['supplier:mange:edit']">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="用户账号" prop="userName">
              <el-input v-model="form.userName" placeholder="请输入用户账号" maxlength="30" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公司名称" prop="companyName">
              <el-input v-model="form.companyName" placeholder="请输入公司名称" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入联系人" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号码" prop="phonenumber">
              <el-input v-model="form.phonenumber" placeholder="请输入手机号码" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="账号状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio label="0">正常</el-radio>
                <el-radio label="1">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入备注"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="供应商详情" :visible.sync="detailOpen" width="800px" append-to-body>
      <el-descriptions :column="2" border v-if="detailData">
        <el-descriptions-item label="用户编号">{{ detailData.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户账号">{{ detailData.userName }}</el-descriptions-item>
        <el-descriptions-item label="公司名称">{{ detailData.companyName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detailData.contactPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号码">{{ detailData.phonenumber || '-' }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">
          <el-tag :type="detailData.status === '0' ? 'success' : 'danger'" size="small">
            {{ detailData.status === '0' ? '正常' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最后登录时间">{{ parseTime(detailData.loginDate) }}</el-descriptions-item>
        <el-descriptions-item label="创建者">{{ detailData.createBy }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ parseTime(detailData.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailOpen = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    getSupplierMangeList,
    getSupplierMange,
    addSupplierMange,
    updateSupplierMange,
    delSupplierMange
  } from "@/api/supplier";

  export default {
    name: "SupplierMange",
    data() {
      return {
        loading: true,
        showSearch: true,
        ids: [],
        single: true,
        multiple: true,
        total: 0,
        dataList: [],
        title: "",
        open: false,
        detailOpen: false,
        detailData: null,
        dateRange: [],
        form: {},
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          userName: null,
          companyName: null,
          contactPerson: null,
          phonenumber: null,
          status: null
        },
        columns: {
          userId: {
            label: "用户编号",
            visible: true
          },
          userName: {
            label: "用户账号",
            visible: true
          },
          companyName: {
            label: "公司名称",
            visible: true
          },
          contactPerson: {
            label: "联系人",
            visible: true
          },
          phonenumber: {
            label: "手机号码",
            visible: true
          },
          status: {
            label: "账号状态",
            visible: true
          },
          loginDate: {
            label: "最后登录时间",
            visible: true
          },
          createBy: {
            label: "创建者",
            visible: true
          },
          createTime: {
            label: "创建时间",
            visible: true
          }
        },
        rules: {
          userName: [{
            required: true,
            message: "用户账号不能为空",
            trigger: "blur"
          }],
          companyName: [{
            required: true,
            message: "公司名称不能为空",
            trigger: "blur"
          }]
        }
      };
    },
    created() {
      this.getList();
    },
    methods: {
      getList() {
        this.loading = true;
        getSupplierMangeList(this.queryParams).then(response => {
          this.dataList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      resetQuery() {
        this.dateRange = [];
        this.resetForm("queryForm");
        this.handleQuery();
      },
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.userId);
        this.single = selection.length !== 1;
        this.multiple = !selection.length;
      },
      handleDetail(row) {
        const userId = row.userId || this.ids[0];
        getSupplierMange(userId).then(response => {
          this.detailData = response.data;
          this.detailOpen = true;
        });
      },
      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加供应商";
      },
      handleUpdate(row) {
        const userId = row.userId || this.ids[0];
        getSupplierMange(userId).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改供应商";
        });
      },
      submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.userId) {
              updateSupplierMange(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addSupplierMange(this.form).then(response => {
                this.$modal.msgSuccess("新增成功");
                this.open = false;
                this.getList();
              });
            }
          }
        });
      },
      cancel() {
        this.open = false;
        this.reset();
      },
      reset() {
        this.form = {
          userId: null,
          userName: null,
          companyName: null,
          contactPerson: null,
          phonenumber: null,
          status: "0",
          remark: null
        };
        this.resetForm("form");
      },
      handleDelete(row) {
        const userIds = row.userId || this.ids;
        this.$modal.confirm('是否确认删除用户编号为"' + userIds + '"的数据项？').then(() => {
          return delSupplierMange(userIds);
        }).then(() => {
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {});
      },
      handleExport() {
        this.download('supplierRegister/supplierMange/export', {
          ...this.queryParams
        }, `supplier_mange_${new Date().getTime()}.xlsx`);
      }
    }
  };
</script>

<style>
  .app-container {
    width: 100% !important;
    min-width: 1200px !important;
    overflow: visible !important;
    flex-direction: column;

  }
</style>
