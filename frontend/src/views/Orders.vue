<template>
  <div class="orders-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>生产订单管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>新建订单
          </el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option
              v-for="item in orderStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="orderList" v-loading="loading" stripe>
        <el-table-column type="index" width="50" />
        <el-table-column prop="orderNo" label="订单编号" width="140" />
        <el-table-column prop="carModel" label="车型" width="120" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="priority" label="优先级" width="90">
          <template #default="{ row }">
            <el-tag :type="row.priority <= 3 ? 'danger' : row.priority <= 6 ? 'warning' : 'info'">
              {{ row.priority }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="completedTaskCount" label="完成进度" width="120">
          <template #default="{ row }">
            <el-progress 
              :percentage="Math.round(((row.completedTaskCount || 0) / (row.totalTaskCount || 1)) * 100)" 
              :status="row.totalTaskCount > 0 && row.completedTaskCount === row.totalTaskCount ? 'success' : ''"
            />
          </template>
        </el-table-column>
        <el-table-column prop="plannedStartDate" label="计划开始" width="110" />
        <el-table-column prop="plannedEndDate" label="计划结束" width="110" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 'PENDING'" link type="success" @click="handleApprove(row)">审核</el-button>
            <el-button v-if="row.status === 'PENDING'" link type="warning" @click="handleReject(row)">驳回</el-button>
            <el-button v-if="row.status === 'APPROVED'" link type="primary" @click="handleStart(row)">开始生产</el-button>
            <el-button v-if="row.status === 'PENDING' || row.status === 'APPROVED'" link type="danger" @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status === 'PENDING'" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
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
    
    <!-- 创建订单对话框 -->
    <el-dialog v-model="dialogVisible" title="新建生产订单" width="500px">
      <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef" label-width="100px">
        <el-form-item label="车型" prop="carModel">
          <el-select v-model="orderForm.carModel" placeholder="请选择车型" style="width: 100%;" @change="handleCarModelChange">
            <el-option
              v-for="item in carModelOptions"
              :key="item.dictCode || item.dictValue"
              :label="item.dictValue"
              :value="item.dictValue"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="工艺模板" prop="templateId">
          <el-select v-model="orderForm.templateId" placeholder="请选择工艺模板" style="width: 100%;" :loading="loadingTemplates" @change="loadTemplateDetail">
            <el-option 
              v-for="template in availableTemplates" 
              :key="template.templateId" 
              :label="`${template.templateName} (v${template.version})`" 
              :value="template.templateId"
            >
              <span>{{ template.templateName }}</span>
              <el-tag size="small" style="margin-left: 8px;">{{ template.processCount || 0 }}个工序</el-tag>
            </el-option>
          </el-select>
          <div v-if="selectedTemplate" class="template-info">
            <el-text size="small" type="info">
              工序数量: {{ selectedTemplate.processCount || 0 }} | 
              预计工时: {{ calculateTotalTime() }}分钟/辆
            </el-text>
          </div>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="orderForm.quantity" :min="1" :max="100" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-slider v-model="orderForm.priority" :min="1" :max="10" show-stops />
        </el-form-item>
        <el-form-item label="计划开始" prop="plannedStartDate">
          <el-date-picker v-model="orderForm.plannedStartDate" type="date" placeholder="选择日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="计划结束" prop="plannedEndDate">
          <el-date-picker v-model="orderForm.plannedEndDate" type="date" placeholder="选择日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="orderForm.remark" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOrder" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ orderDetail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(orderDetail.status)">
            {{ getStatusText(orderDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="车型">{{ orderDetail.carModel }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ orderDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="已完成">{{ orderDetail.completedTaskCount || 0 }}/{{ orderDetail.totalTaskCount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="完成率">{{ Number(orderDetail.completionRate || 0).toFixed(1) }}%</el-descriptions-item>
        <el-descriptions-item label="计划开始">{{ orderDetail.plannedStartDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计划结束">{{ orderDetail.plannedEndDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际开始">{{ orderDetail.actualStartDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际结束">{{ orderDetail.actualEndDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ orderDetail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <el-descriptions :column="2" border>
        <el-descriptions-item label="驳回原因">{{ orderDetail.rejectReason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="驳回时间">{{ orderDetail.rejectTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="取消原因">{{ orderDetail.cancelReason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="取消时间">{{ orderDetail.cancelTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getOrderList, createOrder, approveOrder, startProduction, deleteOrder, rejectOrder, cancelOrder, getOrderDetail } from '@/api/orders'
import { getTemplatesByCarModel, getTemplateDetail } from '@/api/process-templates'
import { getDictByType } from '@/api/dict'

const loading = ref(false)
const orderList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  status: ''
})

const orderStatusOptions = ref([
  { label: '待审核', value: 'PENDING' },
  { label: '已审核', value: 'APPROVED' },
  { label: '生产中', value: 'PRODUCING' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' },
  { label: '已驳回', value: 'REJECTED' }
])

const dialogVisible = ref(false)
const submitting = ref(false)
const orderFormRef = ref(null)

const orderForm = reactive({
  carModel: '',
  templateId: '',
  quantity: 1,
  priority: 5,
  plannedStartDate: null,
  plannedEndDate: null,
  remark: ''
})

const orderRules = {
  carModel: [{ required: true, message: '请选择车型', trigger: 'change' }],
  templateId: [{ required: true, message: '请选择工艺模板', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  plannedStartDate: [{ required: true, message: '请选择计划开始日期', trigger: 'change' }],
  plannedEndDate: [{ required: true, message: '请选择计划结束日期', trigger: 'change' }]
}

const availableTemplates = ref([])
const loadingTemplates = ref(false)
const selectedTemplate = ref(null)

const carModelOptions = ref([])

const detailDialogVisible = ref(false)
const orderDetail = ref({})

const getStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'APPROVED': 'primary',
    'PRODUCING': 'success',
    'COMPLETED': 'info',
    'CANCELLED': 'danger',
    'REJECTED': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'PENDING': '待审核',
    'APPROVED': '已审核',
    'PRODUCING': '生产中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消',
    'REJECTED': '已驳回'
  }
  return texts[status] || status
}

const loadOrderList = async () => {
  loading.value = true
  try {
    const res = await getOrderList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: searchForm.status
    })
    orderList.value = res.list
    total.value = res.total
  } catch (error) {
    console.error('加载订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadOrderList()
}

const handleReset = () => {
  searchForm.status = ''
  pageNum.value = 1
  loadOrderList()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadOrderList()
}

const handleCurrentChange = (val) => {
  pageNum.value = val
  loadOrderList()
}

const loadOrderStatusDict = async () => {
  try {
    const list = await getDictByType('ORDER_STATUS')
    if (Array.isArray(list) && list.length > 0) {
      orderStatusOptions.value = list
        .map(item => ({
          label: item.dictValue,
          value: item.dictCode,
          sortOrder: item.sortOrder || 0
        }))
        .sort((a, b) => a.sortOrder - b.sortOrder)
        .map(({ label, value }) => ({ label, value }))
    }
    if (!orderStatusOptions.value.some(item => item.value === 'REJECTED')) {
      orderStatusOptions.value.push({ label: '已驳回', value: 'REJECTED' })
    }
  } catch (error) {
    console.error('加载订单状态字典失败:', error)
  }
}

const loadCarModelDict = async () => {
  try {
    const list = await getDictByType('CAR_MODEL')
    carModelOptions.value = list || []
  } catch (error) {
    console.error('加载车型字典失败:', error)
  }
}

const handleCreate = () => {
  orderForm.carModel = ''
  orderForm.templateId = ''
  orderForm.quantity = 1
  orderForm.priority = 5
  orderForm.plannedStartDate = null
  orderForm.plannedEndDate = null
  orderForm.remark = ''
  availableTemplates.value = []
  selectedTemplate.value = null
  dialogVisible.value = true
}

const handleCarModelChange = async (carModel) => {
  orderForm.templateId = ''
  selectedTemplate.value = null
  
  if (!carModel) {
    availableTemplates.value = []
    return
  }
  
  loadingTemplates.value = true
  try {
    const templates = await getTemplatesByCarModel(carModel)
    availableTemplates.value = templates
    
    if (templates.length === 1) {
      orderForm.templateId = templates[0].templateId
      await loadTemplateDetail(templates[0].templateId)
    }
  } catch (error) {
    console.error('加载工艺模板失败:', error)
    ElMessage.error('加载工艺模板失败')
  } finally {
    loadingTemplates.value = false
  }
}

const loadTemplateDetail = async (templateId) => {
  if (!templateId) {
    selectedTemplate.value = null
    return
  }
  try {
    const detail = await getTemplateDetail(templateId)
    selectedTemplate.value = detail
  } catch (error) {
    console.error('加载模板详情失败:', error)
  }
}

const calculateTotalTime = () => {
  if (!selectedTemplate.value || !selectedTemplate.value.processes) {
    return 0
  }
  return selectedTemplate.value.processes.reduce((sum, p) => sum + (p.standardTime || 0), 0)
}

const submitOrder = async () => {
  if (!orderFormRef.value) return
  
  await orderFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await createOrder(orderForm)
        ElMessage.success('创建成功')
        dialogVisible.value = false
        loadOrderList()
      } catch (error) {
        console.error('创建订单失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleView = async (row) => {
  try {
    const detail = await getOrderDetail(row.orderId)
    orderDetail.value = detail || {}
    detailDialogVisible.value = true
  } catch (error) {
    console.error('加载订单详情失败:', error)
    ElMessage.error('加载订单详情失败')
  }
}

const handleReject = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^.{2,200}$/,
      inputErrorMessage: '原因长度2-200字符'
    })
    await rejectOrder(row.orderId, value)
    ElMessage.success('驳回成功')
    loadOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('驳回失败:', error)
    }
  }
}

const handleCancel = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入取消原因', '取消订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^.{2,200}$/,
      inputErrorMessage: '原因长度2-200字符'
    })
    await cancelOrder(row.orderId, value)
    ElMessage.success('取消成功')
    loadOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
    }
  }
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要审核通过订单 ${row.orderNo} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await approveOrder(row.orderId)
    ElMessage.success('审核成功')
    loadOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
    }
  }
}

const handleStart = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要开始生产订单 ${row.orderNo} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await startProduction(row.orderId)
    ElMessage.success('开始生产成功')
    loadOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('开始生产失败:', error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除订单 ${row.orderNo} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    })
    await deleteOrder(row.orderId)
    ElMessage.success('删除成功')
    loadOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  loadOrderList()
  loadCarModelDict()
  loadOrderStatusDict()
})
</script>

<style scoped lang="scss">
.orders-page {
  :deep(.el-card__header) {
    padding: 14px 18px;
    border-bottom: 1px solid var(--line-soft);
    background: #fff;
  }

  :deep(.el-card__body) {
    padding: 16px;
  }

  .search-form {
    margin-bottom: 14px;
  }

  .template-info {
    margin-top: 8px;
    padding: 8px 10px;
    border-radius: 8px;
    border: 1px dashed #c7d6eb;
    background: #f5f9ff;
  }

  .pagination-container {
    margin-top: 14px;
    display: flex;
    justify-content: flex-end;
  }

  :deep(.el-progress-bar__outer) {
    background: #ebf1f8;
  }

  :deep(.el-descriptions__label) {
    width: 120px;
    color: #516077;
  }

  @media (max-width: 768px) {
    :deep(.el-table) {
      min-width: 900px;
    }
  }
}
</style>


