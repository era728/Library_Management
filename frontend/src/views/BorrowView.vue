<template>
  <div class="borrow-container">
    <div class="page-header">
      <h3>借阅管理</h3>
    </div>
    
    <div class="borrow-content">
      <el-row :gutter="20">
        <!-- 借书表单 -->
        <el-col :span="12">
          <div class="borrow-card">
            <h4>借书操作</h4>
            <el-form
              ref="borrowFormRef"
              :model="borrowForm"
              :rules="borrowRules"
              label-width="80px"
              class="borrow-form"
            >
              <el-form-item label="用户ID" prop="userId">
                <el-input v-model="borrowForm.userId" type="number" placeholder="请输入用户ID" />
              </el-form-item>
              <el-form-item label="图书ID" prop="bookId">
                <el-input v-model="borrowForm.bookId" type="number" placeholder="请输入图书ID" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleBorrow" class="borrow-btn">确认借书</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-col>
        
        <!-- 还书表单 -->
        <el-col :span="12">
          <div class="return-card">
            <h4>还书操作</h4>
            <el-form
              ref="returnFormRef"
              :model="returnForm"
              :rules="returnRules"
              label-width="80px"
              class="return-form"
            >
              <el-form-item label="借阅记录ID" prop="recordId">
                <el-input v-model="returnForm.recordId" type="number" placeholder="请输入借阅记录ID" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleReturn" class="return-btn">确认还书</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-col>
      </el-row>
      
      <!-- 续借表单 -->
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <div class="renew-card">
            <h4>续借操作</h4>
            <el-form
              ref="renewFormRef"
              :model="renewForm"
              :rules="renewRules"
              label-width="80px"
              class="renew-form"
            >
              <el-form-item label="借阅记录ID" prop="recordId">
                <el-input v-model="renewForm.recordId" type="number" placeholder="请输入借阅记录ID" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleRenew" class="renew-btn">确认续借</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { borrowApi } from '../api/borrow'

// 借书表单
const borrowFormRef = ref()
const borrowForm = reactive({
  userId: 0,
  bookId: 0
})

const borrowRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' },
    { type: 'number', min: 1, message: '用户ID必须大于0', trigger: 'blur' }
  ],
  bookId: [
    { required: true, message: '请输入图书ID', trigger: 'blur' },
    { type: 'number', min: 1, message: '图书ID必须大于0', trigger: 'blur' }
  ]
}

// 还书表单
const returnFormRef = ref()
const returnForm = reactive({
  recordId: 0
})

const returnRules = {
  recordId: [
    { required: true, message: '请输入借阅记录ID', trigger: 'blur' },
    { type: 'number', min: 1, message: '借阅记录ID必须大于0', trigger: 'blur' }
  ]
}

// 续借表单
const renewFormRef = ref()
const renewForm = reactive({
  recordId: 0
})

const renewRules = {
  recordId: [
    { required: true, message: '请输入借阅记录ID', trigger: 'blur' },
    { type: 'number', min: 1, message: '借阅记录ID必须大于0', trigger: 'blur' }
  ]
}

// 借书操作
const handleBorrow = async () => {
  if (!borrowFormRef.value) return
  try {
    await borrowFormRef.value.validate()
    await borrowApi.borrowBook(borrowForm)
    ElMessage.success('借书成功')
    // 重置表单
    if (borrowFormRef.value) {
      borrowFormRef.value.resetFields()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '借书失败')
  }
}

// 还书操作
const handleReturn = async () => {
  if (!returnFormRef.value) return
  try {
    await returnFormRef.value.validate()
    await borrowApi.returnBook(returnForm.recordId)
    ElMessage.success('还书成功')
    // 重置表单
    if (returnFormRef.value) {
      returnFormRef.value.resetFields()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '还书失败')
  }
}

// 续借操作
const handleRenew = async () => {
  if (!renewFormRef.value) return
  try {
    await renewFormRef.value.validate()
    await borrowApi.renewBook(renewForm.recordId)
    ElMessage.success('续借成功')
    // 重置表单
    if (renewFormRef.value) {
      renewFormRef.value.resetFields()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '续借失败')
  }
}
</script>

<style scoped>
.borrow-container {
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

.borrow-content {
  margin-top: 20px;
}

.borrow-card,
.return-card,
.renew-card {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.borrow-card h4,
.return-card h4,
.renew-card h4 {
  margin: 0 0 20px 0;
  color: #303133;
  font-size: 16px;
}

.borrow-form,
.return-form,
.renew-form {
  max-width: 100%;
}

.borrow-btn,
.return-btn,
.renew-btn {
  width: 100%;
}
</style>
