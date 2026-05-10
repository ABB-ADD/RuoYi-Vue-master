<template>
  <div class="app-container">
    <div class="content-wrapper">
      <!-- 查询条件暂时隐藏
      <el-card class="search-card">
        <div slot="header" class="clearfix">
          <span class="card-title"><i class="el-icon-search"></i> 查询条件</span>
        </div>
        <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="80px">
          <el-form-item label="企业名称" prop="supplierName">
            <el-input v-model="queryParams.supplierName" placeholder="请输入企业名称" clearable style="width: 200px"
              @keyup.enter.native="handleQuery" />
          </el-form-item>
          <el-form-item label="提交状态" prop="applyStatus">
            <el-select v-model="queryParams.applyStatus" placeholder="请选择状态" clearable style="width: 150px">
              <el-option label="待提交" value="0" />
              <el-option label="审批中" value="1" />
              <el-option label="审核通过" value="2" />
              <el-option label="审核拒绝" value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="提交时间">
            <el-date-picker v-model="dateRange" style="width: 260px" value-format="yyyy-MM-dd HH:mm:ss" type="daterange"
              range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"
              :default-time="['00:00:00', '23:59:59']" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
      -->

      <el-card class="table-card">
        <div slot="header" class="clearfix">
          <span class="card-title"><i class="el-icon-document"></i> 提交记录列表</span>
        </div>

        <el-table v-loading="loading" :data="filteredSubmittedList" border stripe highlight-current-row
          class="record-table">
          <el-table-column label="序号" type="index" width="60" align="center" header-align="center">
            <template slot-scope="scope">
              <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="企业名称" prop="supplierName" min-width="180" :show-overflow-tooltip="true" align="center"
            header-align="center" />
          <el-table-column label="联系人" prop="contactName" width="100" align="center" header-align="center" />
          <el-table-column label="联系电话" prop="contactPhone" width="130" align="center" header-align="center" />
          <el-table-column label="行业类别" prop="industryCategory" width="150" align="center" :show-overflow-tooltip="true"
            header-align="center" />
          <el-table-column label="提交状态" prop="applyStatus" width="100" align="center" header-align="center">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.applyStatus)" size="small">
                {{ getStatusLabel(scope.row.applyStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="提交时间" prop="submitTime" width="160" align="center" header-align="center">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.submitTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="审批时间" prop="lastStatusUpdateTime" width="160" align="center" header-align="center">
            <template slot-scope="scope">
              <span
                v-if="scope.row.applyStatus === 2 || scope.row.applyStatus === 3">{{ parseTime(scope.row.lastStatusUpdateTime) }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column v-if="showRejectReasonColumn" label="审批意见" prop="rejectReason" min-width="150"
            :show-overflow-tooltip="true" align="center" header-align="center">
            <template slot-scope="scope">
              <span>{{ stripHtmlTags(scope.row.rejectReason) || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center" header-align="center">
            <template slot-scope="scope">
              <el-button type="text" size="small" icon="el-icon-view" @click="handleDetail(scope.row)">
                查看
              </el-button>
              <el-button v-if="scope.row.applyStatus === 3" type="text" size="small" icon="el-icon-edit"
                @click="handleResubmit(scope.row)">
                修改
              </el-button>
            </template>
          </el-table-column>
          <template slot="empty">
            <div class="table-empty">暂未查询到已提交数据</div>
          </template>
        </el-table>

        <pagination v-show="filteredSubmittedList.length > 0" :total="filteredSubmittedList.length"
          :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
      </el-card>

      <el-card class="table-card" style="margin-top: 20px;">
        <div slot="header" class="clearfix">
          <span class="card-title"><i class="el-icon-edit-outline"></i> 历史填写记录（草稿）</span>
        </div>

        <el-table v-loading="loading" :data="filteredDraftList" border stripe highlight-current-row class="record-table">
          <el-table-column label="序号" type="index" width="60" align="center" header-align="center">
            <template slot-scope="scope">
              <span>{{ scope.$index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="企业名称" prop="supplierName" min-width="180" :show-overflow-tooltip="true" align="center"
            header-align="center" />
          <el-table-column label="联系人" prop="contactName" width="100" align="center" header-align="center" />
          <el-table-column label="联系电话" prop="contactPhone" width="130" align="center" header-align="center" />
          <el-table-column label="行业类别" prop="industryCategory" width="150" align="center" :show-overflow-tooltip="true"
            header-align="center" />
          <el-table-column label="当前状态" prop="applyStatus" width="100" align="center" header-align="center">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.applyStatus)" size="small">
                {{ getStatusLabel(scope.row.applyStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="最新更新时间" prop="updateTime" width="160" align="center" header-align="center">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.updateTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="首次填报时间" prop="firstFillTime" width="160" align="center" header-align="center">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.firstFillTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center" header-align="center">
            <template slot-scope="scope">
              <el-button type="text" size="small" icon="el-icon-edit" @click="handleEdit(scope.row)">
                继续填写
              </el-button>
              <el-button type="text" size="small" icon="el-icon-view" @click="handleDetail(scope.row)">
                查看
              </el-button>
            </template>
          </el-table-column>
          <template slot="empty">
            <div class="table-empty">暂无草稿记录</div>
          </template>
        </el-table>
      </el-card>
    </div>

    <el-dialog title="提交详情" :visible.sync="detailVisible" width="1100px" append-to-body class="detail-dialog">
      <div class="detail-content" v-if="detailData">
        <div class="status-bar">
          <el-tag :type="getStatusType(detailData.applyStatus)" size="large" class="status-tag-large">
            {{ getStatusLabel(detailData.applyStatus) }}
          </el-tag>
          <span class="status-info" v-if="detailData.applyStatus === 3"
            style="font-size: 20px; margin-left: 15px;">驳回原因：{{ stripHtmlTags(detailData.rejectReason) || '无' }}</span>
        </div>

        <el-scrollbar class="detail-scrollbar">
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
        </el-scrollbar>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    getToken
  } from "@/utils/auth";
  import supplierBaseUrl from "@/utils/supplierConfig"
  import {
    getApplyList,
    resubmitApply
  } from "@/api/supplier"

  export default {
    name: "SupplierApplyRecord",
    data() {
      return {
        loading: false,
        total: 0,
        recordList: [],
        dateRange: [],
        detailVisible: false,
        detailData: {},
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          supplierName: undefined,
          applyStatus: undefined
        },
        submittedList: [],
        draftList: []
      };
    },
    created() {
      this.getList();
    },
    computed: {
      filteredSubmittedList() {
        return this.recordList.filter(item => item.applyStatus >= 1);
      },
      filteredDraftList() {
        return this.recordList.filter(item => item.applyStatus == 0);
      },
      showRejectReasonColumn() {
        return this.filteredSubmittedList.some(item => item.applyStatus === 3);
      }
    },
    methods: {
      stripHtmlTags(html) {
        if (!html) return '';
        return html.replace(/<[^>]*>/g, '').trim();
      },
      getList() {
        this.loading = true;
        const params = {
          pageNum: this.queryParams.pageNum,
          pageSize: this.queryParams.pageSize
        };
        if (this.queryParams.supplierName) {
          params.supplierName = this.queryParams.supplierName;
        }
        if (this.queryParams.applyStatus) {
          params.applyStatus = this.queryParams.applyStatus;
        }
        if (this.dateRange && this.dateRange.length === 2) {
          params.startTime = this.dateRange[0];
          params.endTime = this.dateRange[1];
        }

        getApplyList(params)
          .then(res => {
            if (res.code === 200) {
              const list = res.rows || [];
              this.recordList = list.map(item => this.parseRecord(item));
              this.total = res.total || 0;
            } else {
              this.$message.error(res.msg || '获取数据失败');
            }
            this.loading = false;
          })
          .catch(error => {
            console.error('获取列表失败:', error);
            this.$message.error('获取数据失败，请检查网络');
            this.loading = false;
          });
      },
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
          console.error('解析applyContent失败:', e);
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
      isEmpty(value) {
        return value === null || value === undefined || value === '';
      },
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      resetQuery() {
        this.dateRange = [];
        this.queryParams = {
          pageNum: 1,
          pageSize: 10,
          supplierName: undefined,
          applyStatus: undefined
        };
        this.handleQuery();
      },
      handleDetail(row) {
        this.detailData = this.parseRecord(row);
        this.detailVisible = true;
      },
      handleEdit(row) {
        this.$router.push({
          path: '/supplierregist/',
          query: {
            recordId: row.id
          }
        });
      },
      handleResubmit(row) {
        this.$confirm('是否确认修改此申请记录？修改后提交状态将转为待提交，需完成修改后重新提交审核。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          resubmitApply({
              applyContent: row.applyContent
            })
            .then(res => {
              if (res.code === 200) {
                this.$message.success('修改成功，状态已更新为待提交');
                this.getList();
              } else {
                this.$message.error(res.msg || '修改失败');
              }
            })
            .catch(error => {
              console.error('修改失败:', error);
              this.$message.error('修改失败，请检查网络');
            });
        }).catch(() => {});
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
        return labelMap[String(status)] || '未知';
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
    flex-direction: column;

  }

  /*  .app-container {
    padding: 20px;
    background-color: #f5f7fa;
    min-height: calc(100vh - 84px);
  } */

  .content-wrapper {
    max-width: 90%;
    margin: 0 auto;
  }

  .search-card {
    margin-bottom: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  }

  .table-card {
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

  .record-table {
    margin-top: 10px;
    border-radius: 4px;
  }

  .record-table::before {
    display: none;
  }

  ::v-deep .el-table th {
    background-color: #f8f9fb;
    color: #606266;
    font-weight: 600;
    font-size: 14px;
  }

  ::v-deep .detail-dialog .el-dialog__body {
    padding: 0;
  }

  .detail-content {
    max-height: 70vh;
    overflow: hidden;
  }

  .status-bar {
    display: flex;
    align-items: center;
    padding: 15px 20px;
    background-color: #f8f9fb;
    border-bottom: 1px solid #ebeef5;
  }

  .status-info {
    margin-left: 15px;
    color: #F56C6C;
    font-size: 14px;
  }

  .detail-scrollbar {
    height: calc(70vh - 70px);
  }

  .detail-sections {
    padding: 20px;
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

  ::v-deep .el-scrollbar__wrap {
    overflow-x: hidden;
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

  .detail-dialog ::v-deep .el-descriptions-item__label {
    background-color: #f8f9fb;
    font-weight: 600;
  }

  .table-empty {
    padding: 40px 0;
    color: #909399;
    font-size: 14px;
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
</style>
