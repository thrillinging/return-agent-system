import axios from 'axios'

const API_BASE = 'http://localhost:8080/api'

export const returnAPI = {
  // 提交退货申请
  submitReturn(data) {
    return axios.post(`${API_BASE}/returns/submit`, {
      orderId: data.orderId,
      reason: data.reason,
      condition: data.condition,
      comments: data.comments
    })
  },
  
  // 健康检查
  health() {
    return axios.get(`${API_BASE}/returns/health`)
  }
}