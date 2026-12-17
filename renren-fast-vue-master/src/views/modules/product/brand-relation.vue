<template>
  <el-dialog
    :title="'关联分类[' + brandName + ']'"
    :close-on-click-modal="false"
    :visible.sync="visible"
    width="60%"
  >
    <el-form :inline="true">
      <el-form-item>
        <category-cascader :catelogPath.sync="catelogPath"></category-cascader>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="associateCatelog">关联</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="dataList" border style="width: 100%">
      <el-table-column
        prop="catelogName"
        header-align="center"
        align="center"
        label="分类名"
      >
      </el-table-column>
      <el-table-column
        prop="catelogId"
        header-align="center"
        align="center"
        label="分类id"
      >
      </el-table-column>
      <el-table-column
        fixed="right"
        header-align="center"
        align="center"
        label="操作"
      >
        <template slot-scope="scope">
          <el-button
            type="text"
            size="small"
            @click="deleteHandle(scope.row)"
            >删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>
  </el-dialog>
</template>

<script>
/* eslint-disable */
import CategoryCascader from "../common/category-cascader";
export default {
  components: {
    CategoryCascader,
  },
  data() {
    return {
      catelogPath: [],
      brandId: "",
      brandName: "",
      visible: false,
      dataList: [],
    };
  },
  methods: {
    init(brandId, brandName) {
      this.brandId = brandId;
      this.brandName = brandName;
      this.catelogPath = [];
      this.visible = true;
      this.getDataList();
    },
    getDataList() {
      this.$http({
        url: this.$http.adornUrl("/product/categorybrandrelation/catelog/list"),
        method: "get",
        params: this.$http.adornParams({
          brandId: this.brandId,
        }),
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.dataList = data.data || [];
        } else {
          this.dataList = [];
        }
      }).catch(() => {
        this.dataList = [];
      });
    },
    associateCatelog() {
      if (!this.catelogPath || this.catelogPath.length === 0) {
        this.$message.error("请选择分类");
        return;
      }
      this.$http({
        url: this.$http.adornUrl("/product/categorybrandrelation/save"),
        method: "post",
        data: this.$http.adornData(
          {
            brandId: this.brandId,
            catelogId: this.catelogPath[this.catelogPath.length - 1],
          },
          false
        ),
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.$message({
            message: "关联成功",
            type: "success",
            duration: 1500,
          });
          this.getDataList();
          this.catelogPath = [];
        } else {
          this.$message.error(data.msg);
        }
      });
    },
    deleteHandle(row) {
      this.$confirm(`确定删除与分类[${row.catelogName}]的关联?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        this.$http({
          url: this.$http.adornUrl("/product/categorybrandrelation/delete"),
          method: "post",
          data: this.$http.adornData([row.id], false),
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: "删除成功",
              type: "success",
              duration: 1500,
            });
            this.getDataList();
          } else {
            this.$message.error(data.msg);
          }
        });
      });
    },
  },
};
</script>
