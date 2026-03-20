<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-side">
        <div class="login-side-badge">Lightning WMS</div>
        <h1>闪电仓业务管理系统</h1>
        <p>面向中小型前置仓的轻量级仓储履约后台，一期骨架已就绪。</p>
      </div>

      <div class="login-form-wrap">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <h2>后台登录</h2>
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              @keyup.enter.native="handleLogin"
            />
          </el-form-item>
          <el-button type="primary" class="submit-btn" @click="handleLogin">
            登录系统
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { setToken } from "@/utils/auth";

export default {
  name: "LoginPage",
  data() {
    return {
      form: {
        username: "admin",
        password: "123456"
      },
      rules: {
        username: [{ required: true, message: "请输入账号", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }]
      }
    };
  },
  methods: {
    handleLogin() {
      this.$refs.formRef.validate((valid) => {
        if (!valid) {
          return;
        }
        setToken("dev-token");
        this.$store.commit("user/SET_TOKEN", "dev-token");
        this.$store.commit("user/SET_USER_INFO", {
          realName: "系统管理员",
          roles: ["ADMIN"]
        });
        this.$router.push("/");
      });
    }
  }
};
</script>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 24px;
  background:
    radial-gradient(circle at top left, rgba(20, 184, 166, 0.18), transparent 34%),
    radial-gradient(circle at bottom right, rgba(59, 130, 246, 0.18), transparent 28%),
    #e2e8f0;
}

.login-card {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  overflow: hidden;
  width: min(1100px, 100%);
  min-height: 580px;
  border-radius: 28px;
  box-shadow: 0 30px 60px rgba(15, 23, 42, 0.18);
  background: #ffffff;
}

.login-side {
  padding: 48px;
  color: #ffffff;
  background: linear-gradient(160deg, #0f172a 0%, #134e4a 100%);
}

.login-side-badge {
  display: inline-flex;
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 999px;
  font-size: 12px;
}

.login-side h1 {
  margin: 24px 0 16px;
  font-size: 40px;
  line-height: 1.2;
}

.login-side p {
  width: 80%;
  color: rgba(255, 255, 255, 0.78);
  line-height: 1.8;
}

.login-form-wrap {
  display: grid;
  place-items: center;
  padding: 32px;
}

.login-form-wrap .el-form {
  width: min(380px, 100%);
}

.login-form-wrap h2 {
  margin: 0 0 24px;
}

.submit-btn {
  width: 100%;
}
</style>

