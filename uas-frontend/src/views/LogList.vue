<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElButton, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElPagination, ElMessage, ElDatePicker } from 'element-plus'
import { getLoginLogList } from '../api/loginLog'

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const searchForm = reactive({
  loginType: '',
  beginTime: '',
  endTime: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const loginTypeOptions = [
  { value: '', label: '全部' },
  { value: 'password', label: '密码登录' },
  { value: 'sms', label: '短信登录' },
  { value: 'enterprise', label: '企业登录' }
]

function getLoginTypeTag(type) {
  const config = {
    password: { label: '密码登录', type: 'primary' },
    sms: { label: '短信登录', type: 'success' },
    enterprise: { label: '企业登录', type: 'warning' }
  }
  return config[type] || { label: type || '-', type: 'info' }
}

function formatDate(date) {
  if (!date) return '-'
  try {
    const dateStr = String(date).replace(' ', 'T')
    const d = new Date(dateStr)
    if (isNaN(d.getTime())) {
      return date
    }
    return d.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
  } catch (e) {
    return date
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getLoginLogList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      loginType: searchForm.loginType,
      beginTime: searchForm.beginTime,
      endTime: searchForm.endTime
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.pageNum = 1
  loadData()
}

function handleReset() {
  searchForm.loginType = ''
  searchForm.beginTime = ''
  searchForm.endTime = ''
  pagination.pageNum = 1
  loadData()
}

function handleSizeChange(val) {
  pagination.pageSize = val
  pagination.pageNum = 1
  loadData()
}

function handleCurrentChange(val) {
  pagination.pageNum = val
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="log-list-container">
    <div class="search-bar">
      <ElForm inline :model="searchForm">
        <ElFormItem label="登录方式">
          <ElSelect v-model="searchForm.loginType" placeholder="请选择登录方式" style="width: 150px">
            <ElOption v-for="option in loginTypeOptions" :key="option.value" :label="option.label" :value="option.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="时间范围">
          <ElDatePicker
            v-model="searchForm.beginTime"
            type="datetime"
            placeholder="开始时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 180px"
          />
          <span class="date-separator">至</span>
          <ElDatePicker
            v-model="searchForm.endTime"
            type="datetime"
            placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 180px"
          />
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleSearch">搜索</ElButton>
          <ElButton @click="handleReset">重置</ElButton>
        </ElFormItem>
      </ElForm>
    </div>

    <ElTable :data="tableData" :loading="loading">
      <ElTableColumn prop="username" label="用户名" width="120" />
      <ElTableColumn prop="loginType" label="登录方式" width="120">
        <template #default="{ row }">
          <ElTag :type="getLoginTypeTag(row.loginType).type" size="small">
            {{ getLoginTypeTag(row.loginType).label }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="ip" label="IP地址" width="160" />
      <ElTableColumn prop="createTime" label="登录时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </ElTableColumn>
    </ElTable>

    <div class="pagination-bar">
      <ElPagination
        :current-page="pagination.pageNum"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<style scoped>
.log-list-container {
  padding: 20px;
}

.search-bar {
  margin-bottom: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.pagination-bar {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.date-separator {
  margin: 0 8px;
  color: #909399;
}
</style>
