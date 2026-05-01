<template>
  <header class="header">
    <div>
      <div class="header-title">闪电仓业务管理系统</div>
    </div>

    <div class="header-actions">
      <el-tag type="success" effect="plain">{{ roleText }}</el-tag>
      <el-dropdown @command="handleCommand">
        <span class="user-entry">
          <span class="header-avatar">
            <img :src="avatarUrl" alt="用户头像" />
          </span>
          {{ userName }}
          <i class="el-icon-arrow-down el-icon--right"></i>
        </span>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="profile">个人中心</el-dropdown-item>
          <el-dropdown-item command="password">修改密码</el-dropdown-item>
          <el-dropdown-item command="logout">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>

    <el-dialog
      title="修改密码"
      :visible.sync="passwordDialogVisible"
      width="460px"
      append-to-body
      @closed="handleDialogClosed"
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
  </header>
</template>

<script>
import { updatePassword } from "@/api/auth";
import { resolveAvatarUrl } from "@/utils/file-url";

const createDefaultPasswordForm = () => ({
  oldPassword: "",
  newPassword: "",
  confirmPassword: ""
});

const roleNameMap = {
  ADMIN: "系统管理员",
  MANAGER: "仓库主管",
  PURCHASER: "采购入库员",
  PICKER: "拣货出库员"
};

export default {
  name: "AppHeader",
  data() {
    const validateNewPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error("请输入新密码"));
        return;
      }
      if (value.length < 6) {
        callback(new Error("新密码长度不能少于6位"));
        return;
      }
      if (value === this.passwordForm.oldPassword) {
        callback(new Error("新密码不能与原密码相同"));
        return;
      }
      callback();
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
      passwordDialogVisible: false,
      passwordLoading: false,
      passwordForm: createDefaultPasswordForm(),
      passwordRules: {
        oldPassword: [{ required: true, message: "请输入原密码", trigger: "blur" }],
        newPassword: [{ validator: validateNewPassword, trigger: "blur" }],
        confirmPassword: [{ validator: validateConfirmPassword, trigger: "blur" }]
      }
    };
  },
  computed: {
    userName() {
      const userInfo = this.$store.state.user.userInfo || {};
      return userInfo.realName || userInfo.username || "用户";
    },
    avatarUrl() {
      return resolveAvatarUrl(this.$store.state.user.userInfo.avatar);
    },
    roleText() {
      const roles = this.$store.state.user.userInfo.roles || [];
      if (!roles.length) {
        return "未分配角色";
      }
      return roles.map((role) => roleNameMap[role] || role).join("、");
    }
  },
  methods: {
    async handleCommand(command) {
      if (command === "profile") {
        if (this.$route.path !== "/profile/index") {
          this.$router.push("/profile/index");
        }
        return;
      }
      if (command === "password") {
        this.openPasswordDialog();
        return;
      }
      if (command === "logout") {
        await this.$store.dispatch("user/logout");
        this.$router.push("/login");
      }
    },
    openPasswordDialog() {
      this.passwordForm = createDefaultPasswordForm();
      this.passwordDialogVisible = true;
      this.$nextTick(() => {
        if (this.$refs.passwordFormRef) {
          this.$refs.passwordFormRef.clearValidate();
        }
      });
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
    handleDialogClosed() {
      this.passwordForm = createDefaultPasswordForm();
      if (this.$refs.passwordFormRef) {
        this.$refs.passwordFormRef.resetFields();
      }
    }
  }
};
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(15, 23, 42, 0.08);
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(18px);
}

.header-title {
  font-size: 22px;
  font-weight: 700;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #0f172a;
  font-weight: 600;
}

.header-avatar {
  display: inline-grid;
  width: 30px;
  height: 30px;
  place-items: center;
  overflow: hidden;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #14b8a6);
  color: #fff;
  font-size: 13px;
  font-weight: 800;
  box-shadow: 0 6px 14px rgba(37, 99, 235, 0.16);
}

.header-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>
