<template>
  <div class="supplier-dashboard">
    <!-- ==================== 顶部标题栏 ==================== -->
    <div class="dashboard-header">
      <div class="header-left">
        <h2 class="header-title">🏠 供应商管理看板</h2>
      </div>
      <div class="header-right">
        <el-badge :value="alertCount" :hidden="alertCount === 0" class="alert-badge">
          <el-button size="small" icon="el-icon-bell" @click="showAlerts = true">
            预警
          </el-button>
        </el-badge>
        <el-dropdown trigger="click" class="user-dropdown">
          <span class="user-info">
            <el-avatar size="small" icon="el-icon-user-solid" />
            管理员
            <i class="el-icon-arrow-down" />
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item>个人中心</el-dropdown-item>
            <el-dropdown-item>系统设置</el-dropdown-item>
            <el-dropdown-item divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <el-button size="small" icon="el-icon-setting" circle />
      </div>
    </div>

    <!-- ==================== 筛选栏 ==================== -->
    <div class="filter-bar">
      <div class="filter-left">
        <span class="filter-label">📅 时间范围：</span>
        <el-radio-group v-model="timeRange" size="small" @change="onTimeRangeChange">
          <el-radio-button label="today">今日</el-radio-button>
          <el-radio-button label="7days">近7天</el-radio-button>
          <el-radio-button label="30days">近30天</el-radio-button>
          <el-radio-button label="90days">近90天</el-radio-button>
        </el-radio-group>
      </div>
      <div class="filter-right">
        <span class="update-time">
          🔄 数据更新于：{{ lastUpdateTime }}
          <el-button type="text" icon="el-icon-refresh" @click="refreshData">刷新</el-button>
        </span>
        <el-button size="small" type="primary" icon="el-icon-download" @click="exportReport">
          导出报表
        </el-button>
      </div>
    </div>

    <!-- ==================== KPI 指标卡片 ==================== -->
    <el-row :gutter="20" class="kpi-row">
      <el-col :xs="12" :sm="12" :lg="6">
        <div class="kpi-card kpi-card--blue">
          <div class="kpi-icon">
            <i class="el-icon-user-solid" />
          </div>
          <div class="kpi-content">
            <div class="kpi-label">👥 供应商总数</div>
            <count-to :start-val="0" :end-val="kpiData.total" :duration="2000" separator="," class="kpi-value" />
            <div class="kpi-trend kpi-trend--up">环比 +5.2%</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :lg="6">
        <div class="kpi-card kpi-card--green">
          <div class="kpi-icon">
            <i class="el-icon-top" />
          </div>
          <div class="kpi-content">
            <div class="kpi-label">📈 今日新增</div>
            <count-to :start-val="0" :end-val="kpiData.todayNew" :duration="2000" class="kpi-value" />
            <div class="kpi-trend kpi-trend--up">↑ 12.5% vs 昨日</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :lg="6">
        <div class="kpi-card kpi-card--orange">
          <div class="kpi-icon">
            <i class="el-icon-time" />
          </div>
          <div class="kpi-content">
            <div class="kpi-label">⏱️ 平均审核时长</div>
            <div class="kpi-value kpi-value--small">{{ kpiData.avgReviewTime }} <span class="kpi-unit">天</span></div>
            <div class="kpi-trend kpi-trend--down">↓ 0.3 天</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :lg="6">
        <div class="kpi-card kpi-card--red">
          <div class="kpi-icon">
            <i class="el-icon-warning" />
          </div>
          <div class="kpi-content">
            <div class="kpi-label">⚠️ 待处理队列</div>
            <count-to :start-val="0" :end-val="kpiData.pendingTotal" :duration="2000" class="kpi-value" />
            <div class="kpi-trend kpi-trend--warn">🔴 超期 {{ kpiData.pendingOverdue }} 家</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第一行图表：新增趋势 + 类型分布 ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="14">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>📈 每日新增用户趋势</span>
            <el-radio-group v-model="trendDays" size="mini" @change="updateTrendChart">
              <el-radio-button label="7">近7天</el-radio-button>
              <el-radio-button label="30">近30天</el-radio-button>
              <el-radio-button label="90">近90天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="trendChart" class="chart-card__body" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="10">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>🥧 供应商类型分布</span>
          </div>
          <div ref="typePieChart" class="chart-card__body" />
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第二行图表：审核状态 + 地域分布 ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>📊 审核状态分布</span>
          </div>
          <div ref="statusBarChart" class="chart-card__body" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>🌍 地域分布 TOP10</span>
          </div>
          <div ref="regionChart" class="chart-card__body" />
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第三行：实时预警 + 最近注册 ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="8">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>⚡ 实时动态 &amp; 预警</span>
            <el-button type="text" size="mini">查看详情 →</el-button>
          </div>
          <div class="alert-list">
            <div v-for="(alert, idx) in alertList" :key="idx" class="alert-item" :class="'alert-item--' + alert.level">
              <span class="alert-dot">{{ alert.icon }}</span>
              <div class="alert-content">
                <div class="alert-title">{{ alert.title }}</div>
                <div class="alert-desc">{{ alert.desc }}</div>
              </div>
              <span class="alert-time">{{ alert.time }}</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="16">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>📋 最近注册供应商</span>
            <el-button type="text" size="mini">查看全部 →</el-button>
          </div>
          <el-table :data="recentList" stripe size="small" class="recent-table" max-height="260">
            <el-table-column prop="name" label="供应商名称" min-width="140">
              <template slot-scope="scope">
                <el-link type="primary">{{ scope.row.name }}</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="80" />
            <el-table-column prop="region" label="地区" width="80" />
            <el-table-column prop="status" label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="statusTagType(scope.row.status)" size="small" effect="plain">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="注册时间" width="120" />
          </el-table>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 预警弹窗 ==================== -->
    <el-dialog title="预警详情" :visible.sync="showAlerts" width="600px">
      <div class="alert-list">
        <div v-for="(alert, idx) in alertList" :key="idx" class="alert-item" :class="'alert-item--' + alert.level">
          <span class="alert-dot">{{ alert.icon }}</span>
          <div class="alert-content">
            <div class="alert-title">{{ alert.title }}</div>
            <div class="alert-desc">{{ alert.desc }}</div>
          </div>
          <span class="alert-time">{{ alert.time }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import CountTo from 'vue-count-to'
import { debounce } from '@/utils'

// ==================== Mock 数据生成 ====================
const MOCK_DATA = {
  kpi: {
    total: 1248,
    todayNew: 28,
    avgReviewTime: 1.8,
    pendingTotal: 23,
    pendingOverdue: 5
  },
  trend30: generateTrendData(30),
  trend7: generateTrendData(7),
  trend90: generateTrendData(90),
  typeDistribution: [
    { value: 562, name: '制造商' },
    { value: 312, name: '贸易商' },
    { value: 249, name: '服务商' },
    { value: 125, name: '其他' }
  ],
  statusDistribution: [
    { name: '未提交', value: 320, color: '#909399' },
    { name: '审核中', value: 23, color: '#E6A23C' },
    { name: '审核通过', value: 850, color: '#67C23A' },
    { name: '审核驳回', value: 55, color: '#F56C6C' }
  ],
  regionTop10: [
    { name: '广东', value: 186 },
    { name: '浙江', value: 142 },
    { name: '江苏', value: 128 },
    { name: '山东', value: 95 },
    { name: '上海', value: 78 },
    { name: '北京', value: 65 },
    { name: '福建', value: 52 },
    { name: '四川', value: 48 },
    { name: '湖北', value: 41 },
    { name: '河南', value: 36 }
  ],
  alerts: [
    { level: 'red', icon: '🔴', title: '驳回率突增', desc: '今日驳回率 15%（高于均值 3 倍）', time: '10分钟前' },
    { level: 'yellow', icon: '🟡', title: '待审核超期', desc: '5 家供应商超 3 天未审核', time: '30分钟前' },
    { level: 'green', icon: '🟢', title: '注册量正常', desc: '注册量处于正常波动范围内', time: '1小时前' }
  ],
  recentList: [
    { name: '深圳XX科技有限公司', type: '制造商', region: '广东', status: '审核中', time: '2026-05-11' },
    { name: '上海YY贸易有限公司', type: '贸易商', region: '上海', status: '审核通过', time: '2026-05-11' },
    { name: '北京ZZ服务有限公司', type: '服务商', region: '北京', status: '未提交', time: '2026-05-11' },
    { name: '杭州AA电子有限公司', type: '制造商', region: '浙江', status: '审核通过', time: '2026-05-10' },
    { name: '成都BB物流有限公司', type: '服务商', region: '四川', status: '审核驳回', time: '2026-05-10' },
    { name: '广州CC材料有限公司', type: '贸易商', region: '广东', status: '审核中', time: '2026-05-10' },
    { name: '武汉DD机械有限公司', type: '制造商', region: '湖北', status: '审核通过', time: '2026-05-09' },
    { name: '南京EE化工有限公司', type: '其他', region: '江苏', status: '未提交', time: '2026-05-09' }
  ]
}

function generateTrendData(days) {
  const now = new Date()
  const data = []
  for (let i = days - 1; i >= 0; i--) {
    const d = new Date(now)
    d.setDate(d.getDate() - i)
    const dateStr = (d.getMonth() + 1) + '/' + d.getDate()
    data.push({
      date: dateStr,
      count: Math.floor(Math.random() * 35) + 10,
      prevCount: Math.floor(Math.random() * 30) + 8
    })
  }
  return data
}

export default {
  name: 'SupplierDisplay',
  components: { CountTo },

  data() {
    return {
      // 筛选
      timeRange: '30days',
      trendDays: '30',
      lastUpdateTime: '2026-05-11 16:45',
      showAlerts: false,

      // KPI
      kpiData: MOCK_DATA.kpi,

      // 预警
      alertCount: 3,
      alertList: MOCK_DATA.alerts,

      // 最近注册
      recentList: MOCK_DATA.recentList,

      // ECharts 实例
      trendChart: null,
      typePieChart: null,
      statusBarChart: null,
      regionChart: null,

      // resize
      $_resizeHandler: null,
      $_sidebarElm: null
    }
  },

  mounted() {
    this.$nextTick(() => {
      this.initAllCharts()
    })
    this.initResizeListener()
  },

  activated() {
    if (!this.$_resizeHandler) {
      this.initResizeListener()
    }
    this.resizeAllCharts()
  },

  beforeDestroy() {
    this.destroyResizeListener()
    this.disposeAllCharts()
  },

  deactivated() {
    this.destroyResizeListener()
  },

  methods: {
    // ==================== 图表初始化 ====================
    initAllCharts() {
      this.initTrendChart()
      this.initTypePieChart()
      this.initStatusBarChart()
      this.initRegionChart()
    },

    // 每日新增趋势 — 折线图
    initTrendChart() {
      if (!this.$refs.trendChart) return
      this.trendChart = echarts.init(this.$refs.trendChart, 'macarons')
      this.updateTrendChart()
    },

    updateTrendChart() {
      if (!this.trendChart) return
      const trendData = MOCK_DATA['trend' + this.trendDays]
      const dates = trendData.map(d => d.date)
      const counts = trendData.map(d => d.count)
      const prevCounts = trendData.map(d => d.prevCount)

      this.trendChart.setOption({
        tooltip: {
          trigger: 'axis',
          backgroundColor: '#fff',
          borderColor: '#e8e8e8',
          textStyle: { color: '#333' },
          formatter: function(params) {
            let html = '<b>' + params[0].axisValue + '</b><br/>'
            params.forEach(function(p) {
              html += p.marker + ' ' + p.seriesName + '：<b>' + p.value + '</b> 家<br/>'
            })
            return html
          }
        },
        legend: {
          data: ['本年度', '去年同期'],
          right: 0,
          textStyle: { fontSize: 12 }
        },
        grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates,
          axisLabel: {
            interval: Math.floor(dates.length / 6),
            fontSize: 11
          }
        },
        yAxis: {
          type: 'value',
          name: '新增(家)',
          minInterval: 1
        },
        series: [
          {
            name: '本年度',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 4,
            lineStyle: { width: 2.5, color: '#409EFF' },
            itemStyle: { color: '#409EFF' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(64,158,255,0.25)' },
                { offset: 1, color: 'rgba(64,158,255,0.02)' }
              ])
            },
            data: counts
          },
          {
            name: '去年同期',
            type: 'line',
            smooth: true,
            symbol: 'emptyCircle',
            symbolSize: 4,
            lineStyle: { width: 2, type: 'dashed', color: '#C0C4CC' },
            itemStyle: { color: '#C0C4CC' },
            data: prevCounts
          }
        ]
      })
    },

    // 供应商类型分布 — 环形图
    initTypePieChart() {
      if (!this.$refs.typePieChart) return
      this.typePieChart = echarts.init(this.$refs.typePieChart, 'macarons')
      const { typeDistribution } = MOCK_DATA
      const total = typeDistribution.reduce((s, i) => s + i.value, 0)

      this.typePieChart.setOption({
        tooltip: {
          trigger: 'item',
          formatter: function(p) {
            return p.name + '：<b>' + p.value + '</b> 家 (' + p.percent + '%)'
          }
        },
        legend: {
          orient: 'vertical',
          left: 10,
          top: 'center',
          textStyle: { fontSize: 13 },
          formatter: function(name) {
            const item = typeDistribution.find(d => d.name === name)
            return name + '  ' + (item ? (item.value / total * 100).toFixed(1) + '%' : '')
          }
        },
        series: [
          {
            type: 'pie',
            radius: ['55%', '78%'],
            center: ['58%', '50%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 6,
              borderColor: '#fff',
              borderWidth: 3
            },
            label: {
              show: true,
              position: 'inside',
              formatter: '{d}%',
              fontSize: 12,
              fontWeight: 'bold',
              color: '#fff'
            },
            emphasis: {
              label: { fontSize: 18, fontWeight: 'bold' },
              scaleSize: 12
            },
            data: typeDistribution,
            color: ['#409EFF', '#67C23A', '#E6A23C', '#909399']
          }
        ]
      })
    },

    // 审核状态分布 — 横向柱状图
    initStatusBarChart() {
      if (!this.$refs.statusBarChart) return
      this.statusBarChart = echarts.init(this.$refs.statusBarChart, 'macarons')
      const { statusDistribution } = MOCK_DATA

      this.statusBarChart.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: function(params) {
            const p = params[0]
            return p.name + '：<b>' + p.value + '</b> 家'
          }
        },
        grid: { left: '3%', right: '8%', bottom: '3%', top: '5%', containLabel: true },
        xAxis: {
          type: 'value',
          name: '数量(家)',
          axisLabel: { fontSize: 11 }
        },
        yAxis: {
          type: 'category',
          data: statusDistribution.map(d => d.name),
          axisLabel: { fontSize: 13, fontWeight: 'bold' },
          inverse: true
        },
        series: [
          {
            type: 'bar',
            barWidth: '50%',
            label: {
              show: true,
              position: 'right',
              fontSize: 13,
              fontWeight: 'bold',
              formatter: '{c} 家'
            },
            data: statusDistribution.map(d => ({
              value: d.value,
              itemStyle: {
                color: d.color,
                borderRadius: [0, 6, 6, 0]
              }
            }))
          }
        ]
      })

      // 点击下钻
      this.statusBarChart.on('click', (params) => {
        this.$message.info('下钻查看【' + params.name + '】列表（待接入后端）')
      })
    },

    // 地域分布 — 横向柱状图 TOP10
    initRegionChart() {
      if (!this.$refs.regionChart) return
      this.regionChart = echarts.init(this.$refs.regionChart, 'macarons')
      const { regionTop10 } = MOCK_DATA
      const names = regionTop10.map(d => d.name).reverse()
      const values = regionTop10.map(d => d.value).reverse()

      this.regionChart.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: function(params) {
            return params[0].name + '：<b>' + params[0].value + '</b> 家'
          }
        },
        grid: { left: '3%', right: '8%', bottom: '3%', top: '5%', containLabel: true },
        xAxis: {
          type: 'value',
          name: '数量(家)',
          axisLabel: { fontSize: 11 }
        },
        yAxis: {
          type: 'category',
          data: names,
          axisLabel: { fontSize: 12 }
        },
        series: [
          {
            type: 'bar',
            barWidth: '55%',
            label: {
              show: true,
              position: 'right',
              fontSize: 12,
              formatter: '{c} 家'
            },
            data: values.map((v, i) => ({
              value: v,
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                  { offset: 0, color: '#409EFF' },
                  { offset: 1, color: '#79bbff' }
                ]),
                borderRadius: [0, 6, 6, 0]
              }
            }))
          }
        ]
      })
    },

    // ==================== 窗口自适应 ====================
    resizeAllCharts() {
      this.trendChart && this.trendChart.resize()
      this.typePieChart && this.typePieChart.resize()
      this.statusBarChart && this.statusBarChart.resize()
      this.regionChart && this.regionChart.resize()
    },

    initResizeListener() {
      this.$_resizeHandler = debounce(() => {
        this.resizeAllCharts()
      }, 100)
      window.addEventListener('resize', this.$_resizeHandler)
      this.$_sidebarElm = document.getElementsByClassName('sidebar-container')[0]
      this.$_sidebarElm && this.$_sidebarElm.addEventListener('transitionend', this.$_sidebarResizeHandler)
    },

    $_sidebarResizeHandler(e) {
      if (e.propertyName === 'width') {
        this.$_resizeHandler()
      }
    },

    destroyResizeListener() {
      window.removeEventListener('resize', this.$_resizeHandler)
      this.$_resizeHandler = null
      this.$_sidebarElm && this.$_sidebarElm.removeEventListener('transitionend', this.$_sidebarResizeHandler)
    },

    disposeAllCharts() {
      [this.trendChart, this.typePieChart, this.statusBarChart, this.regionChart].forEach(c => {
        c && c.dispose()
      })
      this.trendChart = null
      this.typePieChart = null
      this.statusBarChart = null
      this.regionChart = null
    },

    // ==================== 业务操作 ====================
    onTimeRangeChange(val) {
      this.$message.success('已切换为：' + this.timeRangeLabel(val))
      // 后续接入后端：根据时间范围重新请求数据
    },

    timeRangeLabel(val) {
      const map = { today: '今日', '7days': '近7天', '30days': '近30天', '90days': '近90天' }
      return map[val] || val
    },

    refreshData() {
      this.lastUpdateTime = this.formatNow()
      this.$message.success('数据已刷新')
      // 后续接入后端：this.fetchDashboardData()
      this.resizeAllCharts()
    },

    exportReport() {
      this.$message.success('正在生成导出报表...')
      // 后续接入后端导出
    },

    statusTagType(status) {
      const map = {
        '审核通过': 'success',
        '审核中': 'warning',
        '审核驳回': 'danger',
        '未提交': 'info'
      }
      return map[status] || 'info'
    },

    formatNow() {
      const d = new Date()
      const pad = n => String(n).padStart(2, '0')
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
    }
  }
}
</script>

<style lang="scss" scoped>
// ==================== 整体 ====================
.supplier-dashboard {
  padding: 16px 20px;
  background: #f0f2f5;
  min-height: 100vh;
}

// ==================== 顶部标题栏 ====================
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 0 16px 0;

  .header-title {
    margin: 0;
    font-size: 22px;
    font-weight: 600;
    color: #303133;
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 14px;

    .alert-badge {
      ::v-deep .el-badge__content {
        border: none;
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 6px;
      cursor: pointer;
      font-size: 14px;
      color: #606266;

      &:hover { color: #409EFF; }
    }
  }
}

// ==================== 筛选栏 ====================
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  padding: 12px 16px;
  margin-bottom: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);

  .filter-left {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .filter-label {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
  }

  .filter-right {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .update-time {
    font-size: 13px;
    color: #909399;
  }
}

// ==================== KPI 卡片 ====================
.kpi-row {
  margin-bottom: 16px;
}

.kpi-card {
  display: flex;
  align-items: center;
  padding: 20px 18px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.25s, box-shadow 0.25s;
  overflow: hidden;
  position: relative;

  &::after {
    content: '';
    position: absolute;
    top: -20px;
    right: -20px;
    width: 80px;
    height: 80px;
    border-radius: 50%;
    opacity: 0.08;
  }

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  }

  &--blue::after  { background: #409EFF; }
  &--green::after { background: #67C23A; }
  &--orange::after { background: #E6A23C; }
  &--red::after   { background: #F56C6C; }

  .kpi-icon {
    width: 52px;
    height: 52px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 26px;
    color: #fff;
    flex-shrink: 0;
  }

  &--blue  .kpi-icon { background: linear-gradient(135deg, #409EFF, #66b1ff); }
  &--green .kpi-icon { background: linear-gradient(135deg, #67C23A, #85ce61); }
  &--orange .kpi-icon { background: linear-gradient(135deg, #E6A23C, #ebb563); }
  &--red   .kpi-icon { background: linear-gradient(135deg, #F56C6C, #f78989); }

  .kpi-content {
    margin-left: 16px;
    flex: 1;

    .kpi-label {
      font-size: 14px;
      color: #909399;
      margin-bottom: 6px;
    }

    .kpi-value {
      font-size: 28px;
      font-weight: 700;
      color: #303133;
      line-height: 1.3;

      &--small {
        font-size: 24px;
      }
    }

    .kpi-unit {
      font-size: 14px;
      font-weight: 400;
      color: #909399;
    }

    .kpi-trend {
      font-size: 12px;
      margin-top: 4px;

      &--up   { color: #F56C6C; }
      &--down { color: #67C23A; }
      &--warn { color: #E6A23C; }
    }
  }
}

// ==================== 图表卡片通用 ====================
.chart-row {
  margin-bottom: 16px;
}

.chart-card {
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  padding: 16px;
  height: 100%;
  display: flex;
  flex-direction: column;

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    flex-shrink: 0;
  }

  &__body {
    flex: 1;
    min-height: 280px;
    width: 100%;
  }
}

// ==================== 预警列表 ====================
.alert-list {
  flex: 1;
  overflow-y: auto;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child { border-bottom: none; }

  .alert-dot { font-size: 18px; flex-shrink: 0; }

  .alert-content {
    flex: 1;
    min-width: 0;

    .alert-title {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }

    .alert-desc {
      font-size: 12px;
      color: #909399;
      line-height: 1.5;
    }
  }

  .alert-time {
    font-size: 12px;
    color: #C0C4CC;
    flex-shrink: 0;
    white-space: nowrap;
  }

  &--red .alert-title   { color: #F56C6C; }
  &--yellow .alert-title { color: #E6A23C; }
  &--green .alert-title  { color: #67C23A; }
}

// ==================== 表格 ====================
.recent-table {
  width: 100%;
}

// ==================== 响应式 ====================
@media (max-width: 768px) {
  .supplier-dashboard {
    padding: 10px;
  }

  .kpi-card {
    padding: 14px 12px;

    .kpi-icon {
      width: 40px;
      height: 40px;
      font-size: 20px;
    }

    .kpi-content .kpi-value {
      font-size: 22px !important;
    }
  }

  .chart-card__body {
    min-height: 220px;
  }

  .filter-bar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
