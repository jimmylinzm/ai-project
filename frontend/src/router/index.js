import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Books from '../views/Books.vue'
import Users from '../views/Users.vue'
import Borrow from '../views/Borrow.vue'
import Categories from '../views/Categories.vue'
import MathGame from '../views/MathGame.vue'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/books', name: 'Books', component: Books },
  { path: '/users', name: 'Users', component: Users },
  { path: '/borrow', name: 'Borrow', component: Borrow },
  { path: '/categories', name: 'Categories', component: Categories },
  { path: '/math-game', name: 'MathGame', component: MathGame }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router