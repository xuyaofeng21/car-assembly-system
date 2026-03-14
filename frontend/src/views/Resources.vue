<template>
  <div class="resources-page">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 员工管理 -->
      <el-tab-pane label="员工管理" name="employees">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>员工列表</span>
              <el-button type="primary" @click="handleAddEmployee">
                <el-icon><Plus /></el-icon>添加员工
              </el-button>
            </div>
          </template>
          
          <el-table :data="pagedEmployeeList" stripe>
            <el-table-column prop="employeeNo" label="员工编号" width="100" />
            <el-table-column prop="employeeName" label="姓名" width="100" />
            <el-table-column prop="gender" label="性别" width="80">
              <template #default="{ row }">
                {{ formatGender(row.gender) }}
              </template>
            </el-table-column>
            <el-table-column prop="department" label="部门" width="120">
              <template #default="{ row }">
                {{ formatDepartment(row.department) }}
              </template>
            </el-table-column>
            <el-table-column prop="skillLevel" label="技能等级" width="100">
              <template #default="{ row }">
                <el-tag :type="row.skillLevel >= 4 ? 'danger' : row.skillLevel >= 3 ? 'warning' : 'info'">
                  L{{ row.skillLevel }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="primaryStationName" label="主要负责工位" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'IDLE' ? 'success' : row.status === 'BUSY' ? 'danger' : 'info'">
                  {{ row.status === 'IDLE' ? '空闲' : row.status === 'BUSY' ? '忙碌' : '休息' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="电话" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditEmployee(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteEmployee(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="employeePagination.currentPage"
            v-model:page-size="employeePagination.pageSize"
            class="table-pagination"
            layout="total, sizes, prev, pager, next, jumper"
            :page-sizes="[10, 20, 50]"
            :total="employeePagination.total"
            @size-change="() => handlePageSizeChange(employeePagination)"
          />
        </el-card>
      </el-tab-pane>
      
      <!-- 设备管理 -->
      <el-tab-pane label="设备管理" name="devices">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>设备列表</span>
              <el-button type="primary" @click="handleAddDevice">
                <el-icon><Plus /></el-icon>添加设备
              </el-button>
            </div>
          </template>

          <el-table :data="pagedDeviceList" stripe>
            <el-table-column prop="deviceCode" label="设备编号" width="100" />
            <el-table-column prop="deviceName" label="设备名称" width="150" />
            <el-table-column prop="deviceTypeName" label="设备类型" width="120" />
            <el-table-column prop="performanceLevel" label="性能等级" width="90">
              <template #default="{ row }">
                <el-tag :type="row.performanceLevel >= 4 ? 'danger' : row.performanceLevel >= 3 ? 'warning' : 'info'">
                  P{{ row.performanceLevel || 1 }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="precisionLevel" label="精度等级" width="90">
              <template #default="{ row }">
                <el-tag type="success">
                  J{{ row.precisionLevel || 1 }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="healthScore" label="健康度" width="100">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.healthScore || 100"
                  :color="getHealthColor(row.healthScore)"
                  :stroke-width="10"
                  :show-text="true"
                />
              </template>
            </el-table-column>
            <el-table-column prop="usageCount" label="使用次数" width="90">
              <template #default="{ row }">
                <span>{{ row.usageCount || 0 }}次</span>
              </template>
            </el-table-column>
            <el-table-column prop="stationName" label="所属工位" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getDeviceStatusType(row.status)">
                  {{ getDeviceStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="manufacturer" label="制造商" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditDevice(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteDevice(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="devicePagination.currentPage"
            v-model:page-size="devicePagination.pageSize"
            class="table-pagination"
            layout="total, sizes, prev, pager, next, jumper"
            :page-sizes="[10, 20, 50]"
            :total="devicePagination.total"
            @size-change="() => handlePageSizeChange(devicePagination)"
          />
        </el-card>
      </el-tab-pane>
      
      <!-- 排班管理 -->
      <el-tab-pane label="排班管理" name="schedules">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>排班表</span>
              <el-button type="primary" @click="handleAddSchedule">
                <el-icon><Plus /></el-icon>添加排班
              </el-button>
            </div>
          </template>
          
          <el-table :data="pagedScheduleList" stripe>
            <el-table-column prop="employeeName" label="员工姓名" width="100" />
            <el-table-column prop="workDate" label="工作日期" width="120" />
            <el-table-column prop="shiftType" label="班次" width="100">
              <template #default="{ row }">
                <el-tag :type="row.shiftType === 'DAY' ? 'primary' : 'warning'">
                  {{ row.shiftType === 'DAY' ? '白班' : '夜班' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="100" />
            <el-table-column prop="endTime" label="结束时间" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'ATTENDED' ? 'success' : row.status === 'ABSENT' ? 'danger' : 'info'">
                  {{ row.status === 'ATTENDED' ? '已出勤' : row.status === 'ABSENT' ? '缺勤' : '已排班' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditSchedule(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteSchedule(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="schedulePagination.currentPage"
            v-model:page-size="schedulePagination.pageSize"
            class="table-pagination"
            layout="total, sizes, prev, pager, next, jumper"
            :page-sizes="[10, 20, 50]"
            :total="schedulePagination.total"
            @size-change="() => handlePageSizeChange(schedulePagination)"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 员工表单 -->
    <el-dialog v-model="employeeDialogVisible" :title="employeeDialogTitle" width="500px">
      <el-form :model="employeeForm" :rules="employeeRules" ref="employeeFormRef" label-width="100px">
        <el-form-item label="员工编号" prop="employeeNo">
          <el-input v-model="employeeForm.employeeNo" />
        </el-form-item>
        <el-form-item label="姓名" prop="employeeName">
          <el-input v-model="employeeForm.employeeName" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="employeeForm.gender" placeholder="请选择" style="width: 100%;">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="employeeForm.department" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="employeeForm.phone" />
        </el-form-item>
        <el-form-item label="技能等级">
          <el-select v-model="employeeForm.skillLevel" placeholder="请选择" style="width: 100%;">
            <el-option v-for="level in [1,2,3,4,5]" :key="level" :label="`L${level}`" :value="level" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责工位">
          <el-select v-model="employeeForm.primaryStationId" placeholder="请选择工位" style="width: 100%;" clearable>
            <el-option v-for="station in stationOptions" :key="station.stationId" :label="station.stationName" :value="station.stationId" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="employeeForm.status" placeholder="请选择" style="width: 100%;">
            <el-option label="空闲" value="IDLE" />
            <el-option label="忙碌" value="BUSY" />
            <el-option label="休息" value="OFF" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="employeeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEmployee">确定</el-button>
      </template>
    </el-dialog>

    <!-- 设备表单 -->
    <el-dialog v-model="deviceDialogVisible" :title="deviceDialogTitle" width="560px">
      <el-form :model="deviceForm" :rules="deviceRules" ref="deviceFormRef" label-width="100px">
        <el-form-item label="设备编号" prop="deviceCode">
          <el-input v-model="deviceForm.deviceCode" />
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="deviceForm.deviceName" />
        </el-form-item>
        <el-form-item label="设备类型" prop="deviceType">
          <el-select v-model="deviceForm.deviceType" placeholder="请选择" style="width: 100%;">
            <el-option v-for="item in deviceTypeOptions" :key="item.dictCode" :label="item.dictValue" :value="item.dictCode" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性能等级">
              <el-select v-model="deviceForm.performanceLevel" placeholder="请选择" style="width: 100%;">
                <el-option v-for="level in [1,2,3,4,5]" :key="level" :label="`P${level}`" :value="level" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="精度等级">
              <el-select v-model="deviceForm.precisionLevel" placeholder="请选择" style="width: 100%;">
                <el-option v-for="level in [1,2,3,4,5]" :key="level" :label="`J${level}`" :value="level" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="健康度">
          <el-slider v-model="deviceForm.healthScore" :min="0" :max="100" :step="1" show-input />
        </el-form-item>
        <el-form-item label="所属工位">
          <el-select v-model="deviceForm.stationId" placeholder="请选择工位" style="width: 100%;" clearable>
            <el-option v-for="station in stationOptions" :key="station.stationId" :label="station.stationName" :value="station.stationId" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="deviceForm.status" placeholder="请选择" style="width: 100%;">
            <el-option label="空闲" value="IDLE" />
            <el-option label="运行中" value="BUSY" />
            <el-option label="维护中" value="MAINTENANCE" />
            <el-option label="故障" value="FAULT" />
          </el-select>
        </el-form-item>
        <el-form-item label="制造商">
          <el-input v-model="deviceForm.manufacturer" />
        </el-form-item>
        <el-form-item label="购买日期">
          <el-date-picker v-model="deviceForm.purchaseDate" type="date" placeholder="选择日期" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deviceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDevice">确定</el-button>
      </template>
    </el-dialog>

    <!-- 排班表单 -->
    <el-dialog v-model="scheduleDialogVisible" :title="scheduleDialogTitle" width="520px">
      <el-form :model="scheduleForm" :rules="scheduleRules" ref="scheduleFormRef" label-width="100px">
        <el-form-item label="员工" prop="employeeId">
          <el-select v-model="scheduleForm.employeeId" placeholder="请选择员工" style="width: 100%;">
            <el-option v-for="emp in employeeList" :key="emp.employeeId" :label="emp.employeeName" :value="emp.employeeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="工作日期" prop="workDate">
          <el-date-picker v-model="scheduleForm.workDate" type="date" placeholder="选择日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="班次" prop="shiftType">
          <el-select v-model="scheduleForm.shiftType" placeholder="请选择" style="width: 100%;">
            <el-option label="白班" value="DAY" />
            <el-option label="夜班" value="NIGHT" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-picker v-model="scheduleForm.startTime" placeholder="选择开始时间" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-picker v-model="scheduleForm.endTime" placeholder="选择结束时间" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="scheduleForm.status" placeholder="请选择" style="width: 100%;">
            <el-option label="已排班" value="SCHEDULED" />
            <el-option label="已出勤" value="ATTENDED" />
            <el-option label="缺勤" value="ABSENT" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSchedule">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getEmployeeList, createEmployee, updateEmployee, deleteEmployee, getDeviceList, createDevice, updateDevice, deleteDevice, getWorkScheduleList, createWorkSchedule, updateWorkSchedule, deleteWorkSchedule, getStationList } from '@/api/resources'
import { getDictByType } from '@/api/dict'

const activeTab = ref('employees')

const employeeList = ref([])
const deviceList = ref([])
const scheduleList = ref([])
const stationOptions = ref([])
const deviceTypeOptions = ref([])

const DEFAULT_PAGE_SIZE = 10

const createPaginationState = () => ({
  currentPage: 1,
  pageSize: DEFAULT_PAGE_SIZE,
  total: 0
})

const employeePagination = reactive(createPaginationState())
const devicePagination = reactive(createPaginationState())
const schedulePagination = reactive(createPaginationState())

const getPagedData = (list, pagination) => {
  const start = (pagination.currentPage - 1) * pagination.pageSize
  return list.slice(start, start + pagination.pageSize)
}

const refreshPaginationTotal = (list, pagination) => {
  pagination.total = list.length
  const maxPage = Math.max(1, Math.ceil(pagination.total / pagination.pageSize))
  if (pagination.currentPage > maxPage) {
    pagination.currentPage = maxPage
  }
}

const handlePageSizeChange = (pagination) => {
  pagination.currentPage = 1
}

const pagedEmployeeList = computed(() => getPagedData(employeeList.value, employeePagination))
const pagedDeviceList = computed(() => getPagedData(deviceList.value, devicePagination))
const pagedScheduleList = computed(() => getPagedData(scheduleList.value, schedulePagination))

const employeeDialogVisible = ref(false)
const employeeDialogTitle = ref('新增员工')
const employeeFormRef = ref(null)
const employeeForm = reactive({
  employeeId: '',
  employeeNo: '',
  employeeName: '',
  gender: '',
  phone: '',
  department: '',
  skillLevel: 1,
  primaryStationId: '',
  status: 'IDLE'
})

const employeeRules = {
  employeeNo: [{ required: true, message: '请输入员工编号', trigger: 'blur' }],
  employeeName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const deviceDialogVisible = ref(false)
const deviceDialogTitle = ref('新增设备')
const deviceFormRef = ref(null)
const deviceForm = reactive({
  deviceId: '',
  deviceCode: '',
  deviceName: '',
  deviceType: '',
  performanceLevel: 1,
  precisionLevel: 1,
  healthScore: 100,
  stationId: '',
  status: 'IDLE',
  manufacturer: '',
  purchaseDate: ''
})

const deviceRules = {
  deviceCode: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  deviceType: [{ required: true, message: '请选择设备类型', trigger: 'change' }]
}

const scheduleDialogVisible = ref(false)
const scheduleDialogTitle = ref('新增排班')
const scheduleFormRef = ref(null)
const scheduleForm = reactive({
  scheduleId: '',
  employeeId: '',
  workDate: '',
  shiftType: 'DAY',
  startTime: '',
  endTime: '',
  status: 'SCHEDULED'
})

const scheduleRules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  workDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  shiftType: [{ required: true, message: '请选择班次', trigger: 'change' }]
}

const getDeviceStatusType = (status) => {
  const types = {
    'IDLE': 'success',
    'BUSY': 'danger',
    'MAINTENANCE': 'warning',
    'FAULT': 'danger'
  }
  return types[status] || 'info'
}

const getDeviceStatusText = (status) => {
  const texts = {
    'IDLE': '空闲',
    'BUSY': '运行中',
    'MAINTENANCE': '维护中',
    'FAULT': '故障'
  }
  return texts[status] || status
}

// 获取健康度颜色
const getHealthColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  if (score >= 40) return '#f56c6c'
  return '#909399'
}

// 格式化性别显示
const formatGender = (gender) => {
  const genderMap = {
    'M': '男',
    'F': '女',
    '男': '男',
    '女': '女'
  }
  return genderMap[gender] || gender || '-'
}

// 格式化部门显示
const formatDepartment = (department) => {
  const deptMap = {
    'Assembly': '装配车间',
    'QA': '质检车间',
    '装配车间': '装配车间',
    '质检车间': '质检车间'
  }
  return deptMap[department] || department || '-'
}

const getDeviceTypeName = (type) => {
  const match = deviceTypeOptions.value.find(item => item.dictCode === type)
  return match ? match.dictValue : type
}

const loadBaseOptions = async () => {
  try {
    const [stations, deviceTypes] = await Promise.all([
      getStationList(),
      getDictByType('DEVICE_TYPE')
    ])
    stationOptions.value = stations || []
    deviceTypeOptions.value = deviceTypes || []
  } catch (error) {
    console.error('加载字典或工位失败:', error)
  }
}

const loadData = async () => {
  try {
    const employees = await getEmployeeList()
    employeeList.value = employees || []
    refreshPaginationTotal(employeeList.value, employeePagination)
  } catch (error) {
    console.error('加载员工列表失败:', error)
  }

  try {
    const devices = await getDeviceList()
    deviceList.value = (devices || []).map(d => ({
      ...d,
      deviceTypeName: getDeviceTypeName(d.deviceType)
    }))
    refreshPaginationTotal(deviceList.value, devicePagination)
  } catch (error) {
    console.error('加载设备列表失败:', error)
  }

  try {
    const schedules = await getWorkScheduleList()
    scheduleList.value = schedules || []
    refreshPaginationTotal(scheduleList.value, schedulePagination)
  } catch (error) {
    console.error('加载排班列表失败:', error)
  }
}

onMounted(async () => {
  await loadBaseOptions()
  await loadData()
})

const resetEmployeeForm = () => {
  Object.assign(employeeForm, {
    employeeId: '',
    employeeNo: '',
    employeeName: '',
    gender: '',
    phone: '',
    department: '',
    skillLevel: 1,
    primaryStationId: '',
    status: 'IDLE'
  })
}

const handleAddEmployee = () => {
  employeeDialogTitle.value = '新增员工'
  resetEmployeeForm()
  employeeDialogVisible.value = true
}

const handleEditEmployee = (row) => {
  employeeDialogTitle.value = '编辑员工'
  Object.assign(employeeForm, {
    employeeId: row.employeeId,
    employeeNo: row.employeeNo,
    employeeName: row.employeeName,
    gender: row.gender,
    phone: row.phone,
    department: row.department,
    skillLevel: row.skillLevel,
    primaryStationId: row.primaryStationId,
    status: row.status
  })
  employeeDialogVisible.value = true
}

const submitEmployee = async () => {
  if (!employeeFormRef.value) return
  await employeeFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (employeeForm.employeeId) {
        await updateEmployee(employeeForm.employeeId, employeeForm)
        ElMessage.success('更新成功')
      } else {
        await createEmployee(employeeForm)
        ElMessage.success('新增成功')
      }
      employeeDialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('保存员工失败:', error)
    }
  })
}

const handleDeleteEmployee = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除员工 ${row.employeeName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteEmployee(row.employeeId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除员工失败:', error)
    }
  }
}

const resetDeviceForm = () => {
  Object.assign(deviceForm, {
    deviceId: '',
    deviceCode: '',
    deviceName: '',
    deviceType: '',
    performanceLevel: 1,
    precisionLevel: 1,
    healthScore: 100,
    stationId: '',
    status: 'IDLE',
    manufacturer: '',
    purchaseDate: ''
  })
}

const handleAddDevice = () => {
  deviceDialogTitle.value = '新增设备'
  resetDeviceForm()
  deviceDialogVisible.value = true
}

const handleEditDevice = (row) => {
  deviceDialogTitle.value = '编辑设备'
  Object.assign(deviceForm, {
    deviceId: row.deviceId,
    deviceCode: row.deviceCode,
    deviceName: row.deviceName,
    deviceType: row.deviceType,
    performanceLevel: row.performanceLevel || 1,
    precisionLevel: row.precisionLevel || 1,
    healthScore: row.healthScore || 100,
    stationId: row.stationId,
    status: row.status,
    manufacturer: row.manufacturer,
    purchaseDate: row.purchaseDate
  })
  deviceDialogVisible.value = true
}

const submitDevice = async () => {
  if (!deviceFormRef.value) return
  await deviceFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (deviceForm.deviceId) {
        await updateDevice(deviceForm.deviceId, deviceForm)
        ElMessage.success('更新成功')
      } else {
        await createDevice(deviceForm)
        ElMessage.success('新增成功')
      }
      deviceDialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('保存设备失败:', error)
    }
  })
}

const handleDeleteDevice = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除设备 ${row.deviceName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDevice(row.deviceId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除设备失败:', error)
    }
  }
}

const resetScheduleForm = () => {
  Object.assign(scheduleForm, {
    scheduleId: '',
    employeeId: '',
    workDate: '',
    shiftType: 'DAY',
    startTime: '',
    endTime: '',
    status: 'SCHEDULED'
  })
}

const handleAddSchedule = () => {
  scheduleDialogTitle.value = '新增排班'
  resetScheduleForm()
  scheduleDialogVisible.value = true
}

const handleEditSchedule = (row) => {
  scheduleDialogTitle.value = '编辑排班'
  Object.assign(scheduleForm, {
    scheduleId: row.scheduleId,
    employeeId: row.employeeId,
    workDate: row.workDate,
    shiftType: row.shiftType,
    startTime: row.startTime,
    endTime: row.endTime,
    status: row.status
  })
  scheduleDialogVisible.value = true
}

const submitSchedule = async () => {
  if (!scheduleFormRef.value) return
  await scheduleFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (scheduleForm.scheduleId) {
        await updateWorkSchedule(scheduleForm.scheduleId, scheduleForm)
        ElMessage.success('更新成功')
      } else {
        await createWorkSchedule(scheduleForm)
        ElMessage.success('新增成功')
      }
      scheduleDialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('保存排班失败:', error)
    }
  })
}

const handleDeleteSchedule = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除排班 ${row.employeeName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteWorkSchedule(row.scheduleId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除排班失败:', error)
    }
  }
}
</script>

<style scoped lang="scss">
.resources-page {
  :deep(.el-tabs--border-card) {
    border: 1px solid var(--line-soft);
    border-radius: var(--radius-md);
    overflow: hidden;
    box-shadow: var(--shadow-card);
    background: var(--bg-panel);
  }

  :deep(.el-tabs--border-card > .el-tabs__header) {
    background: #fff;
    border-bottom: 1px solid var(--line-soft);
  }

  :deep(.el-tabs--border-card > .el-tabs__content) {
    background: transparent;
    padding: 14px;
  }

  :deep(.el-card) {
    border: none;
  }

  :deep(.el-card__header) {
    padding: 12px 16px;
    border-bottom: 1px solid #e6edf5;
    background: #fff;
  }

  :deep(.el-card__body) {
    padding: 14px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  :deep(.el-table) {
    border-radius: 10px;
    overflow: hidden;
  }

  .table-pagination {
    display: flex;
    margin-top: 12px;
    justify-content: flex-end;
  }

  @media (max-width: 768px) {
    :deep(.el-table) {
      min-width: 950px;
    }
  }
}
</style>
