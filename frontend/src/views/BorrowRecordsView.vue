<template>
  <div class="records-container">
    <div class="page-header">
      <h3>借阅记录</h3>
    </div>
    
    <div class="search-bar">
      <el-input
        v-model="searchQuery"
        placeholder="搜索借阅记录..."
        style="width: 300px; margin-right: 10px;"
      >
        <template #append>
          <el-button @click="handleSearch"><el-icon><search /></el-icon></el-button>
        </template>
      </el-input>
      <el-select v-model="statusFilter" placeholder="筛选状态" style="margin-right: 10px;">
        <el-option label="全部" value="" />
        <el-option label="借阅中" value="BORROWED" />
        <el-option label="已归还" value="RETURNED" />
        <el-option label="已逾期" value="OVERDUE" />
      </el-select>
      <el-button @click="resetSearch">重置</el-button>
    </div>
    
    <el-table :data="filteredRecords" style="width: 100%" stripe>
      <el-table-column prop="id" label="记录ID" width="80" />
      <el-table-column prop="user_id" label="用户ID" width="80" />
      <el-table-column prop="book_id" label="图书ID" width="80" />
      <el-table-column prop="borrow_date" label="借阅日期" width="120" />
      <el-table-column prop="due_date" label="应还日期" width="120" />
      <el-table-column prop="return_date" label="实际归还日期" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag
            :type="scope.row.status === 'BORROWED' ? 'primary' : scope.row.status === 'RETURNED' ? 'success' : 'danger'"
          >
            {{ scope.row.status === 'BORROWED' ? '借阅中' : scope.row.status === 'RETURNED' ? '已归还' : '已逾期' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="created_at" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 'BORROWED'"
            type="primary"
            size="small"
            @click="handleReturn(scope.row.id!)"
            style="margin-right: 10px;"
          >
            还书
          </el-button>
          <el-button
            v-if="scope.row.status === 'BORROWED'"
            type="warning"
            size="small"
            @click="handleRenew(scope.row.id!)"
          >
            续借
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { borrowApi } from '../api/borrow'

interface BorrowRecord {
  id?: number
  user_id: number
  book_id: number
  borrow_date: string
  due_date: string
  return_date?: string
  status: 'BORROWED' | 'RETURNED' | 'OVERDUE'
  created_at?: string
}

const records = ref<BorrowRecord[]>([])
const searchQuery = ref('')
const statusFilter = ref('')

// 过滤后的借阅记录
const filteredRecords = computed(() => {
  return records.value.filter(record => {
    const matchesSearch = !searchQuery.value || 
      record.id?.toString().includes(searchQuery.value) ||
      record.user_id.toString().includes(searchQuery.value) ||
      record.book_id.toString().includes(searchQuery.value)
    const matchesStatus = !statusFilter.value || record.status === statusFilter.value
    return matchesSearch && matchesStatus
  })
})

// 获取所有借阅记录
const getAllRecords = async () => {
  try {
    const response = await borrowApi.getAllBorrowRecords()
    records.value = response
  } catch (error) {
    ElMessage.error('获取借阅记录失败')
  }
}

// 搜索借阅记录
const handleSearch = () => {
  // 这里可以实现更复杂的搜索逻辑，目前先根据ID搜索
  getAllRecords()
}

// 重置搜索
const resetSearch = () => {
  searchQuery.value = ''
  statusFilter.value = ''
  getAllRecords()
}

// 还书操作
const handleReturn = async (id: number) => {
  try {
    await borrowApi.returnBook(id)
    ElMessage.success('还书成功')
    getAllRecords()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '还书失败')
  }
}

// 续借操作
const handleRenew = async (id: number) => {
  try {
    await borrowApi.renewBook(id)
    ElMessage.success('续借成功')
    getAllRecords()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '续借失败')
  }
}

// 页面加载时获取借阅记录
onMounted(() => {
  getAllRecords()
})
</script>

<style scoped>
.records-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-header {
  margin-bottom: 20px;
}

.page-header h3 {
  margin: 0;
  color: #303133;
}

.search-bar {
  margin-bottom: 20px;
}
</style>
