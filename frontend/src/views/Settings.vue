<template>
  <div class="settings-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <span>系统设置</span>
            <p class="header-desc">用于补齐任务书中的系统参数配置与基础数据维护能力。</p>
          </div>
          <el-button type="primary" @click="loadData">
            <el-icon><Refresh /></el-icon>刷新
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane label="系统参数" name="configs">
          <el-table :data="configList" stripe>
            <el-table-column prop="configKey" label="参数键" min-width="180" />
            <el-table-column prop="configDesc" label="参数说明" min-width="200" />
            <el-table-column prop="configValue" label="参数值" min-width="180" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditConfig(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="基础数据维护" name="dict">
          <div class="dict-toolbar">
            <el-select v-model="selectedDictType" class="dict-type-select">
              <el-option
                v-for="item in dictTypeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <el-button type="primary" @click="handleAddDict">
              <el-icon><Plus /></el-icon>新增字典项
            </el-button>
          </div>

          <el-table :data="filteredDictList" stripe>
            <el-table-column prop="dictCode" label="编码" min-width="150" />
            <el-table-column prop="dictValue" label="显示值" min-width="180" />
            <el-table-column prop="sortOrder" label="排序" width="90" />
            <el-table-column label="状态" width="110">
              <template #default="{ row }">
                <el-switch
                  :model-value="row.status === 1"
                  inline-prompt
                  active-text="启用"
                  inactive-text="禁用"
                  @change="toggleDictStatus(row, $event)"
                />
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditDict(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteDict(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="configDialogVisible" title="编辑系统参数" width="480px">
      <el-form :model="configForm" label-width="100px">
        <el-form-item label="参数键">
          <el-input v-model="configForm.configKey" disabled />
        </el-form-item>
        <el-form-item label="参数说明">
          <el-input v-model="configForm.configDesc" />
        </el-form-item>
        <el-form-item label="参数值">
          <el-input v-model="configForm.configValue" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="configDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConfig">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dictDialogVisible" :title="dictDialogTitle" width="520px">
      <el-form :model="dictForm" label-width="100px">
        <el-form-item label="字典类型">
          <el-select v-model="dictForm.dictType" style="width: 100%">
            <el-option
              v-for="item in dictTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="字典编码">
          <el-input v-model="dictForm.dictCode" />
        </el-form-item>
        <el-form-item label="字典值">
          <el-input v-model="dictForm.dictValue" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dictForm.sortOrder" :min="0" :max="999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="dictEnabled" inline-prompt active-text="启用" inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="dictForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dictDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDict">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import {
  createDictItem,
  deleteDictItem,
  getAllDictItems,
  getSystemConfigs,
  updateDictItem,
  updateSystemConfig
} from '@/api/settings'

const activeTab = ref('configs')
const configList = ref([])
const dictList = ref([])
const selectedDictType = ref('CAR_MODEL')

const dictTypeOptions = [
  { label: '车型', value: 'CAR_MODEL' },
  { label: '设备类型', value: 'DEVICE_TYPE' },
  { label: '订单状态', value: 'ORDER_STATUS' },
  { label: '任务状态', value: 'TASK_STATUS' },
  { label: '资源状态', value: 'RESOURCE_STATUS' }
]

const filteredDictList = computed(() =>
  dictList.value.filter(item => item.dictType === selectedDictType.value)
)

const configDialogVisible = ref(false)
const configForm = reactive({
  configId: '',
  configKey: '',
  configValue: '',
  configDesc: ''
})

const dictDialogVisible = ref(false)
const dictDialogTitle = ref('新增字典项')
const dictForm = reactive({
  dictId: '',
  dictType: 'CAR_MODEL',
  dictCode: '',
  dictValue: '',
  sortOrder: 0,
  status: 1,
  remark: ''
})
const dictEnabled = computed({
  get: () => dictForm.status === 1,
  set: (value) => {
    dictForm.status = value ? 1 : 0
  }
})

const loadData = async () => {
  const [configs, dicts] = await Promise.all([
    getSystemConfigs(),
    getAllDictItems()
  ])
  configList.value = configs || []
  dictList.value = dicts || []
}

const handleEditConfig = (row) => {
  Object.assign(configForm, {
    configId: row.configId,
    configKey: row.configKey,
    configValue: row.configValue,
    configDesc: row.configDesc
  })
  configDialogVisible.value = true
}

const submitConfig = async () => {
  if (!configForm.configValue?.toString().trim()) {
    ElMessage.warning('参数值不能为空')
    return
  }
  await updateSystemConfig(configForm.configId, {
    configValue: configForm.configValue,
    configDesc: configForm.configDesc
  })
  ElMessage.success('系统参数已更新')
  configDialogVisible.value = false
  await loadData()
}

const resetDictForm = () => {
  Object.assign(dictForm, {
    dictId: '',
    dictType: selectedDictType.value,
    dictCode: '',
    dictValue: '',
    sortOrder: 0,
    status: 1,
    remark: ''
  })
}

const handleAddDict = () => {
  dictDialogTitle.value = '新增字典项'
  resetDictForm()
  dictDialogVisible.value = true
}

const handleEditDict = (row) => {
  dictDialogTitle.value = '编辑字典项'
  Object.assign(dictForm, {
    dictId: row.dictId,
    dictType: row.dictType,
    dictCode: row.dictCode,
    dictValue: row.dictValue,
    sortOrder: row.sortOrder ?? 0,
    status: row.status ?? 1,
    remark: row.remark || ''
  })
  dictDialogVisible.value = true
}

const submitDict = async () => {
  if (!dictForm.dictType || !dictForm.dictCode?.trim() || !dictForm.dictValue?.trim()) {
    ElMessage.warning('请填写完整的字典类型、编码和值')
    return
  }
  const payload = {
    dictType: dictForm.dictType,
    dictCode: dictForm.dictCode.trim(),
    dictValue: dictForm.dictValue.trim(),
    sortOrder: dictForm.sortOrder ?? 0,
    status: dictForm.status,
    remark: dictForm.remark
  }
  if (dictForm.dictId) {
    await updateDictItem(dictForm.dictId, payload)
    ElMessage.success('字典项已更新')
  } else {
    await createDictItem(payload)
    ElMessage.success('字典项已新增')
  }
  dictDialogVisible.value = false
  await loadData()
}

const toggleDictStatus = async (row, enabled) => {
  await updateDictItem(row.dictId, {
    ...row,
    status: enabled ? 1 : 0
  })
  ElMessage.success(`字典项已${enabled ? '启用' : '禁用'}`)
  await loadData()
}

const handleDeleteDict = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除字典项“${row.dictValue}”吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDictItem(row.dictId)
    ElMessage.success('字典项已删除')
    await loadData()
  } catch (error) {
    if (error !== 'cancel') {
      throw error
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.settings-page {
  .card-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
  }

  .header-desc {
    margin: 6px 0 0;
    color: var(--text-secondary);
    font-size: 13px;
  }

  .dict-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
    margin-bottom: 16px;
    flex-wrap: wrap;
  }

  .dict-type-select {
    width: 220px;
  }

  :deep(.el-tabs--border-card) {
    border: none;
    box-shadow: none;
  }
}
</style>
