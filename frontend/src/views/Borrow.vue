<template>
  <div class="borrow">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-bookmark"></i> 借阅管理</h2>
      <button class="btn btn-primary" @click="showBorrowModal = true">
        <i class="bi bi-plus-lg"></i> 借书
      </button>
    </div>

    <div class="table-responsive">
      <table class="table table-striped table-hover">
        <thead class="table-dark">
          <tr>
            <th>ID</th>
            <th>用户</th>
            <th>图书</th>
            <th>借阅日期</th>
            <th>应还日期</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="record in borrowRecords" :key="record.id">
            <td>{{ record.id }}</td>
            <td>{{ record.userName }}</td>
            <td>{{ record.bookTitle }}</td>
            <td>{{ formatDate(record.borrowDate) }}</td>
            <td>{{ formatDate(record.dueDate) }}</td>
            <td>
              <span class="badge" :class="record.returned ? 'bg-success' : 'bg-warning'">
                {{ record.returned ? '已归还' : '借阅中' }}
              </span>
            </td>
            <td>
              <button v-if="!record.returned" class="btn btn-sm btn-success" @click="returnBook(record.id)">
                <i class="bi bi-check-circle"></i> 还书
              </button>
              <button class="btn btn-sm btn-danger ms-1" @click="deleteRecord(record.id)">
                <i class="bi bi-trash"></i>
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 借书模态框 -->
    <div class="modal" :class="{ show: showBorrowModal }" style="display: block;" v-if="showBorrowModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">借书</h5>
            <button type="button" class="btn-close" @click="closeModal"></button>
          </div>
          <div class="modal-body">
            <form>
              <div class="mb-3">
                <label class="form-label">用户ID</label>
                <input type="number" class="form-control" v-model="borrowForm.userId" required>
              </div>
              <div class="mb-3">
                <label class="form-label">图书ID</label>
                <input type="number" class="form-control" v-model="borrowForm.bookId" required>
              </div>
              <div class="mb-3">
                <label class="form-label">借阅天数</label>
                <input type="number" class="form-control" v-model="borrowForm.borrowDays" value="30">
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">取消</button>
            <button type="button" class="btn btn-primary" @click="borrowBook">借书</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Borrow',
  data() {
    return {
      borrowRecords: [],
      showBorrowModal: false,
      borrowForm: {
        userId: null,
        bookId: null,
        borrowDays: 30
      }
    }
  },
  mounted() {
    this.loadBorrowRecords()
  },
  methods: {
    async loadBorrowRecords() {
      try {
        const response = await axios.get('/api/borrow')
        this.borrowRecords = response.data
      } catch (error) {
        console.error('加载借阅记录失败:', error)
      }
    },
    async borrowBook() {
      try {
        await axios.post('/api/borrow', null, {
          params: {
            userId: this.borrowForm.userId,
            bookId: this.borrowForm.bookId,
            borrowDays: this.borrowForm.borrowDays
          }
        })
        this.closeModal()
        this.loadBorrowRecords()
      } catch (error) {
        console.error('借书失败:', error)
        alert('借书失败: ' + (error.response?.data || error.message))
      }
    },
    async returnBook(id) {
      try {
        await axios.put(`/api/borrow/${id}/return`)
        this.loadBorrowRecords()
      } catch (error) {
        console.error('还书失败:', error)
      }
    },
    async deleteRecord(id) {
      if (confirm('确定要删除这条借阅记录吗？')) {
        try {
          await axios.delete(`/api/borrow/${id}`)
          this.loadBorrowRecords()
        } catch (error) {
          console.error('删除记录失败:', error)
        }
      }
    },
    formatDate(dateString) {
      if (!dateString) return '-'
      return new Date(dateString).toLocaleDateString('zh-CN')
    },
    closeModal() {
      this.showBorrowModal = false
      this.borrowForm = { userId: null, bookId: null, borrowDays: 30 }
    }
  }
}
</script>

<style scoped>
.modal.show {
  display: block;
}
</style>