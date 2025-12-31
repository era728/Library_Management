<template>
  <div class="statistics-container">
    <div class="page-header">
      <h3>统计报表</h3>
    </div>
    
    <el-row :gutter="20">
      <!-- 借阅排行榜 -->
      <el-col :span="12">
        <div class="stats-card">
          <h4>借阅排行榜</h4>
          <el-tabs v-model="activeTab" type="border-card">
            <el-tab-pane label="按图书" name="books">
              <el-table :data="bookRanking" style="width: 100%" stripe>
                <el-table-column prop="rank" label="排名" width="60" />
                <el-table-column prop="bookId" label="图书ID" width="80" />
                <el-table-column prop="title" label="书名" min-width="200" />
                <el-table-column prop="borrowCount" label="借阅次数" width="100" />
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="按用户" name="users">
              <el-table :data="userRanking" style="width: 100%" stripe>
                <el-table-column prop="rank" label="排名" width="60" />
                <el-table-column prop="userId" label="用户ID" width="80" />
                <el-table-column prop="username" label="用户名" width="120" />
                <el-table-column prop="borrowCount" label="借阅次数" width="100" />
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
      
      <!-- 借阅趋势 -->
      <el-col :span="12">
        <div class="trend-card">
          <h4>借阅趋势</h4>
          <el-select v-model="timeRange" placeholder="选择时间范围" style="margin-bottom: 20px;">
            <el-option label="近7天" value="7" />
            <el-option label="近30天" value="30" />
            <el-option label="近90天" value="90" />
            <el-option label="近180天" value="180" />
            <el-option label="近365天" value="365" />
          </el-select>
          <div class="chart-container">
            <!-- 这里可以集成ECharts等图表库 -->
            <div class="placeholder-chart">
              <el-empty description="图表展示区域" />
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 状态分布 -->
    <div class="status-card" style="margin-top: 20px;">
      <h4>借阅状态分布</h4>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="status-item">
            <div class="status-value">{{ statusStats.borrowed }}</div>
            <div class="status-label">借阅中</div>
            <div class="status-percentage">{{ statusStats.total > 0 ? Math.round((statusStats.borrowed / statusStats.total) * 100) : 0 }}%</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="status-item">
            <div class="status-value">{{ statusStats.returned }}</div>
            <div class="status-label">已归还</div>
            <div class="status-percentage">{{ statusStats.total > 0 ? Math.round((statusStats.returned / statusStats.total) * 100) : 0 }}%</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="status-item">
            <div class="status-value">{{ statusStats.overdue }}</div>
            <div class="status-label">已逾期</div>
            <div class="status-percentage">{{ statusStats.total > 0 ? Math.round((statusStats.overdue / statusStats.total) * 100) : 0 }}%</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="status-item total">
            <div class="status-value">{{ statusStats.total }}</div>
            <div class="status-label">总计</div>
            <div class="status-percentage">100%</div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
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

const activeTab = ref('books')
const timeRange = ref('30')

// 图书借阅排行榜
const bookRanking = ref([
  { rank: 1, bookId: 1, title: 'Python编程：从入门到实践', borrowCount: 50 },
  { rank: 2, bookId: 2, title: '深入理解Java虚拟机', borrowCount: 45 },
  { rank: 3, bookId: 3, title: '算法导论', borrowCount: 40 },
  { rank: 4, bookId: 4, title: 'JavaScript高级程序设计', borrowCount: 35 },
  { rank: 5, bookId: 5, title: '设计模式：可复用面向对象软件的基础', borrowCount: 30 }
])

// 用户借阅排行榜
const userRanking = ref([
  { rank: 1, userId: 1, username: 'admin', borrowCount: 20 },
  { rank: 2, userId: 2, username: 'user1', borrowCount: 15 },
  { rank: 3, userId: 3, username: 'user2', borrowCount: 12 },
  { rank: 4, userId: 4, username: 'user3', borrowCount: 10 },
  { rank: 5, userId: 5, username: 'user4', borrowCount: 8 }
])

// 状态分布统计
const statusStats = ref({
  borrowed: 0,
  returned: 0,
  overdue: 0,
  total: 0
})

// 获取借阅状态统计
const getStatusStats = async () => {
  try {
    const records = await borrowApi.getAllBorrowRecords()
    const borrowed = records.filter((record: BorrowRecord) => record.status === 'BORROWED').length
    const returned = records.filter((record: BorrowRecord) => record.status === 'RETURNED').length
    const overdue = records.filter((record: BorrowRecord) => record.status === 'OVERDUE').length
    const total = records.length
    
    statusStats.value = {
      borrowed,
      returned,
      overdue,
      total
    }
  } catch (error) {
    console.error('获取借阅状态统计失败')
  }
}

// 页面加载时获取数据
onMounted(() => {
  getStatusStats()
})
</script>

<style scoped>
.statistics-container {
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

.stats-card,
.trend-card,
.status-card {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.stats-card h4,
.trend-card h4,
.status-card h4 {
  margin: 0 0 20px 0;
  color: #303133;
  font-size: 16px;
}

.chart-container {
  height: 300px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
  display: flex;
  justify-content: center;
  align-items: center;
}

.placeholder-chart {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.status-item {
  text-align: center;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
  position: relative;
  overflow: hidden;
}

.status-item.total {
  background-color: #409eff;
  color: #fff;
}

.status-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 5px;
  color: #409eff;
}

.status-item.total .status-value {
  color: #fff;
}

.status-label {
  font-size: 14px;
  margin-bottom: 5px;
  color: #606266;
}

.status-item.total .status-label {
  color: #fff;
}

.status-percentage {
  font-size: 12px;
  color: #909399;
}

.status-item.total .status-percentage {
  color: rgba(255, 255, 255, 0.8);
}
</style>
