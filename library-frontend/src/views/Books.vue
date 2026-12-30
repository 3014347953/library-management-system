<template>
  <div class="page-container">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="书名/作者/ISBN" clearable style="width: 220px" @keyup.enter="loadData" />
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 160px">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
      <el-button v-if="hasPermission('book:create')" type="success" :icon="Plus" @click="openDialog()">新增图书</el-button>
    </div>

    <el-table :data="records" v-loading="loading" border stripe>
      <el-table-column prop="title" label="书名" min-width="180" />
      <el-table-column prop="author" label="作者" width="140" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="isbn" label="ISBN" width="160" />
      <el-table-column label="库存" width="110">
        <template #default="{ row }">{{ row.availableStock }} / {{ row.totalStock }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button v-if="hasPermission('borrow:create')" size="small" type="primary" link @click="onBorrow(row)">借阅</el-button>
          <el-button v-if="hasPermission('book:update')" size="small" type="primary" link @click="openDialog(row)">编辑</el-button>
          <el-button v-if="hasPermission('book:delete')" size="small" type="danger" link @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      style="margin-top: 16px; justify-content: flex-end"
      background
      layout="total, prev, pager, next"
      :total="total"
      :current-page="query.page"
      :page-size="query.size"
      @current-change="(p) => { query.page = p; loadData() }"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑图书' : '新增图书'" width="500px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="书名" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="作者" prop="author"><el-input v-model="form.author" /></el-form-item>
        <el-form-item label="ISBN" prop="isbn"><el-input v-model="form.isbn" /></el-form-item>
        <el-form-item label="出版社"><el-input v-model="form.publisher" /></el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="馆藏数量" prop="totalStock"><el-input-number v-model="form.totalStock" :min="0" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { pageBooks, createBook, updateBook, deleteBook } from '../api/book'
import { submitBorrow } from '../api/borrow'
import { listCategories } from '../api/category'
import { hasPermission } from '../stores/auth'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const categories = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', categoryId: null })

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, title: '', author: '', isbn: '', publisher: '', categoryId: null, totalStock: 0, price: 0, description: '' })
const formRules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  isbn: [{ required: true, message: '请输入 ISBN', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  totalStock: [{ required: true, message: '请输入馆藏数量', trigger: 'blur' }],
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageBooks(query)
    records.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  const res = await listCategories()
  categories.value = res.data
}

const openDialog = (row) => {
  Object.assign(form, { id: null, title: '', author: '', isbn: '', publisher: '', categoryId: null, totalStock: 0, price: 0, description: '' })
  if (row) Object.assign(form, { id: row.id, title: row.title, author: row.author, isbn: row.isbn, publisher: row.publisher, categoryId: row.categoryId, totalStock: row.totalStock, price: row.price, description: row.description })
  dialogVisible.value = true
}

const onSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) {
      await updateBook(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createBook(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  })
}

const onDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除《${row.title}》吗？`, '提示', { type: 'warning' })
    await deleteBook(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

const onBorrow = async (row) => {
  try {
    await ElMessageBox.confirm(`确定借阅《${row.title}》吗？`, '提示', { type: 'info' })
    await submitBorrow({ bookId: row.id })
    ElMessage.success('借阅申请已提交，等待管理员审批')
    loadData()
  } catch {}
}

onMounted(() => {
  loadCategories()
  loadData()
})
</script>
