<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6">
        <div class="stat-card">
          <div class="stat-icon">
            <el-icon :size="28"><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalResources || 0 }}</div>
            <div class="stat-label">总资源数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card success">
          <div class="stat-icon">
            <el-icon :size="28"><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayReservations || 0 }}</div>
            <div class="stat-label">今日预约</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card warning">
          <div class="stat-icon">
            <el-icon :size="28"><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pendingReservations || 0 }}</div>
            <div class="stat-label">待审批</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card info">
          <div class="stat-icon">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 快捷操作 -->
    <el-row :gutter="20">
      <el-col :xs="24" :md="16">
        <el-card class="quick-actions-card">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <div class="action-item" @click="goToSchedule">
              <div class="action-icon primary">
                <el-icon :size="24"><Calendar /></el-icon>
              </div>
              <div class="action-info">
                <div class="action-title">查看预约表格</div>
                <div class="action-desc">查看资源预约日历视图</div>
              </div>
            </div>
            <div class="action-item" @click="goToMyReservations">
              <div class="action-icon success">
                <el-icon :size="24"><List /></el-icon>
              </div>
              <div class="action-info">
                <div class="action-title">我的预约</div>
                <div class="action-desc">查看和管理个人预约</div>
              </div>
            </div>
            <div class="action-item" @click="showNewReservation">
              <div class="action-icon warning">
                <el-icon :size="24"><Plus /></el-icon>
              </div>
              <div class="action-info">
                <div class="action-title">新建预约</div>
                <div class="action-desc">快速创建资源预约</div>
              </div>
            </div>
            <div class="action-item" @click="goToProfile">
              <div class="action-icon info">
                <el-icon :size="24"><User /></el-icon>
              </div>
              <div class="action-info">
                <div class="action-title">个人中心</div>
                <div class="action-desc">查看和修改个人信息</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :md="8">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>系统公告</span>
            </div>
          </template>
          <div class="announcements">
            <div class="announcement-item">
              <el-tag size="small" type="primary">通知</el-tag>
              <span>欢迎使用资源预约管理系统</span>
            </div>
            <div class="announcement-item">
              <el-tag size="small" type="success">更新</el-tag>
              <span>系统已支持半小时时段预约</span>
            </div>
            <div class="announcement-item">
              <el-tag size="small" type="warning">提醒</el-tag>
              <span>请提前预约，避免资源冲突</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 新建预约对话框 -->
    <el-dialog
      v-model="showReservationDialog"
      title="新建预约"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="reservationFormRef"
        :model="reservationForm"
        :rules="reservationRules"
        label-width="100px"
      >
        <el-form-item label="选择资源" prop="resourceId">
          <el-select v-model="reservationForm.resourceId" placeholder="请选择资源" style="width: 100%">
            <el-option
              v-for="resource in resources"
              :key="resource.id"
              :label="resource.name"
              :value="resource.id"
            >
              <span>{{ resource.name }}</span>
              <span style="color: #909399; font-size: 12px; margin-left: 8px">{{ resource.type }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="预约日期" prop="reserveDate">
          <el-date-picker
            v-model="reservationForm.reserveDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-time-select
            v-model="reservationForm.startTime"
            start="08:00"
            step="00:30"
            end="21:00"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-time-select
            v-model="reservationForm.endTime"
            :start="reservationForm.startTime || '08:00'"
            step="00:30"
            end="22:00"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="使用目的" prop="purpose">
          <el-input
            v-model="reservationForm.purpose"
            type="textarea"
            :rows="3"
            placeholder="请输入使用目的"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showReservationDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReservation">
          提交预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, Calendar, Clock, User, List, Plus } from '@element-plus/icons-vue'
import { getDashboardStats, createReservation } from '../api/reservation'
import { getAvailableResources } from '../api/resource'
import dayjs from 'dayjs'

const router = useRouter()

const stats = ref({})
const resources = ref([])
const showReservationDialog = ref(false)
const submitting = ref(false)
const reservationFormRef = ref(null)

const reservationForm = reactive({
  resourceId: null,
  reserveDate: null,
  startTime: '',
  endTime: '',
  purpose: ''
})

const reservationRules = {
  resourceId: [{ required: true, message: '请选择资源', trigger: 'change' }],
  reserveDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

onMounted(() => {
  fetchStats()
  fetchResources()
})

async function fetchStats() {
  try {
    const res = await getDashboardStats()
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

async function fetchResources() {
  try {
    const res = await getAvailableResources()
    if (res.code === 200) {
      resources.value = res.data
    }
  } catch (error) {
    console.error('获取资源列表失败:', error)
  }
}

function goToSchedule() {
  router.push('/schedule')
}

function goToMyReservations() {
  router.push('/my-reservations')
}

function goToProfile() {
  router.push('/profile')
}

function showNewReservation() {
  Object.assign(reservationForm, {
    resourceId: null,
    reserveDate: null,
    startTime: '',
    endTime: '',
    purpose: ''
  })
  showReservationDialog.value = true
}

function disabledDate(date) {
  return date < dayjs().startOf('day').toDate()
}

async function submitReservation() {
  if (!reservationFormRef.value) return
  
  await reservationFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    if (reservationForm.startTime >= reservationForm.endTime) {
      ElMessage.error('结束时间必须大于开始时间')
      return
    }
    
    submitting.value = true
    try {
      const res = await createReservation({
        resourceId: reservationForm.resourceId,
        reserveDate: dayjs(reservationForm.reserveDate).format('YYYY-MM-DD'),
        startTime: reservationForm.startTime + ':00',
        endTime: reservationForm.endTime + ':00',
        purpose: reservationForm.purpose
      })
      
      if (res.code === 200) {
        ElMessage.success('预约创建成功，等待审批')
        showReservationDialog.value = false
        fetchStats()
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
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  color: white;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-card.success {
  background: linear-gradient(135deg, #67C23A 0%, #85CE61 100%);
  box-shadow: 0 10px 30px rgba(103, 194, 58, 0.3);
}

.stat-card.warning {
  background: linear-gradient(135deg, #E6A23C 0%, #EBB563 100%);
  box-shadow: 0 10px 30px rgba(230, 162, 60, 0.3);
}

.stat-card.info {
  background: linear-gradient(135deg, #909399 0%, #A6A9AD 100%);
  box-shadow: 0 10px 30px rgba(144, 147, 153, 0.3);
}

.stat-icon {
  width: 56px;
  height: 56px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.quick-actions-card,
.info-card {
  height: 100%;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: var(--bg-base);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-item:hover {
  background: var(--bg-light);
  transform: translateX(4px);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.action-icon.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.action-icon.success {
  background: linear-gradient(135deg, #67C23A 0%, #85CE61 100%);
}

.action-icon.warning {
  background: linear-gradient(135deg, #E6A23C 0%, #EBB563 100%);
}

.action-icon.info {
  background: linear-gradient(135deg, #909399 0%, #A6A9AD 100%);
}

.action-title {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.action-desc {
  font-size: 12px;
  color: var(--text-secondary);
}

.announcements {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.announcement-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: var(--bg-base);
  border-radius: 8px;
  font-size: 13px;
  color: var(--text-regular);
}

@media (max-width: 768px) {
  .quick-actions {
    grid-template-columns: 1fr;
  }
}
</style>
