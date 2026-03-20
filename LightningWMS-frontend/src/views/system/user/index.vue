<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">用户管理</h1>
        <div>当前为系统管理模块占位页，可继续接入真实接口。</div>
      </div>
      <div class="toolbar-actions">
        <el-button type="primary">新增用户</el-button>
        <el-button>导出</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="username" label="账号" min-width="140" />
        <el-table-column prop="realName" label="姓名" min-width="120" />
        <el-table-column prop="roleName" label="角色" min-width="160" />
        <el-table-column prop="statusText" label="状态" min-width="100" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small">编辑</el-button>
            <el-button type="text" size="small">分配角色</el-button>
            <el-button type="text" size="small" style="color: #ef4444">停用</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script>
export default {
  name: "SystemUserPage",
  data() {
    return {
      tableData: [
        {
          id: 1,
          username: "admin",
          realName: "系统管理员",
          roleName: "系统管理员",
          statusText: "启用",
          phone: "13800000000"
        },
        {
          id: 2,
          username: "manager",
          realName: "仓库主管",
          roleName: "仓库主管",
          statusText: "启用",
          phone: "13800000001"
        }
      ]
    };
  }
};
</script>

