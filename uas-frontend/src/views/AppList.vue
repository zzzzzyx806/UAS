<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElPagination, ElMessage, ElMessageBox, ElInputNumber } from 'element-plus'
import { getAppList, addApp, updateApp, deleteApp } from '../api/app'

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const createResultVisible = ref(false)
const createResult = ref(null)

const searchForm = reactive({
  appName: '',
  status: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const form = reactive({
  id: null,
  appName: '',
  callbackUrl: '',
  status: 1,
  remark: ''
})

const statusOptions = [
  { value: '', label: '全部' },
  { value: 1, label: '正常' },
  { value: 0, label: '禁用' }
]

function getStatusTag(status) {
  const config = {
    0: { label: '禁用', type: 'danger' },
    1: { label: '正常', type: 'success' }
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

async function loadData() {
  loading.value = true
  try {
    const res = await getAppList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      appName: searchForm.appName,
      status: searchForm.status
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
  searchForm.appName = ''
  searchForm.status = ''
  pagination.pageNum = 1
  loadData()
}

function handleAdd() {
  isEdit.value = false
  form.id = null
  form.appName = ''
  form.callbackUrl = ''
  form.status = 1
  form.remark = ''
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.id = row.id
  form.appName = row.appName
  form.callbackUrl = row.callbackUrl
  form.status = row.status
  form.remark = row.remark
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.appName) {
    ElMessage.warning('请输入应用名')
    return
  }

  try {
    if (isEdit.value) {
      await updateApp({
        id: form.id,
        appName: form.appName,
        callbackUrl: form.callbackUrl,
        status: form.status,
        remark: form.remark
      })
      ElMessage.success('修改成功')
      dialogVisible.value = false
    } else {
      const res = await addApp({
        appName: form.appName,
        callbackUrl: form.callbackUrl,
        remark: form.remark
      })
      ElMessage.success('新增成功')
      dialogVisible.value = false
      // 显示创建结果（App Secret 仅此一次可见）
      createResult.value = {
        appName: res.data.appName,
        appKey: res.data.appKey,
        appSecret: res.data.appSecret,
        callbackUrl: res.data.callbackUrl
      }
      createResultVisible.value = true
    }
    loadData()
  } catch (error) {
    ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定删除该应用吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteApp(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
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

function copyToClipboard(text) {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制到剪贴板')
  }).catch(() => {
    ElMessage.warning('复制失败，请手动复制')
  })
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="app-list-container">
    <div class="search-bar">
      <ElForm inline :model="searchForm">
        <ElFormItem label="应用名">
          <ElInput v-model="searchForm.appName" placeholder="请输入应用名" style="width: 200px" />
        </ElFormItem>
        <ElFormItem label="状态">
          <ElSelect v-model="searchForm.status" placeholder="请选择状态" style="width: 150px">
            <ElOption v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleSearch">搜索</ElButton>
          <ElButton @click="handleReset">重置</ElButton>
        </ElFormItem>
      </ElForm>
    </div>

    <div class="action-bar">
      <ElButton type="primary" @click="handleAdd">新增应用</ElButton>
    </div>

    <ElTable :data="tableData" :loading="loading">
      <ElTableColumn prop="appName" label="应用名" min-width="150" />
      <ElTableColumn prop="appKey" label="App Key" min-width="200" />
      <ElTableColumn prop="appSecret" label="App Secret" min-width="160">
        <template #default="{ row }">
          <ElTag type="info">{{ row.appSecret }}</ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="callbackUrl" label="回调地址" min-width="220">
        <template #default="{ row }">
          <span class="callback-url">{{ row.callbackUrl || '-' }}</span>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="status" label="状态" width="100">
        <template #default="{ row }">
          <ElTag :type="getStatusTag(row.status).type">
            {{ getStatusTag(row.status).label }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <ElButton type="primary" size="small" @click="handleEdit(row)">编辑</ElButton>
          <ElButton type="danger" size="small" @click="handleDelete(row.id)">删除</ElButton>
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

    <!-- 新增/编辑弹窗 -->
    <ElDialog :title="isEdit ? '编辑应用' : '新增应用'" v-model="dialogVisible" width="500px" @close="dialogVisible = false">
      <ElForm :model="form" label-width="100px">
        <ElFormItem label="应用名" required>
          <ElInput v-model="form.appName" placeholder="请输入应用名" maxlength="50" />
        </ElFormItem>
        <ElFormItem label="回调地址">
          <ElInput v-model="form.callbackUrl" placeholder="请输入回调地址" />
        </ElFormItem>
        <ElFormItem label="状态" v-if="isEdit">
          <ElSelect v-model="form.status" style="width: 100%">
            <ElOption :value="1" label="正常" />
            <ElOption :value="0" label="禁用" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="备注">
          <ElInput v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="200" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSubmit">确定</ElButton>
      </template>
    </ElDialog>

    <!-- 创建成功弹窗（显示完整 App Secret） -->
    <ElDialog title="创建成功" v-model="createResultVisible" width="560px" :close-on-click-modal="false" @close="createResultVisible = false">
      <div class="create-result">
        <ElAlert type="warning" :closable="false" show-icon>
          <template #title>
            <strong>请妥善保管 App Secret！</strong>
          </template>
          <p>App Secret 仅在创建时显示一次，关闭后将不再可见。建议立即复制并保存到安全位置。</p>
        </ElAlert>
        <div class="result-item">
          <label>应用名</label>
          <span>{{ createResult?.appName }}</span>
        </div>
        <div class="result-item">
          <label>App Key</label>
          <div class="result-value">
            <code>{{ createResult?.appKey }}</code>
            <ElButton type="primary" link size="small" @click="copyToClipboard(createResult?.appKey)">复制</ElButton>
          </div>
        </div>
        <div class="result-item">
          <label>App Secret</label>
          <div class="result-value">
            <code class="secret-value">{{ createResult?.appSecret }}</code>
            <ElButton type="primary" link size="small" @click="copyToClipboard(createResult?.appSecret)">复制</ElButton>
          </div>
        </div>
        <div class="result-item">
          <label>回调地址</label>
          <span>{{ createResult?.callbackUrl || '-' }}</span>
        </div>
      </div>
      <template #footer>
        <ElButton type="primary" @click="createResultVisible = false">我已保存，关闭</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.app-list-container {
  padding: 20px;
}

.search-bar {
  margin-bottom: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.action-bar {
  margin-bottom: 20px;
}

.pagination-bar {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.callback-url {
  word-break: break-all;
}

.create-result {
  padding: 10px 0;
}

.create-result .result-item {
  display: flex;
  align-items: flex-start;
  margin-top: 16px;
  padding: 10px 12px;
  background: #fafafa;
  border-radius: 6px;
}

.create-result .result-item label {
  width: 90px;
  flex-shrink: 0;
  font-weight: 600;
  color: #606266;
  line-height: 32px;
}

.create-result .result-item span {
  line-height: 32px;
}

.create-result .result-value {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.create-result .result-value code {
  flex: 1;
  padding: 4px 8px;
  background: #f0f0f0;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  word-break: break-all;
}

.create-result .result-value .secret-value {
  color: #e6a23c;
  font-weight: bold;
}
</style>
