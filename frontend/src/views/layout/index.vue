<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="aside">
      <div class="logo">物业管理系统</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon>
            <component :is="item.icon" />
          </el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              {{ userStore.userInfo?.username || '用户' }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 个人信息对话框 -->
  <el-dialog
    v-model="profileDialogVisible"
    title="个人信息"
    width="500px"
  >
    <el-descriptions :column="1" border v-if="userStore.userInfo">
      <el-descriptions-item label="用户名">{{ userStore.userInfo.username }}</el-descriptions-item>
      <el-descriptions-item label="真实姓名">{{ userStore.userInfo.realName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="角色">
        <el-tag :type="getRoleTagType(userStore.userInfo.role)">
          {{ getRoleName(userStore.userInfo.role) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="手机号">{{ userStore.userInfo.phone || '-' }}</el-descriptions-item>
      <el-descriptions-item label="邮箱">{{ userStore.userInfo.email || '-' }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="userStore.userInfo.status === 1 ? 'success' : 'danger'">
          {{ userStore.userInfo.status === 1 ? '正常' : '禁用' }}
        </el-tag>
      </el-descriptions-item>
    </el-descriptions>
    <template #footer>
      <el-button @click="profileDialogVisible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const profileDialogVisible = ref(false)

const menuItems = computed(() => {
  const layoutRoute = route.matched.find(r => r.name === 'Layout')
  return layoutRoute?.children?.map(child => ({
    path: '/' + child.path,
    title: child.meta?.title || child.name,
    icon: child.meta?.icon
  })) || []
})

// 角色名称映射
const getRoleName = (role) => {
  const roleMap = {
    'ADMIN': '管理员',
    'OWNER': '业主',
    'TENANT': '租户',
    'REPAIRMAN': '修理工',
    'FINANCE': '财政',
    'CLEANER': '保洁',
    'GARDENER': '绿化',
    'SECURITY': '保安',
    'CUSTOMER_SERVICE': '客服'
  }
  return roleMap[role] || role
}

// 角色标签类型
const getRoleTagType = (role) => {
  const typeMap = {
    'ADMIN': 'danger',
    'OWNER': 'success',
    'TENANT': 'info',
    'REPAIRMAN': 'warning',
    'FINANCE': 'warning',
    'CLEANER': 'info',
    'GARDENER': 'success',
    'SECURITY': 'primary',
    'CUSTOMER_SERVICE': 'info'
  }
  return typeMap[role] || ''
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch {
      // 取消退出
    }
  } else if (command === 'profile') {
    profileDialogVisible.value = true
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #304156;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #1f2d3d;
}

.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
