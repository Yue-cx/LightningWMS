<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-side">
        <div class="login-side-badge">Lightning WMS</div>
        <h1>闪电仓业务管理系统</h1>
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
          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登录系统
          </el-button>
          <div class="login-links">
            <el-button type="text" @click="registerVisible = true">注册账号</el-button>
            <el-button type="text" @click="forgotVisible = true">忘记密码</el-button>
          </div>
        </el-form>
      </div>
    </div>

    <el-dialog
      title="注册账号"
      :visible.sync="registerVisible"
      width="min(720px, 92vw)"
      custom-class="account-dialog register-dialog"
      @closed="handleRegisterClosed"
    >
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="account-dialog-form register-dialog-form"
        label-position="top"
      >
        <div class="register-dialog-shell">
          <el-form-item class="register-avatar-field" prop="avatar">
            <template slot="label">
              <span>头像</span>
              <span class="field-optional-tag">选填</span>
            </template>
            <div class="register-avatar-editor">
              <el-upload
                action="#"
                :show-file-list="false"
                :http-request="handleRegisterAvatarUpload"
                :before-upload="beforeRegisterAvatarUpload"
              >
                <div class="register-avatar-editor__preview">
                  <img :src="registerAvatarPreviewUrl" alt="注册头像" />
                  <div class="register-avatar-editor__mask">上传头像</div>
                </div>
              </el-upload>
              <div class="register-avatar-editor__meta">
                <div class="register-avatar-editor__hint">不上传将使用默认头像，支持 JPG、PNG、WEBP、GIF，大小不超过 2MB</div>
                <el-button v-if="registerForm.avatar" type="text" @click="clearRegisterAvatar">恢复默认头像</el-button>
              </div>
            </div>
          </el-form-item>

          <div class="register-fields-grid">
            <el-form-item label="账号" prop="username" required>
              <el-input v-model="registerForm.username" placeholder="请输入账号" />
            </el-form-item>
            <el-form-item label="姓名" prop="realName" required>
              <el-input v-model="registerForm.realName" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone" required>
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="验证码" prop="code" required>
              <div class="code-input-row">
                <el-input
                  v-model="registerForm.code"
                  placeholder="请输入6位验证码"
                  maxlength="6"
                />
                <el-button
                  :loading="registerCodeLoading"
                  :disabled="registerCodeCountdown > 0"
                  @click="handleSendRegisterCode"
                >
                  {{ registerCodeButtonText }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item prop="email">
              <template slot="label">
                <span>邮箱</span>
                <span class="field-optional-tag">选填</span>
              </template>
              <el-input v-model="registerForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="角色" prop="roleCode" required>
              <el-select v-model="registerForm.roleCode" placeholder="请选择角色" style="width: 100%">
                <el-option
                  v-for="item in registerRoleOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="密码" prop="password" required>
              <el-input v-model="registerForm.password" type="password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword" required>
              <el-input v-model="registerForm.confirmPassword" type="password" show-password placeholder="请再次输入密码" />
            </el-form-item>
          </div>
        </div>
      </el-form>

      <div slot="footer">
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="registerLoading" @click="handleRegister">提交注册</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="忘记密码"
      :visible.sync="forgotVisible"
      width="min(640px, 92vw)"
      custom-class="account-dialog forgot-dialog"
      @closed="handleForgotClosed"
    >
      <el-form
        ref="forgotFormRef"
        :model="forgotForm"
        :rules="forgotRules"
        class="account-dialog-form forgot-dialog-form"
        label-position="top"
      >
        <div class="account-dialog-shell">
          <div class="forgot-fields-grid">
            <el-form-item label="账号" prop="username" required>
              <el-input v-model="forgotForm.username" placeholder="请输入账号" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone" required>
              <el-input v-model="forgotForm.phone" placeholder="请输入绑定手机号" />
            </el-form-item>
            <el-form-item class="forgot-fields-grid__wide" label="验证码" prop="code" required>
              <div class="code-input-row">
                <el-input
                  v-model="forgotForm.code"
                  placeholder="请输入6位验证码"
                  maxlength="6"
                  @keyup.enter.native="handleForgotPassword"
                />
                <el-button
                  :loading="forgotCodeLoading"
                  :disabled="forgotCodeCountdown > 0"
                  @click="handleSendForgotCode"
                >
                  {{ forgotCodeButtonText }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword" required>
              <el-input v-model="forgotForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword" required>
              <el-input v-model="forgotForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
          </div>
        </div>
      </el-form>

      <div slot="footer">
        <el-button @click="forgotVisible = false">取消</el-button>
        <el-button type="primary" :loading="forgotLoading" @click="handleForgotPassword">确认重置</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { forgotPassword, login, register, sendForgotPasswordCode, sendRegisterCode } from "@/api/auth";
import { uploadAvatar } from "@/api/file";
import { setToken } from "@/utils/auth";
import { resolveAvatarUrl } from "@/utils/file-url";

const phonePattern = /^1[3-9]\d{9}$/;
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

const createRegisterForm = () => ({
  username: "",
  realName: "",
  phone: "",
  code: "",
  email: "",
  avatar: "",
  roleCode: "PURCHASER",
  password: "",
  confirmPassword: ""
});

const createForgotForm = () => ({
  username: "",
  phone: "",
  code: "",
  newPassword: "",
  confirmPassword: ""
});

export default {
  name: "LoginPage",
  data() {
    const validateRegisterUsername = (rule, value, callback) => {
      const normalizedValue = String(value || "").trim();
      if (!normalizedValue) {
        callback(new Error("请输入账号"));
        return;
      }
      if (normalizedValue.length < 3) {
        callback(new Error("账号长度不能少于3位"));
        return;
      }
      callback();
    };
    const validateRegisterPhone = (rule, value, callback) => {
      const normalizedValue = String(value || "").trim();
      if (!normalizedValue) {
        callback(new Error("请输入手机号"));
        return;
      }
      if (!phonePattern.test(normalizedValue)) {
        callback(new Error("请输入正确的手机号"));
        return;
      }
      callback();
    };
    const validateRegisterEmail = (rule, value, callback) => {
      const normalizedValue = String(value || "").trim();
      if (!normalizedValue) {
        callback();
        return;
      }
      if (!emailPattern.test(normalizedValue)) {
        callback(new Error("请输入正确的邮箱"));
        return;
      }
      callback();
    };
    const validateRegisterPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error("请输入密码"));
        return;
      }
      if (String(value).length < 6) {
        callback(new Error("密码长度不能少于6位"));
        return;
      }
      callback();
    };
    const validateRegisterConfirmPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error("请再次输入密码"));
        return;
      }
      if (value !== this.registerForm.password) {
        callback(new Error("两次输入的密码不一致"));
        return;
      }
      callback();
    };
    const validateForgotConfirmPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error("请再次输入新密码"));
        return;
      }
      if (value !== this.forgotForm.newPassword) {
        callback(new Error("两次输入的新密码不一致"));
        return;
      }
      callback();
    };
    return {
      loading: false,
      registerLoading: false,
      registerCodeLoading: false,
      registerCodeCountdown: 0,
      registerCodeTimer: null,
      forgotLoading: false,
      forgotCodeLoading: false,
      forgotCodeCountdown: 0,
      forgotCodeTimer: null,
      registerVisible: false,
      forgotVisible: false,
      registerRoleOptions: [
        { label: "采购入库员", value: "PURCHASER" },
        { label: "拣货出库员", value: "PICKER" }
      ],
      form: {
        username: "",
        password: ""
      },
      registerForm: createRegisterForm(),
      forgotForm: createForgotForm(),
      rules: {
        username: [{ required: true, message: "请输入账号", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }]
      },
      registerRules: {
        username: [{ validator: validateRegisterUsername, trigger: "blur" }],
        realName: [{ required: true, message: "请输入姓名", trigger: "blur" }],
        phone: [{ validator: validateRegisterPhone, trigger: "blur" }],
        code: [
          { required: true, message: "请输入验证码", trigger: "blur" },
          { pattern: /^\d{6}$/, message: "验证码必须为6位数字", trigger: "blur" }
        ],
        email: [{ validator: validateRegisterEmail, trigger: "blur" }],
        roleCode: [{ required: true, message: "请选择角色", trigger: "change" }],
        password: [{ validator: validateRegisterPassword, trigger: "blur" }],
        confirmPassword: [{ validator: validateRegisterConfirmPassword, trigger: "blur" }]
      },
      forgotRules: {
        username: [{ required: true, message: "请输入账号", trigger: "blur" }],
        phone: [{ required: true, message: "请输入绑定手机号", trigger: "blur" }],
        code: [
          { required: true, message: "请输入验证码", trigger: "blur" },
          { pattern: /^\d{6}$/, message: "验证码必须为6位数字", trigger: "blur" }
        ],
        newPassword: [{ required: true, message: "请输入新密码", trigger: "blur" }],
        confirmPassword: [{ validator: validateForgotConfirmPassword, trigger: "blur" }]
      }
    };
  },
  computed: {
    registerCodeButtonText() {
      return this.registerCodeCountdown > 0 ? `${this.registerCodeCountdown}s后重试` : "获取验证码";
    },
    forgotCodeButtonText() {
      return this.forgotCodeCountdown > 0 ? `${this.forgotCodeCountdown}s后重试` : "获取验证码";
    },
    registerAvatarPreviewUrl() {
      return resolveAvatarUrl(this.registerForm.avatar);
    }
  },
  beforeDestroy() {
    this.clearRegisterCodeTimer();
    this.clearForgotCodeTimer();
  },
  methods: {
    handleLogin() {
      this.$refs.formRef.validate((valid) => {
        if (!valid) {
          return;
        }
        this.submitLogin();
      });
    },
    async submitLogin() {
      this.loading = true;
      try {
        const response = await login(this.form);
        const { token, userInfo } = response.data || {};
        setToken(token || "");
        this.$store.commit("user/SET_TOKEN", token || "");
        this.$store.commit("user/SET_USER_INFO", userInfo || {});
        this.$message.success("登录成功");
        this.$router.push("/");
      } finally {
        this.loading = false;
      }
    },
    handleRegister() {
      this.$refs.registerFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.registerLoading = true;
        try {
          const payload = {
            ...this.registerForm,
            username: String(this.registerForm.username || "").trim(),
            realName: String(this.registerForm.realName || "").trim(),
            phone: String(this.registerForm.phone || "").trim(),
            code: String(this.registerForm.code || "").trim(),
            email: String(this.registerForm.email || "").trim(),
            avatar: String(this.registerForm.avatar || "").trim()
          };
          if (!payload.email) {
            delete payload.email;
          }
          if (!payload.avatar) {
            delete payload.avatar;
          }
          delete payload.confirmPassword;
          await register(payload);
          this.$message.success("注册成功，请登录");
          this.form.username = payload.username;
          this.form.password = payload.password;
          this.registerVisible = false;
        } finally {
          this.registerLoading = false;
        }
      });
    },
    async handleSendRegisterCode() {
      if (this.registerCodeCountdown > 0) {
        return;
      }
      const username = String(this.registerForm.username || "").trim();
      const phone = String(this.registerForm.phone || "").trim();
      this.registerForm.username = username;
      this.registerForm.phone = phone;
      if (!username || !phone) {
        this.$message.warning("请先输入账号和手机号");
        return;
      }
      if (username.length < 3) {
        this.$message.warning("账号长度不能少于3位");
        return;
      }
      if (!phonePattern.test(phone)) {
        this.$message.warning("请输入正确的手机号");
        return;
      }
      this.registerCodeLoading = true;
      try {
        const response = await sendRegisterCode({
          username,
          phone
        });
        const mockCode = response.data && response.data.mockCode;
        if (mockCode) {
          this.$message.success(`开发环境验证码：${mockCode}`);
          this.registerForm.code = mockCode;
        } else {
          this.$message.success(response.message || "验证码已发送，请注意查收");
        }
        this.startRegisterCodeCountdown();
      } finally {
        this.registerCodeLoading = false;
      }
    },
    beforeRegisterAvatarUpload(file) {
      const isImage = ["image/jpeg", "image/png", "image/webp", "image/gif"].includes(file.type) ||
        /\.(jpe?g|png|webp|gif)$/i.test(file.name || "");
      if (!isImage) {
        this.$message.error("头像仅支持 JPG、PNG、WEBP、GIF 格式");
        return false;
      }
      if (file.size / 1024 / 1024 > 2) {
        this.$message.error("头像大小不能超过 2MB");
        return false;
      }
      return true;
    },
    async handleRegisterAvatarUpload(options) {
      try {
        const response = await uploadAvatar(options.file);
        this.registerForm.avatar = response.data && response.data.url ? response.data.url : "";
        this.$message.success("头像上传成功");
        if (options.onSuccess) {
          options.onSuccess(response);
        }
      } catch (error) {
        if (options.onError) {
          options.onError(error);
        }
      }
    },
    clearRegisterAvatar() {
      this.registerForm.avatar = "";
    },
    handleForgotPassword() {
      this.$refs.forgotFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.forgotLoading = true;
        try {
          const payload = {
            username: this.forgotForm.username,
            phone: this.forgotForm.phone,
            code: this.forgotForm.code,
            newPassword: this.forgotForm.newPassword
          };
          await forgotPassword(payload);
          this.$message.success("密码已重置，请重新登录");
          this.form.username = this.forgotForm.username;
          this.form.password = this.forgotForm.newPassword;
          this.forgotVisible = false;
        } finally {
          this.forgotLoading = false;
        }
      });
    },
    async handleSendForgotCode() {
      if (this.forgotCodeCountdown > 0) {
        return;
      }
      if (!this.forgotForm.username || !this.forgotForm.phone) {
        this.$message.warning("请先输入账号和绑定手机号");
        return;
      }
      if (!/^1[3-9]\d{9}$/.test(String(this.forgotForm.phone).trim())) {
        this.$message.warning("请输入正确的手机号");
        return;
      }
      this.forgotCodeLoading = true;
      try {
        const response = await sendForgotPasswordCode({
          username: this.forgotForm.username,
          phone: this.forgotForm.phone
        });
        const mockCode = response.data && response.data.mockCode;
        if (mockCode) {
          this.$message.success(`开发环境验证码：${mockCode}`);
          this.forgotForm.code = mockCode;
        } else {
          this.$message.success(response.message || "验证码已发送，请注意查收");
        }
        this.startForgotCodeCountdown();
      } finally {
        this.forgotCodeLoading = false;
      }
    },
    startForgotCodeCountdown() {
      this.clearForgotCodeTimer();
      this.forgotCodeCountdown = 60;
      this.forgotCodeTimer = window.setInterval(() => {
        this.forgotCodeCountdown -= 1;
        if (this.forgotCodeCountdown <= 0) {
          this.clearForgotCodeTimer();
        }
      }, 1000);
    },
    startRegisterCodeCountdown() {
      this.clearRegisterCodeTimer();
      this.registerCodeCountdown = 60;
      this.registerCodeTimer = window.setInterval(() => {
        this.registerCodeCountdown -= 1;
        if (this.registerCodeCountdown <= 0) {
          this.clearRegisterCodeTimer();
        }
      }, 1000);
    },
    clearRegisterCodeTimer() {
      if (this.registerCodeTimer) {
        window.clearInterval(this.registerCodeTimer);
        this.registerCodeTimer = null;
      }
      if (this.registerCodeCountdown < 0) {
        this.registerCodeCountdown = 0;
      }
    },
    clearForgotCodeTimer() {
      if (this.forgotCodeTimer) {
        window.clearInterval(this.forgotCodeTimer);
        this.forgotCodeTimer = null;
      }
      if (this.forgotCodeCountdown < 0) {
        this.forgotCodeCountdown = 0;
      }
    },
    handleRegisterClosed() {
      this.registerForm = createRegisterForm();
      this.clearRegisterCodeTimer();
      this.registerCodeCountdown = 0;
      if (this.$refs.registerFormRef) {
        this.$refs.registerFormRef.resetFields();
      }
    },
    handleForgotClosed() {
      this.forgotForm = createForgotForm();
      this.clearForgotCodeTimer();
      this.forgotCodeCountdown = 0;
      if (this.$refs.forgotFormRef) {
        this.$refs.forgotFormRef.resetFields();
      }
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
  background-image: url("~@/assets/images/login-background.png");
  background-position: 85% center;
  background-size: cover;
  background-repeat: no-repeat;
}

.login-side-badge {
  display: inline-flex;
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 999px;
  font-size: 12px;
}

.login-side h1 {
  margin: 24px 0 0;
  font-size: 40px;
  line-height: 1.2;
  text-align: center;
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

.login-links {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
}

.code-input-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 128px;
  gap: 10px;
  align-items: stretch;
}

.code-input-row .el-button {
  width: 100%;
  border-radius: 14px;
}

/deep/ .account-dialog {
  position: relative;
  top: 50%;
  margin-top: 0 !important;
  transform: translateY(-50%);
  border-radius: 28px;
  overflow: hidden;
}

/deep/ .account-dialog .el-dialog__header {
  padding: 22px 24px 10px;
}

/deep/ .account-dialog .el-dialog__title {
  color: #0f172a;
  font-size: 20px;
  font-weight: 700;
}

/deep/ .account-dialog .el-dialog__body {
  padding: 4px 24px 12px;
}

/deep/ .account-dialog .el-dialog__footer {
  padding: 4px 24px 24px;
}

.account-dialog-shell {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.register-avatar-field {
  margin-bottom: 0;
}

.register-fields-grid,
.forgot-fields-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.forgot-fields-grid__wide {
  grid-column: 1 / -1;
}

.account-dialog-form /deep/ .el-form-item {
  margin-bottom: 18px;
}

.account-dialog-form /deep/ .el-form-item__label {
  padding-bottom: 8px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
  line-height: 1.2;
  white-space: nowrap;
}

.account-dialog-form /deep/ .el-input__inner,
.account-dialog-form /deep/ .el-select .el-input__inner {
  height: 42px;
  border-radius: 14px;
  border-color: #d6dee8;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.account-dialog-form /deep/ .el-input__inner:focus,
.account-dialog-form /deep/ .el-select .el-input__inner:focus {
  border-color: #14b8a6;
  box-shadow: 0 0 0 3px rgba(20, 184, 166, 0.12);
}

.register-avatar-editor {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 18px 20px;
  border: 1px solid #e2e8f0;
  border-radius: 22px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(248, 250, 252, 0.96));
}

.register-avatar-editor__preview {
  position: relative;
  width: 92px;
  height: 92px;
  overflow: hidden;
  border: 1px solid #d9e5f1;
  border-radius: 28px;
  background: #f8fafc;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.75);
  cursor: pointer;
}

.register-avatar-editor__preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.register-avatar-editor__mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(15, 23, 42, 0.48);
  color: #ffffff;
  font-size: 12px;
  font-weight: 600;
  opacity: 0;
  transition: opacity 0.18s ease;
}

.register-avatar-editor__preview:hover .register-avatar-editor__mask {
  opacity: 1;
}

.register-avatar-editor__meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
  justify-content: center;
  color: #475569;
  font-size: 13px;
  line-height: 1.7;
}

.register-avatar-editor__hint {
  color: #64748b;
  font-size: 13px;
  line-height: 1.7;
}

.field-optional-tag {
  margin-left: 6px;
  color: #94a3b8;
  font-size: 12px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .register-fields-grid,
  .forgot-fields-grid {
    grid-template-columns: 1fr;
  }

  .forgot-fields-grid__wide {
    grid-column: auto;
  }

  .register-avatar-editor {
    flex-direction: column;
    align-items: flex-start;
  }

  /deep/ .account-dialog {
    top: 0;
    transform: none;
    margin-top: 40px !important;
  }
}

@media (max-width: 520px) {
  .code-input-row {
    grid-template-columns: 1fr;
  }
}
</style>
