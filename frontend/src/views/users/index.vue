<template>
  <div class="users-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">新增用户</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column type="index" width="50" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="roles" label="角色">
          <template #default="{ row }">
            <el-tag
                v-for="(role, index) in parserole(row.roles)"
                :key="index"
                :type="getRoleTagType(role)"
                style="margin-right: 5px; margin-bottom: 2px"
                size="small"
            >
              {{ getRoleName(role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :total="page.total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" placeholder="请输入用户名" />
        </el-form-item>

        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>

        <!-- 角色多选框 -->
        <el-form-item label="角色" prop="role">
          <el-checkbox-group v-model="form.role">
            <el-checkbox value="ADMIN">管理员</el-checkbox>
            <el-checkbox value="OWNER">业主</el-checkbox>
            <el-checkbox value="TENANT">租户</el-checkbox>
            <el-checkbox value="REPAIRMAN">修理工</el-checkbox>
            <el-checkbox value="FINANCE">财政</el-checkbox>
            <el-checkbox value="CLEANER">保洁</el-checkbox>
            <el-checkbox value="GARDENER">绿化</el-checkbox>
            <el-checkbox value="SECURITY">保安</el-checkbox>
            <el-checkbox value="CUSTOMER_SERVICE">客服</el-checkbox>
          </el-checkbox-group>
          <div class="role-tip">可多选，多个角色用逗号分隔</div>
        </el-form-item>

      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserPage, addUser, updateUser, deleteUser } from '@/api/user'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const searchForm = reactive({
  username: '',
  phone: ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([])

// 修复：form.role 应该是数组，不是字符串
const form = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  role: ['OWNER']  // 改为数组，默认选中业主
})

const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度在4-20之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20之间', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  role: [
    {
      required: true,
      type: 'array',
      min: 1,
      message: '请至少选择一个角色',
      trigger: 'change'
    }
  ]
}

const handleSearch = () => {
  page.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.username = ''
  searchForm.phone = ''
  handleSearch()
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserPage({
      current: page.current,
      size: page.size,
      username: searchForm.username || undefined,
      phone: searchForm.phone || undefined
    })
    tableData.value = res.data.records || []
    page.total = res.data.total || 0
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增用户'
  // 重置表单
  Object.assign(form, {
    id: null,
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    role: ['OWNER'],
  })
  // 清除验证
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  dialogVisible.value = true
}


const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑用户'

  // 解析角色字符串为数组
  const roleArray = parserole(row.role)

  // 填充表单数据
  Object.assign(form, {
    id: row.id,
    username: row.username,
    password: '',  // 编辑时不显示密码
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    role: roleArray.length > 0 ? roleArray : ['OWNER'],
  })

  // 清除验证
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', { type: 'warning' })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    // 准备提交数据
    const submitData = {
      id: form.id,
      username: form.username,
      password: form.password,
      realName: form.realName,
      phone: form.phone,
      email: form.email,
      // 将角色数组转换为逗号分隔的字符串
      role: Array.isArray(form.role) ? form.role.join(',') : form.role,
    }

    if (isEdit.value) {
      if (!form.id) {
        console.error('编辑时缺少用户ID')
        ElMessage.error('用户ID不存在，无法编辑')
        submitLoading.value = false
        return
      }
      submitData.id = form.id
      console.log('编辑用户，提交ID:', submitData.id)
    }

    console.log('提交数据:', submitData)

    if (isEdit.value) {
      await updateUser(submitData)
      ElMessage.success('编辑成功')
    } else {
      await addUser(submitData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(isEdit.value ? '编辑用户失败:' : '新增用户失败:', error)
    ElMessage.error(isEdit.value ? '编辑用户失败' : '新增用户失败')
  } finally {
    submitLoading.value = false
  }
}

// 解析角色字符串（逗号分隔）为数组
const parserole = (role) => {
  if (!role) return []
  if (Array.isArray(role)) return role
  return role.split(',').map(r => r.trim()).filter(r => r)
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

const handleSizeChange = (val) => {
  page.size = val
  fetchData()
}

const handleCurrentChange = (val) => {
  page.current = val
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.role-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.el-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.el-checkbox {
  margin-right: 0;
}
</style>