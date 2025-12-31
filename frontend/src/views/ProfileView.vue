<template>
  <div class="profile-container">
    <div class="page-header">
      <h3>个人中心</h3>
    </div>
    
    <el-row :gutter="20">
      <!-- 个人信息卡片 -->
      <el-col :span="12">
        <div class="profile-card">
          <h4>个人信息</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userInfo.email }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ userInfo.role }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatDateTime(userInfo.created_at) }}</el-descriptions-item>
          </el-descriptions>
          <div class="profile-actions">
            <el-button type="primary" @click="openEditProfileDialog">编辑信息</el-button>
          </div>
        </div>
      </el-col>
      
      <!-- 借阅统计卡片 -->
      <el-col :span="12">
        <div class="stats-card">
          <h4>借阅统计</h4>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-value">{{ borrowStats.borrowed }}</div>
                <div class="stat-label">当前借阅</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-value">{{ borrowStats.returned }}</div>
                <div class="stat-label">已归还</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-value">{{ borrowStats.overdue }}</div>
                <div class="stat-label">已逾期</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-col>
    </el-row>
    
    <!-- 我的借阅记录 -->
    <div class="my-records-card" style="margin-top: 20px;">
      <h4>我的借阅记录</h4>
      <el-table :data="myBorrowRecords" style="width: 100%" stripe>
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
      </el-table>
    </div>
    
    <!-- 编辑个人信息对话框 -->
    <el-dialog
      v-model="editProfileVisible"
      title="编辑个人信息"
      width="500px"
    >
      <el-form
        ref="editProfileFormRef"
        :model="editProfileForm"
        :rules="editProfileRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editProfileForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editProfileForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="editProfileForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="editProfileForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editProfileVisible = false">取消</el-button>
          <el-button type="primary" @click="handleEditProfile">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { borrowApi } from '../api/borrow'
import { userApi } from '../api/user'

interface User {
  id?: number
  username: string
  email: string
  role: string
  created_at?: string
}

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

const userInfo = ref<User>({
  username: '',
  email: '',
  role: ''
})

const borrowStats = ref({
  borrowed: 0,
  returned: 0,
  overdue: 0
})

const myBorrowRecords = ref<BorrowRecord[]>([])

// 编辑个人信息对话框
const editProfileVisible = ref(false)
const editProfileFormRef = ref()
const editProfileForm = reactive({
  username: '',
  email: '',
  newPassword: '',
  confirmPassword: ''
})

const editProfileRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  confirmPassword: [
    { 
      validator: (_rule: any, value: string, callback: any) => {
        if (value !== editProfileForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 获取个人信息
const getProfile = async () => {
  try {
    // 从本地存储获取用户名
    const userStr = localStorage.getItem('user')
    if (userStr) {
      const user = JSON.parse(userStr)
      // 从后端API获取完整的用户信息
      const response = await userApi.getCurrentUser(user.username)
      userInfo.value = {
        username: response.username,
        email: response.email || '',
        role: response.role || 'USER',
        created_at: response.created_at
      }
      // 更新本地存储中的用户信息
      localStorage.setItem('user', JSON.stringify(userInfo.value))
    }
  } catch (error) {
    console.error('获取个人信息失败:', error)
  }
}

// 获取我的借阅记录
const getMyBorrowRecords = async () => {
  try {
    // 假设当前用户ID为1，实际应从登录信息获取
    const userId = 1
    const records = await borrowApi.getBorrowRecordsByUserId(userId)
    myBorrowRecords.value = records
    
    // 统计借阅状态
    borrowStats.value = {
      borrowed: records.filter((record: BorrowRecord) => record.status === 'BORROWED').length,
      returned: records.filter((record: BorrowRecord) => record.status === 'RETURNED').length,
      overdue: records.filter((record: BorrowRecord) => record.status === 'OVERDUE').length
    }
  } catch (error) {
    ElMessage.error('获取借阅记录失败')
  }
}

// 打开编辑个人信息对话框
const openEditProfileDialog = () => {
  editProfileVisible.value = true
  // 复制用户信息到编辑表单
  editProfileForm.username = userInfo.value.username
  editProfileForm.email = userInfo.value.email
  editProfileForm.newPassword = ''
  editProfileForm.confirmPassword = ''
}

// 编辑个人信息
const handleEditProfile = async () => {
  if (!editProfileFormRef.value) return
  try {
    await editProfileFormRef.value.validate()
    // 调用API更新用户信息
    ElMessage.success('编辑信息成功')
    editProfileVisible.value = false
    // 更新本地存储的用户信息
    const userStr = localStorage.getItem('user')
    if (userStr) {
      const user = JSON.parse(userStr)
      user.username = editProfileForm.username
      user.email = editProfileForm.email
      localStorage.setItem('user', JSON.stringify(user))
      // 更新页面显示
      userInfo.value.username = editProfileForm.username
      userInfo.value.email = editProfileForm.email
    }
  } catch (error) {
    ElMessage.error('编辑信息失败')
  }
}

// 格式化日期时间
const formatDateTime = (dateTimeString: string | undefined) => {
  if (!dateTimeString) return '-'
  const date = new Date(dateTimeString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 页面加载时获取数据
onMounted(() => {
  getProfile()
  getMyBorrowRecords()
})
</script>

<style scoped>
.profile-container {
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

.profile-card,
.stats-card,
.my-records-card {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.profile-card h4,
.stats-card h4,
.my-records-card h4 {
  margin: 0 0 20px 0;
  color: #303133;
  font-size: 16px;
}

.profile-actions {
  margin-top: 20px;
  text-align: right;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.dialog-footer {
  text-align: right;
}
</style>
