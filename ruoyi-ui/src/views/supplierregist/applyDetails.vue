<template>
  <div class="app-container">
    <div class="content-wrapper" v-if="!accessDenied">
      <!-- 直接展示详情内容，不再使用弹窗 -->
      <el-card class="detail-card" v-loading="loading">
        <div slot="header" class="clearfix">
          <span class="card-title"><i class="el-icon-document"></i> 申请详情</span>
        </div>

        <div class="detail-content" v-if="detailData">
          <div class="status-bar">
            <el-tag :type="getStatusType(detailData.applyStatus)" size="large" class="status-tag-large">
              {{ getStatusLabel(detailData.applyStatus) }}
            </el-tag>
            <span class="status-info" v-if="detailData.applyStatus === 3"
              style="font-size: 20px; margin-left: 15px;">驳回原因：{{ stripHtmlTags(detailData.rejectReason) || '无' }}</span>
          </div>

          <div class="detail-sections">
            <div class="detail-section">
              <h4 class="section-title"><i class="el-icon-info"></i> 基本信息</h4>
              <div class="detail-grid detail-grid-border">
                <div class="detail-item">
                  <label>供应商全称</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.supplierName)}">{{ detailData.supplierName || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>供应商类型</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.supplierType)}">{{ detailData.supplierType || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>成立时间</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.establishDate)}">{{ detailData.establishDate || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>证照类型</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.licenseType)}">{{ detailData.licenseType || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>证照号码</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.licenseNumber)}">{{ detailData.licenseNumber || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>企业性质</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.enterpriseNature)}">{{ detailData.enterpriseNature || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>法人代表</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.legalRepresentative)}">{{ detailData.legalRepresentative || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>注册资本（万元）</label>
                  <span>{{ detailData.registeredCapital || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>实缴资本（万元）</label>
                  <span>{{ detailData.paidInCapital || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>所在区域</label>
                  <span :class="{'required-empty': isEmpty(detailData.area)}">{{ detailData.area || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>注册地址</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.registeredAddress)}">{{ detailData.registeredAddress || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>经营地址</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.businessAddress)}">{{ detailData.businessAddress || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>注册电话</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.registeredPhone)}">{{ detailData.registeredPhone || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>邮编</label>
                  <span>{{ detailData.postcode || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>电子邮箱</label>
                  <span>{{ detailData.email || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>行业类别</label>
                  <span
                    :class="{'required-empty': isEmpty(detailData.industryCategory)}">{{ detailData.industryCategory || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>基本户银行名称</label>
                  <span>{{ detailData.bankName || '-' }}</span>
                </div>
                <div class="detail-item">
                  <label>基本户银行账号</label>
                  <span>{{ detailData.bankAccount || '-' }}</span>
                </div>
                <div class="detail-item full-width">
                  <label>备注</label>
                  <span>{{ detailData.basicRemark || '-' }}</span>
                </div>
              </div>
            </div>

            <div class="detail-section"
              v-if="detailData.qualificationDetails && detailData.qualificationDetails.length > 0">
              <h4 class="section-title"><i class="el-icon-document"></i> 供应商资质信息</h4>
              <el-table :data="detailData.qualificationDetails" border size="small" class="detail-table">
                <el-table-column prop="qualification" label="资质类型" min-width="150" align="center" />
                <el-table-column prop="qualificationfile" label="文件" min-width="200" align="center">
                  <template slot-scope="scope">
                    <a v-if="scope.row.qualificationfile" :href="scope.row.qualificationfile" target="_blank"
                      class="file-link">查看文件</a>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column prop="licenseNo" label="证书编号" min-width="120" align="center" />
                <el-table-column prop="validDate" label="有效期" min-width="100" align="center" />
                <el-table-column prop="issueOrg" label="发证机构" min-width="120" align="center" />
                <el-table-column prop="remark" label="备注" min-width="120" align="center" />
              </el-table>
            </div>

            <div class="detail-section" v-if="detailData.contactDetails && detailData.contactDetails.length > 0">
              <h4 class="section-title"><i class="el-icon-user"></i> 业务联系人信息</h4>
              <el-table :data="detailData.contactDetails" border size="small" class="detail-table">
                <el-table-column prop="contactName" label="姓名" min-width="100" align="center" />
                <el-table-column prop="contactPosition" label="职位" min-width="100" align="center" />
                <el-table-column prop="contactPhone" label="电话" min-width="120" align="center" />
                <el-table-column prop="contactEmail" label="邮箱" min-width="150" align="center" />
                <el-table-column prop="contactFile" label="授权委托书" min-width="200" align="center">
                  <template slot-scope="scope">
                    <a v-if="scope.row.contactFile" :href="scope.row.contactFile" target="_blank"
                      class="file-link">查看文件</a>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column prop="remark" label="备注" min-width="120" align="center" />
              </el-table>
            </div>

            <div class="detail-section" v-if="detailData.businessDetails && detailData.businessDetails.length > 0">
              <h4 class="section-title"><i class="el-icon-suitcase"></i> 主营业务</h4>
              <el-table :data="detailData.businessDetails" border size="small" class="detail-table">
                <el-table-column prop="productAttr" label="产品属性" min-width="150" align="center" />
                <el-table-column prop="productType" label="产品类型" min-width="150" align="center" />
                <el-table-column prop="productCategory" label="产品类别" min-width="150" align="center" />
                <el-table-column prop="maxSupply" label="最大供应" min-width="100" align="center" />
                <el-table-column prop="deliveryCycle" label="交货周期" min-width="100" align="center" />
                <el-table-column prop="remark" label="备注" min-width="120" align="center" />
              </el-table>
            </div>

            <div class="detail-section" v-if="detailData.financeDetails && detailData.financeDetails.length > 0">
              <h4 class="section-title"><i class="el-icon-money"></i> 财务信息</h4>
              <el-table :data="detailData.financeDetails" border size="small" class="detail-table">
                <el-table-column prop="finance" label="财务指标" min-width="120" align="center" />
                <el-table-column prop="financeYear" label="具体数据(万元)" min-width="100" align="center" />
                <el-table-column prop="financeFile" label="财务文件" min-width="200" align="center">
                  <template slot-scope="scope">
                    <a v-if="scope.row.financeFile" :href="scope.row.financeFile" target="_blank"
                      class="file-link">查看文件</a>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column prop="financeRemark" label="备注" min-width="150" align="center" />
              </el-table>
            </div>

            <div class="detail-section"
              v-if="detailData.trackRecordDetails && detailData.trackRecordDetails.length > 0">
              <h4 class="section-title"><i class="el-icon-tickets"></i> 业绩信息</h4>
              <el-table :data="detailData.trackRecordDetails" border size="small" class="detail-table">
                <el-table-column prop="clientName" label="客户名称" min-width="150" align="center" />
                <el-table-column prop="clientIndustry" label="客户行业" min-width="120" align="center" />
                <el-table-column prop="projectName" label="项目名称" min-width="150" align="center" />
                <el-table-column prop="cooperationAmount" label="合作金额" min-width="100" align="center" />
                <el-table-column prop="cooperationDate" label="合作日期" min-width="120" align="center" />
                <el-table-column prop="clientContact" label="客户联系方式" min-width="150" align="center" />
              </el-table>
            </div>
          </div>
        </div>
      </el-card>
    </div>
    <div v-else class="access-denied">
      <el-result icon="error" title="非法访问" :subTitle="accessDeniedMessage" />
    </div>
  </div>
</template>

<script>
  import {
    getApplyDetail,
    getCusMenuId
  } from "@/api/supplier"
  import axios from 'axios'

  export default {
    name: "SupplierApplyDetails",
    data() {
      return {
        // 当前展示的详情数据
        detailData: {},
        loading: false,
        accessDenied: false,
        accessDeniedMessage: ''
      };
    },
    created() {
      this.checkAccessAndFetch();
    },
    methods: {
      getQueryValue(key) {
        const query = this.$route.query
        return query[key]
      },

      checkAccessAndFetch() {
        const cusMenuId = this.getQueryValue('cusMenuId');

        // 通过匿名接口获取配置值进行校验
        getCusMenuId().then(response => {
          const EXPECT_ID = response.msg;

          if (cusMenuId !== EXPECT_ID) {
            this.accessDenied = true;
            this.accessDeniedMessage = '请求参数校验失败，当前页面不允许直接访问。';
            this.$message.error('非法访问');
            return;
          }

          this.fetchDetail();
        });
      },
      /** 根据路由参数 userId 获取申请详情 */
      fetchDetail() {
        const userId = this.getQueryValue('userId');
        if (!userId) {
          this.$message.warning('缺少用户参数');
          return;
        }
        this.loading = true;
        getApplyDetail(userId)
          .then(res => {
            if (res.code === 200) {
              const record = res.data;
              if (record) {
                this.detailData = this.parseRecord(record);
              } else {
                this.detailData = {};
                this.$message.info('暂无申请记录');
              }
            } else {
              this.$message.error(res.msg || '获取详情失败');
            }
            this.loading = false;
          })
          .catch(error => {
            console.error('获取申请详情失败:', error);
            this.$message.error('获取详情失败，请检查网络');
            this.loading = false;
          });
      },

      /** 解析后端返回的记录，将 applyContent JSON 展开为各字段 */
      parseRecord(record) {
        try {
          if (record.applyContent) {
            const content = typeof record.applyContent === 'string' ?
              JSON.parse(record.applyContent) :
              record.applyContent;
            const allData = content.all || content;
            const formData = allData.formData || {};
            const contactDetails = allData.contactDetails || [];
            return {
              ...record,
              supplierName: formData.supplierName,
              supplierType: formData.supplierType,
              establishDate: formData.establishDate,
              licenseType: formData.licenseType,
              licenseNumber: formData.licenseNumber,
              enterpriseNature: formData.enterpriseNature,
              legalRepresentative: formData.legalRepresentative,
              registeredCapital: formData.registeredCapital,
              paidInCapital: formData.paidInCapital,
              area: formData.area,
              registeredAddress: formData.registeredAddress,
              businessAddress: formData.businessAddress,
              registeredPhone: formData.registeredPhone,
              postcode: formData.postcode,
              email: formData.email,
              industryCategory: formData.industryCategory,
              bankName: formData.bankName,
              bankAccount: formData.bankAccount,
              basicRemark: formData.basicRemark,
              contactName: contactDetails[0]?.contactName,
              contactPhone: contactDetails[0]?.contactPhone,
              qualificationDetails: allData.qualificationDetails || [],
              contactDetails: contactDetails,
              businessDetails: allData.businessDetails || [],
              financeDetails: allData.financeDetails || [],
              trackRecordDetails: allData.trackRecordDetails || []
            };
          }
        } catch (e) {
          console.error('解析 applyContent 失败:', e);
        }
        return {
          ...record,
          supplierName: record.supplierName,
          supplierType: null,
          establishDate: null,
          licenseType: null,
          licenseNumber: null,
          enterpriseNature: null,
          legalRepresentative: null,
          registeredCapital: null,
          paidInCapital: null,
          area: null,
          registeredAddress: null,
          businessAddress: null,
          registeredPhone: null,
          postcode: null,
          email: null,
          industryCategory: null,
          bankName: null,
          bankAccount: null,
          basicRemark: null,
          contactName: null,
          contactPhone: null,
          qualificationDetails: [],
          contactDetails: [],
          businessDetails: [],
          financeDetails: [],
          trackRecordDetails: []
        };
      },

      stripHtmlTags(html) {
        if (!html) return '';
        return html.replace(/<[^>]*>/g, '').trim();
      },
      isEmpty(value) {
        return value === null || value === undefined || value === '';
      },
      getStatusType(status) {
        const statusMap = {
          '0': 'info',
          '1': 'warning',
          '2': 'success',
          '3': 'danger'
        };
        return statusMap[String(status)] || 'info';
      },
      getStatusLabel(status) {
        const labelMap = {
          '0': '待提交',
          '1': '审核中',
          '2': '审核通过',
          '3': '审核拒绝'
        };
        return labelMap[String(status)] || '用户未开始填报';
      },
      parseTime(time) {
        if (!time) return '-';
        const date = new Date(time);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        const seconds = String(date.getSeconds()).padStart(2, '0');
        return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
      }
    }
  };
</script>

<style scoped>
  .app-container {
    width: 100% !important;
    min-width: 1200px !important;
    overflow: visible !important;
    padding: 20px;
    background-color: #f5f7fa;
    min-height: calc(100vh - 84px);
  }

  .content-wrapper {
    max-width: 90%;
    margin: 0 auto;
  }

  .detail-card {
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  }

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  .card-title i {
    margin-right: 8px;
    color: #409eff;
  }

  .status-bar {
    display: flex;
    align-items: center;
    padding: 15px 20px;
    background-color: #f8f9fb;
    border-bottom: 1px solid #ebeef5;
    border-radius: 4px;
    margin-bottom: 20px;
  }

  .status-info {
    margin-left: 15px;
    color: #F56C6C;
    font-size: 14px;
  }

  .detail-sections {
    padding: 0;
  }

  .detail-section {
    margin-bottom: 25px;
    background-color: #fff;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }

  .section-title {
    margin: 0 0 15px 0;
    padding-bottom: 10px;
    border-bottom: 2px solid #409eff;
    color: #303133;
    font-size: 16px;
    display: flex;
    align-items: center;
  }

  .section-title i {
    margin-right: 8px;
    color: #409eff;
  }

  .detail-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
  }

  .detail-grid-border .detail-item {
    border: 1px solid #ebeef5;
    padding: 10px;
    border-radius: 4px;
    background-color: #fafafa;
  }

  .detail-grid-border .detail-item.full-width {
    grid-column: 1 / -1;
  }

  .detail-item {
    display: flex;
    flex-direction: column;
  }

  .detail-item.full-width {
    grid-column: 1 / -1;
  }

  .detail-item label {
    color: #606266;
    font-size: 13px;
    margin-bottom: 5px;
  }

  .detail-item span {
    color: #303133;
    font-size: 14px;
    line-height: 1.5;
  }

  .detail-item span.required-empty {
    color: #F56C6C;
    font-weight: 500;
  }

  .detail-table {
    margin-top: 10px;
  }

  .file-link {
    color: #409eff;
    text-decoration: none;
  }

  .file-link:hover {
    text-decoration: underline;
  }

  ::v-deep .el-table td {
    padding: 12px 0;
  }

  ::v-deep .el-table--border th,
  ::v-deep .el-table--border td {
    border-right: 1px solid #ebeef5;
  }

  ::v-deep .el-table--striped .el-table__body tr.el-table__row--striped td {
    background-color: #fafafa;
  }

  ::v-deep .el-button--text {
    padding: 4px 8px;
    font-size: 13px;
  }

  ::v-deep .el-tag {
    border-radius: 4px;
    padding: 0 10px;
    height: 24px;
    line-height: 22px;
  }

  .status-tag-large {
    font-size: 20px !important;
    padding: 8px 15px !important;
    height: auto !important;
    line-height: 1.5 !important;
  }

  .access-denied {
    min-height: 320px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #fff;
    border-radius: 8px;
  }
</style>
