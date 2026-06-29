<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElTable, ElTableColumn, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElPagination, ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, addUser, updateUser, deleteUser } from '../api/user'

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const selectedIds = ref([])

const searchForm = reactive({
  phone: '',
  status: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const form = reactive({
  id: null,
  username: '',
  phone: '',
  password: '',
  nickname: '',
  email: '',
  userType: 1
})

const statusOptions = [
  { value: '', label: '全部' },
  { value: 1, label: '正常' },
  { value: 0, label: '禁用' }
]

function desensitizePhone(phone) {
  if (!phone || phone.length < 11) return phone
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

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
    // 兼容 "yyyy-MM-dd HH:mm:ss" 格式，替换空格为 T 转 ISO 标准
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
    const res = await getUserList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      phone: searchForm.phone,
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
  searchForm.phone = ''
  searchForm.status = ''
  pagination.pageNum = 1
  loadData()
}

function handleAdd() {
  isEdit.value = false
  form.id = null
  form.username = ''
  form.phone = ''
  form.password = ''
  form.nickname = ''
  form.email = ''
  form.userType = 1
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.id = row.id
  form.username = row.username
  form.phone = row.phone
  form.password = ''
  form.nickname = row.nickname
  form.email = row.email
  form.userType = row.userType
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.username) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (!isEdit.value && !form.password) {
    ElMessage.warning('请输入密码')
    return
  }

  try {
    if (isEdit.value) {
      await updateUser({
        id: form.id,
        username: form.username,
        phone: form.phone,
        password: form.password,
        nickname: form.nickname,
        email: form.email,
        userType: form.userType
      })
      ElMessage.success('修改成功')
    } else {
      await addUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        phone: form.phone,
        email: form.email,
        userType: form.userType,
        status: 1
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定删除该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteUser(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的用户')
    return
  }

  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 个用户吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    for (const id of selectedIds.value) {
      await deleteUser(id)
    }
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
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

function handleSelectionChange(val) {
  selectedIds.value = val.map(item => item.id)
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="user-list-container">
    <div class="search-bar">
      <ElForm inline :model="searchForm">
        <ElFormItem label="手机号">
          <ElInput v-model="searchForm.phone" placeholder="请输入手机号" style="width: 200px" />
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
      <ElButton type="primary" @click="handleAdd">新增</ElButton>
      <ElButton type="danger" @click="handleBatchDelete" :disabled="selectedIds.length === 0">批量删除</ElButton>
    </div>

    <ElTable :data="tableData" :loading="loading" @selection-change="handleSelectionChange">
      <ElTableColumn type="selection" width="50" />
      <ElTableColumn prop="username" label="用户名" />
      <ElTableColumn prop="phone" label="手机号">
        <template #default="{ row }">
          {{ desensitizePhone(row.phone) }}
        </template>
      </ElTableColumn>
      <ElTableColumn prop="nickname" label="姓名" />
      <ElTableColumn prop="userType" label="用户类型">
        <template #default="{ row }">
          <ElTag :type="row.userType === 0 ? 'danger' : 'info'">
            {{ row.userType === 0 ? '管理员' : '普通用户' }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="status" label="状态">
        <template #default="{ row }">
          <ElTag :type="getStatusTag(row.status).type">
            {{ getStatusTag(row.status).label }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="createTime" label="创建时间">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="150">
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

    <ElDialog :title="isEdit ? '编辑用户' : '新增用户'" v-model="dialogVisible" @close="dialogVisible = false">
      <ElForm :model="form" label-width="80px">
        <ElFormItem label="用户名">
          <ElInput v-model="form.username" placeholder="请输入用户名" />
        </ElFormItem>
        <ElFormItem label="手机号">
          <ElInput v-model="form.phone" placeholder="请输入手机号" />
        </ElFormItem>
        <ElFormItem label="密码" v-if="!isEdit">
          <ElInput v-model="form.password" type="password" placeholder="请输入密码" />
        </ElFormItem>
        <ElFormItem label="姓名">
          <ElInput v-model="form.nickname" placeholder="请输入姓名" />
        </ElFormItem>
        <ElFormItem label="用户类型">
          <ElSelect v-model="form.userType" style="width: 100%">
            <ElOption :value="0" label="管理员" />
            <ElOption :value="1" label="普通用户" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="证件号">
          <ElInput v-model="form.email" placeholder="请输入证件号" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSubmit">确定</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.user-list-container {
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
</style>