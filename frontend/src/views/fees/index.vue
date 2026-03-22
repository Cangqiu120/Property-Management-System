<template>
  <div class="fees-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>费用管理</span>
          <el-button type="primary" @click="handleAdd">生成账单</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="房号">
          <el-input v-model="searchForm.roomNumber" placeholder="请输入房号" clearable />
        </el-form-item>
        <el-form-item label="费用类型">
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="物业费" value="PROPERTY" />
            <el-option label="水费" value="WATER" />
            <el-option label="电费" value="ELECTRICITY" />
            <el-option label="停车费" value="PARKING" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="未缴费" :value="0" />
            <el-option label="已缴费" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column type="index" width="50" />
        <el-table-column prop="roomNumber" label="房号" />
        <el-table-column prop="ownerName" label="业主" />
        <el-table-column prop="type" label="费用类型">
          <template #default="{ row }">
            {{ getTypeText(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额(元)">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.amount.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="period" label="账期" />
        <el-table-column prop="dueDate" label="截止日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '已缴费' : '未缴费' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handlePay(row)" v-if="row.status === 0">缴费</el-button>
            <el-button type="success" link @click="handleView(row)">查看</el-button>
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

    <el-dialog v-model="dialogVisible" title="生成账单" width="500px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="选择房产" prop="propertyId">
          <el-select v-model="form.propertyId" style="width: 100%">
            <el-option v-for="item in properties" :key="item.id" :label="item.roomNumber" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="费用类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="物业费" value="PROPERTY" />
            <el-option label="水费" value="WATER" />
            <el-option label="电费" value="ELECTRICITY" />
            <el-option label="停车费" value="PARKING" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="账期" prop="period">
          <el-input v-model="form.period" placeholder="如：2024-03" />
        </el-form-item>
        <el-form-item label="截止日期" prop="dueDate">
          <el-date-picker v-model="form.dueDate" type="date" style="width: 100%" />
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
import { ElMessage } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const formRef = ref()

const searchForm = reactive({
  roomNumber: '',
  type: '',
  status: null
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([
  { id: 1, roomNumber: '1-1-101', ownerName: '张三', type: 'PROPERTY', amount: 268.50, period: '2024-03', dueDate: '2024-03-31', status: 0 },
  { id: 2, roomNumber: '1-1-102', ownerName: '李四', type: 'WATER', amount: 45.60, period: '2024-03', dueDate: '2024-03-31', status: 1 },
  { id: 3, roomNumber: '2-2-201', ownerName: '王五', type: 'ELECTRICITY', amount: 128.90, period: '2024-03', dueDate: '2024-03-31', status: 0 }
])

const properties = ref([
  { id: 1, roomNumber: '1-1-101' },
  { id: 2, roomNumber: '1-1-102' },
  { id: 3, roomNumber: '2-2-201' }
])

const form = reactive({
  propertyId: null,
  type: '',
  amount: 0,
  period: '',
  dueDate: null
})

const formRules = {
  propertyId: [{ required: true, message: '请选择房产', trigger: 'change' }],
  type: [{ required: true, message: '请选择费用类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  period: [{ required: true, message: '请输入账期', trigger: 'blur' }]
}

const getTypeText = (type) => {
  const map = {
    PROPERTY: '物业费',
    WATER: '水费',
    ELECTRICITY: '电费',
    PARKING: '停车费'
  }
  return map[type] || type
}

const handleSearch = () => {
  page.current = 1
  fetchData()
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => searchForm[key] = key === 'status' ? null : '')
  handleSearch()
}

const fetchData = async () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
}

const handleAdd = () => {
  Object.assign(form, {
    propertyId: null,
    type: '',
    amount: 0,
    period: '',
    dueDate: null
  })
  dialogVisible.value = true
}

const handlePay = (row) => {
  // TODO: 缴费
  ElMessage.success('缴费成功')
  fetchData()
}

const handleView = (row) => {
  // TODO: 查看详情
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    setTimeout(() => {
      ElMessage.success('账单生成成功')
      dialogVisible.value = false
      fetchData()
      submitLoading.value = false
    }, 500)
  } catch {}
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
</style>
