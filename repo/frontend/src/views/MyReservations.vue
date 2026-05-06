<template>
  <div class="my-reservations">
    <div class="page-header">
      <h1 class="page-title">我的预约</h1>
      <el-button type="primary" :icon="Plus" @click="showNewDialog">新建预约</el-button>
    </div>
    
    <el-card v-loading="loading">
      <el-table :data="reservations" stripe>
        <el-table-column label="资源" prop="resourceName" min-width="120">
          <template #default="{ row }">
            <div class="resource-info">
              <span class="resource-name">{{ row.resourceName }}</span>
              <span class="resource-type">{{ row.resourceType }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="预约日期" prop="reserveDate" width="120" />
        <el-table-column label="时间段" width="140">
          <template #default="{ row }">
            {{ row.startTime?.slice(0, 5) }} - {{ row.endTime?.slice(0, 5) }}
          </template>
        </el-table-column>
        <el-table-column label="使用目的" prop="purpose" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              size="small"
              text
              @click="handleCancel(row)"
            >
              取消预约
            </el-button>
            <span v-else class="no-action">-</span>
          </template>
        </el-table-column>
      </el-table>
      
      <div v-if="reservations.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无预约记录" />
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
        <el-form-item label="选择资源" prop="resourceId">
          <el-select v-model="form.resourceId" placeholder="请选择资源" style="width: 100%">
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
            v-model="form.reserveDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyReservations, createReservation, cancelReservation } from '../api/reservation'
import { getAvailableResources } from '../api/resource'
import dayjs from 'dayjs'

const loading = ref(false)
const submitting = ref(false)
const reservations = ref([])
const resources = ref([])
const showDialog = ref(false)
const formRef = ref(null)

const form = reactive({
  resourceId: null,
  reserveDate: null,
  startTime: '',
  endTime: '',
  purpose: ''
})

const rules = {
  resourceId: [{ required: true, message: '请选择资源', trigger: 'change' }],
  reserveDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

onMounted(() => {
  fetchReservations()
  fetchResources()
})

async function fetchReservations() {
  loading.value = true
  try {
    const res = await getMyReservations()
    if (res.code === 200) {
      reservations.value = res.data || []
    }
  } catch (error) {
    console.error('获取预约失败:', error)
  } finally {
    loading.value = false
  }
}

async function fetchResources() {
  try {
    const res = await getAvailableResources()
    if (res.code === 200) {
      resources.value = res.data
    }
  } catch (error) {
    console.error('获取资源失败:', error)
  }
}

function getStatusType(status) {
  const map = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info'
  }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = {
    PENDING: '待审批',
    APPROVED: '已通过',
    REJECTED: '已拒绝',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

function showNewDialog() {
  Object.assign(form, {
    resourceId: null,
    reserveDate: null,
    startTime: '',
    endTime: '',
    purpose: ''
  })
  showDialog.value = true
}

function disabledDate(date) {
  return date < dayjs().startOf('day').toDate()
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
        resourceId: form.resourceId,
        reserveDate: dayjs(form.reserveDate).format('YYYY-MM-DD'),
        startTime: form.startTime + ':00',
        endTime: form.endTime + ':00',
        purpose: form.purpose
      })
      
      if (res.code === 200) {
        ElMessage.success('预约创建成功，等待审批')
        showDialog.value = false
        fetchReservations()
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

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定要取消这个预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await cancelReservation(row.id)
    if (res.code === 200) {
      ElMessage.success('预约已取消')
      fetchReservations()
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预约失败:', error)
    }
  }
}
</script>

<style scoped>
.my-reservations {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
}

.resource-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.resource-name {
  font-weight: 500;
}

.resource-type {
  font-size: 12px;
  color: var(--text-secondary);
}

.no-action {
  color: var(--text-placeholder);
}

.empty-state {
  padding: 40px 0;
}
</style>
