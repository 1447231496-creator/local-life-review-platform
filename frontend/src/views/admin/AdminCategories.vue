<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/api/http'

const loading = ref(false)
const categories = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref()

const form = reactive({
  name: '',
  icon: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称不能超过 50 字', trigger: 'blur' }
  ],
  icon: [{ max: 50, message: '图标不能超过 50 个字', trigger: 'blur' }],
  sortOrder: [{ required: true, message: '请输入排序值', trigger: 'blur' }]
}

async function loadCategories() {
  loading.value = true
  try {
    const result = await http.get('/admin/categories')
    categories.value = Array.isArray(result.data) ? result.data : []
  } catch {
    categories.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.name = ''
  form.icon = ''
  form.sortOrder =
    categories.value.reduce((max, item) => Math.max(max, item.sortOrder || 0), 0) + 1
  form.status = 1
  dialogVisible.value = true
  formRef.value?.clearValidate?.()
}

function openEdit(row) {
  editingId.value = row.id
  form.name = row.name || ''
  form.icon = row.icon || ''
  form.sortOrder = row.sortOrder ?? 0
  form.status = row.status ?? 1
  dialogVisible.value = true
  formRef.value?.clearValidate?.()
}

async function submit() {
  if (saving.value || !formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    const payload = {
      name: form.name.trim(),
      icon: form.icon.trim() || undefined,
      sortOrder: form.sortOrder,
      status: form.status
    }
    if (editingId.value) {
      await http.put(`/admin/categories/${editingId.value}`, payload)
      ElMessage.success('分类已更新')
    } else {
      await http.post('/admin/categories', payload)
      ElMessage.success('分类已新增')
    }
    dialogVisible.value = false
    loadCategories()
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function removeCategory(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除分类“${row.name}”吗？分类下存在商家时无法删除。`,
      '删除分类',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await http.delete(`/admin/categories/${row.id}`)
    ElMessage.success('分类已删除')
    loadCategories()
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  }
}

onMounted(loadCategories)
</script>

<template>
  <div class="admin-categories">
    <header class="admin-page-heading">
      <div>
        <p class="admin-eyebrow">CATEGORIES</p>
        <h1>分类管理</h1>
        <p class="admin-page-subtitle">维护商家分类名称、图标、排序和启用状态。</p>
      </div>
      <el-button type="primary" round @click="openCreate">新增分类</el-button>
    </header>

    <section class="admin-panel admin-table-panel">
      <div class="admin-panel-header" style="padding: 18px 18px 0">
        <h2>分类列表</h2>
        <small>共 {{ categories.length }} 个分类</small>
      </div>

      <el-table v-loading="loading" :data="categories" row-key="id" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="图标" width="90">
          <template #default="{ row }">
            <span class="category-icon">{{ row.icon || '🏷️' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="分类名称" min-width="180" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light" round>
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <div class="admin-row-actions">
              <el-button size="small" @click="openEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" plain @click="removeCategory(row)">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="min(480px, 92vw)"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="50" placeholder="例如：美食" clearable />
        </el-form-item>
        <el-form-item label="图标（选填）" prop="icon">
          <el-input v-model="form.icon" maxlength="50" placeholder="例如：🍜 或 🏷️" clearable />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="停用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.category-icon {
  display: inline-grid;
  width: 36px;
  height: 36px;
  place-items: center;
  border-radius: 10px;
  background: #fff4ed;
  font-size: 20px;
}
</style>
