<template>
  <div class="page-container profile-page">
    <div class="profile-header">
      <div>
        <h1 class="profile-header__title">个人中心</h1>
      </div>
<!--      <div class="profile-header__actions">-->
<!--        <el-button icon="el-icon-refresh" :loading="loading" @click="fetchProfile">刷新个人信息</el-button>-->
<!--      </div>-->
    </div>

    <div class="profile-layout">
      <aside class="profile-card profile-card--identity">
        <div class="identity-card">
          <div class="identity-card__avatar">
            <img :src="profileAvatarUrl" alt="用户头像" />
          </div>
          <div class="identity-card__name">{{ profile.realName || profile.username || "-" }}</div>
          <div class="identity-card__account">@{{ profile.username || "-" }}</div>
          <el-tag class="identity-card__status" :type="profile.status === 1 ? 'success' : 'info'" effect="plain">
            {{ profile.statusText || "-" }}
          </el-tag>
        </div>

        <div class="identity-meta">
          <div class="identity-meta__item">
            <span>最近登录</span>
            <strong>{{ formatDateTime(profile.lastLoginTime) }}</strong>
          </div>
        </div>

        <div class="role-block">
          <div class="profile-section-title">当前角色</div>
          <div class="role-tags">
            <el-tag
              v-for="item in roleNames"
              :key="item"
              type="success"
              effect="plain"
            >
              {{ item }}
            </el-tag>
            <span v-if="!roleNames.length" class="empty-text">暂无角色</span>
          </div>
        </div>
      </aside>

      <main class="profile-main">
        <el-card v-loading="loading" shadow="never" class="profile-card">
          <div slot="header" class="card-header">
            <div>
              <div class="card-header__title">基础信息</div>
            </div>
          </div>

          <div class="info-grid">
            <div class="info-item">
              <span class="info-item__label">账号</span>
              <span class="info-item__value">{{ profile.username || "-" }}</span>
            </div>
            <div class="info-item">
              <span class="info-item__label">姓名</span>
              <span class="info-item__value">{{ profile.realName || "-" }}</span>
            </div>
            <div class="info-item">
              <span class="info-item__label">手机号</span>
              <span class="info-item__value">{{ profile.phone || "-" }}</span>
            </div>
            <div class="info-item">
              <span class="info-item__label">邮箱</span>
              <span class="info-item__value">{{ profile.email || "-" }}</span>
            </div>
            <div class="info-item">
              <span class="info-item__label">创建时间</span>
              <span class="info-item__value">{{ formatDateTime(profile.createTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-item__label">最后登录</span>
              <span class="info-item__value">{{ formatDateTime(profile.lastLoginTime) }}</span>
            </div>
          </div>
        </el-card>

        <el-card shadow="never" class="profile-card">
          <div slot="header" class="card-header">
            <div>
              <div class="card-header__title">账号管理</div>
            </div>
          </div>

          <div class="action-grid">
            <button class="action-card" type="button" @click="openProfileDialog">
              <span class="action-card__icon action-card__icon--info">
                <i class="el-icon-edit-outline"></i>
              </span>
              <span class="action-card__content">
                <strong>修改个人信息</strong>
                <small>维护头像、姓名、手机号和邮箱等基础联系信息</small>
              </span>
              <i class="el-icon-arrow-right action-card__arrow"></i>
            </button>

            <button class="action-card" type="button" @click="passwordDialogVisible = true">
              <span class="action-card__icon action-card__icon--primary">
                <i class="el-icon-lock"></i>
              </span>
              <span class="action-card__content">
                <strong>修改登录密码</strong>
                <small>定期更新密码，保护后台账号安全</small>
              </span>
              <i class="el-icon-arrow-right action-card__arrow"></i>
            </button>

<!--            <button class="action-card" type="button" @click="$router.push('/dashboard')">-->
<!--              <span class="action-card__icon action-card__icon&#45;&#45;success">-->
<!--                <i class="el-icon-data-analysis"></i>-->
<!--              </span>-->
<!--              <span class="action-card__content">-->
<!--                <strong>返回工作台</strong>-->
<!--                <small>查看待办任务、库存预警和运营概览</small>-->
<!--              </span>-->
<!--              <i class="el-icon-arrow-right action-card__arrow"></i>-->
<!--            </button>-->

            <button class="action-card action-card--danger" type="button" @click="handleLogout">
              <span class="action-card__icon action-card__icon--danger">
                <i class="el-icon-switch-button"></i>
              </span>
              <span class="action-card__content">
                <strong>退出当前账号</strong>
                <small>退出后需要重新登录才能继续使用系统</small>
              </span>
              <i class="el-icon-arrow-right action-card__arrow"></i>
            </button>
          </div>
        </el-card>
      </main>
    </div>

    <el-dialog
      title="修改个人信息"
      :visible.sync="profileDialogVisible"
      width="480px"
      @closed="handleProfileDialogClosed"
    >
      <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="90px">
        <el-form-item label="头像">
          <div class="profile-avatar-editor">
            <el-upload
              action="#"
              :show-file-list="false"
              :http-request="handleAvatarUpload"
              :before-upload="beforeAvatarUpload"
            >
              <div class="profile-avatar-editor__preview">
                <img :src="profileFormAvatarUrl" alt="用户头像" />
                <div class="profile-avatar-editor__mask">上传</div>
              </div>
            </el-upload>
            <div class="profile-avatar-editor__meta">
              <div>支持 JPG、PNG、WEBP、GIF，大小不超过 2MB</div>
              <el-button v-if="profileForm.avatar" type="text" @click="clearAvatar">移除头像</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model.trim="profileForm.realName" placeholder="请输入姓名" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model.trim="profileForm.phone" placeholder="请输入手机号" maxlength="20" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model.trim="profileForm.email" placeholder="请输入邮箱" maxlength="100" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="profileDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="profileSubmitLoading" @click="handleUpdateProfile">保存修改</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="修改密码"
      :visible.sync="passwordDialogVisible"
      width="460px"
      @closed="handlePasswordDialogClosed"
    >
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="90px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordLoading" @click="handleUpdatePassword">确认修改</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getCurrentProfile, updateCurrentProfile, updatePassword } from "@/api/auth";
import { uploadAvatar } from "@/api/file";
import { resolveAvatarUrl } from "@/utils/file-url";

const roleNameMap = {
  ADMIN: "系统管理员",
  MANAGER: "仓库主管",
  PURCHASER: "采购入库员",
  PICKER: "拣货出库员"
};

const createDefaultProfile = () => ({
  id: null,
  username: "",
  realName: "",
  phone: "",
  email: "",
  avatar: "",
  status: null,
  statusText: "",
  lastLoginTime: "",
  createTime: "",
  roles: [],
  roleNames: [],
  permissions: []
});

const createDefaultPasswordForm = () => ({
  oldPassword: "",
  newPassword: "",
  confirmPassword: ""
});

const createDefaultProfileForm = () => ({
  realName: "",
  phone: "",
  email: "",
  avatar: ""
});

const normalizeProfileForm = (form) => ({
  realName: String(form.realName || "").trim(),
  phone: String(form.phone || "").trim(),
  email: String(form.email || "").trim(),
  avatar: String(form.avatar || "").trim()
});

export default {
  name: "ProfileCenter",
  data() {
    const validatePhone = (rule, value, callback) => {
      if (!value || /^1[3-9]\d{9}$/.test(String(value).trim())) {
        callback();
        return;
      }
      callback(new Error("请输入正确的手机号"));
    };
    const validateEmail = (rule, value, callback) => {
      if (!value || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(value).trim())) {
        callback();
        return;
      }
      callback(new Error("请输入正确的邮箱"));
    };
    const validateConfirmPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error("请再次输入新密码"));
        return;
      }
      if (value !== this.passwordForm.newPassword) {
        callback(new Error("两次输入的新密码不一致"));
        return;
      }
      callback();
    };
    return {
      loading: false,
      profileSubmitLoading: false,
      passwordLoading: false,
      profileDialogVisible: false,
      passwordDialogVisible: false,
      profile: createDefaultProfile(),
      profileForm: createDefaultProfileForm(),
      profileSnapshot: createDefaultProfileForm(),
      passwordForm: createDefaultPasswordForm(),
      profileRules: {
        realName: [{ required: true, message: "请输入姓名", trigger: "blur" }],
        phone: [{ validator: validatePhone, trigger: "blur" }],
        email: [{ validator: validateEmail, trigger: "blur" }]
      },
      passwordRules: {
        oldPassword: [{ required: true, message: "请输入原密码", trigger: "blur" }],
        newPassword: [{ required: true, message: "请输入新密码", trigger: "blur" }],
        confirmPassword: [{ validator: validateConfirmPassword, trigger: "blur" }]
      }
    };
  },
  computed: {
    profileAvatarUrl() {
      return resolveAvatarUrl(this.profile.avatar);
    },
    profileFormAvatarUrl() {
      return resolveAvatarUrl(this.profileForm.avatar);
    },
    roleNames() {
      const names = this.profile.roleNames || [];
      if (names.length) {
        return names;
      }
      return (this.profile.roles || []).map((role) => roleNameMap[role] || role);
    }
  },
  created() {
    this.fetchProfile();
  },
  methods: {
    async fetchProfile() {
      this.loading = true;
      try {
        const response = await getCurrentProfile();
        this.profile = {
          ...createDefaultProfile(),
          ...(response.data || {})
        };
      } finally {
        this.loading = false;
      }
    },
    openProfileDialog() {
      this.profileForm = normalizeProfileForm({
        realName: this.profile.realName,
        phone: this.profile.phone,
        email: this.profile.email,
        avatar: this.profile.avatar
      });
      this.profileSnapshot = { ...this.profileForm };
      this.profileDialogVisible = true;
      this.$nextTick(() => {
        if (this.$refs.profileFormRef) {
          this.$refs.profileFormRef.clearValidate();
        }
      });
    },
    handleUpdateProfile() {
      this.$refs.profileFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        const payload = normalizeProfileForm(this.profileForm);
        if (JSON.stringify(payload) === JSON.stringify(this.profileSnapshot)) {
          this.$message.warning("个人信息没有任何改动");
          return;
        }

        this.profileSubmitLoading = true;
        try {
          await updateCurrentProfile(payload);
          this.$message.success("个人信息更新成功");
          this.profileDialogVisible = false;
          await this.fetchProfile();
          await this.$store.dispatch("user/fetchCurrentUser");
        } finally {
          this.profileSubmitLoading = false;
        }
      });
    },
    beforeAvatarUpload(file) {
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
    async handleAvatarUpload(options) {
      try {
        const response = await uploadAvatar(options.file);
        this.profileForm.avatar = response.data && response.data.url ? response.data.url : "";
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
    clearAvatar() {
      this.profileForm.avatar = "";
    },
    handleUpdatePassword() {
      this.$refs.passwordFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.passwordLoading = true;
        try {
          await updatePassword({
            oldPassword: this.passwordForm.oldPassword,
            newPassword: this.passwordForm.newPassword
          });
          this.$message.success("密码修改成功，请重新登录");
          this.passwordDialogVisible = false;
          await this.$store.dispatch("user/logout");
          this.$router.push("/login");
        } finally {
          this.passwordLoading = false;
        }
      });
    },
    async handleLogout() {
      await this.$store.dispatch("user/logout");
      this.$router.push("/login");
    },
    handleProfileDialogClosed() {
      if (this.$refs.profileFormRef) {
        this.$refs.profileFormRef.clearValidate();
      }
    },
    handlePasswordDialogClosed() {
      this.passwordForm = createDefaultPasswordForm();
      if (this.$refs.passwordFormRef) {
        this.$refs.passwordFormRef.resetFields();
      }
    },
    formatDateTime(value) {
      if (!value) {
        return "-";
      }
      return String(value).replace("T", " ").slice(0, 19);
    }
  }
};
</script>

<style scoped>
.profile-page {
  padding-bottom: 28px;
}

.profile-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.profile-header__title {
  margin: 0;
  color: #1f2d3d;
  font-size: 24px;
  font-weight: 800;
}

.profile-header__actions {
  display: flex;
  gap: 10px;
}

.profile-layout {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 18px;
}

.profile-card {
  border: 1px solid #e8edf3;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.04);
}

.profile-card--identity {
  padding: 22px;
}

.identity-card {
  display: flex;
  align-items: center;
  flex-direction: column;
  padding: 22px 16px;
  border-radius: 16px;
  background: linear-gradient(180deg, #f7fbff 0%, #ffffff 100%);
  text-align: center;
}

.identity-card__avatar {
  display: grid;
  width: 82px;
  height: 82px;
  place-items: center;
  overflow: hidden;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #14b8a6);
  color: #fff;
  font-size: 34px;
  font-weight: 800;
  box-shadow: 0 14px 30px rgba(37, 99, 235, 0.2);
}

.identity-card__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.identity-card__name {
  margin-top: 14px;
  color: #1f2d3d;
  font-size: 20px;
  font-weight: 800;
}

.identity-card__account {
  margin-top: 5px;
  color: #8492a6;
  font-size: 13px;
}

.identity-card__status {
  margin-top: 12px;
}

.identity-meta {
  display: grid;
  gap: 10px;
  margin-top: 16px;
}

.identity-meta__item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 13px 14px;
  border: 1px solid #eef2f7;
  border-radius: 12px;
  background: #fbfdff;
}

.identity-meta__item span {
  color: #7a8798;
  font-size: 13px;
}

.identity-meta__item strong {
  color: #1f2d3d;
  font-size: 14px;
  text-align: right;
}

.role-block {
  margin-top: 18px;
}

.profile-section-title {
  margin-bottom: 10px;
  color: #303133;
  font-size: 14px;
  font-weight: 700;
}

.role-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.profile-main {
  display: grid;
  gap: 18px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card-header__title {
  color: #1f2d3d;
  font-size: 16px;
  font-weight: 800;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.info-item {
  min-height: 78px;
  padding: 14px 16px;
  border: 1px solid #edf1f7;
  border-radius: 14px;
  background: #fbfdff;
}

.info-item__label {
  display: block;
  margin-bottom: 9px;
  color: #7a8798;
  font-size: 13px;
}

.info-item__value {
  display: block;
  color: #1f2d3d;
  font-size: 15px;
  font-weight: 700;
  word-break: break-all;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 94px;
  padding: 16px;
  border: 1px solid #edf1f7;
  border-radius: 14px;
  background: #fbfdff;
  cursor: pointer;
  text-align: left;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.action-card:hover {
  border-color: #cfe1f5;
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.06);
  transform: translateY(-2px);
}

.action-card__icon {
  display: grid;
  flex-shrink: 0;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: 13px;
  font-size: 18px;
}

.action-card__icon--primary {
  background: rgba(37, 99, 235, 0.1);
  color: #2563eb;
}

.action-card__icon--success {
  background: rgba(20, 184, 166, 0.12);
  color: #0f9f8e;
}

.action-card__icon--info {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.action-card__icon--danger {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.action-card__content {
  flex: 1;
  min-width: 0;
}

.action-card__content strong {
  display: block;
  color: #1f2d3d;
  font-size: 14px;
}

.action-card__content small {
  display: block;
  margin-top: 5px;
  color: #7a8798;
  line-height: 1.45;
}

.action-card__arrow {
  color: #b7c1d0;
}

.action-card--danger:hover {
  border-color: #f7c5c5;
}

.empty-text {
  color: #909399;
  font-size: 13px;
}

.profile-avatar-editor {
  display: flex;
  align-items: center;
  gap: 14px;
}

.profile-avatar-editor__preview {
  position: relative;
  display: grid;
  width: 78px;
  height: 78px;
  place-items: center;
  overflow: hidden;
  border: 1px solid #dbe7f3;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #14b8a6);
  color: #fff;
  cursor: pointer;
  font-size: 28px;
  font-weight: 800;
  box-shadow: 0 12px 24px rgba(37, 99, 235, 0.15);
}

.profile-avatar-editor__preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-avatar-editor__mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgba(15, 23, 42, 0.48);
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  opacity: 0;
  transition: opacity 0.18s ease;
}

.profile-avatar-editor__preview:hover .profile-avatar-editor__mask {
  opacity: 1;
}

.profile-avatar-editor__meta {
  color: #8492a6;
  font-size: 13px;
  line-height: 1.7;
}

@media (max-width: 1180px) {
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .action-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .profile-header {
    flex-direction: column;
  }

  .profile-header__actions {
    width: 100%;
  }

  .profile-header__actions .el-button {
    flex: 1;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
