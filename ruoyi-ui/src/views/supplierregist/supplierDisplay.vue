<template>
  <div class="supplier-dashboard">
    <!-- ==================== 顶部标题栏 ==================== -->
    <div class="dashboard-header">
      <div class="header-left">
        <h2 class="header-title">🏠 供应商管理综合展示看板</h2>
      </div>
    </div>

    <!-- ==================== 筛选栏 ==================== -->
    <div class="filter-bar">
      <div class="filter-right">
        <span class="update-time">
          🔄 数据更新于：<strong>{{ lastUpdateTime }}</strong>
          <el-button type="text" icon="el-icon-refresh" @click="refreshData" style="font-size: 15px;">刷新</el-button>
        </span>
      </div>
    </div>

    <!-- ==================== KPI 指标卡片 ==================== -->
    <el-row :gutter="20" class="kpi-row">
      <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
        <div class="kpi-card kpi-card--blue">
          <div class="kpi-icon"><i class="el-icon-user-solid" /></div>
          <div class="kpi-content">
            <div class="kpi-label">👥 供应商注册总数</div>
            <div class="kpi-value-row">
              <count-to :start-val="0" :end-val="dashboard.kpi.totalSupplier" :duration="2000" separator=","
                class="kpi-value" />
              <el-select v-model="supplierPeriod" size="mini" class="period-select" @change="onSupplierPeriodChange">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近一年" value="365" />
              </el-select>
            </div>
            <div class="kpi-trend kpi-trend--up">新增 {{ supplierPeriodCount }} 人</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
        <div class="kpi-card kpi-card--green" @click="openDialog('todayNew')">
          <div class="kpi-icon"><i class="el-icon-top" /></div>
          <div class="kpi-content">
            <div class="kpi-label">📈 今日新增</div>
            <count-to :start-val="0" :end-val="dashboard.kpi.todayNewCount" :duration="2000" class="kpi-value" />
            <div class="kpi-trend kpi-trend--up">昨日新增 {{ dashboard.kpi.yesterdayNewCount }} 人</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
        <div class="kpi-card kpi-card--orange" @click="openDialog('approved')">
          <div class="kpi-icon"><i class="el-icon-folder-checked" /></div>
          <div class="kpi-content">
            <div class="kpi-label">✔️️ 审批通过供应商数量</div>
            <count-to :start-val="0" :end-val="dashboard.kpi.filledCount" :duration="2000" class="kpi-value" />
            <div class="kpi-trend kpi-trend--down">占注册总数 {{ dashboard.kpi.filledRate }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
        <div class="kpi-card kpi-card--red" @click="openDialog('pending')">
          <div class="kpi-icon"><i class="el-icon-s-check" /></div>
          <div class="kpi-content">
            <div class="kpi-label">⚠️ 审核中供应商数量</div>
            <count-to :start-val="0" :end-val="dashboard.kpi.pendingReview" :duration="2000" class="kpi-value" />
            <div class="kpi-trend kpi-trend--warn">占注册总数 {{ pendingRate }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第一行图表：每日新增趋势（独占一行） ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>📈 每日新增用户趋势</span>
            <el-radio-group v-model="trendDays" size="mini" @change="onTrendDaysChange">
              <el-radio-button label="7">近7天</el-radio-button>
              <el-radio-button label="30">近30天</el-radio-button>
              <el-radio-button label="90">近90天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="trendChart" class="chart-card__body" />
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第二行图表：供应商类型分布 + 热门二级分类 ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>🥧 供应商类型分布</span>
          </div>
          <div ref="typePieChart" class="chart-card__body" />
        </div>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>🏷️ 主营业务 TOP10</span>
          </div>
          <div ref="businessL2Bar" class="chart-card__body" />
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第三行图表：审核状态 + 地域分布 ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>📊 审核状态分布</span>
          </div>
          <div ref="statusBarChart" class="chart-card__body" />
        </div>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>🌍 地域分布 TOP10</span>
          </div>
          <div ref="regionChart" class="chart-card__body" />
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第四行图表：行业类别分布 + 企业性质分布 ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>🏭 行业类别分布</span>
          </div>
          <div ref="industryChart" class="chart-card__body" />
        </div>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>🏢 企业性质分布</span>
          </div>
          <div ref="enterpriseNatureChart" class="chart-card__body" />
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第五行：最近注册供应商 ==================== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-card__header">
            <span>📋 最近注册供应商</span>
            <el-select v-model="recentLimit" size="mini" class="recent-limit-select" @change="onRecentLimitChange">
              <el-option :label="'默认20条'" :value="20" />
              <el-option :label="'50条'" :value="50" />
              <el-option :label="'100条'" :value="100" />
            </el-select>
          </div>
          <el-table :data="dashboard.recentList" stripe size="small" class="recent-table" max-height="260" fit>
            <el-table-column prop="name" label="供应商名称" min-width="100" align="center">
              <template slot-scope="scope">
                {{ scope.row.name }}
              </template>
            </el-table-column>
            <el-table-column prop="contactPerson" label="联系人" min-width="70" align="center" />
            <el-table-column prop="contactInfo" label="联系方式" min-width="100" align="center" />
            <el-table-column prop="account" label="用户账号" min-width="90" align="center" />
            <el-table-column prop="type" label="类型" min-width="70" align="center" />
            <el-table-column prop="region" label="地区" min-width="60" align="center" />
            <el-table-column prop="status" label="状态" min-width="100" align="center">
              <template slot-scope="scope">
                <el-tag :type="statusTagType(scope.row.status)" size="small" effect="plain">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="注册时间" min-width="95" align="center" />
          </el-table>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== KPI 卡片下钻弹窗 ==================== -->
    <SupplierListDialog
      :visible.sync="dialogVisible"
      :dialog-type="dialogType"
    />

  </div>
</template>

<script>
  import * as echarts from 'echarts'
  import CountTo from 'vue-count-to'
  import {
    debounce
  } from '@/utils'
  import {
    getDashboard
  } from '@/api/supplier/dashboard'
  import SupplierListDialog from './components/SupplierListDialog.vue'

  // ============================================================================
  // 📦 后端接口：GET /supplierRegister/dashboard/summary?range=today|7days|30days|90days
  // 返回结构 SupplierDashboardVO，赋值给 this.dashboard 即可驱动全部图表
  // ============================================================================


  export default {
    name: 'SupplierDisplay',
    components: {
      CountTo,
      SupplierListDialog
    },

    data() {
      return {
        trendDays: '90',
        lastUpdateTime: '—',
        loading: false,

        // 🆕 供应商总数卡片中的时间段下拉
        supplierPeriod: '7',

        // 🆕 最近注册列表条数
        recentLimit: 20,

        dashboard: {
          updateTime: '',
          kpi: {
            totalSupplier: 0,
            filledCount: 0,
            filledRate: '—',
            pendingReview: 0,
            overdueCount: 0
          },
          trendList: [],
          typeDistribution: [],
          statusDistribution: [],
          regionTop10: [],
          industryDistribution: [],
          enterpriseNatureDistribution: [],
          recentList: [],
          alertList: []
        },

        // ECharts 实例引用
        trendChart: null,
        typePieChart: null,
        statusBarChart: null,
        regionChart: null,
        industryChart: null,
        enterpriseNatureChart: null,

        // 🆕 主营业务图表
        businessL2Bar: null,

        // 🆕 弹窗状态
        dialogVisible: false,
        dialogType: '',

        // resize 自适应
        $_resizeHandler: null,
        $_sidebarElm: null
      }
    },

    computed: {
      /** 🆕 供应商总数卡片 — 根据下拉选项返回对应时间段新增人数 */
      supplierPeriodCount() {
        const kpi = this.dashboard.kpi
        switch (this.supplierPeriod) {
          case '7':
            return kpi.newLast7Days || 0
          case '30':
            return kpi.newLast30Days || 0
          case '365':
            return kpi.newLast365Days || 0
          default:
            return 0
        }
      },

      /** 🆕 审核中占比 */
      pendingRate() {
        const kpi = this.dashboard.kpi
        if (!kpi.totalSupplier || kpi.totalSupplier === 0) return '0%'
        return (kpi.pendingReview * 100 / kpi.totalSupplier).toFixed(1) + '%'
      }
    },

    created() {
      this.fetchDashboard()
    },

    mounted() {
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
      // ==================== 所有图表初始化 ====================
      initAllCharts() {
        this.initTrendChart()
        this.initTypePieChart()
        this.initStatusBarChart()
        this.initRegionChart()
        this.initIndustryChart()
        this.initEnterpriseNatureChart()
        this.initBusinessL2Bar()
      },

      // ---------- 每日新增趋势（折线图，单线） ----------
      initTrendChart() {
        if (!this.$refs.trendChart) return
        this.trendChart = echarts.init(this.$refs.trendChart, 'macarons')
        this.updateTrendChart()
      },

      updateTrendChart() {
        if (!this.trendChart) return
        const trendData = this.dashboard.trendList || []
        const dates = trendData.map(d => d.date)
        const counts = trendData.map(d => d.count)

        this.trendChart.setOption({
          tooltip: {
            trigger: 'axis',
            backgroundColor: '#fff',
            borderColor: '#e8e8e8',
            textStyle: {
              color: '#333'
            },
            formatter(params) {
              return '<b>' + params[0].axisValue + '</b><br/>' +
                params[0].marker + ' 新增：<b>' + params[0].value + '</b> 家'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            top: '10%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            boundaryGap: false,
            data: dates,
            axisLabel: {
              interval: Math.floor(Math.max(dates.length, 1) / 6) || 0,
              fontSize: 11
            }
          },
          yAxis: {
            type: 'value',
            name: '新增(家)',
            minInterval: 1
          },
          series: [{
            name: '每日新增',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 5,
            lineStyle: {
              width: 2.5,
              color: '#409EFF'
            },
            itemStyle: {
              color: '#409EFF'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
                  offset: 0,
                  color: 'rgba(64,158,255,0.25)'
                },
                {
                  offset: 1,
                  color: 'rgba(64,158,255,0.02)'
                }
              ])
            },
            data: counts,
            markLine: {
              silent: true,
              lineStyle: {
                type: 'dashed',
                color: '#E6A23C'
              },
              data: [{
                type: 'average',
                name: '均值'
              }]
            }
          }]
        })
      },

      // ---------- 供应商类型分布（环形图，加宽 10%） ----------
      initTypePieChart() {
        if (!this.$refs.typePieChart) return
        this.typePieChart = echarts.init(this.$refs.typePieChart, 'macarons')
        const arr = this.dashboard.typeDistribution
        const total = arr.reduce((s, i) => s + i.value, 0)
        const COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#909399']

        this.typePieChart.setOption({
          tooltip: {
            trigger: 'item',
            formatter(p) {
              return p.name + '：<b>' + p.value + '</b> 家 (' + p.percent + '%)'
            }
          },
          legend: {
            orient: 'vertical',
            left: 10,
            top: 'center',
            textStyle: {
              fontSize: 13
            },
            formatter(name) {
              const item = arr.find(d => d.name === name)
              return name + '  ' + (item ? (item.value / total * 100).toFixed(1) + '%' : '')
            }
          },
          series: [{
            type: 'pie',
            radius: ['45%', '78%'], // 原 ['55%','78%']，内径 -10% → 更宽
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
              label: {
                fontSize: 18,
                fontWeight: 'bold'
              },
              scaleSize: 12
            },
            data: arr,
            color: COLORS
          }]
        })
      },

      // ---------- 审核状态分布（横向柱状图） ----------
      initStatusBarChart() {
        if (!this.$refs.statusBarChart) return
        this.statusBarChart = echarts.init(this.$refs.statusBarChart, 'macarons')
        const arr = this.dashboard.statusDistribution

        this.statusBarChart.setOption({
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            },
            formatter(params) {
              return params[0].name + '：<b>' + params[0].value + '</b> 家'
            }
          },
          grid: {
            left: '3%',
            right: '10%',
            bottom: '3%',
            top: '5%',
            containLabel: true
          },
          xAxis: {
            type: 'value',
            name: '数量(家)',
            axisLabel: {
              fontSize: 11
            }
          },
          yAxis: {
            type: 'category',
            data: arr.map(d => d.name),
            axisLabel: {
              fontSize: 13,
              fontWeight: 'bold'
            },
            inverse: true
          },
          series: [{
            type: 'bar',
            barWidth: '50%',
            label: {
              show: true,
              position: 'right',
              fontSize: 13,
              fontWeight: 'bold',
              formatter: '{c} 家'
            },
            data: arr.map(d => ({
              value: d.value,
              itemStyle: {
                color: this.statusColor(d.name),
                borderRadius: [0, 6, 6, 0]
              }
            }))
          }]
        })

        this.statusBarChart.on('click', (params) => {
          this.$message.info('下钻查看【' + params.name + '】列表（待接入后端）')
        })
      },

      // ---------- 地域分布 TOP10（横向柱状图） ----------
      initRegionChart() {
        if (!this.$refs.regionChart) return
        this.regionChart = echarts.init(this.$refs.regionChart, 'macarons')
        const arr = this.dashboard.regionTop10
        const names = arr.map(d => d.name).reverse()
        const values = arr.map(d => d.value).reverse()

        this.regionChart.setOption({
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            },
            formatter(params) {
              return params[0].name + '：<b>' + params[0].value + '</b> 家'
            }
          },
          grid: {
            left: '3%',
            right: '8%',
            bottom: '3%',
            top: '5%',
            containLabel: true
          },
          xAxis: {
            type: 'value',
            name: '数量(家)',
            axisLabel: {
              fontSize: 11
            }
          },
          yAxis: {
            type: 'category',
            data: names,
            axisLabel: {
              fontSize: 12
            }
          },
          series: [{
            type: 'bar',
            barWidth: '55%',
            label: {
              show: true,
              position: 'right',
              fontSize: 12,
              formatter: '{c} 家'
            },
            data: values.map(v => ({
              value: v,
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
                  offset: 0,
                  color: '#409EFF'
                }, {
                  offset: 1,
                  color: '#79bbff'
                }]),
                borderRadius: [0, 6, 6, 0]
              }
            }))
          }]
        })
      },

      // ---------- 🆕 行业类别分布（横向柱状图） ----------
      initIndustryChart() {
        if (!this.$refs.industryChart) return
        this.industryChart = echarts.init(this.$refs.industryChart, 'macarons')
        const arr = this.dashboard.industryDistribution
        const COLORS = ['#5470C6', '#91CC75', '#FAC858', '#EE6666', '#73C0DE']

        this.industryChart.setOption({
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            },
            formatter(params) {
              return params[0].name + '：<b>' + params[0].value + '</b> 家'
            }
          },
          grid: {
            left: '3%',
            right: '8%',
            bottom: '3%',
            top: '5%',
            containLabel: true
          },
          xAxis: {
            type: 'value',
            name: '数量(家)',
            axisLabel: {
              fontSize: 11
            }
          },
          yAxis: {
            type: 'category',
            data: arr.map(d => d.name).reverse(),
            axisLabel: {
              fontSize: 11
            },
            inverse: true
          },
          series: [{
            type: 'bar',
            barWidth: '50%',
            label: {
              show: true,
              position: 'right',
              fontSize: 12,
              fontWeight: 'bold',
              formatter: '{c} 家'
            },
            data: arr.map((d, i) => ({
              value: d.value,
              itemStyle: {
                color: COLORS[i % COLORS.length],
                borderRadius: [0, 6, 6, 0]
              }
            })).reverse()
          }]
        })
      },

      // ---------- 🆕 企业性质分布（环形图） ----------
      initEnterpriseNatureChart() {
        if (!this.$refs.enterpriseNatureChart) return
        this.enterpriseNatureChart = echarts.init(this.$refs.enterpriseNatureChart, 'macarons')
        const arr = this.dashboard.enterpriseNatureDistribution
        const total = arr.reduce((s, i) => s + i.value, 0)
        const COLORS = ['#5470C6', '#91CC75', '#FAC858', '#EE6666', '#73C0DE', '#FC8452']

        this.enterpriseNatureChart.setOption({
          tooltip: {
            trigger: 'item',
            formatter(p) {
              return p.name + '：<b>' + p.value + '</b> 家 (' + p.percent + '%)'
            }
          },
          legend: {
            orient: 'vertical',
            left: 10,
            top: 'center',
            textStyle: {
              fontSize: 12
            },
            formatter(name) {
              const item = arr.find(d => d.name === name)
              return name + '  ' + (item ? (item.value / total * 100).toFixed(1) + '%' : '')
            }
          },
          series: [{
            type: 'pie',
            radius: ['45%', '78%'],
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
              fontSize: 11,
              fontWeight: 'bold',
              color: '#fff'
            },
            emphasis: {
              label: {
                fontSize: 16,
                fontWeight: 'bold'
              },
              scaleSize: 10
            },
            data: arr,
            color: COLORS
          }]
        })
      },

      // ==================== 🆕 主营业务图表 ====================

      /** 二级分类 TOP10 横向柱状图（从高到低排列，最多变配色） */
      initBusinessL2Bar() {
        if (!this.$refs.businessL2Bar) return
        this.businessL2Bar = echarts.init(this.$refs.businessL2Bar)
        const bs = this.dashboard.businessScope || {}
        const arr = (bs.topL2List || []).slice(0, 10)
        // 后端已按 value 降序；用 reverse 让横向柱状图从上到下 = 从高到低
        const names = arr.map(d => d.name).reverse()
        const values = arr.map(d => d.value).reverse()

        if (arr.length === 0) {
          this.businessL2Bar.setOption({
            title: {
              text: '暂无数据',
              left: 'center',
              top: 'center',
              textStyle: {
                color: '#999',
                fontSize: 14
              }
            }
          })
          return
        }

        // 10 种渐变色，支持超过 4 条也不重复灰色
        const COLOR_PAIRS = [
          ['#F56C6C', '#f89898'],
          ['#E6A23C', '#f0c87a'],
          ['#409EFF', '#79bbff'],
          ['#67C23A', '#95d475'],
          ['#5470C6', '#8b9fd6'],
          ['#EE6666', '#f59999'],
          ['#FAC858', '#fcdb80'],
          ['#91CC75', '#b2da82'],
          ['#73C0DE', '#9bd1e8'],
          ['#FC8452', '#fda775']
        ]

        this.businessL2Bar.setOption({
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            },
            formatter(p) {
              return p[0].name + '：<b>' + p[0].value + '</b> 家'
            }
          },
          grid: {
            left: '3%',
            right: '10%',
            bottom: '3%',
            top: '5%',
            containLabel: true
          },
          xAxis: {
            type: 'value',
            name: '供应商数',
            axisLabel: {
              fontSize: 10
            }
          },
          yAxis: {
            type: 'category',
            data: names,
            axisLabel: {
              fontSize: 10,
              width: 120,
              overflow: 'truncate'
            }
          },
          series: [{
            type: 'bar',
            barWidth: '55%',
            label: {
              show: true,
              position: 'right',
              fontSize: 10,
              fontWeight: 'bold',
              formatter: '{c} 家'
            },
            data: values.map((v, i) => {
              const [c1, c2] = COLOR_PAIRS[i % COLOR_PAIRS.length]
              return {
                value: v,
                itemStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
                      offset: 0,
                      color: c1
                    },
                    {
                      offset: 1,
                      color: c2
                    }
                  ]),
                  borderRadius: [0, 4, 4, 0]
                }
              }
            })
          }]
        })
      },

      // ==================== 窗口自适应 ====================
      resizeAllCharts() {
        const charts = [this.trendChart, this.typePieChart, this.statusBarChart, this.regionChart, this.industryChart,
          this.enterpriseNatureChart, this.businessL2Bar
        ]
        charts.forEach(c => c && c.resize())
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
        const charts = [this.trendChart, this.typePieChart, this.statusBarChart, this.regionChart, this.industryChart,
          this.enterpriseNatureChart, this.businessL2Bar
        ]
        charts.forEach(c => c && c.dispose())
        // 清空引用，避免残留已销毁实例
        this.trendChart = null
        this.typePieChart = null
        this.statusBarChart = null
        this.regionChart = null
        this.industryChart = null
        this.enterpriseNatureChart = null
        this.businessL2Bar = null
      },

      // ==================== 数据获取 ====================

      /** 从后端获取看板聚合数据 */
      fetchDashboard() {
        this.loading = true
        const params = {}
        // 趋势天数单独传给后端，后端返回对应粒度的 trendList
        if (this.trendDays) {
          params.trendDays = this.trendDays
        }
        // 最近注册列表条数
        params.recentLimit = this.recentLimit
        getDashboard(params).then(res => {
          if (res.code === 200 && res.data) {
            this.dashboard = res.data
            this.lastUpdateTime = res.data.updateTime || this.formatNow()
            this.$nextTick(() => {
              // 先销毁旧实例再重新初始化，避免残留空数据图表
              this.disposeAllCharts()
              this.initAllCharts()
            })
          }
        }).catch(() => {
          // 接口不可用时使用空数据维持页面不报错
          this.$message.warning('获取看板数据失败，请稍后重试')
        }).finally(() => {
          this.loading = false
        })
      },

      // ==================== 业务操作 ====================

      /** 🆕 供应商总数卡片 — 时间段下拉切换（纯前端切换，无需请求后端） */
      onSupplierPeriodChange() {
        // 数据已由后端一次性返回，仅切换前端显示
      },

      refreshData() {
        this.fetchDashboard()
      },

      /** 🆕 打开 KPI 卡片下钻弹窗 */
      openDialog(type) {
        this.dialogType = type
        this.dialogVisible = true
      },

      /** 最近注册列表条数切换 */
      onRecentLimitChange() {
        this.fetchDashboard()
      },

      /** 趋势天数切换：重新请求后端对应粒度的趋势数据 */
      onTrendDaysChange() {
        this.fetchDashboard()
      },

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

      statusColor(name) {
        const map = {
          '未提交': '#909399',
          '审核中': '#E6A23C',
          '审核通过': '#67C23A',
          '审核驳回': '#F56C6C'
        }
        return map[name] || '#909399'
      },

      formatNow() {
        const d = new Date()
        const pad = n => String(n).padStart(2, '0')
        return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()) + ' ' + pad(d.getHours()) + ':' +
          pad(d.getMinutes())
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
      font-size: 16px;
      color: #303133;

      strong {
        font-weight: 700;
        color: #409EFF;
      }
    }
  }

  // ==================== KPI 卡片 ====================
  .kpi-row {
    margin-bottom: 16px;

    // el-col 换行后的垂直间距（row-gap 对 el-row flex 容器不生效，用 margin-bottom 替代）
    ::v-deep .el-col {
      margin-bottom: 20px;
    }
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
    min-height: 112px;
    box-sizing: border-box;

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

    &--blue::after {
      background: #409EFF;
    }

    &--green::after {
      background: #67C23A;
    }

    &--orange::after {
      background: #E6A23C;
    }

    &--red::after {
      background: #F56C6C;
    }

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

    &--blue .kpi-icon {
      background: linear-gradient(135deg, #409EFF, #66b1ff);
    }

    &--green .kpi-icon {
      background: linear-gradient(135deg, #67C23A, #85ce61);
    }

    &--orange .kpi-icon {
      background: linear-gradient(135deg, #E6A23C, #ebb563);
    }

    &--red .kpi-icon {
      background: linear-gradient(135deg, #F56C6C, #f78989);
    }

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
      }

      .kpi-trend {
        font-size: 12px;
        margin-top: 4px;
      }

      .kpi-trend--up {
        color: #F56C6C;
      }

      .kpi-trend--down {
        color: #67C23A;
      }

      .kpi-trend--warn {
        color: #E6A23C;
      }
    }

    .kpi-value-row {
      display: flex;
      align-items: baseline;
      gap: 10px;
      flex-wrap: nowrap;

      .kpi-value {
        font-size: 28px;
        font-weight: 700;
        color: #303133;
        line-height: 1.3;
        flex-shrink: 0;
      }

      .period-select {
        width: 100px;
        flex-shrink: 0;
      }
    }
  }

  // ==================== 图表卡片通用 ====================
  .chart-row {
    margin-bottom: 16px;

    // 图表卡片换行后的垂直间距
    ::v-deep .el-col {
      margin-bottom: 16px;
    }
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

  // ==================== 表格 ====================
  .recent-table {
    width: 100%;
  }

  .recent-limit-select {
    width: 110px;
  }

  // ==================== 响应式 ====================

  // 中等屏幕（平板/窗口化）：992px ~ 1200px，KPI 仍为 2 列，图表并排
  @media (max-width: 1200px) {
    .kpi-card {
      padding: 14px 14px;
      min-height: 96px;

      .kpi-icon {
        width: 44px;
        height: 44px;
        font-size: 22px;
        border-radius: 8px;
      }

      .kpi-content {
        margin-left: 12px;

        .kpi-label {
          font-size: 12px;
          margin-bottom: 4px;
        }

        .kpi-value {
          font-size: 24px;
        }

        .kpi-value-row {
          gap: 6px;
          flex-wrap: nowrap;

          .kpi-value {
            font-size: 24px;
            flex-shrink: 0;
          }

          .period-select {
            width: 80px;
            flex-shrink: 0;
          }
        }

        .kpi-trend {
          font-size: 11px;
        }
      }
    }

    .chart-card {
      padding: 12px;

      &__header {
        font-size: 14px;
        margin-bottom: 8px;
      }

      &__body {
        min-height: 240px;
      }
    }

    .dashboard-header .header-title {
      font-size: 18px;
    }

    .filter-bar {
      padding: 10px 12px;
      margin-bottom: 12px;
    }

    .kpi-row {
      margin-bottom: 12px;

      ::v-deep .el-col {
        margin-bottom: 16px;
      }
    }

    .chart-row {
      margin-bottom: 12px;

      ::v-deep .el-col {
        margin-bottom: 12px;
      }
    }
  }

  // 小屏幕（平板竖屏/手机横屏）：768px ~ 992px，KPI 2 列，图表堆叠
  @media (max-width: 992px) {
    .kpi-card {
      padding: 10px 10px;
      min-height: 84px;

      .kpi-icon {
        width: 36px;
        height: 36px;
        font-size: 18px;
        border-radius: 6px;
      }

      .kpi-content {
        margin-left: 10px;

        .kpi-label {
          font-size: 11px;
          margin-bottom: 2px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .kpi-value {
          font-size: 20px;
        }

        .kpi-value-row {
          gap: 5px;
          flex-wrap: nowrap;

          .kpi-value {
            font-size: 20px;
            flex-shrink: 0;
          }

          .period-select {
            width: 64px;
            flex-shrink: 0;
          }
        }

        .kpi-trend {
          font-size: 10px;
          margin-top: 1px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }
    }

    .chart-card {
      padding: 10px;

      &__header {
        font-size: 13px;
        margin-bottom: 6px;
      }

      &__body {
        min-height: 200px;
      }
    }

    .kpi-row {
      margin-bottom: 12px;

      ::v-deep .el-col {
        margin-bottom: 12px;
      }
    }

    .chart-row {
      margin-bottom: 10px;

      ::v-deep .el-col {
        margin-bottom: 10px;
      }
    }

    .dashboard-header .header-title {
      font-size: 16px;
    }

    .filter-bar .update-time {
      font-size: 13px;
    }
  }

  // 超小屏幕（手机）：< 768px，KPI 堆叠为 1 列
  @media (max-width: 768px) {
    .kpi-row {
      margin-bottom: 10px;

      ::v-deep .el-col {
        margin-bottom: 10px;
      }
    }

    .chart-row {
      margin-bottom: 10px;

      ::v-deep .el-col {
        margin-bottom: 10px;
      }
    }

    .supplier-dashboard {
      padding: 8px;
    }

    .kpi-card {
      padding: 14px 12px;
      min-height: 90px;

      .kpi-icon {
        width: 40px;
        height: 40px;
        font-size: 20px;
        border-radius: 8px;
      }

      .kpi-content {
        margin-left: 12px;

        .kpi-label {
          font-size: 13px;
        }

        .kpi-value {
          font-size: 22px;
        }

        .kpi-value-row {
          gap: 6px;
          flex-wrap: nowrap;

          .kpi-value {
            font-size: 22px;
            flex-shrink: 0;
          }

          .period-select {
            width: 72px;
            flex-shrink: 0;
          }
        }

        .kpi-trend {
          font-size: 11px;
        }
      }
    }

    .chart-card__body {
      min-height: 180px;
    }

    .filter-bar {
      flex-direction: column;
      align-items: flex-start;
    }
  }
</style>
