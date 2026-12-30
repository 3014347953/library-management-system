<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background: #304156">
      <div class="logo">📚 图书馆管理系统</div>
      <el-menu
        :default-active="$route.path"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon><span>首页</span>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('book:list')" index="/books">
          <el-icon><Reading /></el-icon><span>图书管理</span>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('borrow:list')" index="/my-borrows">
          <el-icon><Document /></el-icon><span>我的借阅</span>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('borrow:listAll')" index="/borrow-manage">
          <el-icon><Check /></el-icon><span>借阅审批</span>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('user:list')" index="/users">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="background: #fff; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 1px 4px rgba(0,21,41,.08)">
        <span style="font-weight: 600; color: #303133">图书馆借阅管理系统</span>
        <div style="display: flex; align-items: center; gap: 12px">
          <el-dropdown>
            <span style="cursor: pointer; display: flex; align-items: center; gap: 6px">
              <el-avatar :size="28" icon="UserFilled" />
              <span>{{ user ? user.nickname || user.username : '' }}</span>
              <el-tag v-for="r in (user ? user.roles : [])" :key="r" size="small" type="info">{{ r }}</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="onLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main style="background: #f5f7fa">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authState, clearAuth, hasPermission, setUser } from '../stores/auth'
import { getMe, logout } from '../api/auth'

const router = useRouter()
const user = computed(() => authState.user)

onMounted(async () => {
  // 刷新当前用户信息，保证权限修改后即时生效
  try {
    const res = await getMe()
    setUser(res.data)
  } catch (e) {
    // 401 已由拦截器处理
  }
})

const onLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await logout()
  } catch (e) {
    // 忽略
  }
  clearAuth()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
}
</style>
