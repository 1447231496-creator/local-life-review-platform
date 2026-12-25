<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/api/http'
import { uploadImage } from '@/api/user'

const loading = ref(false)
const banners = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const uploading = ref(false)
const fileInputRef = ref()
const formRef = ref()

const form = reactive({
  title: '',
  imageUrl: '',
  linkUrl: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  title: [
    { required: true, message: '请输入轮播图标题', trigger: 'blur' },
    { max: 100, message: '标题不能超过 100 字', trigger: 'blur' }
  ],
  imageUrl: [{ required: true, message: '请上传轮播图图片', trigger: 'change' }],
  linkUrl: [{ max: 255, message: '跳转地址不能超过 255 字', trigger: 'blur' }],
  sortOrder: [{ required: true, message: '请输入排序值', trigger: 'blur' }]
}

async function loadBanners() {
  loading.value = true
  try {
    const result = await http.get('/admin/banners')
    banners.value = Array.isArray(result.data) ? result.data : []
  } catch {
    banners.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.title = ''
  form.imageUrl = ''
  form.linkUrl = ''
  form.sortOrder =
    banners.value.reduce((max, item) => Math.max(max, item.sortOrder || 0), 0) + 1
  form.status = 1
  dialogVisible.value = true
  formRef.value?.clearValidate?.()
}

function openEdit(row) {
  editingId.value = row.id
  form.title = row.title || ''
  form.imageUrl = row.imageUrl || ''
  form.linkUrl = row.linkUrl || ''
  form.sortOrder = row.sortOrder ?? 0
  form.status = row.status ?? 1
  dialogVisible.value = true
  formRef.value?.clearValidate?.()
}

async function handleFileChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('单张图片不能超过 5MB')
    return
  }

  uploading.value = true
  try {
    const result = await uploadImage(file)
    form.imageUrl = result.data
    formRef.value?.validateField('imageUrl').catch(() => {})
    ElMessage.success('轮播图图片已上传')
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    uploading.value = false
  }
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
      title: form.title.trim(),
      imageUrl: form.imageUrl,
      linkUrl: form.linkUrl.trim() || undefined,
      sortOrder: form.sortOrder,
      status: form.status
    }
    if (editingId.value) {
      await http.put(`/admin/banners/${editingId.value}`, payload)
      ElMessage.success('轮播图已更新')
    } else {
      await http.post('/admin/banners', payload)
      ElMessage.success('轮播图已新增')
    }
    dialogVisible.value = false
    loadBanners()
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function removeBanner(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除轮播图“${row.title}”吗？`,
      '删除轮播图',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await http.delete(`/admin/banners/${row.id}`)
    ElMessage.success('轮播图已删除')
    loadBanners()
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  }
}

onMounted(loadBanners)
</script>

<template>
  <div class="admin-banners">
    <header class="admin-page-heading">
      <div>
        <p class="admin-eyebrow">BANNERS</p>
        <h1>轮播图管理</h1>
        <p class="admin-page-subtitle">管理首页轮播图图片、跳转链接、排序和启用状态。</p>
      </div>
      <el-button type="primary" round @click="openCreate">新增轮播图</el-button>
    </header>

    <section class="admin-panel admin-table-panel">
      <div class="admin-panel-header" style="padding: 18px 18px 0">
        <h2>轮播图列表</h2>
        <small>共 {{ banners.length }} 张</small>
      </div>

      <el-table v-loading="loading" :data="banners" row-key="id" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="图片" width="170">
          <template #default="{ row }">
            <el-image
              :src="row.imageUrl"
              fit="cover"
              class="admin-thumb-wide"
              :preview-src-list="[row.imageUrl]"
              preview-teleported
            />
          </template>
        </el-table-column>
        <el-table-column label="标题" min-width="180">
          <template #default="{ row }">
            <span class="admin-cell-strong">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column label="跳转地址" min-width="200">
          <template #default="{ row }">
            {{ row.linkUrl || '无跳转' }}
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="85" />
        <el-table-column label="状态" width="100">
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
              <el-button size="small" type="danger" plain @click="removeBanner(row)">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑轮播图' : '新增轮播图'"
      width="min(600px, 92vw)"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="100" placeholder="例如：周末咖啡地图" clearable />
        </el-form-item>

        <el-form-item label="轮播图图片" prop="imageUrl">
          <div class="banner-uploader">
            <div v-if="form.imageUrl" class="banner-preview">
              <img :src="form.imageUrl" alt="轮播图预览" />
              <button
                type="button"
                class="remove-preview"
                aria-label="移除图片"
                @click="form.imageUrl = ''"
              >
                ×
              </button>
            </div>
            <button
              type="button"
              class="upload-trigger"
              :disabled="uploading"
              @click="fileInputRef?.click()"
            >
              {{ uploading ? '上传中…' : form.imageUrl ? '更换图片' : '+ 上传图片' }}
            </button>
            <input
              ref="fileInputRef"
              type="file"
              accept="image/*"
              hidden
              @change="handleFileChange"
            />
          </div>
          <p class="field-hint">建议使用 16:9 横版图片，支持 JPG、PNG、WebP。</p>
        </el-form-item>

        <el-form-item label="跳转地址（选填）" prop="linkUrl">
          <el-input
            v-model="form.linkUrl"
            maxlength="255"
            placeholder="站内地址，例如：/merchants?categoryId=1"
            clearable
          />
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
.banner-uploader {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
}

.banner-preview {
  position: relative;
  width: 240px;
  height: 120px;
  overflow: hidden;
  border-radius: 12px;
  background: #f1e9df;
}

.banner-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-preview {
  position: absolute;
  top: 7px;
  right: 7px;
  display: grid;
  width: 24px;
  height: 24px;
  place-items: center;
  border: 0;
  border-radius: 50%;
  color: #fff;
  background: rgba(24, 17, 12, 0.64);
  font-size: 17px;
  line-height: 1;
}

.upload-trigger {
  padding: 10px 16px;
  border: 1px dashed #d8c8bb;
  border-radius: 12px;
  color: #9b8c7e;
  background: #fcf8f3;
  font-size: 13px;
  transition: border-color 0.2s ease, color 0.2s ease;
}

.upload-trigger:hover:not(:disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary-dark);
}

.field-hint {
  margin: 8px 0 0;
  color: #a5988a;
  font-size: 12px;
}
</style>
