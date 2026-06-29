<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElButton, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElPagination, ElMessage, ElDatePicker, ElTable, ElTableColumn, ElDialog } from 'element-plus'
import { getOperationLogList, getOperationLogModules } from '../api/operationLog'

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const modules = ref([])
const detailVisible = ref(false)
const detailData = ref({})

const searchForm = reactive({
  username: '',
  module: '',
  startTime: '',
  endTime: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const operationTypeOptions = [
  { value: '', label: '全部' },
  { value: 'INSERT', label: '新增' },
  { value: 'UPDATE', label: '修改' },
  { value: 'DELETE', label: '删除' },
  { value: 'SELECT', label: '查询' },
  { value: 'LOGIN', label: '登录' },
  { value: 'LOGOUT', label: '登出' },
  { value: 'OTHER', label: '其他' }
]

function getOperationTypeTag(type) {
  const config = {
    INSERT: { label: '新增', type: 'success' },
    UPDATE: { label: '修改', type: 'warning' },
    DELETE: { label: '删除', type: 'danger' },
    SELECT: { label: '查询', type: 'primary' },
    LOGIN: { label: '登录', type: 'info' },
    LOGOUT: { label: '登出', type: 'info' },
    OTHER: { label: '其他', type: 'info' }
  }
  return config[type] || { label: type || '-', type: 'info' }
}

function getStatusTag(status) {
  const config = {
    1: { label: '成功', type: 'success' },
    0: { label: '失败', type: 'danger' }
  }
  return config[status] || { label: '未知', type: 'info' }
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

function formatParams(params) {
  if (!params) return '-'
  try {
    const parsed = JSON.parse(params)
    return JSON.stringify(parsed, null, 2)
  } catch {
    return params
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getOperationLogList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      username: searchForm.username,
      module: searchForm.module,
      startTime: searchForm.startTime,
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

async function loadModules() {
  try {
    const res = await getOperationLogModules()
    modules.value = [{ value: '', label: '全部' }, ...res.data.map(m => ({ value: m, label: m }))]
  } catch (error) {
    console.error('加载模块失败', error)
  }
}

function handleSearch() {
  pagination.pageNum = 1
  loadData()
}

function handleReset() {
  searchForm.username = ''
  searchForm.module = ''
  searchForm.startTime = ''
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

function showDetail(row) {
  detailData.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadData()
  loadModules()
})
</script>

<template>
  <div class="operation-log-container">
    <div class="search-bar">
      <ElForm inline :model="searchForm">
        <ElFormItem label="用户名">
          <ElInput v-model="searchForm.username" placeholder="请输入用户名" style="width: 150px" />
        </ElFormItem>
        <ElFormItem label="模块">
          <ElSelect v-model="searchForm.module" placeholder="请选择模块" style="width: 150px">
            <ElOption v-for="option in modules" :key="option.value" :label="option.label" :value="option.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="时间范围">
          <ElDatePicker
            v-model="searchForm.startTime"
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
      <ElTableColumn prop="module" label="模块" width="120" />
      <ElTableColumn prop="description" label="操作描述" min-width="150" show-overflow-tooltip />
      <ElTableColumn prop="operationType" label="操作类型" width="100">
        <template #default="{ row }">
          <ElTag :type="getOperationTypeTag(row.operationType).type" size="small">
            {{ getOperationTypeTag(row.operationType).label }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="status" label="状态" width="80">
        <template #default="{ row }">
          <ElTag :type="getStatusTag(row.status).type" size="small">
            {{ getStatusTag(row.status).label }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="ip" label="IP地址" width="140" />
      <ElTableColumn prop="duration" label="耗时" width="100">
        <template #default="{ row }">
          {{ row.duration ? row.duration + 'ms' : '-' }}
        </template>
      </ElTableColumn>
      <ElTableColumn prop="createTime" label="操作时间" width="170">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="80" fixed="right">
        <template #default="{ row }">
          <ElButton type="primary" size="small" @click="showDetail(row)">详情</ElButton>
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

    <ElDialog title="操作日志详情" v-model="detailVisible" width="700px">
      <div class="detail-content">
        <div class="detail-row">
          <span class="detail-label">用户名：</span>
          <span class="detail-value">{{ detailData.username || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">模块：</span>
          <span class="detail-value">{{ detailData.module || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">操作描述：</span>
          <span class="detail-value">{{ detailData.description || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">请求方法：</span>
          <span class="detail-value">{{ detailData.method || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">请求URL：</span>
          <span class="detail-value">{{ detailData.url || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">请求方式：</span>
          <span class="detail-value">{{ detailData.requestMethod || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">IP地址：</span>
          <span class="detail-value">{{ detailData.ip || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">执行时长：</span>
          <span class="detail-value">{{ detailData.duration ? detailData.duration + 'ms' : '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">状态：</span>
          <span class="detail-value">
            <ElTag :type="getStatusTag(detailData.status).type" size="small">
              {{ getStatusTag(detailData.status).label }}
            </ElTag>
          </span>
        </div>
        <div class="detail-row" v-if="detailData.errorMsg">
          <span class="detail-label">错误信息：</span>
          <span class="detail-value error">{{ detailData.errorMsg }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">请求参数：</span>
          <pre class="detail-pre">{{ formatParams(detailData.params) }}</pre>
        </div>
      </div>
    </ElDialog>
  </div>
</template>

<style scoped>
.operation-log-container {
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

.detail-content {
  padding: 10px;
}

.detail-row {
  display: flex;
  margin-bottom: 12px;
  line-height: 1.6;
}

.detail-label {
  flex-shrink: 0;
  width: 100px;
  color: #606266;
  font-weight: 500;
}

.detail-value {
  flex: 1;
  color: #303133;
  word-break: break-all;
}

.detail-value.error {
  color: #F56C6C;
}

.detail-pre {
  flex: 1;
  margin: 0;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  overflow-x: auto;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
