
<template>
  <div class="books-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>图书管理</span>
          <div>
            <el-button type="info" @click="goToProfile">个人中心</el-button>
            <el-button type="primary" @click="goToBorrowRecords" v-if="canManage" style="margin-right: 10px">
        借阅记录</el-button>
            <el-button type="primary" @click="openCreateDialog" v-if="canManage">新增图书</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入书名"
          clearable
          style="width: 200px; margin-right: 10px"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchCategoryId"
          placeholder="请选择分类"
          clearable
          style="width: 200px; margin-right: 10px"
          @change="handleSearch"
        >
          <el-option
            v-for="cat in categoryList"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="书名" min-width="150" />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="publisher" label="出版社" width="150" />
        <el-table-column prop="publishDate" label="出版日期" width="120" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="status" label="状态" width="80" />
        <el-table-column label="操作" width="280" fixed="right">
  <template #default="{ row }">
    <!-- 借阅按钮：所有登录用户都能看到 -->
     <!-- 借阅按钮：仅普通读者可见 -->
    <el-button type="success" size="small" @click="handleBorrow(row.id)" v-if="!canManage">
    借阅</el-button>
    <!-- 管理员特有按钮 -->
    <template v-if="canManage">
      <el-button type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
      <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
      <el-button type="warning" size="small" @click="openStockDialog(row)">调整库存</el-button>
    </template>
  </template>
</el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[5, 10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchBooks"
        @size-change="handleSizeChange"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="resetForm"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="书名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" />
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="form.publisher" />
        </el-form-item>
        <el-form-item label="出版日期" prop="publishDate">
          <el-date-picker
            v-model="form.publishDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option
              v-for="cat in categoryList"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="可借" value="可借" />
            <el-option label="下架" value="下架" />
          </el-select>
        </el-form-item>
        <el-form-item label="初始库存" prop="initialStock" v-if="dialogTitle === '新增图书'">
          <el-input-number v-model="form.initialStock" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 调整库存对话框 -->
    <el-dialog
      v-model="stockDialogVisible"
      title="调整库存"
      width="400px"
    >
      <el-form :model="stockForm" label-width="100px">
        <el-form-item label="当前库存">
          <span>{{ currentBookStock }}</span>
        </el-form-item>
        <el-form-item label="调整数量" prop="delta">
          <el-input-number v-model="stockForm.delta" :min="-999" :max="999" />
          <span style="margin-left: 10px;">（正数增加，负数减少）</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="adjustStock">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api/request'
import { getUser } from '../utils/auth'

import { useRouter } from 'vue-router'
const goToBorrowRecords = () => {
  router.push('/borrows')
}
const router = useRouter()
const goToProfile = () => {
  router.push('/profile')
}
// 权限控制：只有馆员/超级管理员/管理员才能增删改
const user = getUser()
const canManage = computed(() => {
  const role = user?.role
  return role === 'LIBRARIAN' || role === 'SUPER_ADMIN' || role === 'ADMIN' || role === '超级管理员'
})

// 数据
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchCategoryId = ref(null)
const categoryList = ref([])  // 分类列表

// 对话框控制
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = ref({
  id: null,
  name: '',
  author: '',
  publisher: '',
  publishDate: '',
  categoryId: null,
  status: '可借',
  initialStock: 0
})

// 库存调整
const stockDialogVisible = ref(false)
const currentBookId = ref(null)
const currentBookStock = ref(0)
const stockForm = ref({ delta: 0 })

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const res = await request.get('/categories')
    console.log('分类响应:', res) // 可选，方便调试
    if (res.code === 200 && Array.isArray(res.data)) {
      categoryList.value = res.data
    } else {
      // 如果接口返回格式不对，使用默认分类
      console.warn('分类接口返回格式异常，使用默认分类')
      categoryList.value = [
        { id: 1, name: '文学' },
        { id: 2, name: '计算机' },
        { id: 3, name: '历史' }
      ]
    }
  } catch (error) {
    console.error('获取分类失败', error)
    // 降级：使用默认分类
    categoryList.value = [
      { id: 1, name: '文学' },
      { id: 2, name: '计算机' },
      { id: 3, name: '历史' }
    ]
  }
}

// 获取图书列表
const fetchBooks = async () => {
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (searchCategoryId.value) params.categoryId = searchCategoryId.value

    const res = await request.get('/books', { params })
    console.log('fetchBooks 响应:', res)
    if (res.code === 200 && res.data) {
      tableData.value = res.data.content
      total.value = res.data.totalElements
    } else {
      ElMessage.error('数据格式错误，请检查控制台')
    }
  } catch (error) {
    console.error('获取图书列表异常', error)
    ElMessage.error('获取图书列表失败')
  }
}
const handleBorrow = async (bookId) => {
  try {
    await ElMessageBox.confirm('确认借阅该图书吗？', '提示', { type: 'info' })
    const res = await request.post('/borrows', { bookId })   // 直接传递对象
    if (res.code === 200) {
      ElMessage.success('借阅成功')
      fetchBooks()   // 刷新列表（库存会减少）
    } else {
      ElMessage.error(res.message || '借阅失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('借阅失败')
  }
}
// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchBooks()
}

// 重置搜索
const resetSearch = () => {
  searchKeyword.value = ''
  searchCategoryId.value = null
  handleSearch()
}

// 分页 size 变化
const handleSizeChange = () => {
  currentPage.value = 1
  fetchBooks()
}

// 打开新增对话框
const openCreateDialog = () => {
  dialogTitle.value = '新增图书'
  form.value = {
    id: null,
    name: '',
    author: '',
    publisher: '',
    publishDate: '',
    categoryId: null,
    status: '可借',
    initialStock: 0
  }
  dialogVisible.value = true
}

// 打开编辑对话框
const openEditDialog = (row) => {
  dialogTitle.value = '编辑图书'
  form.value = {
    id: row.id,
    name: row.name,
    author: row.author,
    publisher: row.publisher,
    publishDate: row.publishDate,
    categoryId: row.categoryId,
    status: row.status,
    initialStock: 0  // 编辑时不需要初始库存
  }
  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  await formRef.value.validate()
  try {
    let res
    if (dialogTitle.value === '新增图书') {
      res = await request.post('/books', {
        categoryId: form.value.categoryId,
        name: form.value.name,
        author: form.value.author,
        publisher: form.value.publisher,
        publishDate: form.value.publishDate,
        initialStock: form.value.initialStock,
        status: form.value.status
      })
    } else {
      res = await request.put(`/books/${form.value.id}`, {
        categoryId: form.value.categoryId,
        name: form.value.name,
        author: form.value.author,
        publisher: form.value.publisher,
        publishDate: form.value.publishDate,
        status: form.value.status
      })
    }
    if (res.code === 200) {
      ElMessage.success(dialogTitle.value === '新增图书' ? '新增成功' : '更新成功')
      dialogVisible.value = false
      fetchBooks()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    console.error('提交表单异常', error)
    ElMessage.error('操作失败')
  }
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
}

// 删除图书
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该图书吗？', '提示', { type: 'warning' })
    const res = await request.delete(`/books/${id}`)
    console.log('删除响应:', res)
    console.log('响应类型:', typeof res, 'code类型:', typeof res.code, 'message类型:', typeof res.message)
    // 尝试直接根据 message 判断
    if (res.message === '已删除') {
      ElMessage.success('删除成功')
    } else if (res.code == 200) {
      ElMessage.success('删除成功')
    } else {
      ElMessage.error(res.message || '删除失败')
    }
    fetchBooks() // 无论成功失败都刷新列表（避免数据已删但未刷新）
  } catch (error) {
    console.error('删除异常:', error)
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}
// 打开库存调整对话框
const openStockDialog = (row) => {
  currentBookId.value = row.id
  currentBookStock.value = row.stock
  stockForm.value.delta = 0
  stockDialogVisible.value = true
}

// 调整库存
const adjustStock = async () => {
  try {
    const res = await request.patch(`/books/${currentBookId.value}/stock/adjust`, {
      delta: stockForm.value.delta
    })
    if (res.code === 200) {
      ElMessage.success('库存调整成功')
      stockDialogVisible.value = false
      fetchBooks()
    } else {
      ElMessage.error(res.message || '调整失败')
    }
  } catch (error) {
    console.error('调整库存异常', error)
    ElMessage.error('调整失败')
  }
}

onMounted(() => {
  fetchCategories()
  fetchBooks()
})
</script>

<style scoped>
.books-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-bar {
  margin-bottom: 20px;
}
</style>