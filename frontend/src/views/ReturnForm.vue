<template>
  <div class="return-form-container">
    <Card shadow class="return-form-card">
      <p slot="title" class="card-title">
        <Icon type="ios-checkmark-circle"></Icon>
        提交退货申请
      </p>
      
      <Form ref="form" :model="formData" :rules="rules" :label-width="100">
        <!-- 订单选择 -->
        <FormItem label="选择订单" prop="orderId">
          <Select 
            v-model="formData.orderId" 
            placeholder="请选择订单"
            @on-change="onOrderSelected"
          >
            <Option value="ORD-001">ORD-001 (跑步鞋 - 2026-06-21收货)</Option>
            <Option value="ORD-002">ORD-002 (T恤 - 2026-05-16收货)</Option>
            <Option value="ORD-003">ORD-003 (短裤 - 2026-04-12收货)</Option>
          </Select>
        </FormItem>

        <!-- 订单信息显示 -->
        <FormItem v-if="selectedOrder" label="订单信息">
          <div class="order-info">
            <p><strong>商品:</strong> {{ selectedOrder.name }}</p>
            <p><strong>价格:</strong> ¥{{ selectedOrder.price }}</p>
            <p><strong>收货日期:</strong> {{ selectedOrder.deliveryDate }}</p>
            <p><strong>退货政策:</strong> {{ selectedOrder.policy }}</p>
          </div>
        </FormItem>

        <!-- 退货原因 -->
        <FormItem label="退货原因" prop="reason">
          <Input
            v-model="formData.reason"
            type="textarea"
            placeholder="请详细说明退货原因..."
            :rows="4"
          ></Input>
        </FormItem>

        <!-- 商品状态 -->
        <FormItem label="商品状态" prop="condition">
          <RadioGroup v-model="formData.condition">
            <Radio label="未使用">
              <span>未使用</span>
            </Radio>
            <Radio label="穿过">
              <span>穿过（无明显损伤）</span>
            </Radio>
            <Radio label="有损伤">
              <span>有明显损伤</span>
            </Radio>
          </RadioGroup>
        </FormItem>

        <!-- 备注 -->
        <FormItem label="备注" prop="comments">
          <Input
            v-model="formData.comments"
            type="textarea"
            placeholder="其他说明..."
            :rows="3"
          ></Input>
        </FormItem>

        <!-- 按钮组 -->
        <FormItem>
          <Button 
            type="primary" 
            size="large"
            :loading="loading"
            @click="handleSubmit"
            class="btn-submit"
          >
            <Icon type="ios-cloud-upload-outline"></Icon>
            提交申请
          </Button>
          <Button 
            @click="handleReset"
            class="btn-reset"
          >
            <Icon type="ios-refresh-outline"></Icon>
            清空表单
          </Button>
        </FormItem>
      </Form>

      <!-- 结果显示 -->
      <Collapse v-if="result" style="margin-top: 20px;">
        <Panel header="处理结果" class="result-panel">
          <div :class="['result-container', result.code === 200 ? 'success' : 'error']">
            <Icon 
              :type="result.code === 200 ? 'ios-checkmark-circle' : 'ios-close-circle'"
              :style="{ fontSize: '32px', marginRight: '10px' }"
            ></Icon>
            <div>
              <p class="result-title">{{ result.message }}</p>
              <div v-if="result.data" class="result-details">
                <p><strong>退货单号:</strong> {{ result.data.returnId }}</p>
                <p><strong>退款金额:</strong> ¥{{ result.data.refundAmount }}</p>
                <p><strong>收货截止:</strong> {{ result.data.returnDeadline }}</p>
                <p><strong>物流单号:</strong> {{ result.data.trackingNumber }}</p>
                <p><strong>收货地址:</strong> {{ result.data.returnAddress }}</p>
              </div>
            </div>
          </div>
        </Panel>
      </Collapse>
    </Card>

    <!-- 日志输出 -->
    <Card shadow class="log-card" style="margin-top: 20px;">
      <p slot="title" class="card-title">
        <Icon type="document-text"></Icon>
        处理日志
      </p>
      <div class="log-output">
        <div 
          v-for="(log, index) in logs" 
          :key="index"
          :class="['log-item', log.type]"
        >
          <span class="log-icon">{{ log.icon }}</span>
          <span class="log-message">{{ log.message }}</span>
        </div>
      </div>
      <Button 
        type="default" 
        @click="clearLogs"
        style="margin-top: 10px;"
      >
        清除日志
      </Button>
    </Card>
  </div>
</template>

<script>
import { returnAPI } from '@/api/returnService'

export default {
  name: 'ReturnForm',
  data() {
    return {
      formData: {
        orderId: '',
        reason: '穿了一次不合脚',
        condition: '穿过',
        comments: ''
      },
      rules: {
        orderId: [
          { required: true, message: '请选择订单', trigger: 'change' }
        ],
        reason: [
          { required: true, message: '请填写退货原因', trigger: 'blur' },
          { min: 5, message: '原因不少于5个字符', trigger: 'blur' }
        ],
        condition: [
          { required: true, message: '请选择商品状态', trigger: 'change' }
        ]
      },
      loading: false,
      result: null,
      logs: [],
      selectedOrder: null,
      orders: {
        'ORD-001': { name: '跑步鞋', price: 599, deliveryDate: '2026-06-21', policy: '7天无理由退货' },
        'ORD-002': { name: 'T恤', price: 199, deliveryDate: '2026-05-16', policy: '7天无理由退货' },
        'ORD-003': { name: '短裤', price: 299, deliveryDate: '2026-04-12', policy: '7天无理由退货' }
      }
    }
  },
  methods: {
    onOrderSelected() {
      this.selectedOrder = this.orders[this.formData.orderId]
      this.addLog('订单信息已加载', 'info', 'ℹ️')
    },
    
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) {
          this.$Message.error('请填写完整的表单信息')
          return
        }

        this.result = null
        this.clearLogs()
        this.loading = true

        this.addLog('🚀 开始处理退货申请...', 'info', '🚀')
        this.addLog('═════════════════════════════════════════════', 'info', '═')

        returnAPI.submitReturn(this.formData)
          .then(response => {
            const { data } = response
            
            if (data.code === 200) {
              this.result = data
              this.addLog('✓ 第1步: AI意图识别', 'success', '✓')
              this.addLog('✓ 第2步: 信息提取', 'success', '✓')
              this.addLog('✓ 第3步: 规则校验', 'success', '✓')
              this.addLog('✓ 第4步: 生成退货单', 'success', '✓')
              this.addLog('✓ 第5步: 收货模拟', 'success', '✓')
              this.addLog('✓ 第6步: 处理退款', 'success', '✓')
              this.addLog('═════════════════════════════════════════════', 'info', '═')
              this.addLog('✓ 退货流程全部完成！', 'success', '🎉')
              this.$Message.success('退货申请成功！')
            } else {
              this.result = data
              this.addLog(`❌ 退货申请被拒绝: ${data.message}`, 'error', '❌')
              this.$Message.error(data.message)
            }
          })
          .catch(error => {
            this.addLog(`❌ 处理失败: ${error.message}`, 'error', '❌')
            this.$Message.error('处理失败，请稍后重试')
          })
          .finally(() => {
            this.loading = false
          })
      })
    },

    handleReset() {
      this.$refs.form.resetFields()
      this.selectedOrder = null
      this.result = null
      this.clearLogs()
    },

    addLog(message, type = 'info', icon = 'ℹ️') {
      this.logs.push({ message, type, icon })
      this.$nextTick(() => {
        const logOutput = document.querySelector('.log-output')
        if (logOutput) {
          logOutput.scrollTop = logOutput.scrollHeight
        }
      })
    },

    clearLogs() {
      this.logs = []
    }
  }
}
</script>

<style scoped>
.return-form-container {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.return-form-card,
.log-card {
  border-radius: 8px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #667eea;
}

.order-info {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
  border-left: 4px solid #667eea;
}

.order-info p {
  margin: 8px 0;
  color: #333;
}

.btn-submit {
  width: 200px;
  margin-right: 10px;
}

.btn-reset {
  width: 100px;
}

.result-container {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 4px;
}

.result-container.success {
  background: #f0f9ff;
  color: #0050b3;
}

.result-container.error {
  background: #fff1f0;
  color: #d9363e;
}

.result-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
}

.result-details {
  margin-left: 42px;
}

.result-details p {
  margin: 5px 0;
}

.log-output {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 4px;
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #ddd;
}

.log-item {
  padding: 8px;
  margin-bottom: 5px;
  border-radius: 3px;
  border-left: 3px solid #667eea;
  background: white;
  font-size: 13px;
}

.log-item.success {
  border-left-color: #52c41a;
  background: #f6ffed;
}

.log-item.error {
  border-left-color: #f5222d;
  background: #fff1f0;
}

.log-item.warning {
  border-left-color: #faad14;
  background: #fffbe6;
}

.log-icon {
  margin-right: 8px;
  font-weight: bold;
}

.log-message {
  color: #333;
}
</style>