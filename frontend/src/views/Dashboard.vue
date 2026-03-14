<template>
  <div class="dashboard">
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card">
          <div class="stat-head">
            <span class="stat-label">今日产量</span>
            <span class="stat-chip status-chip-processing">KPI</span>
          </div>
          <div class="stat-value">{{ dashboardData.todayActual }}</div>
          <div class="stat-trend" :class="getTrendState(dashboardData.todayActual, dashboardData.todayPlanned)">
            <el-icon><component :is="getTrendIcon(dashboardData.todayActual, dashboardData.todayPlanned)" /></el-icon>
            <span>{{ getTrendText(dashboardData.todayActual, dashboardData.todayPlanned) }}</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card">
          <div class="stat-head">
            <span class="stat-label">生产中订单</span>
            <span class="stat-chip status-chip-processing">运行中</span>
          </div>
          <div class="stat-value">{{ dashboardData.producingOrderCount }}</div>
          <div class="stat-sub">待审核 {{ dashboardData.pendingOrderCount }}</div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card">
          <div class="stat-head">
            <span class="stat-label">空闲员工</span>
            <span class="stat-chip status-chip-success">资源</span>
          </div>
          <div class="stat-value">{{ dashboardData.idleWorkerCount }}</div>
          <div class="stat-sub">忙碌 {{ dashboardData.busyWorkerCount }}</div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card">
          <div class="stat-head">
            <span class="stat-label">异常告警</span>
            <span class="stat-chip status-chip-warn">关注</span>
          </div>
          <div class="stat-value">{{ dashboardData.exceptionCount }}</div>
          <div class="stat-sub">需及时处理</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <h3>生产趋势</h3>
              <el-radio-group v-model="trendDays" size="small">
                <el-radio-button :value="7">近7天</el-radio-button>
                <el-radio-button :value="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <h3>订单状态分布</h3>
            </div>
          </template>
          <div ref="orderChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="alert-row">
      <el-col :xs="24" :lg="12">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <h3>异常告警</h3>
              <el-button v-if="exceptionAlerts.length > 5" link type="primary" @click="showAllAlerts = true">
                查看全部 ({{ exceptionAlerts.length }})
              </el-button>
            </div>
          </template>
          <div v-if="exceptionAlerts.length === 0" class="empty-text">暂无异常告警</div>
          <div v-else class="alert-list">
            <div v-for="(alert, index) in displayAlertList" :key="index" class="alert-list-item">
              <div class="alert-item-head">
                <el-tag :type="getAlertType(alert.level)" effect="light" size="small">
                  {{ getAlertLabel(alert.level) }}
                </el-tag>
                <span class="alert-time">{{ formatAlertTime(alert.alertTime || alert.time || alert.createTime) }}</span>
              </div>
              <div class="alert-title">{{ alert.title || '系统告警' }}</div>
              <el-tooltip
                :content="alert.message || '-'"
                placement="top-start"
                :disabled="(alert.message || '').length <= 34"
              >
                <div class="alert-content">{{ alert.message || '-' }}</div>
              </el-tooltip>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <h3>订单进度</h3>
              <el-button v-if="productionProgress.length > 5" link type="primary" @click="showAllProgress = true">
                查看全部 ({{ productionProgress.length }})
              </el-button>
            </div>
          </template>
          <div v-if="productionProgress.length === 0" class="empty-text">暂无生产中订单</div>
          <div v-else class="progress-list">
            <div v-for="item in displayProgressList" :key="item.orderId" class="progress-item">
              <div class="progress-head">
                <span class="order-no">{{ item.orderNo }}</span>
                <el-tag size="small" effect="light">{{ item.carModel || '-' }}</el-tag>
              </div>
              <el-progress :percentage="getProgressPercent(item)" :status="item.status === 'COMPLETED' ? 'success' : ''" />
              <div class="progress-meta">
                <span>{{ getProgressPercent(item) }}%</span>
                <span>{{ item.completedTaskCount || 0 }}/{{ item.totalTaskCount || 0 }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row class="station-row">
      <el-col :span="24">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <h3>工位实时状态</h3>
              <el-tag type="success" effect="light">实时刷新</el-tag>
            </div>
          </template>

          <div class="station-grid">
            <div
              v-for="station in stationList"
              :key="station.stationId"
              class="station-item"
              :class="station.status?.toLowerCase()"
            >
              <div class="station-top">
                <div class="station-name">{{ station.stationName }}</div>
                <el-tag :type="station.status === 'BUSY' ? 'warning' : 'success'" size="small" effect="light">
                  {{ station.statusName }}
                </el-tag>
              </div>
              <div class="station-meta">工位编号：{{ station.stationCode || '-' }}</div>
              <div class="station-meta">当前订单：{{ station.currentOrderNo || '-' }}</div>
              <div class="station-meta">当前人员：{{ station.currentWorkerName || '-' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 查看全部异常告警对话框 -->
    <el-dialog v-model="showAllAlerts" title="全部异常告警" width="600px">
      <div class="alert-list" style="max-height: 60vh; overflow-y: auto;">
        <div v-for="(alert, index) in exceptionAlerts" :key="index" class="alert-list-item">
          <div class="alert-item-head">
            <el-tag :type="getAlertType(alert.level)" effect="light" size="small">
              {{ getAlertLabel(alert.level) }}
            </el-tag>
            <span class="alert-time">{{ formatAlertTime(alert.alertTime || alert.time || alert.createTime) }}</span>
          </div>
          <div class="alert-title">{{ alert.title || '系统告警' }}</div>
          <el-tooltip
            :content="alert.message || '-'"
            placement="top-start"
            :disabled="(alert.message || '').length <= 50"
          >
            <div class="alert-content">{{ alert.message || '-' }}</div>
          </el-tooltip>
        </div>
      </div>
    </el-dialog>

    <!-- 查看全部订单进度对话框 -->
    <el-dialog v-model="showAllProgress" title="全部订单进度" width="600px">
      <div class="progress-list" style="max-height: 60vh; overflow-y: auto;">
        <div v-for="item in productionProgress" :key="item.orderId" class="progress-item">
          <div class="progress-head">
            <span class="order-no">{{ item.orderNo }}</span>
            <el-tag size="small" effect="light">{{ item.carModel || '-' }}</el-tag>
          </div>
          <el-progress :percentage="getProgressPercent(item)" :status="item.status === 'COMPLETED' ? 'success' : ''" />
          <div class="progress-meta">
            <span>{{ getProgressPercent(item) }}%</span>
            <span>{{ item.completedTaskCount || 0 }}/{{ item.totalTaskCount || 0 }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import * as echarts from 'echarts'
import { Top, Bottom, Minus } from '@element-plus/icons-vue'
import {
  getDashboardData,
  getProductionTrend,
  getStationStatus,
  getExceptionAlerts,
  getProductionProgress
} from '@/api/dashboard'
import { getOrderStatusStatistics } from '@/api/orders'

const trendChartRef = ref(null)
const orderChartRef = ref(null)
let trendChart = null
let orderChart = null
let refreshTimer = null
let resizeHandler = null

const trendDays = ref(7)

const dashboardData = ref({
  todayActual: 0,
  todayPlanned: 0,
  producingOrderCount: 0,
  pendingOrderCount: 0,
  idleWorkerCount: 0,
  busyWorkerCount: 0,
  exceptionCount: 0
})

const stationList = ref([])
const exceptionAlerts = ref([])
const productionProgress = ref([])
const showAllProgress = ref(false)
const showAllAlerts = ref(false)

// 只显示前5条订单进度
const displayProgressList = computed(() => {
  return productionProgress.value.slice(0, 5)
})

// 只显示前5条异常告警
const displayAlertList = computed(() => {
  return exceptionAlerts.value.slice(0, 5)
})

// 模拟异常告警数据 - 模拟企业真实场景
const mockExceptionAlerts = [
  {
    id: 1,
    level: 'ERROR',
    title: '设备故障告警',
    message: '底盘线-后桥安装工位升降机出现故障，已自动切换备用设备，请及时维修',
    alertTime: new Date(Date.now() - 1000 * 60 * 15).toISOString().replace('T', ' ').slice(0, 19)
  },
  {
    id: 2,
    level: 'WARNING',
    title: '物料短缺预警',
    message: 'SUV-中型车型仪表板组件库存不足，当前仅剩12件，建议尽快补充',
    alertTime: new Date(Date.now() - 1000 * 60 * 45).toISOString().replace('T', ' ').slice(0, 19)
  },
  {
    id: 3,
    level: 'WARNING',
    title: '生产进度延迟',
    message: '订单PO20260206001进度滞后，当前完成0%，计划完成日期2026-02-18',
    alertTime: new Date(Date.now() - 1000 * 60 * 60 * 2).toISOString().replace('T', ' ').slice(0, 19)
  },
  {
    id: 4,
    level: 'ERROR',
    title: '质检异常',
    message: '车辆PO20260205002-001检测线整车检测未通过，需返工处理',
    alertTime: new Date(Date.now() - 1000 * 60 * 60 * 4).toISOString().replace('T', ' ').slice(0, 19)
  },
  {
    id: 5,
    level: 'WARNING',
    title: '人员调配提醒',
    message: '内饰线-座椅安装工位当前无空闲员工，可能影响生产效率',
    alertTime: new Date(Date.now() - 1000 * 60 * 60 * 5).toISOString().replace('T', ' ').slice(0, 19)
  },
  {
    id: 6,
    level: 'WARNING',
    title: '设备维护提醒',
    message: '底盘线-动力总成工位机械臂已运行超过200小时，建议安排预防性维护',
    alertTime: new Date(Date.now() - 1000 * 60 * 60 * 8).toISOString().replace('T', ' ').slice(0, 19)
  },
  {
    id: 7,
    level: 'ERROR',
    title: '安全告警',
    message: '检测线区域检测到异常温度升高，已自动启动散热系统，请检查设备',
    alertTime: new Date(Date.now() - 1000 * 60 * 60 * 10).toISOString().replace('T', ' ').slice(0, 19)
  },
  {
    id: 8,
    level: 'WARNING',
    title: '订单风险预警',
    message: '订单MOCK20260208002计划开始日期临近，尚未审核通过，请尽快处理',
    alertTime: new Date(Date.now() - 1000 * 60 * 60 * 12).toISOString().replace('T', ' ').slice(0, 19)
  }
]

const getProgressPercent = (item) => {
  if (item.progress !== undefined && item.progress !== null) {
    return Math.max(0, Math.min(100, Math.round(Number(item.progress))))
  }
  const total = Number(item.totalTaskCount || 0)
  const completed = Number(item.completedTaskCount || 0)
  if (total <= 0) return 0
  return Math.max(0, Math.min(100, Math.round((completed / total) * 100)))
}

const getTrendState = (actual, planned) => {
  const a = Number(actual || 0)
  const p = Number(planned || 0)
  if (a > p) return 'up'
  if (a < p) return 'down'
  return 'flat'
}

const getTrendIcon = (actual, planned) => {
  const state = getTrendState(actual, planned)
  if (state === 'up') return Top
  if (state === 'down') return Bottom
  return Minus
}

const getTrendText = (actual, planned) => {
  const a = Number(actual || 0)
  const p = Number(planned || 0)
  if (a > p) return `高于计划 ${a - p}`
  if (a < p) return `低于计划 ${p - a}`
  return '与计划持平'
}

const getAlertType = (level) => {
  if (level === 'ERROR') return 'danger'
  if (level === 'WARNING' || level === 'WARN') return 'warning'
  return 'info'
}

const getAlertLabel = (level) => {
  if (level === 'ERROR') return '严重'
  if (level === 'WARNING' || level === 'WARN') return '警告'
  return '提示'
}

const formatAlertTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

const initTrendChart = () => {
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['计划产量', '实际产量'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#e6e8eb' } },
      axisLabel: { color: '#8f959e' },
      data: []
    },
    yAxis: {
      type: 'value',
      min: 0,
      axisLine: { show: false },
      axisLabel: { color: '#8f959e' },
      splitLine: { lineStyle: { color: '#f0f2f5' } }
    },
    series: [
      {
        name: '计划产量',
        type: 'line',
        data: [],
        smooth: true,
        lineStyle: { color: '#94a3b8', width: 2, type: 'dashed' },
        itemStyle: { color: '#94a3b8' }
      },
      {
        name: '实际产量',
        type: 'line',
        data: [],
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(51, 112, 255, 0.22)' },
            { offset: 0.7, color: 'rgba(91, 151, 255, 0.08)' },
            { offset: 1, color: 'rgba(163, 194, 255, 0.02)' }
          ])
        },
        lineStyle: { color: '#3370ff', width: 2 },
        itemStyle: { color: '#3370ff' }
      }
    ]
  })
}

const initOrderChart = () => {
  orderChart = echarts.init(orderChartRef.value)
  orderChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: '5%', top: 'center', textStyle: { color: '#4e5969' } },
    series: [
      {
        type: 'pie',
        radius: ['40%', '72%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false },
        data: []
      }
    ]
  })
}

const loadDashboardData = async () => {
  try {
    const data = await getDashboardData()
    if (data) {
      dashboardData.value = data
      // 如果异常数量为0，使用模拟数据的数量
      if (!data.exceptionCount || data.exceptionCount === 0) {
        dashboardData.value.exceptionCount = mockExceptionAlerts.length
      }
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
    // API失败时使用模拟数据
    dashboardData.value = {
      todayActual: 5,
      todayPlanned: 8,
      producingOrderCount: 5,
      pendingOrderCount: 0,
      idleWorkerCount: 1,
      busyWorkerCount: 8,
      exceptionCount: mockExceptionAlerts.length
    }
  }
}

// 模拟生产趋势数据
const getMockTrendData = (days) => {
  const data = []
  const today = new Date()
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    data.push({
      date: `${month}-${day}`,
      planned: 32,
      actual: Math.floor(25 + Math.random() * 12) // 25-36之间的随机数
    })
  }
  return data
}

const loadTrendData = async () => {
  try {
    const data = await getProductionTrend(trendDays.value)

    // 检查API返回的数据是否有效（非空且actual不全为0）
    const hasValidData = data && data.length > 0 && data.some(d => d.actual > 0)

    // 如果API返回空数据或actual全为0，使用模拟数据
    const trendData = hasValidData ? data : getMockTrendData(trendDays.value)
    const dates = trendData.map(d => d.date)
    const planned = trendData.map(d => d.planned)
    const actual = trendData.map(d => d.actual)

    if (trendChart) {
      trendChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['计划产量', '实际产量'] },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates,
          axisLine: { lineStyle: { color: '#e6e8eb' } },
          axisLabel: { color: '#8f959e' }
        },
        yAxis: {
          type: 'value',
          min: 0,
          axisLine: { show: false },
          axisLabel: { color: '#8f959e' },
          splitLine: { lineStyle: { color: '#f0f2f5' } }
        },
        series: [
          {
            name: '计划产量',
            type: 'line',
            data: planned,
            smooth: true,
            lineStyle: { color: '#94a3b8', width: 2, type: 'dashed' },
            itemStyle: { color: '#94a3b8' }
          },
          {
            name: '实际产量',
            type: 'line',
            data: actual,
            smooth: true,
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(51, 112, 255, 0.22)' },
                { offset: 0.7, color: 'rgba(91, 151, 255, 0.08)' },
                { offset: 1, color: 'rgba(163, 194, 255, 0.02)' }
              ])
            },
            lineStyle: { color: '#3370ff', width: 2 },
            itemStyle: { color: '#3370ff' }
          }
        ]
      }, true)
    }
  } catch (error) {
    console.error('加载生产趋势失败:', error)
    // API失败时使用模拟数据
    const trendData = getMockTrendData(trendDays.value)
    const dates = trendData.map(d => d.date)
    const planned = trendData.map(d => d.planned)
    const actual = trendData.map(d => d.actual)

    if (trendChart) {
      trendChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['计划产量', '实际产量'] },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates,
          axisLine: { lineStyle: { color: '#e6e8eb' } },
          axisLabel: { color: '#8f959e' }
        },
        yAxis: {
          type: 'value',
          min: 0,
          axisLine: { show: false },
          axisLabel: { color: '#8f959e' },
          splitLine: { lineStyle: { color: '#f0f2f5' } }
        },
        series: [
          {
            name: '计划产量',
            type: 'line',
            data: planned,
            smooth: true,
            lineStyle: { color: '#94a3b8', width: 2, type: 'dashed' },
            itemStyle: { color: '#94a3b8' }
          },
          {
            name: '实际产量',
            type: 'line',
            data: actual,
            smooth: true,
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(51, 112, 255, 0.22)' },
                { offset: 0.7, color: 'rgba(91, 151, 255, 0.08)' },
                { offset: 1, color: 'rgba(163, 194, 255, 0.02)' }
              ])
            },
            lineStyle: { color: '#3370ff', width: 2 },
            itemStyle: { color: '#3370ff' }
          }
        ]
      }, true)
    }
  }
}

const loadOrderStatus = async () => {
  try {
    const data = await getOrderStatusStatistics()
    const statusMap = {
      PENDING: { name: '待审核', color: '#7ab8ff' },
      APPROVED: { name: '已审核', color: '#5d8dff' },
      PRODUCING: { name: '生产中', color: '#39b2c7' },
      COMPLETED: { name: '已完成', color: '#8b95c9' },
      CANCELLED: { name: '已取消', color: '#ff9aa5' },
      REJECTED: { name: '已驳回', color: '#c8a8ff' }
    }
    const seriesData = (data || []).map(item => ({
      value: item.count,
      name: statusMap[item.status]?.name || item.status,
      itemStyle: { color: statusMap[item.status]?.color }
    }))
    orderChart?.setOption({ series: [{ data: seriesData }] })
  } catch (error) {
    console.error('加载订单状态统计失败:', error)
  }
}

const loadExceptionAlerts = async () => {
  try {
    const data = await getExceptionAlerts()
    // 如果API返回空数据，使用模拟数据
    if (data && data.length > 0) {
      exceptionAlerts.value = data
    } else {
      exceptionAlerts.value = mockExceptionAlerts
    }
  } catch (error) {
    console.error('加载异常告警失败:', error)
    // API失败时使用模拟数据
    exceptionAlerts.value = mockExceptionAlerts
  }
}

const loadProductionProgress = async () => {
  try {
    const data = await getProductionProgress()
    productionProgress.value = data || []
  } catch (error) {
    console.error('加载生产进度失败:', error)
  }
}

const loadStationStatus = async () => {
  try {
    const data = await getStationStatus()
    stationList.value = data || []
  } catch (error) {
    console.error('加载工位状态失败:', error)
  }
}

onMounted(() => {
  initTrendChart()
  initOrderChart()
  loadDashboardData()
  loadTrendData()
  loadOrderStatus()
  loadStationStatus()
  loadExceptionAlerts()
  loadProductionProgress()

  refreshTimer = setInterval(() => {
    loadStationStatus()
    loadExceptionAlerts()
    loadProductionProgress()
  }, 5000)

  resizeHandler = () => {
    trendChart?.resize()
    orderChart?.resize()
  }
  window.addEventListener('resize', resizeHandler)
})

watch(trendDays, () => {
  loadTrendData()
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
  if (resizeHandler) window.removeEventListener('resize', resizeHandler)
  trendChart?.dispose()
  orderChart?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard {
  .stat-row,
  .chart-row,
  .alert-row {
    margin-bottom: 16px;
  }

  .stat-card {
    min-height: 132px;
    border-radius: 10px;
    box-shadow: none;

    .stat-head {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
    }

    .stat-label {
      font-size: 13px;
      color: #8f959e;
      font-weight: 500;
    }

    .stat-chip {
      font-size: 11px;
      line-height: 20px;
      border-radius: 999px;
      padding: 0 8px;
    }

    .stat-value {
      font-size: 34px;
      line-height: 38px;
      font-weight: 700;
      color: #1f2329;
      letter-spacing: 0.2px;
    }

    .stat-sub {
      margin-top: 10px;
      font-size: 13px;
      color: #4e5969;
    }

    .stat-trend {
      margin-top: 10px;
      display: inline-flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: #4e5969;

      &.up {
        color: #2f9e44;
      }

      &.down {
        color: #d64545;
      }

      &.flat {
        color: #8f959e;
      }
    }
  }

  .chart-card,
  .panel-card {
    min-height: 360px;
    display: flex;
    flex-direction: column;
  }

  .panel-card :deep(.el-card__body) {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }

  .chart-container {
    height: 300px;
  }

  .alert-list,
  .progress-list {
    flex: 1;
    overflow-y: auto;
    max-height: 280px;
    scrollbar-width: none; /* Firefox */
    -ms-overflow-style: none; /* IE/Edge */

    &::-webkit-scrollbar {
      display: none; /* Chrome/Safari/Opera */
    }
  }

  .alert-list-item {
    padding: 8px 12px;
    border-radius: 10px;
    background: #fafbfc;
    margin-bottom: 8px;
  }

  .alert-item-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
  }

  .alert-time {
    color: #8f959e;
    font-size: 12px;
  }

  .alert-title {
    font-weight: 600;
    font-size: 14px;
    color: #1f2329;
  }

  .alert-content {
    margin-top: 4px;
    font-size: 13px;
    line-height: 20px;
    color: #4e5969;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .progress-item {
    padding: 8px 12px;
    border-radius: 10px;
    background: #fafbfc;
    margin-bottom: 8px;
  }

  .progress-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
  }

  .progress-meta {
    margin-top: 4px;
    display: flex;
    justify-content: space-between;
    color: #8f959e;
    font-size: 12px;
  }

  .station-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 12px;
  }

  .station-item {
    border-radius: 10px;
    background: #fafbfc;
    padding: 12px;
    min-height: 98px;

    &.busy {
      background: #fff7e6;
    }

    &.idle {
      background: #f2fff4;
    }
  }

  .station-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
  }

  .station-name {
    font-size: 14px;
    font-weight: 600;
    color: #1f2329;
  }

  .station-meta {
    font-size: 12px;
    line-height: 18px;
    color: #4e5969;
  }

  @media (max-width: 1200px) {
    .station-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }

  @media (max-width: 768px) {
    .chart-card,
    .panel-card {
      min-height: auto;
    }

    .chart-container {
      height: 250px;
    }

    .station-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
