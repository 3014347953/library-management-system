<template>
  <div class="page-container">
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 160px" @change="loadData">
        <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
      </el-select>
      <el-button v-if="hasPermission('borrow:create')" type="primary" :icon="Plus" @click="openBorrowDialog">申请借阅</el-button>
    </div>

    <el-table :data="records" v-loading="loading" border stripe>
      <el-table-column prop="bookTitle" label="图书" min-width="180" />
      <el-table-column prop="borrowDate" label="借阅日期" width="120" />
      <el-table-column prop="dueDate" label="应还日期" width="120" />
      <el-table-column prop="returnDate" label="归还日期" width="120" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="120" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING'" size="small" type="warning" link @click="onCancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      style="margin-top: 16px; justify-content: flex-end"
      background layout="total, prev, pager, next"
      :total="total" :current-page="query.page" :page-size="query.size"
      @current-change="(p) => { query.page = p; loadData() }"
    />

    <el-dialog v-model="dialogVisible" title="申请借阅" width="480px">
      <el-form label-width="80px">
        <el-form-item label="选择图书">
          <el-select v-model="selectedBookId" filterable placeholder="输入书名搜索" style="width: 100%">
            <el-option v-for="b in bookOptions" :key="b.id" :label="b.title + '（剩余' + b.availableStock + '）'" :value="b.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { pageBorrows, cancelBorrow, submitBorrow } from '../api/borrow'
import { pageBooks } from '../api/book'
import { hasPermission } from '../stores/auth'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '' })
const statusOptions = [
  { value: 'PENDING', label: '待借出' },
  { value: 'BORROWED', label: '已借出' },
  { value: 'RETURNED', label: '已归还' },
  { value: 'REJECTED', label: '已驳回' },
  { value: 'OVERDUE', label: '已逾期' },
  { value: 'CANCELED', label: '已取消' },
]

const dialogVisible = ref(false)
const selectedBookId = ref(null)
const bookOptions = ref([])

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

const openBorrowDialog = async () => {
  selectedBookId.value = null
  const res = await pageBooks({ page: 1, size: 100 })
  bookOptions.value = res.data.records
  dialogVisible.value = true
}

const onSubmit = async () => {
  if (!selectedBookId.value) {
    ElMessage.warning('请选择图书')
    return
  }
  await submitBorrow({ bookId: selectedBookId.value })
  ElMessage.success('借阅申请已提交，等待管理员审批')
  dialogVisible.value = false
  loadData()
}

const onCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定取消该借阅申请吗？', '提示', { type: 'warning' })
    await cancelBorrow(row.id)
    ElMessage.success('已取消')
    loadData()
  } catch {}
}

onMounted(loadData)
</script>
