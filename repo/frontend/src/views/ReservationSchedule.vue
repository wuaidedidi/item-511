<template>
  <div class="schedule-container">
    <div class="page-header">
      <h1 class="page-title">预约表格</h1>
      <div class="header-actions">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          :clearable="false"
          @change="fetchSchedule"
        />
        <el-button type="primary" @click="goToday">今天</el-button>
      </div>
    </div>
    
    <el-card class="schedule-card" v-loading="loading">
      <div class="schedule-legend">
        <span class="legend-item">
          <span class="legend-dot available"></span>可预约
        </span>
        <span class="legend-item">
          <span class="legend-dot pending"></span>待审批
        </span>
        <span class="legend-item">
          <span class="legend-dot approved"></span>已预约
        </span>
        <span class="scroll-hint">
          <el-icon><Right /></el-icon>左右滚动查看全部时段
        </span>
      </div>
      
      <div class="schedule-wrapper">
        <table class="schedule-table">
          <thead>
            <tr>
              <th class="resource-header">资源</th>
              <th 
                v-for="slot in timeSlots" 
                :key="slot"
                class="time-header"
              >
                {{ slot }}
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="resource in resources" :key="resource.id">
              <td class="resource-cell">
                <div class="resource-info">
                  <span class="resource-name">{{ resource.name }}</span>
                  <span class="resource-type">{{ resource.type }}</span>
                </div>
              </td>
              <template v-for="(slot, index) in timeSlots" :key="slot">
                <td
                  v-if="!isSlotSkipped(resource.id, index)"
                  :colspan="getColspan(resource.id, index)"
                  :class="getCellClass(resource.id, index)"
                  @click="handleCellClick(resource, index)"
                >
                  <div v-if="getReservationInfo(resource.id, index)" class="reservation-info">
                    <span class="reservation-time">
                      {{ getReservationInfo(resource.id, index).startTime.slice(0, 5) }} - 
                      {{ getReservationInfo(resource.id, index).endTime.slice(0, 5) }}
                    </span>
                    <span class="reservation-user">
                      {{ getReservationInfo(resource.id, index).userRealName || getReservationInfo(resource.id, index).username }}
                    </span>
                    <span class="reservation-purpose" v-if="getReservationInfo(resource.id, index).purpose">
                      {{ getReservationInfo(resource.id, index).purpose }}
                    </span>
                  </div>
                </td>
              </template>
            </tr>
          </tbody>
        </table>
      </div>
      
      <div v-if="resources.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无可用资源" />
      </div>
    </el-card>
    
    <!-- 新建预约对话框 -->
    <el-dialog
      v-model="showDialog"
      title="新建预约"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="资源">
          <el-input :value="selectedResource?.name" disabled />
        </el-form-item>
        
        <el-form-item label="预约日期">
          <el-input :value="formatDate(selectedDate)" disabled />
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-time-select
            v-model="form.startTime"
            start="08:00"
            step="00:30"
            end="21:00"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-time-select
            v-model="form.endTime"
            :start="form.startTime || '08:00'"
            step="00:30"
            end="22:00"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="使用目的" prop="purpose">
          <el-input
            v-model="form.purpose"
            type="textarea"
            :rows="3"
            placeholder="请输入使用目的"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReservation">
          提交预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Right } from '@element-plus/icons-vue'
import { getSchedule, createReservation } from '../api/reservation'
import dayjs from 'dayjs'

const loading = ref(false)
const submitting = ref(false)
const selectedDate = ref(new Date())
const resources = ref([])
const reservations = ref([])
const showDialog = ref(false)
const selectedResource = ref(null)
const formRef = ref(null)

const form = reactive({
  startTime: '',
  endTime: '',
  purpose: ''
})

const rules = {
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

// 生成时段列表 (08:00 - 22:00, 每半小时一个)
const timeSlots = computed(() => {
  const slots = []
  for (let hour = 8; hour < 22; hour++) {
    slots.push(`${String(hour).padStart(2, '0')}:00`)
    slots.push(`${String(hour).padStart(2, '0')}:30`)
  }
  return slots
})

// 预约映射表，用于快速查找
const reservationMap = computed(() => {
  const map = {}
  reservations.value.forEach(r => {
    if (!map[r.resourceId]) {
      map[r.resourceId] = []
    }
    map[r.resourceId].push(r)
  })
  return map
})

onMounted(() => {
  fetchSchedule()
})

async function fetchSchedule() {
  loading.value = true
  try {
    const date = dayjs(selectedDate.value).format('YYYY-MM-DD')
    const res = await getSchedule(date)
    if (res.code === 200) {
      resources.value = res.data.resources || []
      reservations.value = res.data.reservations || []
    }
  } catch (error) {
    console.error('获取预约表格失败:', error)
  } finally {
    loading.value = false
  }
}

function goToday() {
  selectedDate.value = new Date()
  fetchSchedule()
}

function formatDate(date) {
  return dayjs(date).format('YYYY-MM-DD')
}

// 获取某资源某时段的预约信息
function getReservationForSlot(resourceId, slotIndex) {
  const slot = timeSlots.value[slotIndex]
  const slotTime = slot + ':00'
  const resourceReservations = reservationMap.value[resourceId] || []
  
  return resourceReservations.find(r => {
    return r.startTime <= slotTime && r.endTime > slotTime
  })
}

// 判断某时段是否被预约占用（但不是起始点）
function isSlotSkipped(resourceId, slotIndex) {
  const reservation = getReservationForSlot(resourceId, slotIndex)
  if (!reservation) return false
  
  const slot = timeSlots.value[slotIndex]
  const slotTime = slot + ':00'
  
  // 如果不是起始时段，则跳过渲染（因为会被合并）
  return reservation.startTime !== slotTime
}

// 获取合并的列数
function getColspan(resourceId, slotIndex) {
  const reservation = getReservationForSlot(resourceId, slotIndex)
  if (!reservation) return 1
  
  const startSlot = timeSlots.value[slotIndex]
  const startTime = startSlot + ':00'
  
  // 只有在起始时段才计算colspan
  if (reservation.startTime !== startTime) return 1
  
  // 计算跨越的时段数
  let colspan = 0
  for (let i = slotIndex; i < timeSlots.value.length; i++) {
    const checkTime = timeSlots.value[i] + ':00'
    if (reservation.endTime > checkTime) {
      colspan++
    } else {
      break
    }
  }
  
  return Math.max(colspan, 1)
}

// 获取单元格样式类
function getCellClass(resourceId, slotIndex) {
  const reservation = getReservationForSlot(resourceId, slotIndex)
  if (!reservation) return 'cell-available'
  
  if (reservation.status === 'PENDING') return 'cell-pending'
  if (reservation.status === 'APPROVED') return 'cell-approved'
  
  return 'cell-available'
}

// 获取预约信息（仅在起始时段显示）
function getReservationInfo(resourceId, slotIndex) {
  const reservation = getReservationForSlot(resourceId, slotIndex)
  if (!reservation) return null
  
  const slot = timeSlots.value[slotIndex]
  const slotTime = slot + ':00'
  
  // 只在起始时段显示信息
  if (reservation.startTime === slotTime) {
    return reservation
  }
  
  return null
}

function handleCellClick(resource, slotIndex) {
  const reservation = getReservationForSlot(resource.id, slotIndex)
  if (reservation) {
    ElMessage.info(`该时段已被 ${reservation.userRealName || reservation.username} 预约`)
    return
  }
  
  selectedResource.value = resource
  form.startTime = timeSlots.value[slotIndex]
  form.endTime = ''
  form.purpose = ''
  showDialog.value = true
}

async function submitReservation() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    if (form.startTime >= form.endTime) {
      ElMessage.error('结束时间必须大于开始时间')
      return
    }
    
    submitting.value = true
    try {
      const res = await createReservation({
        resourceId: selectedResource.value.id,
        reserveDate: dayjs(selectedDate.value).format('YYYY-MM-DD'),
        startTime: form.startTime + ':00',
        endTime: form.endTime + ':00',
        purpose: form.purpose
      })
      
      if (res.code === 200) {
        ElMessage.success('预约创建成功，等待审批')
        showDialog.value = false
        fetchSchedule()
      } else {
        ElMessage.error(res.message || '预约创建失败')
      }
    } catch (error) {
      console.error('创建预约失败:', error)
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped>
.schedule-container {
  max-width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.schedule-card {
  overflow: hidden;
}

.schedule-legend {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: var(--bg-base);
  border-radius: 8px;
  flex-wrap: wrap;
  align-items: center;
}

.scroll-hint {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-secondary);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-regular);
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-dot.available {
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
}

.legend-dot.pending {
  background: #fdf6ec;
  border: 1px solid #e6a23c;
}

.legend-dot.approved {
  background: #f0f9eb;
  border: 1px solid #67c23a;
}

.schedule-wrapper {
  overflow-x: auto;
  overflow-y: visible;
  position: relative;
  padding-bottom: 8px;
}

.schedule-wrapper::-webkit-scrollbar {
  height: 10px;
}

.schedule-wrapper::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 5px;
}

.schedule-wrapper::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 5px;
}

.schedule-wrapper::-webkit-scrollbar-thumb:hover {
  background: #909399;
}

.schedule-table {
  width: max-content;
  min-width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.schedule-table th,
.schedule-table td {
  border: 1px solid var(--border-lighter);
  padding: 0;
  text-align: center;
  vertical-align: middle;
}

.resource-header {
  width: 150px;
  background: var(--bg-base);
  font-weight: 600;
  padding: 12px 8px;
  position: sticky;
  left: 0;
  z-index: 10;
}

.time-header {
  min-width: 55px;
  width: 55px;
  background: var(--bg-base);
  font-size: 11px;
  font-weight: 500;
  padding: 8px 2px;
  color: var(--text-regular);
  white-space: nowrap;
}

.resource-cell {
  background: white;
  padding: 12px 8px;
  position: sticky;
  left: 0;
  z-index: 5;
  border-right: 2px solid var(--border-light);
}

.resource-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.resource-name {
  font-weight: 600;
  font-size: 13px;
  color: var(--text-primary);
}

.resource-type {
  font-size: 11px;
  color: var(--text-secondary);
}

.cell-available {
  background: #fafafa;
  cursor: pointer;
  transition: background 0.2s;
  height: 60px;
}

.cell-available:hover {
  background: #e6f7ff;
}

.cell-pending {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
  border: 1px solid #e6a23c !important;
  cursor: default;
}

.cell-approved {
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
  border: 1px solid #67c23a !important;
  cursor: default;
}

.reservation-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 4px 8px;
  text-align: left;
  height: 100%;
  justify-content: center;
}

.reservation-time {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-primary);
}

.reservation-user {
  font-size: 12px;
  color: var(--text-regular);
}

.reservation-purpose {
  font-size: 11px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-state {
  padding: 40px 0;
}
</style>
