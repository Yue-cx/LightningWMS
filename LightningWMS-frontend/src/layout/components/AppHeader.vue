<template>
  <header class="header">
    <div>
      <div class="header-title">闪电仓业务管理系统</div>
      <div class="header-sub">一期后台骨架已初始化，可按模块继续开发</div>
    </div>

    <div class="header-actions">
      <el-tag type="success" effect="plain">开发骨架</el-tag>
      <el-dropdown @command="handleCommand">
        <span class="user-entry">
          {{ userName }}
          <i class="el-icon-arrow-down el-icon--right"></i>
        </span>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="logout">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </header>
</template>

<script>
import { removeToken } from "@/utils/auth";

export default {
  name: "AppHeader",
  computed: {
    userName() {
      return this.$store.state.user.userInfo.realName;
    }
  },
  methods: {
    handleCommand(command) {
      if (command === "logout") {
        removeToken();
        this.$store.dispatch("user/logout");
        this.$router.push("/login");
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

.header-sub {
  margin-top: 6px;
  color: #64748b;
  font-size: 13px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-entry {
  cursor: pointer;
  color: #0f172a;
  font-weight: 600;
}
</style>

