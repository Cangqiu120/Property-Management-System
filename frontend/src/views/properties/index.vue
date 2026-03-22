<template>
  <div class="properties-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>房产管理</span>
          <el-button type="primary" @click="handleAdd">新增房产</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="楼栋">
          <el-input v-model="searchForm.building" placeholder="请输入楼栋" clearable />
        </el-form-item>
        <el-form-item label="单元">
          <el-input v-model="searchForm.unit" placeholder="请输入单元" clearable />
        </el-form-item>
        <el-form-item label="房号">
          <el-input v-model="searchForm.roomNumber" placeholder="请输入房号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column type="index" width="50" />
        <el-table-column prop="building" label="楼栋" />
        <el-table-column prop="unit" label="单元" />
        <el-table-column prop="roomNumber" label="房号" />
        <el-table-column prop="area" label="面积(m²)" />
        <el-table-column prop="type" label="户型" />
        <el-table-column prop="ownerName" label="业主" />
        <el-table-column prop="ownerPhone" label="业主电话" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="楼栋" prop="building">
          <el-input v-model="form.building" />
        </el-form-item>
        <el-form-item label="单元" prop="unit">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="房号" prop="roomNumber">
          <el-input v-model="form.roomNumber" />
        </el-form-item>
        <el-form-item label="面积(m²)" prop="area">
          <el-input-number v-model="form.area" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="户型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="一室一厅" value="1室1厅" />
            <el-option label="两室一厅" value="2室1厅" />
            <el-option label="两室两厅" value="2室2厅" />
            <el-option label="三室两厅" value="3室2厅" />
            <el-option label="四室两厅" value="4室2厅" />
          </el-select>
        </el-form-item>
        <el-form-item label="业主" prop="ownerName">
          <el-input v-model="form.ownerName" />
        </el-form-item>
        <el-form-item label="业主电话" prop="ownerPhone">
          <el-input v-model="form.ownerPhone" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="空置" :value="0" />
            <el-option label="已售" :value="1" />
            <el-option label="出租" :value="2" />
          </el-select>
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

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const searchForm = reactive({
  building: '',
  unit: '',
  roomNumber: ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([
  { id: 1, building: '1号楼', unit: '1单元', roomNumber: '101', area: 89.5, type: '2室1厅', ownerName: '张三', ownerPhone: '13800138001', status: 1 },
  { id: 2, building: '1号楼', unit: '1单元', roomNumber: '102', area: 120.0, type: '3室2厅', ownerName: '李四', ownerPhone: '13800138002', status: 1 },
  { id: 3, building: '2号楼', unit: '2单元', roomNumber: '201', area: 95.0, type: '2室2厅', ownerName: '', ownerPhone: '', status: 0 }
])

const form = reactive({
  id: null,
  building: '',
  unit: '',
  roomNumber: '',
  area: 0,
  type: '',
  ownerName: '',
  ownerPhone: '',
  status: 0
})

const formRules = {
  building: [{ required: true, message: '请输入楼栋', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单元', trigger: 'blur' }],
  roomNumber: [{ required: true, message: '请输入房号', trigger: 'blur' }],
  area: [{ required: true, message: '请输入面积', trigger: 'blur' }]
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '空置', 1: '已售', 2: '出租' }
  return map[status] || '未知'
}

const handleSearch = () => {
  page.current = 1
  fetchData()
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => searchForm[key] = '')
  handleSearch()
}

const fetchData = async () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增房产'
  Object.assign(form, {
    id: null, building: '', unit: '', roomNumber: '',
    area: 0, type: '', ownerName: '', ownerPhone: '', status: 0
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑房产'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该房产吗？', '提示', { type: 'warning' })
    ElMessage.success('删除成功')
    fetchData()
  } catch {}
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    setTimeout(() => {
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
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
