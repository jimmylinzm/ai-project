<template>
  <div class="books">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-book"></i> 图书管理</h2>
      <button class="btn btn-primary" @click="showAddModal = true">
        <i class="bi bi-plus-lg"></i> 添加图书
      </button>
    </div>

    <div class="mb-3">
      <input type="text" class="form-control" v-model="searchKeyword" placeholder="搜索图书..." @keyup.enter="searchBooks">
    </div>

    <div class="table-responsive">
      <table class="table table-striped table-hover">
        <thead class="table-dark">
          <tr>
            <th>ID</th>
            <th>书名</th>
            <th>作者</th>
            <th>ISBN</th>
            <th>分类</th>
            <th>库存</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="book in books" :key="book.id">
            <td>{{ book.id }}</td>
            <td>{{ book.title }}</td>
            <td>{{ book.author }}</td>
            <td>{{ book.isbn }}</td>
            <td>{{ book.categoryName || '无分类' }}</td>
            <td>{{ book.quantity }}</td>
            <td>
              <button class="btn btn-sm btn-warning me-1" @click="editBook(book)">
                <i class="bi bi-pencil"></i>
              </button>
              <button class="btn btn-sm btn-danger" @click="deleteBook(book.id)">
                <i class="bi bi-trash"></i>
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 添加/编辑图书模态框 -->
    <div class="modal" :class="{ show: showAddModal || showEditModal }" style="display: block;" v-if="showAddModal || showEditModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">{{ showAddModal ? '添加图书' : '编辑图书' }}</h5>
            <button type="button" class="btn-close" @click="closeModal"></button>
          </div>
          <div class="modal-body">
            <form>
              <div class="mb-3">
                <label class="form-label">书名</label>
                <input type="text" class="form-control" v-model="currentBook.title" required>
              </div>
              <div class="mb-3">
                <label class="form-label">作者</label>
                <input type="text" class="form-control" v-model="currentBook.author" required>
              </div>
              <div class="mb-3">
                <label class="form-label">ISBN</label>
                <input type="text" class="form-control" v-model="currentBook.isbn" required>
              </div>
              <div class="mb-3">
                <label class="form-label">分类ID</label>
                <input type="number" class="form-control" v-model="currentBook.categoryId">
              </div>
              <div class="mb-3">
                <label class="form-label">库存数量</label>
                <input type="number" class="form-control" v-model="currentBook.quantity" required>
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">取消</button>
            <button type="button" class="btn btn-primary" @click="saveBook">保存</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Books',
  data() {
    return {
      books: [],
      searchKeyword: '',
      showAddModal: false,
      showEditModal: false,
      currentBook: {}
    }
  },
  mounted() {
    this.loadBooks()
  },
  methods: {
    async loadBooks() {
      try {
        const response = await axios.get('/api/books')
        this.books = response.data
      } catch (error) {
        console.error('加载图书失败:', error)
      }
    },
    async searchBooks() {
      try {
        const response = await axios.get(`/api/books/search?keyword=${this.searchKeyword}`)
        this.books = response.data
      } catch (error) {
        console.error('搜索失败:', error)
      }
    },
    async saveBook() {
      try {
        if (this.showAddModal) {
          await axios.post('/api/books', this.currentBook)
        } else {
          await axios.put(`/api/books/${this.currentBook.id}`, this.currentBook)
        }
        this.closeModal()
        this.loadBooks()
      } catch (error) {
        console.error('保存图书失败:', error)
      }
    },
    async deleteBook(id) {
      if (confirm('确定要删除这本书吗？')) {
        try {
          await axios.delete(`/api/books/${id}`)
          this.loadBooks()
        } catch (error) {
          console.error('删除图书失败:', error)
        }
      }
    },
    editBook(book) {
      this.currentBook = { ...book }
      this.showEditModal = true
    },
    closeModal() {
      this.showAddModal = false
      this.showEditModal = false
      this.currentBook = {}
    }
  }
}
</script>

<style scoped>
.modal.show {
  display: block;
}
</style>