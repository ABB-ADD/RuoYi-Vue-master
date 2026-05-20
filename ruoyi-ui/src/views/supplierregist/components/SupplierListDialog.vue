<template>
  <el-dialog
    :title="dialogTitle"
    :visible.sync="dialogVisible"
    width="1000px"
    top="8vh"
    :close-on-click-modal="false"
    @opened="onDialogOpened"
    class="supplier-list-dialog"
  >
    <!-- 用 v-if 包裹确保关闭时彻底销毁 -->
    <div v-if="dialogVisible" class="dialog-inner" v-loading="loading">
      <!-- ========== 今日新增：双 Tab 模式 ========== -->
      <template v-if="dialogType === 'todayNew'">
        <el-tabs v-model="todayActiveTab" type="card">
          <el-tab-pane :label="'📈 今日新增（' + todayList.length + '）'" name="today">
            <div class="table-section">
              <el-table
                v-if="todayList.length > 0"
                :data="todayList" stripe size="small" height="380" fit
              >
                <el-table-column prop="name" label="供应商名称" min-width="180" show-overflow-tooltip />
                <el-table-column prop="contactPerson" label="联系人" min-width="75" align="center" />
                <el-table-column prop="contactInfo" label="联系方式" min-width="105" align="center" />
                <el-table-column prop="account" label="用户账号" min-width="130" show-overflow-tooltip />
                <el-table-column prop="time" label="注册时间" min-width="128" align="center" />
                <el-table-column prop="status" label="状态" min-width="90" align="center">
                  <template slot-scope="scope">
                    <el-tag :type="statusTagType(scope.row.status)" size="small" effect="plain">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
              <div v-else class="empty-state">
                <i class="el-icon-document" />
                <p>暂未有今日新增用户</p>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane :label="'📈 昨日新增（' + yesterdayList.length + '）'" name="yesterday">
            <div class="table-section">
              <el-table
                v-if="yesterdayList.length > 0"
                :data="yesterdayList" stripe size="small" height="380" fit
              >
                <el-table-column prop="name" label="供应商名称" min-width="180" show-overflow-tooltip />
                <el-table-column prop="contactPerson" label="联系人" min-width="75" align="center" />
                <el-table-column prop="contactInfo" label="联系方式" min-width="105" align="center" />
                <el-table-column prop="account" label="用户账号" min-width="130" show-overflow-tooltip />
                <el-table-column prop="time" label="注册时间" min-width="128" align="center" />
                <el-table-column prop="status" label="状态" min-width="90" align="center">
                  <template slot-scope="scope">
                    <el-tag :type="statusTagType(scope.row.status)" size="small" effect="plain">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
              <div v-else class="empty-state">
                <i class="el-icon-document" />
                <p>暂未有昨日新增用户</p>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </template>

      <!-- ========== 审批通过 / 审核中：单表格 + 分页 ========== -->
      <template v-else>
        <div class="table-section">
          <el-table
            v-if="pageList.length > 0"
            :data="pageList" stripe size="small" height="380" fit
          >
            <el-table-column prop="name" label="供应商名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="contactPerson" label="联系人" min-width="75" align="center" />
            <el-table-column prop="contactInfo" label="联系方式" min-width="110" align="center" />
            <el-table-column prop="account" label="用户账号" min-width="130" show-overflow-tooltip />
            <el-table-column v-if="dialogType === 'approved'" prop="approveTime" label="审批时间" min-width="128" align="center" />
            <el-table-column v-if="dialogType === 'pending'" prop="submitTime" label="提交时间" min-width="128" align="center" />
            <el-table-column label="状态" min-width="115" align="center">
              <template slot-scope="scope">
                <el-tag :type="pendingStatusTagType(scope.row)" size="small" effect="plain">
                  {{ pendingStatusText(scope.row) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div v-else class="empty-state">
            <i class="el-icon-document" />
            <p>{{ emptyText }}</p>
          </div>
        </div>

        <div class="dialog-pagination" v-if="pageTotal > 0">
          <el-pagination
            background
            layout="total, prev, pager, next, jumper"
            :total="pageTotal"
            :page-size="pageSize"
            :current-page.sync="pageNum"
            @current-change="onPageChange"
          />
        </div>
      </template>
    </div>
  </el-dialog>
</template>

<script>
import {
  getTodayNewList,
  getApprovedSupplierList,
  getPendingSupplierList
} from '@/api/supplier/dashboard'

export default {
  name: 'SupplierListDialog',

  props: {
    visible: { type: Boolean, default: false },
    dialogType: { type: String, default: '' }   // 'todayNew' | 'approved' | 'pending'
  },

  data() {
    return {
      loading: false,
      // 今日/昨日
      todayList: [],
      yesterdayList: [],
      todayActiveTab: 'today',
      // 审批通过 / 审核中（分页）
      pageList: [],
      pageNum: 1,
      pageSize: 15,
      pageTotal: 0
    }
  },

  computed: {
    dialogVisible: {
      get() { return this.visible },
      set(v) { this.$emit('update:visible', v) }
    },
    dialogTitle() {
      const map = {
        todayNew: '📈 新增供应商明细',
        approved: '✔️ 审批通过供应商',
        pending: '⚠️ 审核中供应商'
      }
      return map[this.dialogType] || '供应商明细'
    },
    emptyText() {
      const map = {
        approved: '暂无审批通过的供应商',
        pending: '暂无审核中的供应商'
      }
      return map[this.dialogType] || '暂无数据'
    }
  },

  methods: {
    /** 弹窗打开时加载数据 */
    onDialogOpened() {
      // 每次打开重置为初始状态
      this.todayList = []
      this.yesterdayList = []
      this.pageList = []
      this.pageNum = 1
      this.pageTotal = 0
      this.todayActiveTab = 'today'

      if (this.dialogType === 'todayNew') {
        this.fetchTodayNewList()
      } else if (this.dialogType === 'approved') {
        this.fetchApprovedList()
      } else if (this.dialogType === 'pending') {
        this.fetchPendingList()
      }
    },

    /** 获取今日+昨日新增列表 */
    fetchTodayNewList() {
      this.loading = true
      getTodayNewList().then(res => {
        if (res.code === 200) {
          this.todayList = res.todayList || []
          this.yesterdayList = res.yesterdayList || []
        }
      }).catch(() => {
        this.$message.warning('获取新增明细失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 获取审批通过列表（分页） */
    fetchApprovedList() {
      this.loading = true
      getApprovedSupplierList({ pageNum: this.pageNum, pageSize: this.pageSize }).then(res => {
        if (res.code === 200) {
          this.pageList = res.rows || []
          this.pageTotal = res.total || 0
        }
      }).catch(() => {
        this.$message.warning('获取审批通过列表失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 获取审核中列表（分页） */
    fetchPendingList() {
      this.loading = true
      getPendingSupplierList({ pageNum: this.pageNum, pageSize: this.pageSize }).then(res => {
        if (res.code === 200) {
          this.pageList = res.rows || []
          this.pageTotal = res.total || 0
        }
      }).catch(() => {
        this.$message.warning('获取审核中列表失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 分页切换 */
    onPageChange(page) {
      this.pageNum = page
      if (this.dialogType === 'approved') {
        this.fetchApprovedList()
      } else if (this.dialogType === 'pending') {
        this.fetchPendingList()
      }
    },

    /** 状态 → el-tag type（今日/昨日新增用） */
    statusTagType(status) {
      const map = {
        '审核通过': 'success',
        '审核中': 'warning',
        '审核驳回': 'danger',
        '未提交': 'info',
        '用户未开始填报': ''
      }
      return map[status] || 'info'
    },

    /** 🆕 审核中/审批通过弹窗 — 计算天数文本（提交当天不计入） */
    pendingStatusText(row) {
      if (this.dialogType === 'approved') return '审核通过'
      if (!row.submitTime) return '审核中'
      const days = this.calcDaysSinceSubmit(row.submitTime)
      if (days <= 0) return '审核中'
      return '审核中(滞留' + days + '天)'
    },

    /** 🆕 审核中/审批通过弹窗 — 标签颜色 */
    pendingStatusTagType(row) {
      if (this.dialogType === 'approved') return 'success'
      if (!row.submitTime) return 'warning'
      const days = this.calcDaysSinceSubmit(row.submitTime)
      if (days > 14) return 'danger'
      if (days > 7) return 'warning'
      return ''
    },

    /** 🆕 计算提交至今的日历天数（提交当天不计） */
    calcDaysSinceSubmit(submitTime) {
      // 截取到日期部分，忽略时分秒
      const submitDate = new Date(submitTime.replace(/-/g, '/'))
      submitDate.setHours(0, 0, 0, 0)
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      const diffMs = today - submitDate
      return Math.floor(diffMs / (1000 * 60 * 60 * 24))
    }
  }
}
</script>

<style lang="scss" scoped>
.supplier-list-dialog {
  ::v-deep .el-dialog__body {
    padding: 12px 20px 16px;
  }

  ::v-deep .el-tabs__header {
    margin-bottom: 10px;
  }

  .dialog-inner {
    // 固定最小高度，防止数据加载前后弹窗尺寸跳变产生抖动
    // 10 行表格(380px) + tabs头(44px) + 分页(44px) ≈ 468px
    min-height: 460px;
  }

  .table-section {
    // 固定高度 = 表格 380px，确保有/无数据时区域尺寸一致
    height: 380px;
    position: relative;
  }

  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: #c0c4cc;

    i {
      font-size: 56px;
      margin-bottom: 12px;
    }

    p {
      margin: 0;
      font-size: 14px;
      color: #909399;
    }
  }

  .dialog-pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 14px;
    padding-top: 8px;
  }
}
</style>
