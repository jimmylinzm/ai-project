<template>
  <div id="app">
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
      <div class="container">
        <a class="navbar-brand" href="/">
          <i class="bi bi-book"></i> 图书管理系统
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
          <ul class="navbar-nav">
            <li class="nav-item">
              <router-link class="nav-link" to="/">
                <i class="bi bi-house"></i> 首页
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/books">
                <i class="bi bi-book"></i> 图书管理
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/users">
                <i class="bi bi-people"></i> 用户管理
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/borrow">
                <i class="bi bi-bookmark"></i> 借阅管理
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/categories">
                <i class="bi bi-tags"></i> 分类管理
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/math-game">
                <i class="bi bi-calculator"></i> 数学游戏
              </router-link>
            </li>
          </ul>
        </div>
      </div>
    </nav>
    <div class="container mt-4">
      <router-view />
    </div>
  </div>
</template>

<style>
body {
  background-color: #f8f9fa;
}
.navbar-brand {
  font-size: 1.5rem;
  font-weight: bold;
}
.nav-link {
  font-size: 1.1rem;
}
</style>