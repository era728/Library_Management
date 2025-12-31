<template>
  <div class="book-list-container">
    <div class="page-header">
      <h3>图书列表</h3>
      <el-button type="primary" @click="openAddDialog">
        <template #icon>
          <el-icon><plus /></el-icon>
        </template>
        添加图书
      </el-button>
    </div>
    
    <div class="search-bar">
      <el-input
        v-model="searchQuery"
        placeholder="搜索图书..."
        style="width: 300px; margin-right: 10px;"
      >
        <template #append>
          <el-button @click="handleSearch"><el-icon><search /></el-icon></el-button>
        </template>
      </el-input>
      <el-button @click="resetSearch">重置</el-button>
    </div>
    
    <el-table :data="books" style="width: 100%" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="isbn" label="ISBN" width="150" />
      <el-table-column prop="title" label="书名" min-width="200" />
      <el-table-column prop="author" label="作者" width="120" />
      <el-table-column prop="publisher" label="出版社" min-width="150" />
      <el-table-column prop="location" label="馆藏位置" width="120" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column prop="created_at" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openEditDialog(scope.row)" style="margin-right: 10px;">
            编辑
          </el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row.id!)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 添加图书对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加图书"
      width="500px"
    >
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="addForm.isbn" placeholder="请输入ISBN号" />
        </el-form-item>
        <el-form-item label="书名" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="addForm.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="addForm.publisher" placeholder="请输入出版社" />
        </el-form-item>
        <el-form-item label="馆藏位置" prop="location">
          <el-input v-model="addForm.location" placeholder="请输入馆藏位置" />
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="addForm.stock" :min="0" placeholder="请输入库存数量" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleAdd">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 编辑图书对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑图书"
      width="500px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="editForm.isbn" placeholder="请输入ISBN号" />
        </el-form-item>
        <el-form-item label="书名" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="editForm.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="editForm.publisher" placeholder="请输入出版社" />
        </el-form-item>
        <el-form-item label="馆藏位置" prop="location">
          <el-input v-model="editForm.location" placeholder="请输入馆藏位置" />
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="editForm.stock" :min="0" placeholder="请输入库存数量" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleEdit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { bookApi } from '../api/book'

interface Book {
  id?: number
  isbn: string
  title: string
  author: string
  publisher?: string
  location?: string
  stock: number
  created_at?: string
  updated_at?: string
}

const books = ref<Book[]>([])
const searchQuery = ref('')

// 添加图书对话框
const addDialogVisible = ref(false)
const addFormRef = ref()
const addForm = reactive<Book>({
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  location: '',
  stock: 0
})

// 编辑图书对话框
const editDialogVisible = ref(false)
const editFormRef = ref()
const editForm = reactive<Book>({
  id: undefined,
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  location: '',
  stock: 0
})

// 表单验证规则
const formRules = {
  isbn: [
    { required: true, message: '请输入ISBN号', trigger: 'blur' },
    { min: 10, max: 20, message: 'ISBN号长度在10到20个字符之间', trigger: 'blur' }
  ],
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' },
    { min: 1, max: 100, message: '书名长度在1到100个字符之间', trigger: 'blur' }
  ],
  author: [
    { required: true, message: '请输入作者', trigger: 'blur' },
    { min: 1, max: 50, message: '作者长度在1到50个字符之间', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' }
  ]
}

// 获取图书列表
const getBooks = async () => {
  try {
    console.log('开始获取图书列表...')
    const token = localStorage.getItem('token')
    console.log('当前令牌:', token)
    const response = await bookApi.getAllBooks()
    console.log('获取图书列表成功:', response)
    books.value = response
  } catch (error: any) {
    console.error('获取图书列表失败:', error)
    console.error('错误详情:', error.response)
    ElMessage.error('获取图书列表失败: ' + (error.message || '未知错误'))
  }
}

// 搜索图书
const handleSearch = () => {
  // 这里可以实现搜索功能，目前先展示所有图书
  getBooks()
}

// 重置搜索
const resetSearch = () => {
  searchQuery.value = ''
  getBooks()
}

// 打开添加图书对话框
const openAddDialog = () => {
  addDialogVisible.value = true
  // 重置表单
  if (addFormRef.value) {
    addFormRef.value.resetFields()
  }
  // 重置表单数据
  Object.assign(addForm, {
    isbn: '',
    title: '',
    author: '',
    publisher: '',
    location: '',
    stock: 0
  })
}

// 打开编辑图书对话框
const openEditDialog = (book: Book) => {
  editDialogVisible.value = true
  // 复制图书数据到编辑表单
  Object.assign(editForm, book)
}

// 添加图书
const handleAdd = async () => {
  if (!addFormRef.value) return
  try {
    await addFormRef.value.validate()
    await bookApi.addBook(addForm)
    ElMessage.success('添加图书成功')
    addDialogVisible.value = false
    getBooks()
  } catch (error) {
    ElMessage.error('添加图书失败')
  }
}

// 编辑图书
const handleEdit = async () => {
  if (!editFormRef.value || !editForm.id) return
  try {
    await editFormRef.value.validate()
    await bookApi.updateBook(editForm.id, editForm)
    ElMessage.success('编辑图书成功')
    editDialogVisible.value = false
    getBooks()
  } catch (error) {
    ElMessage.error('编辑图书失败')
  }
}

// 删除图书
const handleDelete = async (id: number) => {
  try {
    await bookApi.deleteBook(id)
    ElMessage.success('删除图书成功')
    getBooks()
  } catch (error) {
    ElMessage.error('删除图书失败')
  }
}

// 页面加载时获取图书列表
onMounted(() => {
  getBooks()
})
</script>

<style scoped>
.book-list-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h3 {
  margin: 0;
  color: #303133;
}

.search-bar {
  margin-bottom: 20px;
}

.dialog-footer {
  text-align: right;
}
</style>
