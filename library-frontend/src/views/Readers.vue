<template>
  <div class="readers-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>读者列表</span>
          <div>
            <!-- 新增图书管理按钮，仅管理员可见 -->
            <el-button
              v-if="isAdmin"
              type="primary"
              @click="goToBooks"
              style="margin-right: 10px"
            >
              进入图书管理
            </el-button>
            <el-button type="danger" @click="logout">退出登录</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="role" label="角色" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(row.id)"
              :disabled="!isAdmin"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchReaders"
        @size-change="handleSizeChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '../api/request'
import { getUser, removeUser } from '../utils/auth'

const router = useRouter()
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

const user = getUser()
const isAdmin = computed(() => {
  const role = user?.role
  return role === 'ADMIN' || role === 'ROLE_SUPER_ADMIN' || role === '超级管理员'
})

// 跳转到图书管理页面
const goToBooks = () => {
  router.push('/books')
}

const fetchReaders = async () => {
  try {
    const res = await request.get('/readers', {
      params: { page: page.value - 1, size: size.value }
    })
    console.log('fetchReaders 响应:', res)

    // 兼容多种可能的返回格式
    let data = res.data || res
    if (data.content !== undefined) {
      tableData.value = data.content
      total.value = data.totalElements
    } else if (Array.isArray(data)) {
      tableData.value = data
      total.value = data.length
    } else {
      ElMessage.error('数据格式错误，请检查控制台')
    }
  } catch (error) {
    console.error('获取列表异常:', error)
    ElMessage.error('获取列表失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该读者吗？', '提示', { type: 'warning' })
    const res = await request.delete(`/readers/${id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchReaders()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleSizeChange = () => {
  page.value = 1
  fetchReaders()
}

const logout = () => {
  removeUser()
  router.push('/login')
}

onMounted(() => {
  fetchReaders()
})
</script>

<style scoped>
.readers-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>