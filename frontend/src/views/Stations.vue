<template>
  <div class="stations-page">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>8工位实时监控</span>
              <el-radio-group v-model="viewMode" size="small">
                <el-radio-button label="grid">网格视图</el-radio-button>
                <el-radio-button label="list">列表视图</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          
          <!-- 网格视图 -->
          <div v-if="viewMode === 'grid'" class="station-grid">
            <el-card
              v-for="station in stationList"
              :key="station.stationId"
              class="station-card"
              :class="station.status.toLowerCase()"
              shadow="hover"
            >
              <div class="station-header">
                <div class="station-code">{{ station.stationCode }}</div>
                <el-tag :type="station.status === 'BUSY' ? 'danger' : 'success'" size="small">
                  {{ station.statusName }}
                </el-tag>
              </div>
              <div class="station-body">
                <div class="station-name">{{ station.stationName }}</div>
                <div class="station-line">{{ station.lineName }}</div>
                <div v-if="station.currentTask" class="task-info">
                  <el-divider />
                  <div class="task-detail">
                    <span class="label">当前任务:</span>
                    <span class="value">{{ station.currentTask.orderNo }}</span>
                  </div>
                  <div class="task-detail">
                    <span class="label">操作员工:</span>
                    <span class="value">{{ station.currentTask.workerName }}</span>
                  </div>
                  <div class="task-detail">
                    <span class="label">开始时间:</span>
                    <span class="value">{{ station.currentTask.startTime }}</span>
                  </div>
                  <div class="task-progress">
                    <el-progress 
                      :percentage="station.currentTask.progress" 
                      :status="station.currentTask.progress >= 100 ? 'success' : ''"
                    />
                  </div>
                </div>
                <div v-else class="empty-state">
                  <el-icon size="48" color="#dcdfe6"><VideoPause /></el-icon>
                  <p>暂无任务</p>
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 列表视图 -->
          <el-table v-else :data="stationList" stripe>
            <el-table-column prop="stationCode" label="工位编号" width="100" />
            <el-table-column prop="stationName" label="工位名称" width="150" />
            <el-table-column prop="lineName" label="所属产线" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'BUSY' ? 'danger' : 'success'">
                  {{ row.statusName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentTask.orderNo" label="当前订单" width="140" />
            <el-table-column prop="currentTask.workerName" label="操作员工" width="100" />
            <el-table-column prop="currentTask.progress" label="进度">
              <template #default="{ row }">
                <el-progress 
                  v-if="row.currentTask"
                  :percentage="row.currentTask.progress"
                  :status="row.currentTask.progress >= 100 ? 'success' : ''"
                />
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 产线流程图 -->
    <el-row class="process-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>生产流程图</span>
            </div>
          </template>
          <div class="process-flow">
            <div class="process-line chassis-line">
              <div class="line-title">底盘装配线</div>
              <div class="line-stations">
                <div 
                  v-for="station in chassisStations" 
                  :key="station.stationId"
                  class="flow-station"
                  :class="station.status.toLowerCase()"
                >
                  <div class="station-icon">
                    <el-icon size="24"><SetUp /></el-icon>
                  </div>
                  <div class="station-info">
                    <div class="name">{{ station.stationName }}</div>
                    <div class="time">{{ station.standardTime }}分钟</div>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="process-line interior-line">
              <div class="line-title">内饰装配线</div>
              <div class="line-stations">
                <div 
                  v-for="station in interiorStations" 
                  :key="station.stationId"
                  class="flow-station"
                  :class="station.status.toLowerCase()"
                >
                  <div class="station-icon">
                    <el-icon size="24"><FirstAidKit /></el-icon>
                  </div>
                  <div class="station-info">
                    <div class="name">{{ station.stationName }}</div>
                    <div class="time">{{ station.standardTime }}分钟</div>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="process-line final-line">
              <div class="line-title">最终装配/检测线</div>
              <div class="line-stations">
                <div 
                  v-for="station in finalStations" 
                  :key="station.stationId"
                  class="flow-station"
                  :class="station.status.toLowerCase()"
                >
                  <div class="station-icon">
                    <el-icon size="24"><Finished /></el-icon>
                  </div>
                  <div class="station-info">
                    <div class="name">{{ station.stationName }}</div>
                    <div class="time">{{ station.standardTime }}分钟</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getStationStatus } from '@/api/dashboard'

const viewMode = ref('grid')

const stationList = ref([])

const loadStations = async () => {
  try {
    const data = await getStationStatus()
    stationList.value = (data || []).map(s => ({
      ...s,
      currentTask: s.currentOrderNo ? {
        orderNo: s.currentOrderNo,
        workerName: s.currentWorkerName,
        startTime: s.currentStartTime || '',
        progress: s.progress || 0
      } : null
    }))
  } catch (error) {
    console.error('加载工位状态失败:', error)
  }
}

const chassisStations = computed(() => stationList.value.filter(s => s.lineName === '底盘装配线'))
const interiorStations = computed(() => stationList.value.filter(s => s.lineName === '内饰装配线'))
const finalStations = computed(() => stationList.value.filter(s => s.lineName === '最终装配线' || s.lineName === '检测线'))

onMounted(() => {
  loadStations()
})
</script>

<style scoped lang="scss">
.stations-page {
  :deep(.el-card__header) {
    padding: 14px 18px;
    border-bottom: 1px solid var(--line-soft);
    background: #fff;
  }

  :deep(.el-card__body) {
    padding: 16px;
  }

  .station-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 14px;
    
    .station-card {
      border: 1px solid #e8eaef;
      border-radius: 10px;
      background: #fafbfc;

      &.busy {
        border-color: #f1dbc7;
        background: #fff7e6;
      }
      
      &.idle {
        border-color: #d8eddc;
        background: #f2fff4;
      }
      
      .station-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        
        .station-code {
          font-size: 14px;
          color: #8f959e;
          font-family: 'Inter', 'Noto Sans SC', sans-serif;
        }
      }
      
      .station-body {
        .station-name {
          font-size: 17px;
          font-weight: 700;
          color: #243548;
          margin-bottom: 4px;
        }
        
        .station-line {
          font-size: 12px;
          color: #6b7990;
        }
        
        .task-info {
          margin-top: 12px;
          
          .task-detail {
            display: flex;
            justify-content: space-between;
            margin-bottom: 8px;
            font-size: 13px;
            
            .label {
              color: #708099;
            }
            
            .value {
              color: #425268;
            }
          }
          
          .task-progress {
            margin-top: 12px;
          }
        }
        
        .empty-state {
          text-align: center;
          padding: 20px;
          
          p {
            margin-top: 8px;
            color: #6b7990;
          }
        }
      }
    }
  }
  
  .process-row {
    margin-top: 16px;
    
    .process-flow {
      .process-line {
        margin-bottom: 18px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .line-title {
          font-size: 15px;
          font-weight: 700;
          color: #1f2329;
          margin-bottom: 10px;
          padding-left: 10px;
          border-left: 3px solid #3370ff;
        }
        
        .line-stations {
          display: flex;
          gap: 12px;
          
          .flow-station {
            flex: 1;
            display: flex;
            align-items: center;
            padding: 12px;
            border-radius: 10px;
            background-color: #fafbfc;
            border: 1px solid #e8eaef;
            
            &.busy {
              border-color: #f1dbc7;
              background-color: #fff7e6;
            }
            
            &.idle {
              border-color: #d8eddc;
              background-color: #f2fff4;
            }
            
            .station-icon {
              width: 48px;
              height: 48px;
              border-radius: 50%;
              background-color: #fff;
              display: flex;
              align-items: center;
              justify-content: center;
              margin-right: 12px;
            }
            
            .station-info {
              .name {
                font-size: 14px;
                font-weight: 700;
                color: #243548;
              }
              
              .time {
                font-size: 12px;
                color: #6b7990;
                margin-top: 4px;
              }
            }
          }
        }
      }
    }
  }

  @media (max-width: 1200px) {
    .station-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .process-row .process-flow .process-line .line-stations {
      flex-wrap: wrap;
    }
  }

  @media (max-width: 768px) {
    .station-grid {
      grid-template-columns: 1fr;
    }

    :deep(.el-table) {
      min-width: 860px;
    }
  }
}
</style>
