<template>
  <div class="page-container">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="用户名/书名" clearable style="width: 200px" @keyup.enter="loadData" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="loadData">
        <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
      <el-button type="warning" :icon="AlarmClock" @click="onMarkOverdue">标记逾期</el-button>
    </div>

    <el-table :data="records" v-loading="loading" border stripe>
      <el-table-column prop="username" label="借阅人" width="120" />
      <el-table-column prop="bookTitle" label="图书" min-width="180" />
      <el-table-column prop="borrowDate" label="借阅日期" width="120" />
      <el-table-column prop="dueDate" label="应还日期" width="120" />
      <el-table-column prop="returnDate" label="归还日期" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="100" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'PENDING'">
            <el-button size="small" type="success" link @click="onApprove(row)">批准</el-button>
            <el-button size="small" type="danger" link @click="onReject(row)">驳回</el-button>
          </template>
          <el-button v-else-if="row.status === 'BORROWED' || row.status === 'OVERDUE'" size="small" type="primary" link @click="onReturn(row)">
            确认归还
          </el-button>
          <span v-else class="muted">—</span>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      style="margin-top: 16px; justify-content: flex-end"
      background layout="total, prev, pager, next"
      :total="total" :current-page="query.page" :page-size="query.size"
      @current-change="(p) => { query.page = p; loadData() }"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, AlarmClock } from '@element-plus/icons-vue'
import { pageBorrows, approveBorrow, rejectBorrow, returnBorrow, markOverdue } from '../api/borrow'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })
const statusOptions = [
  { value: 'PENDING', label: '待借出' },
  { value: 'BORROWED', label: '已借出' },
  { value: 'RETURNED', label: '已归还' },
  { value: 'REJECTED', label: '已驳回' },
  { value: 'OVERDUE', label: '已逾期' },
  { value: 'CANCELED', label: '已取消' },
]
const statusType = (s) => ({ PENDING: 'warning', BORROWED: 'primary', RETURNED: 'success', REJECTED: 'info', OVERDUE: 'danger', CANCELED: 'info' }[s] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageBorrows(query)
    records.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const onApprove = async (row) => {
  await approveBorrow(row.id)
  ElMessage.success('已批准借出')
  loadData()
}
const onReject = async (row) => {
  try {
    await ElMessageBox.confirm('确定驳回该申请吗？', '提示', { type: 'warning' })
    await rejectBorrow(row.id)
    ElMessage.success('已驳回')
    loadData()
  } catch {}
}
const onReturn = async (row) => {
  await returnBorrow(row.id)
  ElMessage.success('已确认归还')
  loadData()
}
const onMarkOverdue = async () => {
  const res = await markOverdue()
  ElMessage.success(`已标记 ${res.data} 条逾期记录`)
  loadData()
}

onMounted(loadData)
</script>
