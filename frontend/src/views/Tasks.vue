<template>
  <div class="tasks-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>生产任务管理</span>
          <div>
            <el-button type="warning" @click="handleAutoAllocate">
              <el-icon><MagicStick /></el-icon>自动分配
            </el-button>
            <el-button type="success" @click="handleBatchStart">
              <el-icon><VideoPlay /></el-icon>批量开始
            </el-button>
            <el-button type="primary" @click="handleRefresh">
              <el-icon><Refresh /></el-icon>刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="任务状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option
              v-for="item in taskStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="工序">
          <el-select v-model="searchForm.processId" placeholder="全部工序" clearable>
            <el-option v-for="p in processList" :key="p.processId" :label="p.processName" :value="p.processId" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="输入订单编号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 任务折叠列表 -->
      <el-collapse v-model="activeOrders" v-loading="loading">
        <el-collapse-item v-for="group in groupedTasks" :key="group.orderNo" :name="group.orderNo">
          <template #title>
            <div class="collapse-title">
              <span class="order-no">{{ group.orderNo }}</span>
              <el-tag size="small" type="info" class="order-model">{{ group.carModel || '-' }}</el-tag>
              <span class="order-count">{{ group.taskCount }} 个任务</span>
            </div>
          </template>

          <div v-for="vehicle in group.vehicles" :key="vehicle.vehicleNo" class="vehicle-block">
            <div class="vehicle-title">
              <span>车辆编号：{{ vehicle.vehicleNo }}</span>
              <el-tag size="small" type="info" style="margin-left: 8px;">{{ vehicle.tasks.length }} 个任务</el-tag>
            </div>

            <el-table
              :data="vehicle.tasks"
              row-key="taskId"
              stripe
              @selection-change="(val) => handleSelectionChange(val, group.orderNo, vehicle.vehicleNo)"
            >
              <el-table-column type="selection" width="55" />
              <el-table-column label="任务编号" width="160">
                <template #default="{ row }">
                  {{ row.taskNo || row.taskId }}
                </template>
              </el-table-column>
              <el-table-column prop="processName" label="工序" width="120" />
              <el-table-column prop="plannedTime" label="预测计划工时" width="120">
                <template #default="{ row }">
                  {{ formatMinutes(row.plannedTime) }}
                </template>
              </el-table-column>
              <el-table-column label="预测信息" width="220">
                <template #default="{ row }">
                  <div class="prediction-meta">
                    <el-tag size="small" :type="row.predictionModel === 'Baseline' ? 'info' : 'success'">
                      {{ row.predictionModel || '未预测' }}
                    </el-tag>
                    <div class="prediction-confidence-row">
                      <span class="prediction-confidence">{{ formatConfidence(row.confidenceScore) }}</span>
                      <el-tag v-if="row.confidenceScore !== null && row.confidenceScore !== undefined" size="small" effect="plain" :type="getConfidenceLevelType(row.confidenceScore)">
                        {{ getConfidenceLevelText(row.confidenceScore) }}
                      </el-tag>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="workerName" label="分配员工" width="100" />
              <el-table-column prop="deviceName" label="分配设备" width="120" />
              <el-table-column prop="plannedStartTime" label="计划开始" width="160" />
              <el-table-column label="操作" width="260" fixed="right">
                <template #default="{ row }">
                  <el-button v-if="row.status === 'PENDING'" link type="warning" @click="handleAllocate(row)">分配资源</el-button>
                  <el-button v-if="row.status === 'READY'" link type="primary" @click="handleStart(row)">开始</el-button>
                  <el-button v-if="row.status === 'PROCESSING'" link type="success" @click="handleComplete(row)">完成</el-button>
                  <el-button link type="info" @click="handleView(row)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-collapse-item>
      </el-collapse>

      <div v-if="!loading && groupedTasks.length === 0" class="empty-text">暂无任务数据</div>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 资源分配对话框 -->
    <el-dialog v-model="allocationDialogVisible" title="分配资源" width="700px">
      <el-form :model="allocationForm" label-width="120px">
        <el-form-item label="任务信息">
          <div class="task-info">
            <p><strong>任务编号：</strong>{{ currentTask?.taskNo || currentTask?.taskId }}</p>
            <p><strong>订单编号：</strong>{{ currentTask?.orderNo }}</p>
            <p><strong>车型：</strong>{{ currentTask?.carModel }}</p>
            <p><strong>工序：</strong>{{ currentTask?.processName }}</p>
            <p><strong>预测计划工时：</strong>{{ formatMinutes(currentTask?.plannedTime) }}</p>
          </div>
        </el-form-item>
        
        <el-form-item label="分配员工">
          <el-select v-model="allocationForm.workerId" placeholder="请选择员工" style="width: 100%">
            <el-option
              v-for="worker in availableWorkers"
              :key="worker.employeeId"
              :label="getWorkerLabel(worker)"
              :value="worker.employeeId"
              :disabled="!worker.available"
            >
              <span :style="{ color: worker.recommended ? '#67C23A' : '' }">
                {{ worker.employeeName }}
                <el-tag v-if="worker.recommended" type="success" size="small" style="margin-left: 8px">推荐</el-tag>
                <el-tag v-if="!worker.available" type="info" size="small" style="margin-left: 8px">{{ worker.statusText }}</el-tag>
                <span style="color: #909399; margin-left: 8px">技能等级: {{ worker.skillLevel }}</span>
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="分配设备">
          <el-select v-model="allocationForm.deviceId" placeholder="请选择设备（可选）" clearable style="width: 100%">
            <el-option
              v-for="device in availableDevices"
              :key="device.deviceId"
              :label="getDeviceLabel(device)"
              :value="device.deviceId"
              :disabled="!device.available"
            >
              <span :style="{ color: device.recommended ? '#67C23A' : '' }">
                {{ device.deviceName }}
                <el-tag v-if="device.recommended" type="success" size="small" style="margin-left: 8px">推荐</el-tag>
                <el-tag v-if="!device.available" type="info" size="small" style="margin-left: 8px">{{ device.statusText }}</el-tag>
                <span style="color: #909399; margin-left: 8px">{{ device.deviceType }}</span>
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="计划开始时间">
          <el-date-picker
            v-model="allocationForm.plannedStartTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="allocationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAllocate" :loading="allocating">确定分配</el-button>
      </template>
    </el-dialog>

    <!-- 任务详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="任务详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务编号">{{ taskDetail.taskNo || taskDetail.taskId }}</el-descriptions-item>
        <el-descriptions-item label="订单编号">{{ taskDetail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="车型">{{ taskDetail.carModel }}</el-descriptions-item>
        <el-descriptions-item label="车辆编号">{{ taskDetail.vehicleNo }}</el-descriptions-item>
        <el-descriptions-item label="工序">{{ taskDetail.processName }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(taskDetail.status) }}</el-descriptions-item>
        <el-descriptions-item label="分配员工">{{ taskDetail.workerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="分配设备">{{ taskDetail.deviceName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计划开始">{{ taskDetail.plannedStartTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计划结束">{{ taskDetail.plannedEndTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际开始">{{ taskDetail.actualStartTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际结束">{{ taskDetail.actualEndTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="预测计划工时">{{ formatMinutes(taskDetail.plannedTime) }}</el-descriptions-item>
        <el-descriptions-item label="实际工时">{{ formatMinutes(taskDetail.actualTime) }}</el-descriptions-item>
        <el-descriptions-item label="预测模型">{{ taskDetail.predictionModel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="置信度">
          <span>{{ formatConfidence(taskDetail.confidenceScore) }}</span>
          <el-tag v-if="taskDetail.confidenceScore !== null && taskDetail.confidenceScore !== undefined" size="small" effect="plain" :type="getConfidenceLevelType(taskDetail.confidenceScore)" style="margin-left: 8px;">
            {{ getConfidenceLevelText(taskDetail.confidenceScore) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <div class="detail-tip">当前展示的计划工时为模型预测后的计划值，不再等同于工序标准工时。</div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MagicStick, VideoPlay, Refresh, Search } from '@element-plus/icons-vue'
import { allocateResources, autoAllocateTasks, getAvailableResources } from '@/api/resource-allocation'
import { getTaskList, getTaskDetail, startTask, completeTask, batchStartTasks } from '@/api/tasks'
import { getDictByType } from '@/api/dict'

const loading = ref(false)
const taskList = ref([])
const activeOrders = ref([])
const selectedMap = reactive({})
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 资源分配对话框
const allocationDialogVisible = ref(false)
const allocating = ref(false)
const currentTask = ref(null)
const availableWorkers = ref([])
const availableDevices = ref([])

const allocationForm = reactive({
  taskId: '',
  workerId: null,
  deviceId: null,
  plannedStartTime: null,
  plannedEndTime: null
})

const detailDialogVisible = ref(false)
const taskDetail = ref({})

const searchForm = reactive({
  status: '',
  processId: '',
  orderNo: ''
})

const taskStatusOptions = ref([
  { label: '待分配', value: 'PENDING' },
  { label: '就绪', value: 'READY' },
  { label: '进行中', value: 'PROCESSING' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '异常', value: 'EXCEPTION' }
])

const processList = ref([])

const groupedTasks = computed(() => {
  const map = {}
  taskList.value.forEach((task) => {
    const orderKey = task.orderNo || '未知订单'
    if (!map[orderKey]) {
      map[orderKey] = {
        orderNo: orderKey,
        orderId: task.orderId,
        carModel: task.carModel,
        vehicles: {}
      }
    }
    const vehicleKey = task.vehicleNo || '未分配车辆'
    if (!map[orderKey].vehicles[vehicleKey]) {
      map[orderKey].vehicles[vehicleKey] = {
        vehicleNo: vehicleKey,
        tasks: []
      }
    }
    map[orderKey].vehicles[vehicleKey].tasks.push(task)
  })

  return Object.values(map).map(order => {
    const vehicles = Object.values(order.vehicles)
    const taskCount = vehicles.reduce((sum, v) => sum + v.tasks.length, 0)
    return {
      ...order,
      vehicles,
      taskCount
    }
  })
})

const selectedTasks = computed(() => {
  return Object.values(selectedMap).flat()
})

const getStatusType = (status) => {
  const types = {
    'PENDING': 'info',
    'READY': 'warning',
    'PROCESSING': 'primary',
    'COMPLETED': 'success',
    'EXCEPTION': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'PENDING': '待分配',
    'READY': '就绪',
    'PROCESSING': '进行中',
    'COMPLETED': '已完成',
    'EXCEPTION': '异常'
  }
  return texts[status] || status
}

const getWorkerLabel = (worker) => {
  return `${worker.employeeName} - 技能等级${worker.skillLevel} - ${worker.statusText}`
}

const getDeviceLabel = (device) => {
  return `${device.deviceName} - ${device.deviceType} - ${device.statusText}`
}

const formatMinutes = (value) => {
  if (value === null || value === undefined || value === '') {
    return '-'
  }
  const numericValue = Number(value)
  if (!Number.isFinite(numericValue)) {
    return '-'
  }
  return `${numericValue.toFixed(2)}分钟`
}

const formatConfidence = (value) => {
  if (value === null || value === undefined || value === '') {
    return '-'
  }
  const numericValue = Number(value)
  if (!Number.isFinite(numericValue)) {
    return '-'
  }
  return `${Math.round(numericValue * 100)}%`
}

const getConfidenceLevelText = (value) => {
  const numericValue = Number(value)
  if (!Number.isFinite(numericValue)) {
    return '未知'
  }
  if (numericValue >= 0.85) {
    return '高置信'
  }
  if (numericValue >= 0.70) {
    return '中置信'
  }
  return '低置信'
}

const getConfidenceLevelType = (value) => {
  const numericValue = Number(value)
  if (!Number.isFinite(numericValue)) {
    return 'info'
  }
  if (numericValue >= 0.85) {
    return 'success'
  }
  if (numericValue >= 0.70) {
    return 'warning'
  }
  return 'danger'
}

const loadTaskStatusDict = async () => {
  try {
    const list = await getDictByType('TASK_STATUS')
    if (Array.isArray(list) && list.length > 0) {
      taskStatusOptions.value = list
        .map(item => ({
          label: item.dictValue,
          value: item.dictCode,
          sortOrder: item.sortOrder || 0
        }))
        .sort((a, b) => a.sortOrder - b.sortOrder)
        .map(({ label, value }) => ({ label, value }))
    }
    if (!taskStatusOptions.value.some(item => item.value === 'EXCEPTION')) {
      taskStatusOptions.value.push({ label: '异常', value: 'EXCEPTION' })
    }
  } catch (error) {
    console.error('加载任务状态字典失败:', error)
  }
}

const loadTaskList = async () => {
  loading.value = true
  try {
    const res = await getTaskList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: searchForm.status,
      processId: searchForm.processId,
      orderNo: searchForm.orderNo
    })
    taskList.value = res.list || []
    total.value = res.total || 0

    // 清空选择
    Object.keys(selectedMap).forEach((key) => delete selectedMap[key])

    // 生成工序筛选列表
    const map = new Map()
    taskList.value.forEach(t => {
      if (t.processId && t.processName && !map.has(t.processId)) {
        map.set(t.processId, t.processName)
      }
    })
    processList.value = Array.from(map, ([processId, processName]) => ({ processId, processName }))
  } catch (error) {
    console.error('加载任务列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 打开资源分配对话框
const handleAllocate = async (row) => {
  currentTask.value = row
  allocationForm.taskId = row.taskId
  allocationForm.workerId = null
  allocationForm.deviceId = null
  allocationForm.plannedStartTime = null
  allocationForm.plannedEndTime = null
  
  try {
    const res = await getAvailableResources(row.taskId)
    availableWorkers.value = res.workers || []
    availableDevices.value = res.devices || []
    allocationDialogVisible.value = true
  } catch (error) {
    console.error('获取可用资源失败:', error)
    ElMessage.error('获取可用资源失败')
  }
}

// 提交资源分配
const submitAllocate = async () => {
  if (!allocationForm.workerId) {
    ElMessage.warning('请选择员工')
    return
  }
  
  if (!allocationForm.plannedStartTime) {
    ElMessage.warning('请选择计划开始时间')
    return
  }
  
  if (allocationForm.plannedStartTime && currentTask.value?.plannedTime) {
    const startTime = new Date(allocationForm.plannedStartTime)
    const endTime = new Date(startTime.getTime() + currentTask.value.plannedTime * 60000)
    allocationForm.plannedEndTime = endTime.toISOString().slice(0, 19).replace('T', ' ')
  }
  
  allocating.value = true
  try {
    await allocateResources(allocationForm)
    ElMessage.success('资源分配成功')
    allocationDialogVisible.value = false
    loadTaskList()
  } catch (error) {
    console.error('资源分配失败:', error)
    ElMessage.error('资源分配失败')
  } finally {
    allocating.value = false
  }
}

// 自动分配资源
const handleAutoAllocate = async () => {
  try {
    await ElMessageBox.confirm('确定要自动分配所有待分配的任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    loading.value = true
    const result = await autoAllocateTasks(null)
    ElMessage.success(`自动分配完成！总数: ${result.total}, 成功: ${result.success}, 失败: ${result.fail}`)
    loadTaskList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('自动分配失败:', error)
      ElMessage.error('自动分配失败')
    }
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadTaskList()
}

const handleReset = () => {
  searchForm.status = ''
  searchForm.processId = ''
  searchForm.orderNo = ''
  pageNum.value = 1
  loadTaskList()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadTaskList()
}

const handleCurrentChange = (val) => {
  pageNum.value = val
  loadTaskList()
}

const handleSelectionChange = (selection, orderKey, vehicleKey) => {
  const key = `${orderKey}::${vehicleKey}`
  selectedMap[key] = selection
}

const handleStart = async (row) => {
  const label = row.taskNo || row.taskId
  try {
    await ElMessageBox.confirm(`确定要开始任务 ${label} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await startTask(row.taskId)
    ElMessage.success('任务开始成功')
    loadTaskList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('开始任务失败:', error)
    }
  }
}

const handleComplete = async (row) => {
  const label = row.taskNo || row.taskId
  try {
    await ElMessageBox.confirm(`确定要完成任务 ${label} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await completeTask(row.taskId)
    ElMessage.success('任务完成')
    loadTaskList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成任务失败:', error)
    }
  }
}

const handleView = async (row) => {
  try {
    const detail = await getTaskDetail(row.taskId)
    taskDetail.value = detail || {}
    detailDialogVisible.value = true
  } catch (error) {
    console.error('加载任务详情失败:', error)
    ElMessage.error('加载任务详情失败')
  }
}

const handleBatchStart = async () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请选择要开始的任务')
    return
  }
  const readyTasks = selectedTasks.value.filter(t => t.status === 'READY')
  if (readyTasks.length === 0) {
    ElMessage.warning('请选择状态为就绪的任务')
    return
  }
  try {
    const res = await batchStartTasks(readyTasks.map(t => t.taskId))
    ElMessage.success(`批量开始完成：成功${res.success || 0}，失败${res.fail || 0}，跳过${res.skipped || 0}`)
    loadTaskList()
  } catch (error) {
    console.error('批量开始失败:', error)
  }
}

const handleRefresh = () => {
  loadTaskList()
  ElMessage.success('刷新成功')
}

onMounted(() => {
  loadTaskList()
  loadTaskStatusDict()
})
</script>

<style scoped lang="scss">
.tasks-page {
  :deep(.el-card__header) {
    padding: 14px 18px;
    border-bottom: 1px solid var(--line-soft);
    background: #fff;
  }

  :deep(.el-card__body) {
    padding: 16px;
  }

  .card-header > div {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .search-form {
    margin-bottom: 14px;
  }
  
  .pagination-container {
    margin-top: 14px;
    display: flex;
    justify-content: flex-end;
  }

  .empty-text {
    margin-top: 12px;
    text-align: center;
    color: #909399;
  }

  .collapse-title {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 0 2px;
  }

  .order-no {
    font-weight: 600;
    color: #243548;
  }

  .order-model {
    margin-left: 4px;
  }

  .order-count {
    color: #657388;
    font-size: 12px;
  }

  .vehicle-block {
    margin-bottom: 12px;
    border: 1px solid #e1e8f0;
    border-radius: 10px;
    padding: 12px;
    background: #fafbfc;
  }

  .vehicle-title {
    font-weight: 600;
    color: #243548;
    margin-bottom: 8px;
  }

  .prediction-meta {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  .prediction-confidence {
    color: #657388;
    font-size: 12px;
  }

  .prediction-confidence-row {
    display: flex;
    align-items: center;
    gap: 6px;
    flex-wrap: wrap;
  }

  .detail-tip {
    margin-top: 12px;
    padding: 10px 12px;
    border-radius: 8px;
    background: #f5f8fc;
    color: #657388;
    font-size: 13px;
    line-height: 1.6;
  }
  
  .task-info {
    background-color: #f5f8fc;
    padding: 15px;
    border: 1px solid #e1e8f0;
    border-radius: 8px;
    
    p {
      margin: 8px 0;
      line-height: 1.6;
      
      strong {
        color: #243548;
        margin-right: 8px;
      }
    }
  }

  :deep(.el-collapse-item__header) {
    border-radius: 8px;
    font-weight: 600;
  }

  :deep(.el-table) {
    border-radius: 10px;
    overflow: hidden;
  }

  @media (max-width: 768px) {
    :deep(.el-table) {
      min-width: 1080px;
    }
  }
}
</style>

