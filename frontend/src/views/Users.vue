<template>
  <div class="users">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-people"></i> 用户管理</h2>
      <button class="btn btn-primary" @click="showAddModal = true">
        <i class="bi bi-plus-lg"></i> 添加用户
      </button>
    </div>

    <div class="table-responsive">
      <table class="table table-striped table-hover">
        <thead class="table-dark">
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>邮箱</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.email }}</td>
            <td>
              <button class="btn btn-sm btn-warning me-1" @click="editUser(user)">
                <i class="bi bi-pencil"></i>
              </button>
              <button class="btn btn-sm btn-danger" @click="deleteUser(user.id)">
                <i class="bi bi-trash"></i>
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 添加/编辑用户模态框 -->
    <div class="modal" :class="{ show: showAddModal || showEditModal }" style="display: block;" v-if="showAddModal || showEditModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">{{ showAddModal ? '添加用户' : '编辑用户' }}</h5>
            <button type="button" class="btn-close" @click="closeModal"></button>
          </div>
          <div class="modal-body">
            <form>
              <div class="mb-3">
                <label class="form-label">用户名</label>
                <input type="text" class="form-control" v-model="currentUser.username" required>
              </div>
              <div class="mb-3">
                <label class="form-label">邮箱</label>
                <input type="email" class="form-control" v-model="currentUser.email" required>
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">取消</button>
            <button type="button" class="btn btn-primary" @click="saveUser">保存</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Users',
  data() {
    return {
      users: [],
      showAddModal: false,
      showEditModal: false,
      currentUser: {}
    }
  },
  mounted() {
    this.loadUsers()
  },
  methods: {
    async loadUsers() {
      try {
        const response = await axios.get('/api/users')
        this.users = response.data
      } catch (error) {
        console.error('加载用户失败:', error)
      }
    },
    async saveUser() {
      try {
        if (this.showAddModal) {
          await axios.post('/api/users', this.currentUser)
        } else {
          await axios.put(`/api/users/${this.currentUser.id}`, this.currentUser)
        }
        this.closeModal()
        this.loadUsers()
      } catch (error) {
        console.error('保存用户失败:', error)
      }
    },
    async deleteUser(id) {
      if (confirm('确定要删除这个用户吗？')) {
        try {
          await axios.delete(`/api/users/${id}`)
          this.loadUsers()
        } catch (error) {
          console.error('删除用户失败:', error)
        }
      }
    },
    editUser(user) {
      this.currentUser = { ...user }
      this.showEditModal = true
    },
    closeModal() {
      this.showAddModal = false
      this.showEditModal = false
      this.currentUser = {}
    }
  }
}
</script>

<style scoped>
.modal.show {
  display: block;
}
</style>