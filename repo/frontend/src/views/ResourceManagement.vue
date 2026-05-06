<template>
  <div class="resource-management">
    <div class="page-header">
      <h1 class="page-title">资源管理</h1>
      <el-button type="primary" :icon="Plus" @click="showAddDialog">添加资源</el-button>
    </div>
    
    <el-card class="search-card">
      <div class="search-bar">
        <el-input
          v-model="searchParams.keyword"
          placeholder="搜索资源名称/位置"
          :prefix-icon="Search"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="searchParams.type" placeholder="资源类型" clearable style="width: 150px">
          <el-option v-for="t in resourceTypes" :key="t" :label="t" :value="t" />
        </el-select>
        <el-select v-model="searchParams.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="可用" :value="1" />
          <el-option label="不可用" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </el-card>
    
    <el-card v-loading="loading">
      <el-table :data="resources" stripe>
        <el-table-column label="资源名称" prop="name" min-width="120" />
        <el-table-column label="类型" prop="type" width="100" />
        <el-table-column label="位置" prop="location" min-width="150" show-overflow-tooltip />
        <el-table-column label="描述" prop="description" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              @change="(val) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" text @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" text @click="handleDelete(row)">删除</el-button>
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
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="showDialog"
      :title="isEdit ? '编辑资源' : '添加资源'"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入资源名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择或输入类型" filterable allow-create style="width: 100%">
            <el-option v-for="t in resourceTypes" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import {
  getResources,
  getResourceTypes,
  createResource,
  updateResource,
  updateResourceStatus,
  deleteResource
} from '../api/resource'

const loading = ref(false)
const submitting = ref(false)
const resources = ref([])
const resourceTypes = ref([])
const total = ref(0)
const showDialog = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editingId = ref(null)

const searchParams = reactive({
  keyword: '',
  type: '',
  status: null,
  page: 1,
  size: 10
})

const form = reactive({
  name: '',
  type: '',
  location: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入资源名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择资源类型', trigger: 'change' }]
}

onMounted(() => {
  fetchResources()
  fetchTypes()
})

async function fetchResources() {
  loading.value = true
  try {
    const res = await getResources(searchParams)
    if (res.code === 200) {
      resources.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取资源失败:', error)
  } finally {
    loading.value = false
  }
}

async function fetchTypes() {
  try {
    const res = await getResourceTypes()
    if (res.code === 200) {
      resourceTypes.value = res.data || []
    }
  } catch (error) {
    console.error('获取类型失败:', error)
  }
}

function handleSearch() {
  searchParams.page = 1
  fetchResources()
}

function resetSearch() {
  Object.assign(searchParams, {
    keyword: '',
    type: '',
    status: null,
    page: 1
  })
  fetchResources()
}

function handlePageChange(page) {
  searchParams.page = page
  fetchResources()
}

function showAddDialog() {
  isEdit.value = false
  editingId.value = null
  Object.assign(form, { name: '', type: '', location: '', description: '' })
  showDialog.value = true
}

function handleEdit(row) {
  isEdit.value = true
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    type: row.type,
    location: row.location,
    description: row.description
  })
  showDialog.value = true
}

async function submitForm() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      const res = isEdit.value
        ? await updateResource(editingId.value, form)
        : await createResource(form)
      
      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '资源更新成功' : '资源创建成功')
        showDialog.value = false
        fetchResources()
        fetchTypes()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      console.error('保存资源失败:', error)
    } finally {
      submitting.value = false
    }
  })
}

async function handleStatusChange(row, val) {
  try {
    const res = await updateResourceStatus(row.id, val ? 1 : 0)
    if (res.code === 200) {
      ElMessage.success('状态更新成功')
      row.status = val ? 1 : 0
    } else {
      ElMessage.error(res.message || '更新失败')
    }
  } catch (error) {
    console.error('更新状态失败:', error)
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除这个资源吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteResource(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchResources()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除资源失败:', error)
    }
  }
}
</script>

<style scoped>
.resource-management {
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

.search-card {
  margin-bottom: 20px;
}

.search-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
