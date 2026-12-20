<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <section class="brand-panel">
      <div class="deco deco-a"></div>
      <div class="deco deco-b"></div>

      <div class="brand-top">
        <img class="brand-logo" src="/logo.svg" alt="物业管理系统" />
        <span class="brand-name">物业管理系统</span>
      </div>

      <div class="brand-main">
        <h1>让社区服务<br />更简单、更高效</h1>
        <p>房产台账、收费管理、报修工单、设备巡检与经营分析，一套系统管好一个社区的全部日常。</p>
        <ul class="brand-points">
          <li><b>01</b><span>房产、业主、车辆档案统一归档</span></li>
          <li><b>02</b><span>账单生成、收款、欠费催缴闭环</span></li>
          <li><b>03</b><span>工单流转与单据打印全程留痕</span></li>
        </ul>
      </div>

      <div class="brand-foot">© 2026 物业管理系统</div>
    </section>

    <!-- 右侧登录区 -->
    <section class="form-panel">
      <div class="form-card">
        <div class="form-head">
          <h2>登录</h2>
          <p>欢迎回来，请使用账号密码登录系统</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model.trim="form.username" size="large" placeholder="请输入用户名" clearable>
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="验证码" prop="captchaAnswer">
            <div class="captcha-row">
              <el-input v-model.trim="form.captchaAnswer" size="large" placeholder="请输入计算结果" />
              <img
                v-if="captchaImage"
                :src="captchaImage"
                class="captcha-img"
                title="点击刷新验证码"
                alt="验证码"
                @click="loadCaptcha"
              />
              <div v-else class="captcha-img captcha-empty" @click="loadCaptcha">点击加载</div>
            </div>
          </el-form-item>

          <div class="form-extra">
            <el-checkbox v-model="remember">记住账号</el-checkbox>
            <span class="hint">默认账号 admin / admin123</span>
          </div>

          <el-button class="submit-btn" :loading="loading" @click="submit">登 录</el-button>
        </el-form>

        <div class="divider"><span>或</span></div>

        <el-button class="demo-btn" size="large" :loading="demoLoading" @click="demoLogin">一键演示登录</el-button>
        <p class="foot-tip">演示环境可直接进入管理员视图，无需验证码</p>
      </div>
    </section>
  </div>
</template>

<script>
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

export default {
  name: 'Login',
  data() {
    return {
      form: { username: 'admin', password: '', captchaId: '', captchaAnswer: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        captchaAnswer: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
      },
      captchaImage: '',
      loading: false,
      demoLoading: false,
      remember: true
    }
  },
  created() {
    const saved = localStorage.getItem('loginUsername')
    if (!saved) {
      this.loadCaptcha()
      return
    }
    this.form.username = saved
    this.loadCaptcha()
  },
  methods: {
    async loadCaptcha() {
      try {
        const res = await request.get('/auth/captcha')
        this.captchaImage = (res.data && res.data.image) || ''
        this.form.captchaId = (res.data && res.data.captchaId) || ''
        this.form.captchaAnswer = ''
      } catch (e) {
        this.captchaImage = ''
      }
    },
    saveSession(data) {
      localStorage.setItem('token', data.token)
      localStorage.setItem('username', data.username || this.form.username || 'admin')
      localStorage.setItem('perms', JSON.stringify(data.perms || []))
    },
    afterLogin(data) {
      this.saveSession(data)
      if (this.remember && this.form.username) {
        localStorage.setItem('loginUsername', this.form.username)
      } else {
        localStorage.removeItem('loginUsername')
      }
      if (data.kickedNotice) {
        ElMessage({ message: data.kickedNotice, type: 'info', duration: 4000 })
      }
      if (data.passwordExpired) {
        ElMessage({ message: data.passwordExpireNotice || '密码已过期，请及时修改', type: 'warning', duration: 5000 })
      }
      ElMessage.success('登录成功')
      const redirect = typeof this.$route.query.redirect === 'string' ? this.$route.query.redirect : '/home'
      this.$router.replace(redirect || '/home')
    },
    submit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await request.post('/auth/login', this.form)
          this.afterLogin(res.data || {})
        } catch (e) {
          // 验证码一次性：失败后必须换新码，否则重放必错
          this.loadCaptcha()
        } finally {
          this.loading = false
        }
      })
    },
    async demoLogin() {
      this.demoLoading = true
      try {
        const res = await request.post('/auth/demo-login', {})
        this.afterLogin(res.data || {})
      } catch (e) {
        // 错误提示由请求拦截器统一处理
      } finally {
        this.demoLoading = false
      }
    }
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: #f5f7fb;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ---------- 左侧品牌区 ---------- */
.brand-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  width: 52%;
  min-height: 100vh;
  padding: 44px 56px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(155deg, #1d2842 0%, #121a2c 55%, #0d1526 100%);
}

.deco {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.deco-a {
  top: -140px;
  right: -120px;
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(240, 68, 56, 0.32), rgba(240, 68, 56, 0) 68%);
}

.deco-b {
  bottom: -160px;
  left: -100px;
  width: 380px;
  height: 380px;
  background: radial-gradient(circle, rgba(109, 139, 255, 0.26), rgba(109, 139, 255, 0) 70%);
}

.brand-top {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-logo {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  box-shadow: 0 8px 18px rgba(217, 30, 18, 0.28);
}

.brand-name {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
}

.brand-main {
  position: relative;
  max-width: 460px;
}

.brand-main h1 {
  margin: 0 0 18px;
  font-size: 40px;
  font-weight: 700;
  line-height: 1.28;
  letter-spacing: 0.5px;
}

.brand-main p {
  margin: 0 0 26px;
  font-size: 14px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.62);
}

.brand-points {
  margin: 0;
  padding: 0;
  list-style: none;
}

.brand-points li {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 13px 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.78);
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-points b {
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 12px;
  font-weight: 600;
  color: #ff8a76;
}

.brand-foot {
  position: relative;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.32);
}

/* ---------- 右侧登录区 ---------- */
.form-panel {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
}

.form-card {
  width: 400px;
  padding: 36px 36px 26px;
  background: #fff;
  border: 1px solid #eef1f7;
  border-radius: 16px;
  box-shadow: 0 22px 50px rgba(20, 30, 60, 0.1);
}

.form-head h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #1f2d50;
}

.form-head p {
  margin: 8px 0 22px;
  font-size: 13px;
  color: #8a94a6;
}

.form-card :deep(.el-form-item__label) {
  padding-bottom: 4px;
  font-size: 13px;
  color: #5a657c;
}

.form-card :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.captcha-row :deep(.el-input) {
  flex: 1;
}

.captcha-img {
  width: 112px;
  height: 40px;
  object-fit: cover;
  border: 1px solid #e4e9f2;
  border-radius: 8px;
  background: #f7f9fd;
  cursor: pointer;
}

.captcha-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #a0a8b8;
}

.form-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 2px 0 18px;
}

.form-extra .hint {
  font-size: 12px;
  color: #a0a8b8;
}

.submit-btn {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 4px;
  color: #fff;
  background: linear-gradient(135deg, #f2543f 0%, #d91e12 100%);
  box-shadow: 0 10px 20px rgba(217, 30, 18, 0.22);
}

.submit-btn:hover {
  background: linear-gradient(135deg, #f96754 0%, #e32619 100%);
}

.divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 18px 0;
  font-size: 12px;
  color: #b6bdcb;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #eef1f7;
}

.demo-btn {
  width: 100%;
  height: 42px;
  border-radius: 8px;
  border-color: #dfe5f0;
  color: #40506e;
}

.demo-btn:hover {
  border-color: #f0b3ab;
  color: #d91e12;
  background: #fff7f5;
}

.foot-tip {
  margin: 14px 0 0;
  font-size: 12px;
  text-align: center;
  color: #a0a8b8;
}

@media (max-width: 980px) {
  .brand-panel {
    display: none;
  }

  .form-card {
    width: 100%;
    max-width: 420px;
    box-shadow: 0 12px 32px rgba(20, 30, 60, 0.08);
  }
}
</style>
