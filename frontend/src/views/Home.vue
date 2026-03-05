<template>
  <div class="home">
    <div class="row">
      <div class="col-md-4">
        <div class="card text-center mb-4">
          <div class="card-body">
            <i class="bi bi-book fs-1 text-primary"></i>
            <h3 class="card-title mt-3">图书管理</h3>
            <p class="card-text">管理系统中的所有图书信息</p>
            <router-link to="/books" class="btn btn-primary">进入</router-link>
          </div>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card text-center mb-4">
          <div class="card-body">
            <i class="bi bi-people fs-1 text-success"></i>
            <h3 class="card-title mt-3">用户管理</h3>
            <p class="card-text">管理系统中的所有用户信息</p>
            <router-link to="/users" class="btn btn-success">进入</router-link>
          </div>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card text-center mb-4">
          <div class="card-body">
            <i class="bi bi-bookmark fs-1 text-warning"></i>
            <h3 class="card-title mt-3">借阅管理</h3>
            <p class="card-text">管理图书借阅和归还</p>
            <router-link to="/borrow" class="btn btn-warning">进入</router-link>
          </div>
        </div>
      </div>
    </div>
    <div class="row">
      <div class="col-md-6">
        <div class="card text-center mb-4">
          <div class="card-body">
            <i class="bi bi-tags fs-1 text-info"></i>
            <h3 class="card-title mt-3">分类管理</h3>
            <p class="card-text">管理图书分类信息</p>
            <router-link to="/categories" class="btn btn-info">进入</router-link>
          </div>
        </div>
      </div>
      <div class="col-md-6">
        <div class="card text-center mb-4">
          <div class="card-body">
            <i class="bi bi-calculator fs-1 text-secondary"></i>
            <h3 class="card-title mt-3">数学游戏</h3>
            <p class="card-text">有趣的数学益智游戏</p>
            <router-link to="/math-game" class="btn btn-secondary">开始游戏</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Home'
}
</script>

<style scoped>
.card {
  transition: transform 0.2s;
}
.card:hover {
  transform: translateY(-5px);
}
</style>