<template>
  <div class="profile-container">
    <!-- 个人信息卡片 -->
    <el-card class="user-info">
      <template #header>个人资料</template>
      <div>用户名：{{ user.username }}</div>
      <div>手机号：{{ user.phone || '未设置' }}</div>
      <div>邮箱：{{ user.email }}</div>
      <div>角色：{{ user.role }}</div>
    </el-card>

    <!-- 借阅记录卡片 -->
    <el-card class="borrow-records">
      <template #header>我的借阅记录</template>
      <el-table :data="borrows" border stripe>
        <el-table-column prop="bookName" label="图书" min-width="150" />
        <el-table-column prop="borrowTime" label="借阅时间" width="160" />
        <el-table-column prop="returnTime" label="应还时间" width="160" />
        <el-table-column prop="actualReturnTime" label="实际归还时间" width="160" />
        <el-table-column prop="status" label="状态" width="80" />
      </el-table>
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchBorrows"
        @size-change="handleSizeChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api/request'
import { getUser } from '../utils/auth'

const user = getUser()
const borrows = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

const fetchBorrows = async () => {
  try {
    const res = await request.get('/borrows/my', {
      params: { page: page.value - 1, size: size.value }
    })
    if (res.code === 200 && res.data) {
      borrows.value = res.data.content
      total.value = res.data.totalElements
    }
  } catch (error) {
    console.error('获取借阅记录失败', error)
    ElMessage.error('获取借阅记录失败')
  }
}

const handleSizeChange = () => {
  page.value = 1
  fetchBorrows()
}

onMounted(() => {
  fetchBorrows()
})
</script>