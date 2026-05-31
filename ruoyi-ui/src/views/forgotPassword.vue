<template>
  <div class="register">
    <el-form ref="forgotForm" :model="forgotForm" :rules="forgotRules" class="register-form">
      <h3 class="title">供应商管理系统</h3>
      <el-form-item prop="companyName">
        <el-input v-model="forgotForm.companyName" type="text" auto-complete="off" placeholder="公司名称"
          @keyup.enter.native="handleSubmit">
          <svg-icon slot="prefix" icon-class="post" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="contactPerson">
        <el-input v-model="forgotForm.contactPerson" type="text" auto-complete="off" placeholder="联系人"
          @keyup.enter.native="handleSubmit">
          <svg-icon slot="prefix" icon-class="people" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="phone">
        <el-input v-model="forgotForm.phone" type="text" auto-complete="off" placeholder="手机号"
          @keyup.enter.native="handleSubmit" maxlength="11">
          <svg-icon slot="prefix" icon-class="phone" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="code" v-if="captchaEnabled">
        <el-input v-model="forgotForm.code" auto-complete="off" placeholder="验证码" style="width: 63%"
          @keyup.enter.native="handleSubmit">
          <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
        </el-input>
        <div class="register-code">
          <img :src="codeUrl" @click="getCode" class="register-code-img" />
        </div>
      </el-form-item>
      <el-form-item style="width:100%;">
        <el-button :loading="loading" size="medium" type="primary" style="width:100%;"
          @click.native.prevent="handleSubmit">
          <span v-if="!loading">重 置 密 码</span>
          <span v-else>提 交 中...</span>
        </el-button>
        <div style="float: right;">
          <router-link class="link-type" :to="'/login'">返回登录</router-link>
        </div>
      </el-form-item>
    </el-form>
    <!-- 重置成功弹窗 -->
    <el-dialog title="密码重置成功" :visible.sync="dialogVisible" width="400px" :close-on-press-escape="false"
      :close-on-click-modal="false" :show-close="false" center>
      <div style="text-align: center; font-size: 16px; line-height: 2.5;">
        <div>登录账户：<b>{{ resetResult.username }}</b></div>
        <div>密码已重置为：<b>Aa123456</b></div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="goToLogin" style="width: 100%;">去 登 录</el-button>
      </span>
    </el-dialog>
    <div class="el-register-footer">
      <span>{{ footerContent }}</span>
    </div>
  </div>
</template>

<script>
  import {
    getCodeImg,
    forgotPassword
  } from "@/api/login"
  import defaultSettings from '@/settings'

  export default {
    name: "ForgotPassword",
    data() {
      return {
        title: process.env.VUE_APP_TITLE,
        footerContent: defaultSettings.footerContent,
        codeUrl: "",
        forgotForm: {
          companyName: "",
          contactPerson: "",
          phone: "",
          code: "",
          uuid: ""
        },
        forgotRules: {
          companyName: [{
            required: true,
            trigger: "blur",
            message: "请输入注册时的公司名称"
          }],
          contactPerson: [{
            required: true,
            trigger: "blur",
            message: "请输入注册时的联系人"
          }],
          phone: [{
            required: true,
            trigger: "blur",
            message: "请输入注册时的手机号"
          }, {
            pattern: /^1[3456789]\d{9}$/,
            message: "请输入正确的手机号",
            trigger: "blur"
          }],
          code: [{
            required: true,
            trigger: "change",
            message: "请输入验证码"
          }]
        },
        loading: false,
        captchaEnabled: true,
        dialogVisible: false,
        resetResult: {
          username: "",
          password: "Aa123456"
        }
      }
    },
    created() {
      this.getCode()
    },
    methods: {
      getCode() {
        getCodeImg().then(res => {
          this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
          if (this.captchaEnabled) {
            this.codeUrl = "data:image/gif;base64," + res.img
            this.forgotForm.uuid = res.uuid
          }
        })
      },
      handleSubmit() {
        this.$refs.forgotForm.validate(valid => {
          if (valid) {
            this.loading = true
            forgotPassword(this.forgotForm).then((res) => {
              this.loading = false
              this.resetResult.username = res.data
              this.dialogVisible = true
            }).catch(() => {
              this.loading = false
              if (this.captchaEnabled) {
                this.getCode()
              }
            })
          }
        })
      },
      goToLogin() {
        this.dialogVisible = false
        this.$router.push({
          path: "/login"
        })
      }
    }
  }
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
  .register {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
    background-image: url("../assets/images/login-background.jpg");
    background-size: cover;
  }

  .title {
    margin: 0px auto 30px auto;
    text-align: center;
    color: #707070;
  }

  .register-form {
    border-radius: 6px;
    background: #ffffff;
    width: 400px;
    padding: 25px 25px 5px 25px;
    z-index: 1;
  }

  .register-form .el-input {
    height: 38px;
  }

  .register-form .el-input input {
    height: 38px;
  }

  .register-form .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 2px;
  }

  .register-code {
    width: 33%;
    height: 38px;
    float: right;
  }

  .register-code img {
    cursor: pointer;
    vertical-align: middle;
  }

  .register-code-img {
    height: 38px;
  }

  .el-register-footer {
    height: 40px;
    line-height: 40px;
    position: fixed;
    bottom: 0;
    width: 100%;
    text-align: center;
    color: #fff;
    font-family: Arial;
    font-size: 12px;
    letter-spacing: 1px;
  }
</style>
