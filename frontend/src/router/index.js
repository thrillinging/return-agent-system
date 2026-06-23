import Vue from 'vue'
import VueRouter from 'vue-router'
import ReturnForm from '@/views/ReturnForm.vue'
import ReturnList from '@/views/ReturnList.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    redirect: '/return-form'
  },
  {
    path: '/return-form',
    name: 'ReturnForm',
    component: ReturnForm,
    meta: { title: '提交退货申请' }
  },
  {
    path: '/return-list',
    name: 'ReturnList',
    component: ReturnList,
    meta: { title: '退货单查询' }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router