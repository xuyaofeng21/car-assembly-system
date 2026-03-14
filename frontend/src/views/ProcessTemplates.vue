<template>
  <div class="process-templates-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>工艺流程模板管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>新建模板
          </el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="车型">
          <el-input v-model="searchForm.carModel" placeholder="请输入车型" clearable style="width: 200px;" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="启用" value="ACTIVE" />
            <el-option label="禁用" value="INACTIVE" />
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
      <el-table :data="templateList" v-loading="loading" stripe>
        <el-table-column type="index" width="50" />
        <el-table-column prop="templateCode" label="模板编码" width="140" />
        <el-table-column prop="templateName" label="模板名称" width="180" />
        <el-table-column prop="carModel" label="适用车型" width="120" />
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="processCount" label="工序数量" width="100">
          <template #default="{ row }">
            <el-tag type="info">{{ row.processCount || 0 }} 个</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">
              {{ row.status === 'ACTIVE' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="handleCopy(row)">复制</el-button>
            <el-button 
              link 
              :type="row.status === 'ACTIVE' ? 'warning' : 'success'" 
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
    
    <!-- 创建/编辑模板对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="900px"
      :close-on-click-modal="false"
    >
      <el-form :model="templateForm" :rules="templateRules" ref="templateFormRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="模板编码" prop="templateCode">
              <el-input v-model="templateForm.templateCode" placeholder="如: TPL-SEDAN-A" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="模板名称" prop="templateName">
              <el-input v-model="templateForm.templateName" placeholder="如: 轿车A级标准工艺" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="适用车型" prop="carModel">
              <el-select v-model="templateForm.carModel" placeholder="请选择车型" style="width: 100%;">
                <el-option
                  v-for="item in carModelOptions"
                  :key="item.dictCode || item.dictValue"
                  :label="item.dictValue"
                  :value="item.dictValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="版本号" prop="version">
              <el-input v-model="templateForm.version" placeholder="如: 1.0" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="描述" prop="description">
          <el-input v-model="templateForm.description" type="textarea" rows="2" />
        </el-form-item>
        
        <el-divider>工序定义</el-divider>
        
        <el-button type="primary" size="small" @click="handleAddProcess" :disabled="templateForm.processes.length >= 8" style="margin-bottom: 10px;">
          <el-icon><Plus /></el-icon>添加工序
        </el-button>
        
        <el-table :data="templateForm.processes" border max-height="300">
          <el-table-column prop="sequenceNo" label="顺序" width="60" />
          <el-table-column prop="processName" label="工序名称" width="120">
            <template #default="{ row }">
              <el-input v-model="row.processName" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="stationId" label="工位" width="100">
            <template #default="{ row }">
              <el-select v-model="row.stationId" size="small" style="width: 100%;">
                <el-option label="ST001" value="1" />
                <el-option label="ST002" value="2" />
                <el-option label="ST003" value="3" />
                <el-option label="ST004" value="4" />
                <el-option label="ST005" value="5" />
                <el-option label="ST006" value="6" />
                <el-option label="ST007" value="7" />
                <el-option label="ST008" value="8" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column prop="standardTime" label="标准工时(分)" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.standardTime" :min="1" :max="60" size="small" style="width: 100%;" />
            </template>
          </el-table-column>
          <el-table-column prop="minSkillLevel" label="技能等级" width="100">
            <template #default="{ row }">
              <el-select v-model="row.minSkillLevel" size="small" style="width: 100%;">
                <el-option label="L1" :value="1" />
                <el-option label="L2" :value="2" />
                <el-option label="L3" :value="3" />
                <el-option label="L4" :value="4" />
                <el-option label="L5" :value="5" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column prop="requiredDeviceType" label="所需设备" width="100">
            <template #default="{ row }">
              <el-input v-model="row.requiredDeviceType" size="small" placeholder="如: LIFT" />
            </template>
          </el-table-column>
          <el-table-column prop="minDeviceLevel" label="设备等级" width="100">
            <template #default="{ row }">
              <el-select v-model="row.minDeviceLevel" size="small" style="width: 100%;" placeholder="P1">
                <el-option label="P1" :value="1" />
                <el-option label="P2" :value="2" />
                <el-option label="P3" :value="3" />
                <el-option label="P4" :value="4" />
                <el-option label="P5" :value="5" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ $index }">
              <el-button link type="danger" size="small" @click="handleRemoveProcess($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitTemplate" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 查看模板详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="模板详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="模板编码">{{ viewTemplate.templateCode }}</el-descriptions-item>
        <el-descriptions-item label="模板名称">{{ viewTemplate.templateName }}</el-descriptions-item>
        <el-descriptions-item label="适用车型">{{ viewTemplate.carModel }}</el-descriptions-item>
        <el-descriptions-item label="版本号">{{ viewTemplate.version }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewTemplate.status === 'ACTIVE' ? 'success' : 'info'">
            {{ viewTemplate.status === 'ACTIVE' ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工序数量">{{ viewTemplate.processCount || 0 }} 个</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ viewTemplate.description }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider>工序列表</el-divider>
      
      <el-table :data="viewTemplate.processes" border>
        <el-table-column prop="sequenceNo" label="顺序" width="60" />
        <el-table-column prop="processName" label="工序名称" width="120" />
        <el-table-column prop="stationName" label="工位" width="120" />
        <el-table-column prop="standardTime" label="标准工时(分)" width="110" />
        <el-table-column prop="minSkillLevel" label="技能等级" width="90">
          <template #default="{ row }">
            L{{ row.minSkillLevel }}
          </template>
        </el-table-column>
        <el-table-column prop="requiredDeviceType" label="所需设备" width="100" />
        <el-table-column prop="minDeviceLevel" label="设备等级" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.minDeviceLevel" type="info" size="small">P{{ row.minDeviceLevel }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { 
  getTemplateList, 
  createTemplate, 
  updateTemplate, 
  getTemplateDetail,
  copyTemplate,
  updateTemplateStatus,
  deleteTemplate 
} from '@/api/process-templates'
import { getDictByType } from '@/api/dict'

const loading = ref(false)
const templateList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  carModel: '',
  status: ''
})

const dialogVisible = ref(false)
const dialogTitle = ref('新建模板')
const submitting = ref(false)
const templateFormRef = ref(null)
const isEdit = ref(false)

const templateForm = reactive({
  templateId: '',
  templateCode: '',
  templateName: '',
  carModel: '',
  version: '1.0',
  description: '',
  processes: []
})

const templateRules = {
  templateCode: [{ required: true, message: '请输入模板编码', trigger: 'blur' }],
  templateName: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  carModel: [{ required: true, message: '请选择车型', trigger: 'change' }]
}

const viewDialogVisible = ref(false)
const viewTemplate = ref({})

const carModelOptions = ref([])

// 格式化日期时间
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  // 处理ISO格式 "2026-02-05T23:56:49" 转换为 "2026-02-05 23:56"
  if (dateStr.includes('T')) {
    return dateStr.replace('T', ' ').substring(0, 16)
  }
  return dateStr
}

const DEFAULT_PROCESS_NAMES = [
  '后桥',
  '前桥',
  '动力总成',
  '仪表板',
  '座椅',
  '门板',
  '加注油液',
  '整车检测'
]

const createDefaultProcesses = () => {
  return DEFAULT_PROCESS_NAMES.map((name, index) => {
    const sequenceNo = index + 1
    return {
      processCode: `PROC-${String(sequenceNo).padStart(3, '0')}`,
      processName: name,
      stationId: String(sequenceNo),
      standardTime: 10,
      minSkillLevel: 2,
      requiredDeviceType: '',
      minDeviceLevel: 1,
      sequenceNo
    }
  })
}

const loadCarModelDict = async () => {
  try {
    const list = await getDictByType('CAR_MODEL')
    carModelOptions.value = list || []
  } catch (error) {
    console.error('加载车型字典失败:', error)
  }
}
const loadTemplateList = async () => {
  loading.value = true
  try {
    const res = await getTemplateList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      carModel: searchForm.carModel,
      status: searchForm.status
    })
    templateList.value = res.list
    total.value = res.total
  } catch (error) {
    console.error('加载模板列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadTemplateList()
}

const handleReset = () => {
  searchForm.carModel = ''
  searchForm.status = ''
  pageNum.value = 1
  loadTemplateList()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadTemplateList()
}

const handleCurrentChange = (val) => {
  pageNum.value = val
  loadTemplateList()
}

const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新建模板'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑模板'
  
  try {
    const detail = await getTemplateDetail(row.templateId)
    Object.assign(templateForm, detail)
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载模板详情失败')
  }
}

const handleView = async (row) => {
  try {
    const detail = await getTemplateDetail(row.templateId)
    viewTemplate.value = detail
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载模板详情失败')
  }
}

const handleCopy = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入新版本号', '复制模板', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^\d+\.\d+$/,
      inputErrorMessage: '版本号格式不正确，如: 2.0'
    })
    
    await copyTemplate(row.templateId, value)
    ElMessage.success('复制成功')
    loadTemplateList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('复制模板失败:', error)
    }
  }
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  const action = newStatus === 'ACTIVE' ? '启用' : '禁用'
  
  try {
    await ElMessageBox.confirm(`确定要${action}模板 ${row.templateName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await updateTemplateStatus(row.templateId, newStatus)
    ElMessage.success(`${action}成功`)
    loadTemplateList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新状态失败:', error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除模板 ${row.templateName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    })
    
    await deleteTemplate(row.templateId)
    ElMessage.success('删除成功')
    loadTemplateList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleAddProcess = () => {
  if (templateForm.processes.length >= 8) {
    ElMessage.warning('工序最多为8个')
    return
  }
  const sequenceNo = templateForm.processes.length + 1
  templateForm.processes.push({
    processCode: `PROC-${String(sequenceNo).padStart(3, '0')}`,
    processName: '',
    stationId: String(sequenceNo),
    standardTime: 10,
    minSkillLevel: 2,
    requiredDeviceType: '',
    minDeviceLevel: 1,
    sequenceNo: sequenceNo
  })
}

const handleRemoveProcess = (index) => {
  templateForm.processes.splice(index, 1)
  // 重新排序
  templateForm.processes.forEach((process, idx) => {
    process.sequenceNo = idx + 1
  })
}

const submitTemplate = async () => {
  if (!templateFormRef.value) return
  
  await templateFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (isEdit.value) {
          await updateTemplate(templateForm.templateId, templateForm)
          ElMessage.success('更新成功')
        } else {
          await createTemplate(templateForm)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadTemplateList()
      } catch (error) {
        console.error('保存模板失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const resetForm = () => {
  templateForm.templateId = ''
  templateForm.templateCode = ''
  templateForm.templateName = ''
  templateForm.carModel = ''
  templateForm.version = '1.0'
  templateForm.description = ''
  templateForm.processes = createDefaultProcesses()
}

onMounted(() => {
  loadTemplateList()
  loadCarModelDict()
})
</script>

<style scoped lang="scss">
.process-templates-page {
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
  
  .pagination-container {
    margin-top: 14px;
    display: flex;
    justify-content: flex-end;
  }

  :deep(.el-divider__text) {
    color: #32465d;
    font-weight: 700;
  }

  :deep(.el-table) {
    border-radius: 10px;
    overflow: hidden;
  }

  @media (max-width: 768px) {
    :deep(.el-table) {
      min-width: 980px;
    }
  }
}
</style>
