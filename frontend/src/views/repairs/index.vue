<template>
  <div class="repairs-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>报修管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column type="index" width="50" />
        <el-table-column prop="title" label="报修标题" />
        <el-table-column prop="content" label="报修内容" show-overflow-tooltip />
        <el-table-column prop="applicant" label="报修人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="createTime" label="报修时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleProcess(row)" v-if="row.status !== 2">处理</el-button>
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

    <el-dialog v-model="dialogVisible" title="处理报修" width="500px">
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="处理状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input v-model="form.remark" type="textarea" :rows="4" placeholder="请输入处理备注" />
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
  status: null
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([
  { id: 1, title: '3号楼电梯故障', content: '电梯门无法正常关闭，存在安全隐患', applicant: '张三', phone: '13800138001', address: '3号楼1单元', createTime: '2024-03-15 10:30', status: 0 },
  { id: 2, title: '5楼水管漏水', content: '厨房水管漏水，需要紧急维修', applicant: '李四', phone: '13800138002', address: '1号楼5层', createTime: '2024-03-15 09:15', status: 1 },
  { id: 3, title: '门禁系统维修', content: '单元门禁刷卡无反应', applicant: '王五', phone: '13800138003', address: '2号楼2单元', createTime: '2024-03-14 16:45', status: 2 }
])

const form = reactive({
  id: null,
  status: 1,
  remark: ''
})

const getStatusType = (status) => {
  const map = { 0: 'danger', 1: 'warning', 2: 'success' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已完成' }
  return map[status] || '未知'
}

const handleSearch = () => {
  page.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.status = null
  handleSearch()
}

const fetchData = async () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
}

const handleProcess = (row) => {
  form.id = row.id
  form.status = row.status === 0 ? 1 : 2
  form.remark = ''
  dialogVisible.value = true
}

const handleView = (row) => {
  // TODO: 查看详情
}

const handleSubmit = async () => {
  submitLoading.value = true
  setTimeout(() => {
    ElMessage.success('处理成功')
    dialogVisible.value = false
    fetchData()
    submitLoading.value = false
  }, 500)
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
