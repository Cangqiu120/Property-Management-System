<template>
  <div class="login-container">
    <el-card class="login-box">
      <h2 class="title">物业管理系统</h2>
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            style="width: 100%"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 角色选择对话框 -->
    <el-dialog
      v-model="roleDialogVisible"
      title="选择登录身份"
      width="400px"
      :close-on-click-modal="false"
      :show-close="false"
    >
      <div class="dialog-username">用户名：{{ currentUsername }}</div>
      <div class="role-list">
        <el-radio-group v-model="selectedRole">
          <el-radio
            v-for="(role, index) in userStore.roleList"
            :key="index"
            :label="role"
            border
            class="role-item"
          >
            <span class="role-name">{{ getRoleName(role) }}</span>
          </el-radio>
        </el-radio-group>
      </div>
      <template #footer>
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleRoleSelect" :loading="roleLoading">
          确认登录
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const roleDialogVisible = ref(false)
const roleLoading = ref(false)
const selectedRole = ref('')
const currentUsername = ref('')

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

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
    'CUSTOMER_SERVICE': '客服',

  }
  return roleMap[role] || role
}

// 第一步登录：验证用户名密码
const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    // 调用第一步登录，获取角色列表
    const res = await userStore.loginStepOne(form)
    currentUsername.value = res.data.username

    // 如果只有一个角色，直接进行第二步登录
    if (userStore.roleList.length === 1) {
      await completeLogin(userStore.roleList[0])
    } else {
      // 多个角色，显示选择对话框
      selectedRole.value = userStore.roleList[0] || ''
      roleDialogVisible.value = true
    }
  } catch (error) {
    console.error(error)
    ElMessage.error(error.response?.data?.message || '登录失败')
  } finally {
    loading.value = false
  }
}

// 第二步登录：选择角色后完成登录
const handleRoleSelect = async () => {
  if (!selectedRole.value) {
    ElMessage.warning('请选择一个身份')
    return
  }
  await completeLogin(selectedRole.value)
}

// 完成登录
const completeLogin = async (role) => {
  try {
    roleLoading.value = true
    await userStore.loginStepTwo(role)
    ElMessage.success('登录成功')
    roleDialogVisible.value = false
    router.push('/')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.response?.data?.message || '登录失败')
  } finally {
    roleLoading.value = false
  }
}

// 取消选择
const handleCancel = () => {
  roleDialogVisible.value = false
  selectedRole.value = ''
  currentUsername.value = ''
  userStore.roleList = []
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 400px;
  padding: 20px;
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.role-list {
  padding: 20px 0;
}

.role-item {
  display: flex;
  margin-bottom: 15px;
  width: 100%;
  height: auto;
  padding: 15px;
}

.role-item :deep(.el-radio__input) {
  margin-right: 10px;
}

.role-item :deep(.el-radio__label) {
  padding: 0;
}

.role-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.dialog-username {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
  color: #333;
}

.role-name {
  font-weight: bold;
  font-size: 16px;
}

.real-name {
  color: #666;
  font-size: 14px;
}
</style>
