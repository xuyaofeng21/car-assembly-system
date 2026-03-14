<template>
  <div class="statistics-page">
    <el-row :gutter="20" class="summary-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="summary-card">
          <div class="summary-label">模型版本</div>
          <div class="summary-value">{{ predictionSummary.modelVersion }}</div>
          <div class="summary-note">当前在线推理模型</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="summary-card">
          <div class="summary-label">线上 MAPE</div>
          <div class="summary-value">{{ predictionSummary.mape }}</div>
          <div class="summary-note">越低越好</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="summary-card">
          <div class="summary-label">15% 内准确率</div>
          <div class="summary-value">{{ predictionSummary.accuracy15 }}</div>
          <div class="summary-note">误差不超过 15%</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="summary-card">
          <div class="summary-label">线上 MAE</div>
          <div class="summary-value">{{ predictionSummary.mae }}</div>
          <div class="summary-note">平均绝对误差</div>
        </el-card>
      </el-col>
    </el-row>
    <!-- 工时统计 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>各工序工时统计</span>
            </div>
          </template>
          <div ref="worktimeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>工时效率分析</span>
            </div>
          </template>
          <div ref="efficiencyChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 资源利用率 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>工位资源利用率</span>
            </div>
          </template>
          <div ref="utilizationChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>工时预测准确性</span>
              <el-button size="small" type="success" @click="handleGeneratePrediction" :loading="generating">生成数据</el-button>
            </div>
          </template>
          <div ref="predictionChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 数据表格 -->
    <el-row class="table-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>工时详细统计</span>
              <el-button type="primary" @click="handleExport">
                <el-icon><Download /></el-icon>导出数据
              </el-button>
            </div>
          </template>
          <el-table :data="worktimeStats" stripe>
            <el-table-column prop="processName" label="工序名称" />
            <el-table-column prop="standardTime" label="标准工时(分钟)" />
            <el-table-column prop="actualTime" label="平均实际(分钟)" />
            <el-table-column prop="minTime" label="最短(分钟)" />
            <el-table-column prop="maxTime" label="最长(分钟)" />
            <el-table-column prop="efficiency" label="效率">
              <template #default="{ row }">
                <el-progress
                  :percentage="getEfficiencyPercent(row.efficiency)"
                  :status="getEfficiencyPercent(row.efficiency) >= 95 ? 'success' : ''"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getWorkTimeStatistics } from '@/api/dashboard'
import { getResourceUtilization, getPredictionAccuracy, generatePredictionAccuracy, exportWorktime, getPredictionModelStats } from '@/api/statistics'

const worktimeChartRef = ref(null)
const efficiencyChartRef = ref(null)
const utilizationChartRef = ref(null)
const predictionChartRef = ref(null)

let worktimeChart = null
let efficiencyChart = null
let utilizationChart = null
let predictionChart = null

const worktimeStats = ref([])
const generating = ref(false)
const predictionSummary = ref({
  modelVersion: '-',
  mape: '-',
  accuracy15: '-',
  mae: '-'
})

const getEfficiencyPercent = (value) => {
  const normalizedValue = Number(value || 0)
  if (!Number.isFinite(normalizedValue)) return 0
  return Math.max(0, Math.min(100, Math.round(normalizedValue)))
}

const formatMetric = (value, suffix = '') => {
  const numericValue = Number(value)
  if (!Number.isFinite(numericValue)) {
    return '-'
  }
  return `${numericValue.toFixed(2)}${suffix}`
}

const initWorktimeChart = () => {
  worktimeChart = echarts.init(worktimeChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['标准工时', '平均实际']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: []
    },
    yAxis: {
      type: 'value',
      name: '分钟'
    },
    series: [
      {
        name: '标准工时',
        type: 'bar',
        data: [],
        itemStyle: { color: '#409eff' }
      },
      {
        name: '平均实际',
        type: 'bar',
        data: [],
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
  worktimeChart.setOption(option)
}

const initEfficiencyChart = () => {
  efficiencyChart = echarts.init(efficiencyChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      min: 90,
      max: 100,
      name: '%'
    },
    yAxis: {
      type: 'category',
      data: []
    },
    series: [
      {
        type: 'bar',
        data: [],
        label: {
          show: true,
          position: 'right',
          formatter: '{c}%'
        }
      }
    ]
  }
  efficiencyChart.setOption(option)
}

const initUtilizationChart = () => {
  utilizationChart = echarts.init(utilizationChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}%'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}\n{c}%'
        },
        data: []
      }
    ]
  }
  utilizationChart.setOption(option)
}

const initPredictionChart = () => {
  predictionChart = echarts.init(predictionChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['预测误差']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: []
    },
    yAxis: {
      type: 'value',
      name: '%',
      max: 5
    },
    series: [
      {
        name: '预测误差',
        type: 'bar',
        data: [],
        label: {
          show: true,
          position: 'top',
          formatter: '{c}%'
        },
        markLine: {
          data: [
            { yAxis: 5, name: '目标误差', lineStyle: { color: '#67c23a', type: 'dashed' } }
          ]
        }
      }
    ]
  }
  predictionChart.setOption(option)
}

const handleExport = async () => {
  try {
    const res = await exportWorktime()
    const blob = res?.data instanceof Blob ? res.data : new Blob([res?.data], { type: 'text/csv;charset=utf-8;' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    const date = new Date()
    const dateStr = `${date.getFullYear()}${String(date.getMonth() + 1).padStart(2, '0')}${String(date.getDate()).padStart(2, '0')}`
    link.href = url
    link.download = `worktime_${dateStr}.csv`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

const handleGeneratePrediction = async () => {
  generating.value = true
  try {
    await generatePredictionAccuracy()
    ElMessage.success('生成成功')
    await loadStatistics()
  } catch (error) {
    console.error('生成预测数据失败:', error)
  } finally {
    generating.value = false
  }
}

const loadStatistics = async () => {
  try {
    const modelStats = await getPredictionModelStats()
    predictionSummary.value = {
      modelVersion: modelStats.model_version || '-',
      mape: formatMetric(modelStats.model_mape ?? modelStats.mape, '%'),
      accuracy15: formatMetric(modelStats.model_accuracy_15 ?? modelStats.accuracy_15, '%'),
      mae: formatMetric(modelStats.model_mae ?? modelStats.mae, '分钟')
    }
  } catch (error) {
    console.error('加载模型统计失败:', error)
  }

  try {
    const stats = await getWorkTimeStatistics()
    worktimeStats.value = stats || []

    const names = worktimeStats.value.map(s => s.processName)
    const standard = worktimeStats.value.map(s => Number(s.standardTime || 0))
    const actual = worktimeStats.value.map(s => Number(s.actualTime || 0))
    const efficiency = worktimeStats.value.map(s => Number(s.efficiency || 0))

    worktimeChart.setOption({
      xAxis: { data: names },
      series: [
        { name: '标准工时', data: standard },
        { name: '平均实际', data: actual }
      ]
    })

    efficiencyChart.setOption({
      yAxis: { data: [...names].reverse() },
      series: [
        { data: [...efficiency].reverse().map(v => ({ value: v, itemStyle: { color: v >= 95 ? '#67c23a' : '#e6a23c' } })) }
      ]
    })
  } catch (error) {
    console.error('加载工时统计失败:', error)
  }

  try {
    const utilization = await getResourceUtilization()
    utilizationChart.setOption({
      series: [{
        data: (utilization || []).map(item => ({
          value: Number(item.utilization || 0),
          name: item.stationName,
          itemStyle: { color: Number(item.utilization || 0) >= 85 ? '#67c23a' : '#e6a23c' }
        }))
      }]
    })
  } catch (error) {
    console.error('加载资源利用率失败:', error)
  }

  try {
    const accuracy = await getPredictionAccuracy()
    const names = (accuracy || []).map(a => a.processName)
    const errors = (accuracy || []).map(a => Number(a.avgError || 0).toFixed(2))
    predictionChart.setOption({
      xAxis: { data: names },
      series: [
        { data: errors }
      ]
    })
  } catch (error) {
    console.error('加载预测误差统计失败:', error)
  }
}

onMounted(() => {
  initWorktimeChart()
  initEfficiencyChart()
  initUtilizationChart()
  initPredictionChart()
  loadStatistics()
  
  window.addEventListener('resize', () => {
    worktimeChart?.resize()
    efficiencyChart?.resize()
    utilizationChart?.resize()
    predictionChart?.resize()
  })
})

onUnmounted(() => {
  worktimeChart?.dispose()
  efficiencyChart?.dispose()
  utilizationChart?.dispose()
  predictionChart?.dispose()
})
</script>

<style scoped lang="scss">
.statistics-page {
  .summary-row {
    margin-bottom: 16px;
  }

  .summary-card {
    border-radius: 12px;
  }

  .summary-label {
    color: #657388;
    font-size: 13px;
    margin-bottom: 8px;
  }

  .summary-value {
    color: #243548;
    font-size: 26px;
    font-weight: 700;
    line-height: 1.2;
  }

  .summary-note {
    color: #8a97a8;
    font-size: 12px;
    margin-top: 6px;
  }

  :deep(.el-card__header) {
    padding: 14px 18px;
    border-bottom: 1px solid var(--line-soft);
    background: #fff;
  }

  :deep(.el-card__body) {
    padding: 16px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
  }

  .chart-row {
    margin-bottom: 16px;
    
    .chart-container {
      height: 300px;
    }
  }
  
  .table-row {
    :deep(.el-table) {
      border-radius: 10px;
      overflow: hidden;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  @media (max-width: 768px) {
    .summary-value {
      font-size: 22px;
    }

    .chart-row .chart-container {
      height: 250px;
    }

    :deep(.el-table) {
      min-width: 860px;
    }
  }
}
</style>

