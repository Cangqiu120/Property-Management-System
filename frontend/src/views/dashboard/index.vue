<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in statistics" :key="item.title">
        <el-card class="stat-card">
          <div class="stat-icon" :style="{ background: item.color }">
            <el-icon size="40" color="#fff">
              <component :is="item.icon" />
            </el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">{{ item.title }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近公告</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="notice in recentNotices"
              :key="notice.id"
              :timestamp="notice.createTime"
            >
              {{ notice.title }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>待处理报修</span>
          </template>
          <el-table :data="pendingRepairs" style="width: 100%">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="createTime" label="提交时间" width="180" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button type="primary" link>处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const statistics = ref([
  { title: '总用户数', value: 128, icon: 'UserFilled', color: '#409EFF' },
  { title: '房产数量', value: 256, icon: 'OfficeBuilding', color: '#67C23A' },
  { title: '待处理报修', value: 12, icon: 'Tools', color: '#E6A23C' },
  { title: '本月收入', value: '¥58,000', icon: 'Money', color: '#F56C6C' }
])

const recentNotices = ref([
  { id: 1, title: '关于小区停水通知', createTime: '2024-03-15' },
  { id: 2, title: '电梯维护公告', createTime: '2024-03-14' },
  { id: 3, title: '物业费缴纳提醒', createTime: '2024-03-13' }
])

const pendingRepairs = ref([
  { id: 1, title: '3号楼电梯故障', createTime: '2024-03-15 10:30' },
  { id: 2, title: '5楼水管漏水', createTime: '2024-03-15 09:15' },
  { id: 3, title: '门禁系统维修', createTime: '2024-03-14 16:45' }
])
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-icon {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-title {
  color: #909399;
  font-size: 14px;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
</style>
