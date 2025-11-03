import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import WordDetail from '../views/WordDetail.vue'
import History from '../views/History.vue'
import Favorites from '../views/Favorites.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/word/:term',
    name: 'WordDetail',
    component: WordDetail,
    props: true
  },
  {
    path: '/history',
    name: 'History',
    component: History
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: Favorites
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router