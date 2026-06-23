<template>
  <div class="return-list-container">
    <Card shadow>
      <p slot="title" class="card-title">
        <Icon type="ios-list"></Icon>
        退货单查询
      </p>

      <div style="margin-bottom: 20px;">
        <Button 
          type="primary" 
          @click="loadData"
          :loading="loading"
        >
          <Icon type="ios-refresh-outline"></Icon>
          刷新数据
        </Button>
      </div>

      <Table 
        :columns="columns" 
        :data="tableData"
        :loading="loading"
        stripe
        border
      >
        <template slot-scope="{ row }" slot="status">
          <Tag 
            :color="getStatusColor(row.status)"
          >
            {{ row.status }}
          </Tag>
        </template>

        <template slot-scope="{ row }" slot="action">
          <Button type="primary" size="small" @click="viewDetail(row)">
            查看详情
          </Button>
        </template>
      </Table>
    </Card>

    <!-- 详情Modal -->
    <Modal
      v-model="modalVisible"
      title="退货单详情"
      @on-ok="modalVisible = false"
      width="600"
    >
      <Form v-if="selectedReturn" label-position="left" :label-width="80">
        <FormItem label="退货单号">
          <Input :value="selectedReturn.returnId" disabled></Input>
        </FormItem>
        <FormItem label="订单号">
          <Input :value="selectedReturn.orderId" disabled></Input>
        </FormItem>
        <FormItem label="状态">
          <Tag :color="getStatusColor(selectedReturn.status)">
            {{ selectedReturn.status }}
          </Tag>
        </FormItem>
        <FormItem label="退款金额">
          <Input :value="`¥${selectedReturn.refundAmount}`" disabled></Input>
        </FormItem>
        <FormItem label="退货原因">
          <Input :value="selectedReturn.reason" disabled type="textarea" :rows="3"></Input>
        </FormItem>
        <FormItem label="收货截止">
          <Input :value="selectedReturn.returnDeadline" disabled></Input>
        </FormItem>
        <FormItem label="物流单号">
          <Input :value="selectedReturn.trackingNumber" disabled></Input>
        </FormItem>
        <FormItem label="收货地址">
          <Input :value="selectedReturn.returnAddress" disabled type="textarea" :rows="2"></Input>
        </FormItem>
      </Form>
    </Modal>
  </div>
</template>

<script>
export default {
  name: 'ReturnList',
  data() {
    return {
      loading: false,
      columns: [
        {
          title: '退货单号',
          key: 'returnId',
          width: 180
        },
        {
          title: '订单号',
          key: 'orderId',
          width: 120
        },
        {
          title: '状态',
          slot: 'status',
          width: 100
        },
        {
          title: '退款金额',
          key: 'refundAmount',
          width: 100,
          render: (h, params) => {
            return h('span', `¥${params.row.refundAmount}`)
          }
        },
        {
          title: '创建时间',
          key: 'createdAt',
          width: 150
        },
        {
          title: '操作',
          slot: 'action',
          width: 100,
          align: 'center'
        }
      ],
      tableData: [],
      modalVisible: false,
      selectedReturn: null
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      setTimeout(() => {
        this.tableData = [
          {
            returnId: 'RET-20260622-0001',
            orderId: 'ORD-001',
            status: '已退款',
            refundAmount: 599,
            reason: '穿了一次不合脚',
            createdAt: '2026-06-22',
            returnDeadline: '2026-06-29',
            trackingNumber: 'ZTO123456789',
            returnAddress: '北京中关村仓库，朝阳区XXX街道'
          }
        ]
        this.loading = false
      }, 500)
    },

    getStatusColor(status) {
      const colorMap = {
        '待审核': 'default',
        '已批准': 'blue',
        '已拒绝': 'red',
        '退货中': 'orange',
        '已收货': 'cyan',
        '已退款': 'green'
      }
      return colorMap[status] || 'default'
    },

    viewDetail(row) {
      this.selectedReturn = row
      this.modalVisible = true
    }
  }
}
</script>

<style scoped>
.return-list-container {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #667eea;
}
</style>