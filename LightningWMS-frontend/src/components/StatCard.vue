<template>
  <div class="stat-card">
    <div class="stat-label">{{ label }}</div>
    <div class="stat-value">{{ value }}</div>
    <div class="stat-desc">{{ desc }}</div>
  </div>
</template>

<script>
export default {
  name: "StatCard",
  props: {
    label: {
      type: String,
      default: ""
    },
    value: {
      type: [String, Number],
      default: ""
    },
    desc: {
      type: String,
      default: ""
    }
  }
};
</script>

<style scoped>
.stat-card {
  padding: 18px;
  border-radius: 16px;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.08);
}

.stat-label {
  color: #64748b;
  font-size: 13px;
}

.stat-value {
  margin: 12px 0 8px;
  font-size: 30px;
  font-weight: 700;
}

.stat-desc {
  color: #94a3b8;
  font-size: 12px;
}
</style>

