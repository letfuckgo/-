<template>
  <div class="borrow-records-container">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>所有借阅记录</span>
          <el-radio-group v-model="filterStatus" size="small" @change="handleFilterChange">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="未还">未还</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="records" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="bookName" label="图书" min-width="150" />
        <el-table-column prop="readerName" label="借阅人" width="120" />
        <el-table-column prop="borrowTime" label="借阅时间" width="160" />
        <el-table-column prop="returnTime" label="应还时间" width="160" />
        <el-table-column prop="actualReturnTime" label="实际归还时间" width="160" />
        <el-table-column prop="status" label="状态" width="80" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '未还'"
              type="success"
              size="small"
              @click="handleReturn(row.id)"
            >
              归还
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[5, 10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchRecords"
        @size-change="handleSizeChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api/request'

const records = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const filterStatus = ref('')  // '' 表示全部，'未还' 表示只显示未还

const fetchRecords = async () => {
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    const res = await request.get('/borrows', { params })
    if (res.code === 200 && res.data) {
      records.value = res.data.content || []
      total.value = res.data.totalElements || 0
    } else {
      ElMessage.error(res.message || '获取借阅记录失败')
    }
  } catch (error) {
    console.error('获取借阅记录失败', error)
    ElMessage.error('获取借阅记录失败')
  }
}

const handleFilterChange = () => {
  currentPage.value = 1
  fetchRecords()
}

const handleReturn = async (borrowId) => {
  try {
    await ElMessageBox.confirm('确认归还该图书吗？', '提示', { type: 'info' })
    const res = await request.post(`/borrows/${borrowId}/return`)
    if (res.code === 200) {
      ElMessage.success('归还成功')
      fetchRecords()
    } else {
      ElMessage.error(res.message || '归还失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('归还失败')
    }
  }
}

const handleSizeChange = () => {
  currentPage.value = 1
  fetchRecords()
}

onMounted(() => {
  fetchRecords()
})
</script>

<style scoped>
.borrow-records-container {
  padding: 20px;
}
</style>