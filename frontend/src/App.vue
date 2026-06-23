<template>
  <div id="app">
    <Layout style="height: 100vh;">
      <!-- 顶部导航栏 -->
      <Header style="background: linear-gradient(90deg, #667eea 0%, #764ba2 100%); color: white; display: flex; align-items: center; padding: 0 20px;">
        <div style="flex: 1;">
          <h1 style="margin: 0; font-size: 20px;">🛍️ 电商退货智能体系统</h1>
        </div>
        <Menu mode="horizontal" active-name="1" @on-select="goTo" style="background: transparent; border: none;">
          <MenuItem name="/return-form" style="color: white;">
            <Icon type="ios-checkmark-circle"></Icon>
            提交申请
          </MenuItem>
          <MenuItem name="/return-list" style="color: white;">
            <Icon type="ios-list"></Icon>
            查询退货单
          </MenuItem>
        </Menu>
      </Header>

      <!-- 主内容 -->
      <Content>
        <router-view></router-view>
      </Content>

      <!-- 底部页脚 -->
      <Footer style="background: #f5f5f5; text-align: center; padding: 20px; color: #666;">
        <p>© 2026 电商退货智能体系统 | AI-Powered Return Processing</p>
      </Footer>
    </Layout>
  </div>
</template>

<script>
export default {
  name: 'App',
  methods: {
    goTo(name) {
      this.$router.push(name)
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  width: 100%;
  font-family: '微软雅黑', Arial, sans-serif;
}

.ivu-menu-horizontal {
  background: transparent !important;
  border: none !important;
}

.ivu-menu-item {
  color: white !important;
}

.ivu-menu-item:hover {
  background: rgba(255, 255, 255, 0.2) !important;
}
</style>