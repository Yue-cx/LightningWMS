<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">商品档案</h1>
        <div>商品中心骨架页面，后续接入分类、供应商和上下架逻辑。</div>
      </div>
      <div class="toolbar-actions">
        <el-button type="primary">新增商品</el-button>
        <el-button>批量导入</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="skuCode" label="商品编码" min-width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="180" />
        <el-table-column prop="categoryName" label="分类" min-width="120" />
        <el-table-column prop="unit" label="单位" min-width="80" />
        <el-table-column prop="salePrice" label="销售价" min-width="100" />
        <el-table-column prop="statusText" label="状态" min-width="100" />
        <el-table-column label="操作" width="160">
          <template>
            <el-button type="text" size="small">编辑</el-button>
            <el-button type="text" size="small">上下架</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script>
export default {
  name: "ProductGoodsPage",
  data() {
    return {
      tableData: [
        {
          skuCode: "SKU10001",
          productName: "鲜牛奶 250ml",
          categoryName: "乳制品",
          unit: "盒",
          salePrice: "6.50",
          statusText: "上架"
        },
        {
          skuCode: "SKU10002",
          productName: "香蕉 500g",
          categoryName: "水果",
          unit: "袋",
          salePrice: "8.90",
          statusText: "上架"
        }
      ]
    };
  }
};
</script>

