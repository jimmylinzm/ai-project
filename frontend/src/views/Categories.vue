<template>
  <div class="categories">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-tags"></i> 分类管理</h2>
      <button class="btn btn-primary" @click="showAddModal = true">
        <i class="bi bi-plus-lg"></i> 添加分类
      </button>
    </div>

    <div class="table-responsive">
      <table class="table table-striped table-hover">
        <thead class="table-dark">
          <tr>
            <th>ID</th>
            <th>分类名称</th>
            <th>描述</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="category in categories" :key="category.id">
            <td>{{ category.id }}</td>
            <td>{{ category.name }}</td>
            <td>{{ category.description || '-' }}</td>
            <td>
              <button class="btn btn-sm btn-warning me-1" @click="editCategory(category)">
                <i class="bi bi-pencil"></i>
              </button>
              <button class="btn btn-sm btn-danger" @click="deleteCategory(category.id)">
                <i class="bi bi-trash"></i>
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 添加/编辑分类模态框 -->
    <div class="modal" :class="{ show: showAddModal || showEditModal }" style="display: block;" v-if="showAddModal || showEditModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">{{ showAddModal ? '添加分类' : '编辑分类' }}</h5>
            <button type="button" class="btn-close" @click="closeModal"></button>
          </div>
          <div class="modal-body">
            <form>
              <div class="mb-3">
                <label class="form-label">分类名称</label>
                <input type="text" class="form-control" v-model="currentCategory.name" required>
              </div>
              <div class="mb-3">
                <label class="form-label">描述</label>
                <textarea class="form-control" v-model="currentCategory.description" rows="3"></textarea>
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">取消</button>
            <button type="button" class="btn btn-primary" @click="saveCategory">保存</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Categories',
  data() {
    return {
      categories: [],
      showAddModal: false,
      showEditModal: false,
      currentCategory: {}
    }
  },
  mounted() {
    this.loadCategories()
  },
  methods: {
    async loadCategories() {
      try {
        const response = await axios.get('/api/categories')
        this.categories = response.data
      } catch (error) {
        console.error('加载分类失败:', error)
      }
    },
    async saveCategory() {
      try {
        if (this.showAddModal) {
          await axios.post('/api/categories', this.currentCategory)
        } else {
          await axios.put(`/api/categories/${this.currentCategory.id}`, this.currentCategory)
        }
        this.closeModal()
        this.loadCategories()
      } catch (error) {
        console.error('保存分类失败:', error)
      }
    },
    async deleteCategory(id) {
      if (confirm('确定要删除这个分类吗？')) {
        try {
          await axios.delete(`/api/categories/${id}`)
          this.loadCategories()
        } catch (error) {
          console.error('删除分类失败:', error)
        }
      }
    },
    editCategory(category) {
      this.currentCategory = { ...category }
      this.showEditModal = true
    },
    closeModal() {
      this.showAddModal = false
      this.showEditModal = false
      this.currentCategory = {}
    }
  }
}
</script>

<style scoped>
.modal.show {
  display: block;
}
</style>