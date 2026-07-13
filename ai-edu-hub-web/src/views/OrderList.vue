<template>
  <div class="min-h-screen bg-gray-50">
    <AppHeader />
    <div class="max-w-4xl mx-auto px-4 py-6">
      <h2 class="text-xl font-bold mb-6">我的订单</h2>
      <el-table :data="orders" v-loading="loading" stripe>
        <el-table-column prop="id" label="订单ID" width="80" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="{ row }">
            <span class="text-orange-500 font-bold">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 'UNPAID'" type="danger" size="small" @click="handleCancel(row.id)">
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'

const orders = ref([])
const loading = ref(false)

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.list()
    orders.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleCancel = async (id) => {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await orderApi.cancel(id)
  ElMessage.success('订单已取消')
  fetchOrders()
}

const statusType = (status) => ({ UNPAID: 'warning', PAID: 'success', CANCELLED: 'info' }[status] || 'info')
const statusText = (status) => ({ UNPAID: '待支付', PAID: '已支付', CANCELLED: '已取消' }[status] || status)

onMounted(fetchOrders)
</script>
