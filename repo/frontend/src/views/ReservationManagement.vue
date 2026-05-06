<template>
  <div class="reservation-management">
    <div class="page-header">
      <h1 class="page-title">预约管理</h1>
    </div>
    
    <el-card class="search-card">
      <div class="search-bar">
        <el-select v-model="searchParams.resourceId" placeholder="选择资源" clearable style="width: 180px">
          <el-option
            v-for="r in resources"
            :key="r.id"
            :label="r.name"
            :value="r.id"
          />
        </el-select>
        <el-select v-model="searchParams.status" placeholder="预约状态" clearable style="width: 120px">
          <el-option label="待审批" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="-"
          start-placeholder="开始"
          end-placeholder="结束"
          style="width: 220px"
          :shortcuts="dateShortcuts"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </el-card>
    
    <el-card v-loading="loading">
      <el-table :data="reservations" stripe>
        <el-table-column label="预约人" min-width="100">
          <template #default="{ row }">
            {{ row.userRealName || row.username }}
          </template>
        </el-table-column>
        <el-table-column label="资源" prop="resourceName" min-width="120">
          <template #default="{ row }">
            <div>
              <span>{{ row.resourceName }}</span>
              <span style="color: #909399; font-size: 12px; margin-left: 4px">({{ row.resourceType }})</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="预约日期" prop="reserveDate" width="110" />
        <el-table-column label="时间段" width="130">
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <template v-if="row.status === 'PENDING'">
                <el-button type="success" size="small" @click="handleApprove(row)">通过</el-button>
                <el-button type="warning" size="small" @click="handleReject(row)">拒绝</el-button>
              </template>
              <el-button type="danger" size="small" plain @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-if="total > 0"
        :current-page="searchParams.page"
        :page-size="searchParams.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservations, updateReservationStatus, deleteReservation } from '../api/reservation'
import { getAvailableResources } from '../api/resource'
import dayjs from 'dayjs'

const loading = ref(false)
const reservations = ref([])
const resources = ref([])
const total = ref(0)
const dateRange = ref(null)

const searchParams = reactive({
  resourceId: null,
  status: '',
  startDate: null,
  endDate: null,
  page: 1,
  size: 10
})

const dateShortcuts = [
  {
    text: '今天',
    value: () => {
      const today = new Date()
      return [today, today]
    }
  },
  {
    text: '最近7天',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    }
  },
  {
    text: '最近30天',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    }
  }
]

onMounted(() => {
  fetchReservations()
  fetchResources()
})

async function fetchReservations() {
  loading.value = true
  try {
    const params = { ...searchParams }
    if (dateRange.value) {
      params.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
    }
    
    const res = await getReservations(params)
    if (res.code === 200) {
      reservations.value = res.data.list || []
      total.value = res.data.total || 0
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

function handleSearch() {
  searchParams.page = 1
  fetchReservations()
}

function resetSearch() {
  Object.assign(searchParams, {
    resourceId: null,
    status: '',
    startDate: null,
    endDate: null,
    page: 1
  })
  dateRange.value = null
  fetchReservations()
}

function handlePageChange(page) {
  searchParams.page = page
  fetchReservations()
}

async function handleApprove(row) {
  try {
    await ElMessageBox.confirm('确定要通过这个预约申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const res = await updateReservationStatus(row.id, 'APPROVED')
    if (res.code === 200) {
      ElMessage.success('预约已通过')
      fetchReservations()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审批失败:', error)
    }
  }
}

async function handleReject(row) {
  try {
    await ElMessageBox.confirm('确定要拒绝这个预约申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await updateReservationStatus(row.id, 'REJECTED')
    if (res.code === 200) {
      ElMessage.success('预约已拒绝')
      fetchReservations()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审批失败:', error)
    }
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除这个预约记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteReservation(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchReservations()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}
</script>

<style scoped>
.reservation-management {
  max-width: 1400px;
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

.search-card {
  margin-bottom: 20px;
}

.search-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.action-buttons {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
  justify-content: flex-start;
}

.action-buttons .el-button {
  padding: 5px 12px;
  margin: 0;
}
</style>
