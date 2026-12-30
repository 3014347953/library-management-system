<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span style="font-weight: 600">欢迎，{{ user ? user.nickname || user.username : '' }}</span>
      </template>
      <p>本系统为「工业互联网应用系统后端技术」课程设计项目 —— 图书馆借阅管理系统。</p>
      <p>核心演示点：JWT 登录认证、RBAC 后端权限校验、跨角色借阅状态流转、防水平越权、分页搜索。</p>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ user ? user.username : '-' }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ user ? user.nickname : '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag v-for="r in (user ? user.roles : [])" :key="r" size="small" style="margin-right: 6px">{{ r }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user ? user.email || '-' : '-' }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 16px">
        <div class="muted" style="margin-bottom: 8px">当前拥有的权限（接口/操作级）：</div>
        <el-tag v-for="p in (user ? user.permissions : [])" :key="p" size="small" type="success" style="margin: 3px">
          {{ p }}
        </el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { authState } from '../stores/auth'
const user = computed(() => authState.user)
</script>
