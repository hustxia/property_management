<template>
  <div class="home">
    <el-card shadow="never">
      <template #header>property_management 已就绪</template>
      <p>这是一个由 codegen-server 生成的空工程。</p>
      <p>下一步：在平台的「代码生成」里导入表配置，生成页面后会自动落到 src/views 下。</p>
      <el-button type="primary" size="small" @click="ping">测试后端连通</el-button>
      <span class="result">{{ result }}</span>
    </el-card>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'Home',
  data() {
    return { result: '' }
  },
  methods: {
    ping() {
      request({ url: '/health', method: 'get' })
        .then(res => { this.result = '连通正常：' + JSON.stringify(res.data) })
        .catch(() => { this.result = '请求失败，检查后端是否启动' })
    }
  }
}
</script>

<style scoped>
.home {
  padding: 8px;
}
.result {
  margin-left: 12px;
  color: #67c23a;
}
</style>
