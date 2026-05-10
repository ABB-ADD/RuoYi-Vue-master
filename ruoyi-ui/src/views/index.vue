<template>
  <div class="app-container">
    <!-- 侧边栏导航 -->
    <div class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <div class="logo-icon">
            <i class="fas fa-building"></i>
          </div>
          <div class="logo-text">
            <h2>供应商注册</h2>
          </div>
        </div>
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
        </div>
      </div>

      <div class="nav-steps">
        <div v-for="(step, index) in steps" :key="index" class="nav-step" :class="{
            'active': currentSection === index + 1,
            'completed': currentSection > index + 1
          }" @click="navigateToSection(index + 1)">
          <div class="step-number">{{ index + 1 }}</div>
          <div class="step-info">
            <div class="step-title">{{ step.title }}</div>
            <div class="step-desc">{{ step.desc }}</div>
          </div>
        </div>
      </div>

      <div class="sidebar-footer">
        <p id="copyright">© 2026 联鑫供应商管理系统</p>
        <p>专业 • 安全 • 高效</p>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <h4 class="section-title"><i class="el-icon-info"></i> 为方便您填报，申请采用分步填写模式，点击下一步系统将自动保存已填内容。
        如中途退出，可通过提交记录中的历史填报信息继续完成。</h4>

      <!-- 供应商注册表单 -->
      <el-form ref="supplierForm" :model="formData" :rules="rules" label-width="150px">
        <!-- 第一部分：基本信息 -->
        <transition name="fade">
          <div class="form-card form-section" v-show="currentSection === 1">
            <div class="card-header">
              <h3><i class="fas fa-info-circle"></i> 基本信息</h3>
              <p>填写企业营业执照等基础信息，确保信息准确无误</p>
            </div>
            <!-- <span class="user-nickname"> {{ id }} </span> -->
            <div class="form-grid">
              <!-- 供应商全称 -->
              <div class="form-item">
                <el-form-item label="供应商全称" prop="supplierName" :required="true">
                  <el-input v-model="formData.supplierName" placeholder="请输入供应商全称" disabled></el-input>
                </el-form-item>
              </div>

              <!-- 供应商类型 -->
              <div class="form-item">
                <el-form-item label="供应商类型" prop="supplierType" :required="true">
                  <el-select v-model="formData.supplierType" placeholder="请选择供应商类型" filterable>
                    <el-option value="原料供应商" label="原料供应商"></el-option>
                    <el-option value="资材供应商" label="资材供应商"></el-option>
                    <el-option value="运输供应商" label="运输供应商"></el-option>
                    <el-option value="委外供应商" label="委外供应商"></el-option>
                    <el-option value="工程供应商" label="工程供应商"></el-option>
                    <el-option value="其他供应商" label="其他供应商"></el-option>
                  </el-select>
                </el-form-item>
              </div>

              <!-- 成立时间 -->
              <div class="form-item">
                <el-form-item label="成立时间" prop="establishDate" :required="true">
                  <!-- <el-input v-model="formData.establishDate" placeholder="按“YYYY-MM-DD”格式"></el-input> -->
                  <el-date-picker v-model="formData.establishDate" type="date" placeholder="请选择成立时间"
                    value-format="yyyy-MM-dd" format="yyyy-MM-dd" style="width: 100%;" />

                </el-form-item>
              </div>



              <!-- 证照类型 -->
              <div class="form-item">
                <el-form-item label="证照类型" prop="licenseType" :required="true">
                  <el-select v-model="formData.licenseType" placeholder="请选择证照类型" filterable>
                    <el-option value="统一社会信用代码证" label="统一社会信用代码证"></el-option>
                  </el-select>
                </el-form-item>
              </div>

              <!-- 证照号码 -->
              <div class="form-item">
                <el-form-item label="证照号码" prop="licenseNumber" :required="true">
                  <el-input v-model="formData.licenseNumber" placeholder="请输入证照号码"></el-input>
                </el-form-item>
              </div>

              <!-- 企业性质 -->
              <div class="form-item">
                <el-form-item label="企业性质" prop="enterpriseNature" :required="true">
                  <el-select v-model="formData.enterpriseNature" placeholder="请选择企业性质" filterable>
                    <el-option value="国有企业" label="国有企业"></el-option>
                    <el-option value="中外合作企业" label="中外合作企业"></el-option>
                    <el-option value="中外合资企业" label="中外合资企业"></el-option>
                    <el-option value="外商独资企业" label="外商独资企业"></el-option>
                    <el-option value="集体企业" label="集体企业"></el-option>
                    <el-option value="私营企业" label="私营企业"></el-option>
                  </el-select>
                </el-form-item>
              </div>

              <!-- 法人代表 -->
              <div class="form-item">
                <el-form-item label="法人代表" prop="legalRepresentative" :required="true">
                  <el-input v-model="formData.legalRepresentative" placeholder="请输入法人代表"></el-input>
                </el-form-item>
              </div>

              <!-- 注册资本 -->
              <div class="form-item">
                <el-form-item label="注册资本（万元）">
                  <el-input v-model.number="formData.registeredCapital" type="number" placeholder="请输入注册资本"></el-input>
                </el-form-item>
              </div>

              <!-- 实缴资本 -->
              <div class="form-item">
                <el-form-item label="实缴资本（万元）">
                  <el-input v-model.number="formData.paidInCapital" type="number" placeholder="请输入实缴资本"></el-input>
                </el-form-item>
              </div>

              <!-- 所在区域 -->
              <div class="form-item">
                <el-form-item label="所在区域" prop="area" :required="true">
                  <el-select v-model="formData.area" placeholder="请选择所在区域" filterable>
                    <el-option v-for="item in areaOptions" :key="item.value" :label="item.label"
                      :value="item.value"></el-option>
                  </el-select>
                </el-form-item>
              </div>

              <!-- 注册地址 -->
              <div class="form-item">
                <el-form-item label="注册地址" prop="registeredAddress" :required="true">
                  <el-input v-model="formData.registeredAddress" placeholder="请输入注册地址"></el-input>
                </el-form-item>
              </div>

              <!-- 经营地址 -->
              <div class="form-item">
                <el-form-item label="经营地址" prop="businessAddress" :required="true">
                  <el-input v-model="formData.businessAddress" placeholder="请输入经营地址"></el-input>
                </el-form-item>
              </div>

              <!-- 注册电话 -->
              <div class="form-item">
                <el-form-item label="注册电话" prop="registeredPhone" :required="true">
                  <el-input v-model="formData.registeredPhone" placeholder="请输入注册电话"></el-input>
                </el-form-item>
              </div>

              <!-- 邮编 -->
              <div class="form-item">
                <el-form-item label="邮编">
                  <el-input v-model="formData.postcode" placeholder="请输入邮编"></el-input>
                </el-form-item>
              </div>

              <!-- 电子邮箱 -->
              <div class="form-item">
                <el-form-item label="电子邮箱">
                  <el-input v-model="formData.email" type="email" placeholder="请输入电子邮箱"></el-input>
                </el-form-item>
              </div>

              <!-- 行业类别 -->
              <div class="form-item">
                <el-form-item label="行业类别" prop="industryCategory" :required="true">
                  <el-select v-model="formData.industryCategory" placeholder="请选择行业类别" filterable>
                    <el-option value="冶金专用设备制造" label="冶金专用设备制造"></el-option>
                    <el-option value="机械设备制造" label="机械设备制造"></el-option>
                    <el-option value="矿山设备制造" label="矿山设备制造"></el-option>
                    <el-option value="通用设备制造" label="通用设备制造"></el-option>
                    <el-option value="其他" label="其他"></el-option>
                  </el-select>
                </el-form-item>
              </div>

              <!-- 基本户银行名称 -->
              <div class="form-item">
                <el-form-item label="基本户银行名称">
                  <el-input v-model="formData.bankName" placeholder="请输入基本户银行名称"></el-input>
                </el-form-item>
              </div>

              <!-- 基本户银行账号 -->
              <div class="form-item">
                <el-form-item label="基本户银行账号">
                  <el-input v-model="formData.bankAccount" placeholder="请输入基本户银行账号"></el-input>
                </el-form-item>
              </div>

              <!-- 备注 -->
              <div class="form-item full-width">
                <el-form-item label="备注">
                  <el-input v-model="formData.basicRemark" type="textarea" rows="3" placeholder="请输入备注信息"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="form-footer">
              <div></div>
              <el-button type="primary" @click="nextToSection(2)">
                下一步：供应商资质与联系人 <i class="fas fa-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </transition>

        <!-- 第二部分：供应商资质与联系人信息 -->
        <transition name="fade">
          <div class="form-card form-section" v-show="currentSection === 2">
            <div class="card-header">
              <h3><i class="fas fa-certificate"></i> 供应商资质信息</h3>
              <p>填写企业相关资质证书信息（营业执照副本为必选项）</p>
            </div>

            <div class="form-item full-width">
              <el-table :data="qualificationDetails" style="width: 100%" border>
                <el-table-column label="序号" min-width="80" type="index" :index="index => index + 1"></el-table-column>
                <el-table-column prop="qualification" label="资质类型" min-width="200">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 资质类型</span>
                  </template>
                  <template #default="scope">
                    <el-select v-model="scope.row.qualification" placeholder="请选择" filterable>
                      <el-option value="营业执照副本" label="营业执照副本"></el-option>
                      <el-option value="生产/经营许可证" label="生产/经营许可证"></el-option>
                      <el-option value="质量体系认证" label="质量体系认证"></el-option>
                      <el-option value="环境体系认证" label="环境体系认证"></el-option>
                      <el-option value="职业健康安全管理体系认证" label="职业健康安全管理体系认证"></el-option>
                      <el-option value="其他行业专项认证" label="其他行业专项认证"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="qualificationfile" label="文件上传" min-width="200">
                  <template #default="scope">
                    <el-upload class="upload-demo" :action="supplierBaseUrl + '/supplierRegister/updateFile'" :limit="1"
                      :on-success="(response, file, fileList) => handleUploadSuccess(response, file, fileList, scope.row, 'qualificationfile')"
                      :on-error="handleUploadError" :file-list="scope.row.fileList" :auto-upload="true">
                      <template slot="trigger">
                        <el-button type="primary"><i class="el-icon-upload"></i> 上传</el-button>
                      </template>
                      <template slot="tip">
                        <div class="el-upload__tip">
                          <p>支持文件格式：PDF、DOC、XLS、JPG</p>
                          <p>仅支持上传单个小于20MB的文件</p>
                        </div>
                      </template>
                    </el-upload>
                  </template>
                </el-table-column>
                <el-table-column prop="licenseNo" label="证书编号" min-width="150">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 证书编号</span>
                  </template>
                  <template #default="scope">
                    <el-input v-model="scope.row.licenseNo" placeholder="请输入证书编号"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="validDate" label="有效期" min-width="100">
                  <template #default="scope">
                    <el-input v-model="scope.row.validDate" placeholder="请输入有效期"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="issueOrg" label="发证机构" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.issueOrg" placeholder="请输入发证机构"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="remark" label="备注" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.remark" placeholder="请输入备注"></el-input>
                  </template>
                </el-table-column>
                <el-table-column label="操作" min-width="80">
                  <template #default="scope">
                    <el-button type="danger" size="small" @click="deleteRow(scope.$index, qualificationDetails)"
                      :disabled="qualificationDetails.length <= 1">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div style="text-align: center; margin-top: 20px; margin-bottom: 30px;">
              <el-button type="secondary" @click="addQualificationRow">
                <i class="fas fa-plus-circle"></i> 添加供应商资质信息行
              </el-button>
            </div>
            <div class="card-header" style="margin-top: 40px;">
              <h3><i class="fas fa-users"></i> 业务联系人信息</h3>
              <p>填写企业业务联系人信息（至少填写一位联系人，如非法人作为业务联系人，供应商应提供业务负责人委托授权书，并盖章）</p>
            </div>

            <div class="form-item full-width">
              <el-table :data="contactDetails" style="width: 100%" border>
                <el-table-column label="序号" min-width="80" type="index" :index="index => index + 1"></el-table-column>
                <el-table-column prop="contactName" label="姓名" min-width="150" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 姓名</span>
                  </template>
                  <template #default="scope">
                    <el-input v-model="scope.row.contactName" placeholder="请输入姓名"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="contactPosition" label="职位" min-width="150" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 职位</span>
                  </template>
                  <template #default="scope">
                    <el-input v-model="scope.row.contactPosition" placeholder="请输入职位"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="contactPhone" label="电话" min-width="150" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 电话</span>
                  </template>
                  <template #default="scope">
                    <el-input v-model="scope.row.contactPhone" placeholder="请输入电话"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="contactEmail" label="邮箱" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.contactEmail" placeholder="请输入邮箱"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="contactFile" label="授权委托书" min-width="200">
                  <template #default="scope">
                    <el-upload class="upload-demo" :action="supplierBaseUrl + '/supplierRegister/updateFile'" :limit="1"
                      :on-success="(response, file, fileList) => handleUploadSuccess(response, file, fileList, scope.row, 'contactFile')"
                      :on-error="handleUploadError" :file-list="scope.row.fileList" :auto-upload="true">
                      <template #trigger>
                        <el-button type="primary"><i class="el-icon-upload"></i> 上传</el-button>
                      </template>
                      <template #tip>
                        <div class="el-upload__tip">
                          <p>支持文件格式：PDF、DOC、XLS、JPG</p>
                          <p>仅支持上传单个小于20MB的文件</p>
                        </div>
                      </template>
                    </el-upload>
                  </template>
                </el-table-column>
                <el-table-column prop="remark" label="备注" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.remark" placeholder="请输入备注"></el-input>
                  </template>
                </el-table-column>
                <el-table-column label="操作" min-width="80">
                  <template #default="scope">
                    <el-button type="danger" size="small" @click="deleteRow(scope.$index, contactDetails)"
                      :disabled="contactDetails.length <= 1">
                      <i class="fas fa-times">删除</i>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div style="text-align: center; margin-top: 20px; margin-bottom: 30px;">
              <el-button type="secondary" @click="addContactRow">
                <i class="fas fa-plus-circle"></i> 添加业务联系人信息行
              </el-button>
            </div>

            <div class="form-footer">
              <el-button type="secondary" @click="navigateToSection(1)">
                <i class="fas fa-arrow-left"></i> 上一步：基本信息
              </el-button>
              <el-button type="primary" @click="nextToSection(3)">
                下一步：主营业务 <i class="fas fa-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </transition>

        <!-- 第三部分：主营业务 -->
        <transition name="fade">
          <div class="form-card form-section" v-show="currentSection === 3">
            <div class="card-header">
              <h3><i class="fas fa-boxes"></i> 主营业务</h3>
              <p>填写企业主营业务产品信息，支持添加多行数据（每行前三项为必填）</p>
            </div>

            <div class="table-container">
              <el-table :data="businessDetails" style="width: 100%" border>
                <el-table-column label="序号" min-width="80" type="index" :index="index => index + 1"></el-table-column>
                <el-table-column prop="productAttr" label="主营产品属性" min-width="150" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 主营产品属性</span>
                  </template>
                  <template #default="scope">
                    <el-select v-model="scope.row.productAttrNo" placeholder="请选择"
                      @change="handleProductAttrChange(scope.row, scope.$index)" filterable>
                      <el-option v-for="item in productAttrOptions" :key="item.value" :label="item.label"
                        :value="item.value"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="productType" label="类型" min-width="200" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 类型</span>
                  </template>
                  <template #default="scope">
                    <el-select v-model="scope.row.productTypeNo" placeholder="请选择"
                      @change="handleProductTypeChange(scope.row, scope.$index)" filterable>
                      <el-option v-for="item in scope.row.productTypeOptions" :key="item.value" :label="item.label"
                        :value="item.value"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="productCategory" label="类别" min-width="200" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 类别</span>
                  </template>
                  <template #default="scope">
                    <el-select v-model="scope.row.productCategoryNo" placeholder="请选择" filterable
                      @change="handleProductCategoryChange(scope.row, scope.$index)">
                      <el-option v-for="item in scope.row.productCategoryOptions" :key="item.value" :label="item.label"
                        :value="item.value"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="maxSupply" label="最大供应量/最短供应周期" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.maxSupply" placeholder="如：50台/10天"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="deliveryCycle" label="常规交货周期" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.deliveryCycle" placeholder="如：20天"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="remark" label="备注" min-width="100">
                  <template #default="scope">
                    <el-input v-model="scope.row.remark" placeholder="备注"></el-input>
                  </template>
                </el-table-column>
                <el-table-column label="操作" min-width="80">
                  <template #default="scope">
                    <el-button type="danger" size="small" @click="deleteRow(scope.$index, businessDetails)"
                      :disabled="businessDetails.length <= 1">
                      <i class="fas fa-times">删除</i>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div style="text-align: center; margin-top: 20px; margin-bottom: 30px;">
              <el-button type="secondary" @click="addBusinessRow">
                <i class="fas fa-plus-circle"></i> 添加产品行
              </el-button>
            </div>

            <div class="form-footer">
              <el-button type="secondary" @click="navigateToSection(2)">
                <i class="fas fa-arrow-left"></i> 上一步：资质与联系人
              </el-button>
              <el-button type="primary" @click="nextToSection(4)">
                下一步：财务状况 <i class="fas fa-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </transition>

        <!-- 第四部分：财务状况 -->
        <transition name="fade">
          <div class="form-card form-section" v-show="currentSection === 4">
            <div class="card-header">
              <h3><i class="fas fa-chart-line"></i> 财务状况</h3>
              <p>填写企业近3年的财务数据，支持上传相关证明文件</p>
            </div>

            <div class="table-container">
              <el-table :data="financeDetails" style="width: 100%" border>
                <el-table-column label="序号" min-width="80" type="index" :index="index => index + 1"></el-table-column>
                <el-table-column prop="finance" label="财务指标" min-width="250" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 财务指标</span>
                  </template>
                  <template #default="scope">
                    <el-select v-model="scope.row.finance" placeholder="请选择" filterable>
                      <el-option value="近3年营业额(万元)" label="近3年营业额(万元)"></el-option>
                      <el-option value="净利润" label="净利润"></el-option>
                      <el-option value="总资产" label="总资产"></el-option>
                      <el-option value="资产负债率" label="资产负债率"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="financeYear" label="具体数据" min-width="250" :required="true">
                  <template #header>
                    <span><span style="color: #F56C6C">*</span> 具体数据</span>
                  </template>
                  <template #default="scope">
                    <el-input v-model="scope.row.financeYear" placeholder="请输入具体数据"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="financeFile" label="资料上传" min-width="300">
                  <template #default="scope">
                    <el-upload class="upload-demo" :action="supplierBaseUrl + '/supplierRegister/updateFile'" :limit="1"
                      :on-success="(response, file, fileList) => handleUploadSuccess(response, file, fileList, scope.row, 'financeFile')"
                      :on-error="handleUploadError" :file-list="scope.row.fileList" :auto-upload="true">
                      <template #trigger>
                        <el-button type="primary"><i class="el-icon-upload"></i> 上传</el-button>
                      </template>
                      <template #tip>
                        <div class="el-upload__tip">
                          <p>支持文件格式：PDF、DOC、XLS、JPG</p>
                          <p>仅支持上传单个小于20MB的文件</p>
                        </div>
                      </template>
                    </el-upload>
                  </template>
                </el-table-column>
                <el-table-column prop="financeRemark" label="备注" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.financeRemark" placeholder="备注"></el-input>
                  </template>
                </el-table-column>
                <el-table-column label="操作" min-width="80">
                  <template #default="scope">
                    <el-button type="danger" size="small" @click="deleteRow(scope.$index, financeDetails)"
                      :disabled="financeDetails.length <= 1">
                      <i class="fas fa-times">删除</i>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div style="text-align: center; margin-top: 20px; margin-bottom: 30px;">
              <el-button type="secondary" @click="addFinanceRow">
                <i class="fas fa-plus-circle"></i> 添加财务指标
              </el-button>
            </div>

            <div class="form-footer">
              <el-button type="secondary" @click="navigateToSection(3)">
                <i class="fas fa-arrow-left"></i> 上一步：主营业务
              </el-button>
              <el-button type="primary" @click="nextToSection(5)">
                下一步：过往业绩 <i class="fas fa-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </transition>

        <!-- 第五部分：过往业绩 -->
        <transition name="fade">
          <div class="form-card form-section" v-show="currentSection === 5">
            <div class="card-header">
              <h3><i class="fas fa-history"></i> 过往业绩</h3>
              <p>填写企业近3年的主要合作客户业绩信息，优先填写钢铁行业客户业绩</p>
            </div>

            <div class="table-container">
              <el-table :data="trackRecordDetails" style="width: 100%" border>
                <el-table-column label="序号" min-width="80" type="index" :index="index => index + 1"></el-table-column>
                <el-table-column prop="clientName" label="合作客户名称" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.clientName" placeholder="客户名称"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="clientIndustry" label="客户所属行业" min-width="150">
                  <template #default="scope">
                    <el-select v-model="scope.row.clientIndustry" placeholder="请选择" filterable>
                      <el-option value="冶金" label="冶金"></el-option>
                      <el-option value="制造" label="制造"></el-option>
                      <el-option value="建筑" label="建筑"></el-option>
                      <el-option value="能源" label="能源"></el-option>
                      <el-option value="其他" label="其他"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="projectName" label="合作项目/产品名称" min-width="200">
                  <template #default="scope">
                    <el-input v-model="scope.row.projectName" placeholder="合作项目"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="cooperationAmount" label="合作金额" min-width="100">
                  <template #default="scope">
                    <el-input v-model="scope.row.cooperationAmount" placeholder="合作金额"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="cooperationDate" label="合作时间" min-width="150">
                  <template #default="scope">
                    <el-input v-model="scope.row.cooperationDate" placeholder="合作时间"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="clientContact" label="客户联系方式职务及电话" min-width="200">
                  <template #default="scope">
                    <el-input v-model="scope.row.clientContact" placeholder="联系方式"></el-input>
                  </template>
                </el-table-column>
                <el-table-column label="操作" min-width="80">
                  <template #default="scope">
                    <el-button type="danger" size="small" @click="deleteRow(scope.$index, trackRecordDetails)"
                      :disabled="trackRecordDetails.length <= 1">
                      <i class="fas fa-times">删除</i>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div style="text-align: center; margin-top: 20px; margin-bottom: 30px;">
              <el-button type="secondary" @click="addTrackRecordRow">
                <i class="fas fa-plus-circle"></i> 添加业绩行
              </el-button>
            </div>

            <div class="form-footer">
              <el-button type="secondary" @click="navigateToSection(4)">
                <i class="fas fa-arrow-left"></i> 上一步：财务状况
              </el-button>
              <div style="display: flex; gap: 15px;">
                <el-button type="secondary" @click="resetForm">
                  <i class="fas fa-redo"></i> 重置表单
                </el-button>
                <el-button type="success" @click="submitForm" :disabled="isSubmitted">
                  <i class="fas fa-check-circle"></i> 提交注册
                </el-button>
              </div>
            </div>
          </div>
        </transition>
      </el-form>
    </div>

    <el-dialog title="申请状态提示" :visible.sync="statusDialogVisible" width="500px" :close-on-click-modal="false"
      :show-close="false" center class="status-dialog">
      <div style="text-align: center; padding: 40px 0;">
        <el-tag :type="getStatusTagType(currentApplyStatus)" size="medium"
          style="font-size: 18px;  margin-bottom: 30px; display: inline-block;">
          {{ getStatusText(currentApplyStatus) }}
        </el-tag>
        <p style="font-size: 18px; color: #333; line-height: 1.5;">{{ getStatusMessage(currentApplyStatus) }}</p>
      </div>
      <div slot="footer" style="text-align: center;">
        <el-button type="primary" @click="statusDialogVisible = false">确认</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    mapGetters
  } from 'vuex'
  import {
    getToken
  } from "@/utils/auth"
  import supplierBaseUrl from "@/utils/supplierConfig"
  import {
    getApplyContent,
    getProductAttr,
    getProductDetailByType,
    getProductDetailByNo,
    saveDraft,
    getCurrentApply,
    submitApply,
    submitApplyStatus
  } from "@/api/supplier"
  export default {
    name: 'App',
    data() {
      return {
        recordId: null,
        supplierBaseUrl: supplierBaseUrl,
        currentSection: 1,
        totalSections: 5,
        statusDialogVisible: false,
        currentApplyStatus: null,
        companyName: '',
        typeOptionsCache: {},
        categoryOptionsCache: {},
        optionsLoadCount: 0,
        optionsLoadTotal: 0,
        optionsLoadTimer: null,
        steps: [{
            title: '基本信息',
            desc: '企业基础信息录入'
          },
          {
            title: '资质与联系人',
            desc: '供应商资质与联系人信息'
          },
          {
            title: '主营业务',
            desc: '产品与服务信息'
          },
          {
            title: '财务状况',
            desc: '财务数据与资料'
          },
          {
            title: '过往业绩',
            desc: '历史合作记录'
          }
        ],
        formData: {
          supplierName: '',
          supplierType: '',
          establishDate: '',
          licenseType: '',
          licenseNumber: '',
          enterpriseNature: '',
          legalRepresentative: '',
          registeredCapital: '',
          paidInCapital: '',
          area: '',
          registeredAddress: '',
          businessAddress: '',
          registeredPhone: '',
          postcode: '',
          email: '',
          industryCategory: '',
          bankName: '',
          bankAccount: '',
          basicRemark: ''
        },
        // 提交状态
        isSubmitted: false,
        rules: {
          supplierName: [{
            required: true,
            message: '供应商全称不能为空',
            trigger: 'blur'
          }],
          supplierType: [{
            required: true,
            message: '请选择供应商类型',
            trigger: 'change'
          }],
          establishDate: [{
            required: true,
            message: '请选择成立时间',
            trigger: 'change'
          }],
          licenseType: [{
            required: true,
            message: '请选择证照类型',
            trigger: 'change'
          }],
          licenseNumber: [{
            required: true,
            message: '证照号码不能为空',
            trigger: 'blur'
          }],
          enterpriseNature: [{
            required: true,
            message: '请选择企业性质',
            trigger: 'change'
          }],
          legalRepresentative: [{
            required: true,
            message: '法人代表不能为空',
            trigger: 'blur'
          }],
          area: [{
            required: true,
            message: '所在区域不能为空',
            trigger: 'change'
          }],
          registeredAddress: [{
            required: true,
            message: '注册地址不能为空',
            trigger: 'blur'
          }],
          businessAddress: [{
            required: true,
            message: '经营地址不能为空',
            trigger: 'blur'
          }],
          registeredPhone: [{
              required: true,
              message: '注册电话不能为空',
              trigger: 'blur'
            },
            {
              validator: this.validatePhone,
              trigger: 'blur'
            }
          ],
          postcode: [{
            pattern: /^\d{6}$/,
            message: '请输入正确的邮编格式',
            trigger: 'blur'
          }],
          email: [{
            type: 'email',
            message: '请输入正确的电子邮箱格式',
            trigger: 'blur'
          }],
          industryCategory: [{
            required: true,
            message: '请选择行业类别',
            trigger: 'change'
          }]
        },
        areaOptions: [],
        productAttrOptions: [],
        // 验证码相关
        captcha: '',
        captchaExpression: '',
        captchaAnswer: 0,
        qualificationDetails: [{
          qualification: '营业执照副本',
          qualificationfile: '',
          licenseNo: '',
          validDate: '',
          issueOrg: '',
          remark: '',
          fileList: []
        }],
        contactDetails: [{
          contactName: '',
          contactPosition: '',
          contactPhone: '',
          contactEmail: '',
          contactFile: '',
          remark: '',
          fileList: []
        }],
        businessDetails: [{
          productAttr: '',
          productAttrNo: '',
          productType: '',
          productTypeNo: '',
          productCategory: '',
          productCategoryNo: '',
          maxSupply: '',
          deliveryCycle: '',
          remark: '',
          productTypeOptions: [],
          productCategoryOptions: []
        }],
        financeDetails: [{
          finance: '',
          financeYear: '',
          financeFile: '',
          financeRemark: '',
          fileList: []
        }],
        trackRecordDetails: [{
          clientName: '',
          clientIndustry: '',
          projectName: '',
          cooperationAmount: '',
          cooperationDate: '',
          clientContact: ''
        }]
      };
    },
    computed: {
      ...mapGetters([
        'id',
        'nickName'
      ]),
      progressPercent() {
        return (this.currentSection / this.totalSections) * 100;
      }
    },
    mounted() {
      // 将当前实例赋值给window.vueApp，以便在弹窗中调用方法
      window.vueApp = this;

      this.loadAreaOptions();
      this.loadProductAttrOptions();

      this.checkCurrentApplyStatus();
      this.loadDraftFromServer();

      // 生成验证码
      this.generateCaptcha();
      // 监听表单数据变化，自动保存到localStorage
      this.setupAutoSave();
      this.setupStepWatcher(); // 监听跳转到步骤三

    },

    beforeUnmount() {
      // 组件卸载前保存数据
      this.saveDraft();
    },
    methods: {
      getStatusTagType(status) {
        const statusMap = {
          '0': 'info',
          '1': 'warning',
          '2': 'success',
          '3': 'danger'
        };
        return statusMap[status] || 'info';
      },
      getStatusText(status) {
        const textMap = {
          '0': '待提交',
          '1': '审核中',
          '2': '审核通过',
          '3': '审核拒绝'
        };
        return textMap[status] || '未知状态';
      },
      getStatusMessage(status) {
        const messageMap = {
          '0': '您有待提交的申请记录，可以继续填写。',
          '1': '当前申请正在审核中，暂时无法修改。',
          '2': '恭喜！您的申请已审核通过，无需再次提交。',
          '3': '您的申请被驳回，请在原记录上修改后重新提交。'
        };
        return messageMap[status] || '未知状态';
      },
      checkCurrentApplyStatus() {
        getCurrentApply().then(res => {
          if (res.code === 200 && res.data) {
            this.currentApplyStatus = res.data.applyStatus;
            this.statusDialogVisible = true;
          }
        }).catch(() => {});
      },
      // 从服务器加载草稿数据
      loadDraftFromServer() {
        getApplyContent().then(data => {
            const content = data.applyContent || data.data;
            this.recordId = data.recordId || null;
            if (data.companyName) {
              this.companyName = data.companyName;
              this.formData.supplierName = data.companyName;
            }
            if ((data.code === 200 || data.code === 0) && content) {
              try {
                const draftDataRaw = typeof content === 'string' ? JSON.parse(content) : content;
                const draftData = draftDataRaw && draftDataRaw.all ? draftDataRaw.all : draftDataRaw;
                if (!draftData || typeof draftData !== 'object') {
                  throw new Error('无效的草稿数据格式');
                }
                this.formData = draftData.formData || this.formData;
                if (this.companyName) {
                  this.formData.supplierName = this.companyName;
                }
                this.qualificationDetails = draftData.qualificationDetails || this.qualificationDetails;
                this.contactDetails = draftData.contactDetails || this.contactDetails;
                this.businessDetails = draftData.businessDetails || this.businessDetails;
                this.financeDetails = draftData.financeDetails || this.financeDetails;
                this.trackRecordDetails = draftData.trackRecordDetails || this.trackRecordDetails;
                this.currentSection = draftData.currentSection || 1;
              } catch (parseError) {
                console.error('解析草稿数据失败:', parseError);
                // this.loadFromLocalStorage();
              }
            } else {
              // this.loadFromLocalStorage();
            }
          })
          .catch(error => {
            console.error('从服务器加载草稿失败:', error);
            // this.loadFromLocalStorage();
          });
      },
      // 导航到指定部分
      navigateToSection(sectionNum) {
        if (sectionNum <= this.currentSection) {
          // 可以跳转到之前的部分
          this.currentSection = sectionNum;
          window.scrollTo({
            top: 0,
            behavior: 'smooth'
          });
        } else if (sectionNum === this.currentSection + 1) {
          // 跳转到下一部分需要验证当前部分
          if (this.currentSection === 1) {
            // 对于第一部分，使用异步验证
            this.$refs.supplierForm.validate((valid) => {
              if (valid) {
                this.currentSection = sectionNum;
                this.saveDraft();
                window.scrollTo({
                  top: 0,
                  behavior: 'smooth'
                });
              }
            });
          } else {
            // 对于其他部分，使用同步验证
            if (this.validateCurrentSection()) {
              this.currentSection = sectionNum;
              this.saveDraft();
              window.scrollTo({
                top: 0,
                behavior: 'smooth'
              });
            }
          }
        } else {
          // 跳转到非相邻的后续部分需要验证所有中间部分
          this.$message.info('请按顺序完成表单');
        }
      },

      // 下一步
      nextToSection(sectionNum) {
        if (this.currentSection === 1) {
          // 对于第一部分，使用异步验证
          this.$refs.supplierForm.validate((valid) => {
            if (valid) {
              this.proceedToNextSection(sectionNum);
            }
          });
        } else {
          // 对于其他部分，使用同步验证
          if (this.validateCurrentSection()) {
            this.proceedToNextSection(sectionNum);
          }
        }
      },

      // 跳转到下一个部分
      proceedToNextSection(sectionNum) {

        if (sectionNum === 2) {
          // 直接进入下一步
        } else if (sectionNum === 3) {
          this.saveQualification();
          this.saveContact();
          this.initBusinessDropdownOptions();
        } else if (sectionNum === 4) {
          this.saveBusiness();
        } else if (sectionNum === 5) {
          this.saveFinance();
        }
        this.currentSection = sectionNum;
        this.saveDraft();
        window.scrollTo({
          top: 0,
          behavior: 'smooth'
        });
      },

      // 验证当前部分
      validateCurrentSection() {
        let isValid = true;
        if (this.currentSection === 1) {
          // 第一部分使用同步验证
          let formValid = true;
          this.$refs.supplierForm.validate((valid) => {
            formValid = valid;
          });
          isValid = formValid;
        } else if (this.currentSection === 2) {
          isValid = this.validateQualificationSection();
        } else if (this.currentSection === 3) {
          isValid = this.validateBusinessSection();
        } else if (this.currentSection === 4) {
          isValid = this.validateFinanceSection();
        } else if (this.currentSection === 5) {
          isValid = this.validateTrackRecordSection();
        }
        return isValid;
      },

      // 验证资质与联系人部分
      validateQualificationSection() {
        let isValid = true;
        let hasBusinessLicense = false;
        // 验证资质信息
        for (let i = 0; i < this.qualificationDetails.length; i++) {
          const item = this.qualificationDetails[i];
          if (!item.qualification) {
            this.$message.error(`资质信息第 ${i + 1} 行：请选择资质类型`);
            isValid = false;
            break;
          }
          if (item.qualification === '营业执照副本') {
            hasBusinessLicense = true;
            if (!item.qualificationfile) {
              this.$message.error(`资质信息第 ${i + 1} 行：请上传营业执照副本文件`);
              isValid = false;
              break;
            }
          }
          // 证书编号改为必填
          if (!item.licenseNo) {
            this.$message.error(`资质信息第 ${i + 1} 行：请输入证书编号`);
            isValid = false;
            break;
          }
        }
        // 确保有营业执照副本
        if (isValid && !hasBusinessLicense) {
          this.$message.error('请至少添加一行资质类型为"营业执照副本"的记录');
          isValid = false;
        }
        // 验证联系人信息
        if (isValid) {
          for (let i = 0; i < this.contactDetails.length; i++) {
            const item = this.contactDetails[i];
            if (!item.contactName) {
              this.$message.error(`联系人信息第 ${i + 1} 行：请输入联系人姓名`);
              isValid = false;
              break;
            }
            if (!item.contactPosition) {
              this.$message.error(`联系人信息第 ${i + 1} 行：请输入联系人职位`);
              isValid = false;
              break;
            }
            if (!item.contactPhone) {
              this.$message.error(`联系人信息第 ${i + 1} 行：请输入联系人电话`);
              isValid = false;
              break;
            }
            if (!this.validatePhoneFormat(item.contactPhone)) {
              this.$message.error(`联系人信息第 ${i + 1} 行：请输入正确的手机号码或固定电话`);
              isValid = false;
              break;
            }
          }
        }
        return isValid;
      },

      // 验证主营业务部分
      validateBusinessSection() {
        let isValid = true;
        for (let i = 0; i < this.businessDetails.length; i++) {
          const item = this.businessDetails[i];
          if (!item.productAttrNo) {
            this.$message.error(`主营业务第 ${i + 1} 行：请选择主营产品属性`);
            isValid = false;
            break;
          }
          if (!item.productTypeNo) {
            this.$message.error(`主营业务第 ${i + 1} 行：请选择产品类型`);
            isValid = false;
            break;
          }
          if (!item.productCategoryNo) {
            this.$message.error(`主营业务第 ${i + 1} 行：请选择产品类别`);
            isValid = false;
            break;
          }
        }
        return isValid;
      },

      // 验证财务状况部分
      validateFinanceSection() {
        let isValid = true;
        for (let i = 0; i < this.financeDetails.length; i++) {
          const item = this.financeDetails[i];
          if (!item.finance) {
            this.$message.error(`财务状况第 ${i + 1} 行：请选择财务指标`);
            isValid = false;
            break;
          }
          if (!item.financeYear) {
            this.$message.error(`财务状况第 ${i + 1} 行：请输入财务数据`);
            isValid = false;
            break;
          }
        }
        return isValid;
      },

      // 验证过往业绩部分
      validateTrackRecordSection() {
        return true; // 过往业绩部分没有必填项
      },

      // 验证电话号码
      validatePhone(rule, value, callback) {
        if (value && !this.validatePhoneFormat(value)) {
          callback(new Error('请输入正确的手机号码或固定电话'));
        } else {
          callback();
        }
      },

      // 验证电话号码格式
      validatePhoneFormat(phone) {
        // 手机号
        const regMobile = /^1[3-9]\d{9}$/;
        // 固定电话（支持 010-12345678、0571-12345678、可带分机号 -1234）
        const regTel = /^(0\d{2,3}-?)?\d{7,8}(-\d{1,6})?$/;
        return regMobile.test(phone) || regTel.test(phone);
      },

      // 加载区域选项
      loadAreaOptions() {
        // 直接使用模拟数据（中国省级行政区）
        this.areaOptions = [{
            value: '北京市',
            label: '北京市'
          },
          {
            value: '天津市',
            label: '天津市'
          },
          {
            value: '河北省',
            label: '河北省'
          },
          {
            value: '山西省',
            label: '山西省'
          },
          {
            value: '内蒙古自治区',
            label: '内蒙古自治区'
          },
          {
            value: '辽宁省',
            label: '辽宁省'
          },
          {
            value: '吉林省',
            label: '吉林省'
          },
          {
            value: '黑龙江省',
            label: '黑龙江省'
          },
          {
            value: '上海市',
            label: '上海市'
          },
          {
            value: '江苏省',
            label: '江苏省'
          },
          {
            value: '浙江省',
            label: '浙江省'
          },
          {
            value: '安徽省',
            label: '安徽省'
          },
          {
            value: '福建省',
            label: '福建省'
          },
          {
            value: '江西省',
            label: '江西省'
          },
          {
            value: '山东省',
            label: '山东省'
          },
          {
            value: '河南省',
            label: '河南省'
          },
          {
            value: '湖北省',
            label: '湖北省'
          },
          {
            value: '湖南省',
            label: '湖南省'
          },
          {
            value: '广东省',
            label: '广东省'
          },
          {
            value: '广西壮族自治区',
            label: '广西壮族自治区'
          },
          {
            value: '海南省',
            label: '海南省'
          },
          {
            value: '重庆市',
            label: '重庆市'
          },
          {
            value: '四川省',
            label: '四川省'
          },
          {
            value: '贵州省',
            label: '贵州省'
          },
          {
            value: '云南省',
            label: '云南省'
          },
          {
            value: '西藏自治区',
            label: '西藏自治区'
          },
          {
            value: '陕西省',
            label: '陕西省'
          },
          {
            value: '甘肃省',
            label: '甘肃省'
          },
          {
            value: '青海省',
            label: '青海省'
          },
          {
            value: '宁夏回族自治区',
            label: '宁夏回族自治区'
          },
          {
            value: '新疆维吾尔自治区',
            label: '新疆维吾尔自治区'
          },
          {
            value: '香港特别行政区',
            label: '香港特别行政区'
          },
          {
            value: '澳门特别行政区',
            label: '澳门特别行政区'
          },
          {
            value: '台湾省',
            label: '台湾省'
          }
        ];
      },

      // 加载产品属性选项
      loadProductAttrOptions() {
        getProductAttr().then(data => {
            if (data.code === 0) {
              const productAttrs = JSON.parse(data.msg);
              this.productAttrOptions = productAttrs.map(item => ({
                value: item.type,
                label: `${item.type}-${item.name}`
              }));
            }
          })
          .catch(error => {
            console.error('获取产品属性信息失败:', error);
            this.productAttrOptions = [{
                value: 'type1',
                label: '类型1-产品属性1'
              },
              {
                value: 'type2',
                label: '类型2-产品属性2'
              },
              {
                value: 'type3',
                label: '类型3-产品属性3'
              }
            ];
          });
      },
      // 监听步骤切换，进入第3步时自动初始化下拉框
      setupStepWatcher() {
        this.$watch('currentSection', (newVal) => {
          // this.$message.success(`当前步骤：${newVal}`);

          // 只要进入第3步，无论从哪里跳过来，都执行
          if (newVal === 3) {
            this.initBusinessDropdownOptions();
          }
        });
      },
      // 初始化主营业务下拉选项（用于草稿回显）
      initBusinessDropdownOptions() {
        if (!this.businessDetails || this.businessDetails.length === 0) {
          return;
        }
        this.typeOptionsCache = {};
        this.categoryOptionsCache = {};
        this.optionsLoadCount = 0;
        this.optionsLoadTotal = 0;
        this.businessDetails.forEach((row) => {
          if (row.productAttrNo) {
            this.optionsLoadTotal++;
            if (row.productTypeNo) {
              this.optionsLoadTotal++;
            }
            this.loadProductTypeOptions(row);
          }
        });
        const loading = this.$loading({
          lock: true,
          text: '正在加载下拉选项...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        this.optionsLoadTimer = setInterval(() => {
          if (this.optionsLoadCount >= this.optionsLoadTotal) {
            clearInterval(this.optionsLoadTimer);
            loading.close();
          }
        }, 100);
      },
      loadProductTypeOptions(row) {
        if (this.typeOptionsCache[row.productAttrNo]) {
          this.$set(row, 'productTypeOptions', this.typeOptionsCache[row.productAttrNo]);
          const selectedAttr = this.productAttrOptions.find(option => option.value === row.productAttrNo);
          if (selectedAttr) {
            this.$set(row, 'productAttr', selectedAttr.label);
          }
          if (row.productTypeNo) {
            this.setProductTypeLabel(row);
            this.loadProductCategoryOptions(row);
          }
          this.optionsLoadCount++;
          return;
        }
        getProductDetailByType(row.productAttrNo)
          .then(data => {
            if (data.code === 0) {
              const productTypes = JSON.parse(data.msg);
              const options = productTypes.map(item => ({
                value: item.no,
                label: `${item.no}-${item.name}`
              }));
              this.typeOptionsCache[row.productAttrNo] = options;
              this.$set(row, 'productTypeOptions', options);
              const selectedAttr = this.productAttrOptions.find(option => option.value === row.productAttrNo);
              if (selectedAttr) {
                this.$set(row, 'productAttr', selectedAttr.label);
              }
              if (row.productTypeNo) {
                this.setProductTypeLabel(row);
                this.loadProductCategoryOptions(row);
              }
              this.optionsLoadCount++;
            }
          });
      },
      setProductTypeLabel(row) {
        if (row.productTypeOptions && row.productTypeOptions.length > 0) {
          const selectedType = row.productTypeOptions.find(option => option.value === row.productTypeNo);
          if (selectedType) {
            this.$set(row, 'productType', selectedType.label);
          }
        }
      },
      setProductCategoryLabel(row) {
        if (row.productCategoryOptions && row.productCategoryOptions.length > 0) {
          const selectedCat = row.productCategoryOptions.find(option => option.value === row.productCategoryNo);
          if (selectedCat) {
            this.$set(row, 'productCategory', selectedCat.label);
          }
        }
      },
      loadProductCategoryOptions(row) {
        if (this.categoryOptionsCache[row.productTypeNo]) {
          this.$set(row, 'productCategoryOptions', this.categoryOptionsCache[row.productTypeNo]);
          this.setProductCategoryLabel(row);
          this.optionsLoadCount++;
          return;
        }
        getProductDetailByNo(row.productTypeNo)
          .then(data => {
            if (data.code === 0) {
              const productCategories = JSON.parse(data.msg);
              const options = productCategories.map(item => ({
                value: item.no,
                label: `${item.no}-${item.name}`
              }));
              this.categoryOptionsCache[row.productTypeNo] = options;
              this.$set(row, 'productCategoryOptions', options);
              this.setProductCategoryLabel(row);
              this.optionsLoadCount++;
            }
          });
      },

      // 处理产品属性变化
      handleProductAttrChange(row, index) {
        // 1. 打开加载框
        const loading = this.$loading({
          lock: true,
          text: '正在加载产品类型...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });

        // 查找对应的产品属性名称
        const selectedAttr = this.productAttrOptions.find(option => option.value === row.productAttrNo);
        if (selectedAttr) {
          this.$set(row, 'productAttr', selectedAttr.label);
        }

        // 调用后端接口获取产品类型数据
        getProductDetailByType(row.productAttrNo)
          .then(data => {
            // 2. 关闭加载框
            loading.close();
            if (data.code === 0) {
              const productTypes = JSON.parse(data.msg);

              this.$set(row, 'productTypeOptions', productTypes.map(item => ({
                value: item.no,
                label: `${item.no}-${item.name}`
              })));
            }
          })
          .catch(error => {
            // 失败也关闭加载框
            loading.close();
            console.error('获取产品类型信息失败:', error);
            // 失败时使用默认数据
            this.$set(row, 'productTypeOptions', [{
                value: 'type1-1',
                label: '类型1-1'
              },
              {
                value: 'type1-2',
                label: '类型1-2'
              }
            ]);
          });
        this.$set(row, 'productTypeNo', '');
        this.$set(row, 'productType', '');
        this.$set(row, 'productCategoryOptions', []);
        this.$set(row, 'productCategoryNo', '');
        this.$set(row, 'productCategory', '');
      },

      // 处理产品类型变化
      handleProductTypeChange(row, index) {
        // 1. 打开加载框
        const loading = this.$loading({
          lock: true,
          text: '正在加载产品类别...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        // 查找对应的产品类型名称
        const selectedType = row.productTypeOptions.find(option => option.value === row.productTypeNo);
        if (selectedType) {
          this.$set(row, 'productType', selectedType.label);
        }

        // 调用后端接口获取产品类别数据
        getProductDetailByNo(row.productTypeNo)
          .then(data => {
            // 2. 关闭加载框
            loading.close();
            if (data.code === 0) {
              const productCategories = JSON.parse(data.msg);
              this.$set(row, 'productCategoryOptions', productCategories.map(item => ({
                value: item.no,
                label: `${item.no}-${item.name}`
              })));
            }
          })
          .catch(error => {
            // 失败也关闭加载框
            loading.close();
            console.error('获取产品类别信息失败:', error);
            // 失败时使用默认数据
            this.$set(row, 'productCategoryOptions', [{
                value: 'category1-1',
                label: '类别1-1'
              },
              {
                value: 'category1-2',
                label: '类别1-2'
              }
            ]);
          });
        this.$set(row, 'productCategoryNo', '');
        this.$set(row, 'productCategory', '');
      },

      // 处理产品类别变化
      handleProductCategoryChange(row, index) {
        // 查找对应的产品类别名称
        const selectedCategory = row.productCategoryOptions.find(option => option.value === row.productCategoryNo);
        if (selectedCategory) {
          row.productCategory = selectedCategory.label;
        }
      },

      // 添加供应商资质信息行
      addQualificationRow() {
        this.qualificationDetails.push({
          qualification: '',
          qualificationfile: '',
          licenseNo: '',
          validDate: '',
          issueOrg: '',
          remark: '',
          fileList: []
        });
      },

      // 添加业务联系人信息行
      addContactRow() {
        this.contactDetails.push({
          contactName: '',
          contactPosition: '',
          contactPhone: '',
          contactEmail: '',
          contactFile: '',
          remark: '',
          fileList: []
        });
      },

      // 添加主营业务行
      addBusinessRow() {
        this.businessDetails.push({
          productAttr: '',
          productAttrNo: '',
          productType: '',
          productTypeNo: '',
          productCategory: '',
          productCategoryNo: '',
          maxSupply: '',
          deliveryCycle: '',
          remark: '',
          productTypeOptions: [],
          productCategoryOptions: []
        });
      },

      // 添加财务指标行
      addFinanceRow() {
        this.financeDetails.push({
          finance: '',
          financeYear: '',
          financeFile: '',
          financeRemark: '',
          fileList: []
        });
      },

      // 添加过往业绩行
      addTrackRecordRow() {
        this.trackRecordDetails.push({
          clientName: '',
          clientIndustry: '',
          projectName: '',
          cooperationAmount: '',
          cooperationDate: '',
          clientContact: ''
        });
      },

      // 删除行
      deleteRow(index, list) {
        if (list.length > 1) {
          list.splice(index, 1);
          this.$message.success('已删除');
        } else {
          this.$message.error('至少需要保留一行数据');
        }
      },

      // 处理文件上传成功
      handleUploadSuccess(response, file, fileList, row, field) {
        if (response.code === 0) {
          this.$message.success('上传成功');
          row[field] = response.url;
          row.fileList = fileList;
        } else {
          this.$message.error('上传失败');
        }
      },

      // 处理文件上传失败
      handleUploadError() {
        this.$message.error('上传失败');
      },

      // 保存供应商资质信息
      saveQualification() {
        // 保存逻辑
      },

      // 保存业务联系人信息
      saveContact() {
        // 保存逻辑
      },

      // 保存主营业务信息
      saveBusiness() {
        // 保存逻辑
      },

      // 保存财务状况信息
      saveFinance() {
        // 保存逻辑
      },

      // 保存草稿
      saveDraft() {
        const draftData = {
          formData: this.formData,
          qualificationDetails: this.qualificationDetails,
          contactDetails: this.contactDetails,
          businessDetails: this.businessDetails.map(item => {
            const {
              productTypeOptions,
              productCategoryOptions,
              ...rest
            } = item;
            return rest;
          }),
          financeDetails: this.financeDetails,
          trackRecordDetails: this.trackRecordDetails,
          currentSection: this.currentSection
        };

        saveDraft(draftData)
          .then(response => {
            if (response.code === 200 || response.code === 0) {
              if (response.recordId) {
                this.recordId = response.recordId;
              }
            } else {
              this.$message.error('草稿保存失败：' + response.msg);
            }
          })
          .catch(error => {
            console.error('Error:', error);
            this.$message.error('草稿保存失败');
          });
      },

      // 重置表单
      resetForm() {
        this.$confirm('确定要重置所有表单数据吗？', '确认重置', {
          confirmButtonText: '确定重置',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          // 重置主表单字段
          if (this.$refs.supplierForm) {
            this.$refs.supplierForm.resetFields();
          }

          // 显式重置所有formData字段，确保包括那些没有验证规则的字段
          this.formData = {
            supplierType: '',
            establishDate: '',
            licenseType: '',
            licenseNumber: '',
            enterpriseNature: '',
            legalRepresentative: '',
            registeredCapital: '',
            paidInCapital: '',
            area: '',
            registeredAddress: '',
            businessAddress: '',
            registeredPhone: '',
            postcode: '',
            email: '',
            industryCategory: '',
            bankName: '',
            bankAccount: '',
            basicRemark: ''
          };

          if (this.companyName) {
            this.formData.supplierName = this.companyName;
          }

          // 重置到第一页
          this.currentSection = 1;

          // 强制重置所有可输入细节
          // 重置供应商资质信息
          this.qualificationDetails = [{
            qualification: '营业执照副本',
            qualificationfile: '',
            licenseNo: '',
            validDate: '',
            issueOrg: '',
            remark: '',
            fileList: []
          }];

          // 重置联系人信息
          this.contactDetails = [{
            contactName: '',
            contactPosition: '',
            contactPhone: '',
            contactEmail: '',
            contactFile: '',
            remark: '',
            fileList: []
          }];

          // 重置主营业务信息
          this.businessDetails = [{
            productAttr: '',
            productAttrNo: '',
            productType: '',
            productTypeNo: '',
            productCategory: '',
            productCategoryNo: '',
            maxSupply: '',
            deliveryCycle: '',
            remark: '',
            productTypeOptions: [],
            productCategoryOptions: []
          }];

          // 重置财务状况信息
          this.financeDetails = [{
            finance: '',
            financeYear: '',
            financeFile: '',
            financeRemark: '',
            fileList: []
          }];

          // 重置过往业绩信息
          this.trackRecordDetails = [{
            clientName: '',
            clientIndustry: '',
            projectName: '',
            cooperationAmount: '',
            cooperationDate: '',
            clientContact: ''
          }];

          // 清除localStorage数据
          this.clearLocalStorage();

          // 显示成功提示
          this.$message.success('表单已重置');
        }).catch(() => {
          // 取消重置
        });
      },

      // 提交表单
      submitForm() {
        // 先获取当前申请状态
        getCurrentApply().then(res => {
          if (res.code === 200 && res.data) {
            const currentStatus = res.data.applyStatus;
            // 0-待提交, 1-审核中, 2-审核通过, 3-审核拒绝
            if (currentStatus === 1) {
              this.$message.warning('当前有审核中的记录，无法提交新申请');
              return;
            }
            if (currentStatus === 2) {
              this.$message.warning('当前账号已经注册，请勿重复注册。如需注册新单位，请重新申请账号');
              return;
            }
            if (currentStatus === 3) {
              this.$message.warning('已有审批拒绝记录，请在原记录上修改后重新提交');
              return;
            }
          }
          // 状态检查通过，继续提交流程
          this.doSubmitForm();
        }).catch(err => {
          console.error('获取申请状态失败:', err);
          // 获取状态失败时，允许继续提交
          this.doSubmitForm();
        });
      },

      // 执行提交表单（状态检查通过后调用）
      doSubmitForm() {
        if (this.validateCurrentSection()) {
          // 收集表单数据
          const data = {
            registerId: this.recordId,
            // 新增 recordId 字段
            ...this.formData,
            qualificationDetails: this.qualificationDetails,
            contactDetails: this.contactDetails,
            businessDetails: this.businessDetails,
            financeDetails: this.financeDetails,
            trackRecordDetails: this.trackRecordDetails
          };

          // 重新生成验证码，确保每次弹窗都有新的验证码
          this.generateCaptcha();

          // 显示验证码弹窗
          this.$alert(`
          <div style="padding: 30px; background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%); border-radius: 10px; text-align: center;">
            <h3 style="margin-bottom: 25px; color: #333; font-size: 18px; font-weight: 600;">验证码校验</h3>
            <div style="margin-bottom: 30px; text-align: center;">
              <div id="captchaContainer" style="font-size: 24px; margin: 0 auto 20px; padding: 15px 30px; background: #f8f9fa; border-radius: 8px; display: inline-block; box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1); border: 1px solid #e4e7ed; position: relative; overflow: hidden; font-family: 'Arial', 'Helvetica', 'Times New Roman', serif; font-weight: bold; color: #333;">
                ${this.captchaExpression}
                <div id="captchaNoise" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; pointer-events: none;"></div>
              </div>
            </div>
            <div style="margin-bottom: 25px;">
              <input
                id="captchaInput"
                placeholder="请输入计算结果"
                style="width: 250px; padding: 12px; border: 1px solid #dcdfe6; border-radius: 4px; font-size: 16px; text-align: center;"
                type="number"
              />
            </div>
          </div>
        `, '验证码校验', {
            confirmButtonText: '验证',
            cancelButtonText: '取消',
            showCancelButton: true,
            dangerouslyUseHTMLString: true,
            customClass: 'captcha-dialog',
            buttonSize: 'large',
            beforeClose: (action, instance, done) => {
              if (action === 'confirm') {
                if (this.validateCaptcha()) {
                  // 验证通过，继续提交
                  done();
                } else {
                  // 验证失败，阻止关闭
                  return false;
                }
              } else {
                // 取消操作，重新生成验证码
                this.generateCaptcha();
                done();
              }
            }
          }).then(() => {
            // 验证码验证通过，显示确认弹窗fv
            return this.$confirm('供应商注册，请点击确认按钮进行保存！', '注册确认', {
              confirmButtonText: '确认',
              showCancelButton: false,
              type: 'success',
              message: `
              <div style="padding: 20px; text-align: center;">
                <div style="font-size: 60px; color: #67c23a; margin-bottom: 20px;">
                  <!--<i class="fas fa-check-circle"></i>-->
                </div>
                <h3 style="font-size: 1.5rem; margin-bottom: 15px; color: #333;">供应商注册，请点击确认按钮进行保存！</h3>
                <div style="background: #f8f9fa; padding: 20px; border-radius: 10px; margin-bottom: 25px; text-align: left;">
                  <p style="margin-bottom: 5px;"><strong>供应商名称：</strong>${data.supplierName || ''}</p>
                  <p style="margin-bottom: 5px;"><strong>注册电话：</strong>${data.registeredPhone || ''}</p>
                  <p style="margin-bottom: 5px;"><strong>提交时间：</strong>${new Date().toLocaleString()}</p>
                </div>
                <p style="color: #666; line-height: 1.5;">系统将在 1-3 个工作日内完成审核，审核结果可登录系统后在提交记录页面查询。</p>
              </div>
            `,
              dangerouslyUseHTMLString: true
            });
          }).then(() => {
            // 显示加载中提示
            const loading = this.$loading({
              lock: true,
              text: '提交中...',
              background: 'rgba(0, 0, 0, 0.7)'
            });

            // 提交数据到后端
            submitApply(data)
              .then(response => {
                loading.close();
                if (response.code === 0) {
                  this.$message.success('提交成功');

                  submitApplyStatus().then(res => {
                    if (res.code === 0) {
                      getCurrentApply();
                    }
                  }).catch(err => {
                    console.error('更新状态失败:', err);
                  });

                  // 注册成功后清除localStorage数据
                  this.clearLocalStorage();
                  // 禁用提交按钮，防止重复提交
                  this.isSubmitted = true;
                } else {
                  this.$message.error('提交失败：请稍后再试');
                }
              })
              .catch(error => {
                loading.close();
                console.error('提交失败:', error);
                this.$message.error('提交失败：网络错误，请稍后重试');
              });
          }).catch(() => {
            // 取消操作
          });

          // 生成干扰像素和随机字体样式
          setTimeout(() => {
            this.generateCaptchaNoise();
            this.randomizeCaptchaStyle();
          }, 100);
        }
      },
      // 从localStorage加载数据
      loadFromLocalStorage() {
        try {
          const savedData = localStorage.getItem('supplierRegisterForm');
          if (savedData) {
            const data = JSON.parse(savedData);
            this.formData = {
              ...data.formData
            };
            this.qualificationDetails = [...data.qualificationDetails];
            this.contactDetails = [...data.contactDetails];
            this.businessDetails = [...data.businessDetails];
            this.financeDetails = [...data.financeDetails];
            this.trackRecordDetails = [...data.trackRecordDetails];
            this.currentSection = data.currentSection || 1;
          }
        } catch (error) {
          console.error('从localStorage加载数据失败:', error);
        }
      },

      // 保存数据到localStorage
      saveToLocalStorage() {
        try {
          const data = {
            formData: this.formData,
            qualificationDetails: this.qualificationDetails,
            contactDetails: this.contactDetails,
            businessDetails: this.businessDetails,
            financeDetails: this.financeDetails,
            trackRecordDetails: this.trackRecordDetails,
            currentSection: this.currentSection
          };
          localStorage.setItem('supplierRegisterForm', JSON.stringify(data));
        } catch (error) {
          console.error('保存数据到localStorage失败:', error);
        }
      },

      // 设置自动保存
      setupAutoSave() {
        // 监听表单数据变化
        this.$watch('formData', () => {
          this.saveToLocalStorage();
        }, {
          deep: true
        });

        this.$watch('qualificationDetails', () => {
          this.saveToLocalStorage();
        }, {
          deep: true
        });

        this.$watch('contactDetails', () => {
          this.saveToLocalStorage();
        }, {
          deep: true
        });

        this.$watch('businessDetails', () => {
          this.saveToLocalStorage();
        }, {
          deep: true
        });

        this.$watch('financeDetails', () => {
          this.saveToLocalStorage();
        }, {
          deep: true
        });

        this.$watch('trackRecordDetails', () => {
          this.saveToLocalStorage();
        }, {
          deep: true
        });

        this.$watch('currentSection', () => {
          this.saveToLocalStorage();
        });
      },

      // 清除localStorage数据
      clearLocalStorage() {
        try {
          localStorage.removeItem('supplierRegisterForm');
        } catch (error) {
          console.error('清除localStorage数据失败:', error);
        }
      },

      // 生成前端验证码（一位数的加减乘除）
      generateCaptcha() {
        const operators = ['+', '-', '*'];
        const num1 = Math.floor(Math.random() * 9) + 1; // 1-9
        const num2 = Math.floor(Math.random() * 9) + 1; // 1-9
        const operator = operators[Math.floor(Math.random() * operators.length)];

        let answer;
        let expression;

        switch (operator) {
          case '+':
            answer = num1 + num2;
            expression = `${num1} + ${num2} = ?`;
            break;
          case '-':
            // 确保结果为正数
            const max = Math.max(num1, num2);
            const min = Math.min(num1, num2);
            answer = max - min;
            expression = `${max} - ${min} = ?`;
            break;
          case '*':
            answer = num1 * num2;
            expression = `${num1} × ${num2} = ?`;
            break;
        }

        this.captchaExpression = expression;
        this.captchaAnswer = answer;
        this.captcha = ''; // 清空输入
      },

      // 刷新验证码
      refreshCaptcha() {
        // 生成新的验证码
        this.generateCaptcha();

        // 仅刷新验证码，不重新提交表单
        // 直接操作DOM更新验证码表达式
        setTimeout(() => {
          // 尝试多种选择器来找到验证码元素
          const captchaElements = [
            document.querySelector('.captcha-dialog .el-dialog__body > div:nth-child(2) > div'),
            document.querySelector('.captcha-dialog .el-dialog__body div div'),
            document.querySelector('.el-dialog__body > div:nth-child(2) > div'),
            document.querySelector('.el-dialog__body div div')
          ];

          let captchaElement = null;
          for (let i = 0; i < captchaElements.length; i++) {
            if (captchaElements[i]) {
              captchaElement = captchaElements[i];
              break;
            }
          }

          if (captchaElement) {
            captchaElement.textContent = this.captchaExpression;
          }

          // 清空输入框
          const captchaInput = document.getElementById('captchaInput');
          if (captchaInput) {
            captchaInput.value = '';
          }
        }, 100);
      },

      // 验证验证码
      validateCaptcha() {
        // 获取输入框的值
        const captchaInput = document.getElementById('captchaInput');
        if (!captchaInput) {
          this.$message.error('验证码输入框未找到');
          return false;
        }

        const captchaValue = captchaInput.value;
        if (!captchaValue) {
          this.$message.error('请输入验证码');
          return false;
        }

        // 验证前端生成的算术题结果
        if (parseInt(captchaValue) !== this.captchaAnswer) {
          this.$message.error('验证码错误，请重新输入');
          // 验证失败后不清空输入，让用户重新输入
          return false;
        }

        // 将输入值保存到this.captcha
        this.captcha = captchaValue;
        return true;
      },

      // 生成验证码干扰像素
      generateCaptchaNoise() {
        const noiseElement = document.getElementById('captchaNoise');
        if (noiseElement) {
          // 清空之前的干扰
          noiseElement.innerHTML = '';

          // 生成随机干扰点
          for (let i = 0; i < 50; i++) {
            const dot = document.createElement('div');
            dot.style.position = 'absolute';
            dot.style.width = Math.random() * 3 + 1 + 'px';
            dot.style.height = Math.random() * 3 + 1 + 'px';
            dot.style.backgroundColor = 'rgba(0, 0, 0, ' + (Math.random() * 0.3 + 0.1) + ')';
            dot.style.left = Math.random() * 100 + '%';
            dot.style.top = Math.random() * 100 + '%';
            dot.style.borderRadius = '50%';
            noiseElement.appendChild(dot);
          }

          // 生成随机干扰线
          for (let i = 0; i < 5; i++) {
            const line = document.createElement('div');
            line.style.position = 'absolute';
            line.style.width = Math.random() * 100 + 50 + 'px';
            line.style.height = '1px';
            line.style.backgroundColor = 'rgba(0, 0, 0, ' + (Math.random() * 0.2 + 0.1) + ')';
            line.style.left = Math.random() * 100 + '%';
            line.style.top = Math.random() * 100 + '%';
            line.style.transform = 'rotate(' + Math.random() * 360 + 'deg)';
            noiseElement.appendChild(line);
          }
        }
      },

      // 随机验证码样式
      randomizeCaptchaStyle() {
        const container = document.getElementById('captchaContainer');
        if (container) {
          // 随机字体
          const fonts = ['Arial', 'Helvetica', 'Times New Roman', 'Georgia', 'Courier New', 'Verdana'];
          const randomFont = fonts[Math.floor(Math.random() * fonts.length)];
          container.style.fontFamily = randomFont;

          // 随机字体大小
          const fontSize = Math.floor(Math.random() * 6) + 20;
          container.style.fontSize = fontSize + 'px';

          // 随机字间距
          const letterSpacing = Math.random() * 3 + 1;
          container.style.letterSpacing = letterSpacing + 'px';

          // 随机颜色
          const colors = ['#333', '#555', '#666', '#777', '#888'];
          const randomColor = colors[Math.floor(Math.random() * colors.length)];
          container.style.color = randomColor;
        }
      },

      // 禁用今天之后的日期
      disabledDate(time) {
        return time.getTime() > Date.now();
      }
    }
  };
</script>

<style>
  @import "../assets/styles/main.css";


  .section-title i {
    margin-right: 8px;
    color: #409eff;
    margin-bottom: 10px;
    font-size: 16px;
  }

  /* 组件内样式 */
  .app-container {
    display: flex;
    min-height: 100vh;
    width: 100%;
  }

  /* 确保label不换行且不被输入框挡住 */
  :deep(.el-form-item) {
    display: flex;
    align-items: center;
    /* width: 100%; */
  }

  /* 修复日期选择器宽度问题 */
  :deep(.el-date-picker) {
    width: 400px !important;
    min-width: 322px !important;
    /* Element Plus 默认宽度 */
  }

  :deep(.el-form-item__label) {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    flex-shrink: 0;
    min-width: 120px;
    max-width: 200px;
    padding-right: 15px;
    box-sizing: border-box;
  }

  :deep(.el-form-item__content) {
    flex: 1;
    min-width: 0;
    box-sizing: border-box;
  }

  /* 验证码弹窗样式 */
  :deep(.captcha-dialog) {
    border-radius: 10px !important;
    overflow: hidden;
    width: 90% !important;
    max-width: 500px !important;
  }

  :deep(.captcha-dialog .el-message-box__header) {
    background: #f5f7fa;
    border-bottom: 1px solid #e4e7ed;
    padding: 20px;
  }

  :deep(.captcha-dialog .el-message-box__title) {
    font-size: 18px;
    font-weight: 600;
    color: #333;
  }

  :deep(.captcha-dialog .el-message-box__content) {
    padding: 0;
  }

  :deep(.captcha-dialog .el-message-box__message) {
    width: 100% !important;
    margin: 0 !important;
    padding: 0 !important;
  }

  :deep(.captcha-dialog .el-message-box__message > div) {
    width: 100% !important;
  }

  :deep(.captcha-dialog .el-message-box__footer) {
    background: #f5f7fa;
    border-top: 1px solid #e4e7ed;
    padding: 20px;
    text-align: center;
  }

  :deep(.captcha-dialog .el-button--primary) {
    background: #409eff;
    border-color: #409eff;
    padding: 12px 24px;
    font-size: 16px;
  }

  :deep(.captcha-dialog .el-button--primary:hover) {
    background: #66b1ff;
    border-color: #66b1ff;
  }

  :deep(.captcha-dialog .el-button--default) {
    padding: 12px 24px;
    font-size: 16px;
  }

  /* 禁用状态的提交按钮样式 */
  :deep(.el-button--success:disabled) {
    background: #c0c4cc !important;
    border-color: #c0c4cc !important;
    color: #fff !important;
    cursor: not-allowed;
  }

  /* 申请状态提示对话框垂直居中 */
  .status-dialog {
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .status-dialog :deep(.el-dialog) {
    margin: 0 !important;
    max-height: 90vh;
  }

  .status-dialog :deep(.el-dialog__body) {
    font-size: 18px;
  }

  .status-dialog :deep(.el-tag) {
    height: auto !important;
    line-height: 1.5 !important;
  }
</style>
