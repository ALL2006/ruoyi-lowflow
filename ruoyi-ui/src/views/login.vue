<template>
  <div class="login">
    <div class="login-bg-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="shape shape-4"></div>
      <div class="shape shape-5"></div>
    </div>

    <div class="main">
      <div class="left-panel">
        <div class="brand-area">
          <img src="@/assets/logo/logo.png" alt="" class="brand-logo">
          <h3>OA管理系统</h3>
          <h4>OFFICE AUTOMATION</h4>
          <p class="brand-desc">高效协同 · 智能审批 · 数据驱动</p>
        </div>
        <div class="left-decoration">
          <div class="deco-circle deco-circle-1"></div>
          <div class="deco-circle deco-circle-2"></div>
          <div class="deco-line deco-line-1"></div>
          <div class="deco-line deco-line-2"></div>
        </div>
      </div>

      <div class="right-panel">
        <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
          <div class="form-header">
            <h2 class="title">欢迎登录</h2>
            <p class="subtitle">Welcome Back</p>
          </div>
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" type="text" auto-complete="off"
                      @focus="isUsername=true" @blur="isUsername=false" placeholder="请输入用户名" prefix-icon="el-icon-user">
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              auto-complete="off"
              placeholder="请输入密码"
              @focus="isPassword=true"
              @blur="isPassword=false"
              @keyup.enter.native="handleLogin"
              prefix-icon="el-icon-lock"
            >
            </el-input>
          </el-form-item>
          <el-form-item prop="code">
            <div class="code-row">
              <el-input
                v-model="loginForm.code"
                auto-complete="off"
                placeholder="验证码"
                @focus="isValidCode=true"
                @blur="isValidCode=false"
                @keyup.enter.native="handleLogin"
                prefix-icon="el-icon-key"
              >
              </el-input>
              <div class="login-code">
                <img :src="codeUrl" @click="getCode" />
              </div>
            </div>
          </el-form-item>
          <el-checkbox v-model="loginForm.rememberMe" class="remember-me">记住密码</el-checkbox>
          <el-form-item class="login-btn-item">
            <el-button
              :loading="loading"
              type="primary"
              class="login-btn"
              @click.native.prevent="handleLogin"
            >
              <span v-if="!loading">登 录</span>
              <span v-else>登 录 中...</span>
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <div class="el-login-footer">
      <span>© 2026 吕梁野山坡食品有限公司 · OA管理系统</span>
    </div>
  </div>
</template>

<script>
  import { getCodeImg } from "@/api/login";
  import Cookies from "js-cookie";
  import { encrypt, decrypt } from '@/utils/jsencrypt'

  export default {
    name: "Login",
    data() {
      return {
        isUsername: false,
        isPassword: false,
        isValidCode: false,
        codeUrl: "",
        cookiePassword: "",
        loginForm: {
          username: "",
          password: "",
          rememberMe: false,
          code: "",
          uuid: ""
        },
        loginRules: {
          username: [
            { required: true, trigger: "blur", message: "用户名不能为空" }
          ],
          password: [
            { required: true, trigger: "blur", message: "密码不能为空" }
          ],
          code: [{ required: true, trigger: "change", message: "验证码不能为空" }]
        },
        loading: false,
        redirect: undefined
      };
    },
    watch: {
      $route: {
        handler: function(route) {
          this.redirect = route.query && route.query.redirect;
        },
        immediate: true
      }
    },
    created() {
      this.getCode();
      this.getCookie();
    },
    methods: {
      getCode() {
        getCodeImg().then(res => {
          this.codeUrl = "data:image/gif;base64," + res.img;
          this.loginForm.uuid = res.uuid;
        });
      },
      getCookie() {
        const username = Cookies.get("username");
        const password = Cookies.get("password");
        const rememberMe = Cookies.get('rememberMe')
        this.loginForm = {
          username: username === undefined ? this.loginForm.username : username,
          password: password === undefined ? this.loginForm.password : decrypt(password),
          rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
        };
      },
      handleLogin() {
        this.$refs.loginForm.validate(valid => {
          if (valid) {
            this.loading = true;
            if (this.loginForm.rememberMe) {
              Cookies.set("username", this.loginForm.username, { expires: 30 });
              Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 });
              Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 });
            } else {
              Cookies.remove("username");
              Cookies.remove("password");
              Cookies.remove('rememberMe');
            }
            this.$store
              .dispatch("Login", this.loginForm)
              .then(() => {
                this.$router.push({ path: this.redirect || "/" });
              })
              .catch(() => {
                this.loading = false;
                this.getCode();
              });
          }
        });
      }
    }
  };
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
  .login {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
    background: linear-gradient(135deg, #0D1B2A 0%, #1B2A4A 50%, #162447 100%);
    position: relative;
    overflow: hidden;
  }

  /* 背景装饰 */
  .login-bg-shapes {
    position: absolute;
    inset: 0;
    pointer-events: none;
  }
  .shape {
    position: absolute;
    border-radius: 50%;
    opacity: 0.06;
    background: #fff;
  }
  .shape-1 { width: 400px; height: 400px; top: -120px; right: -80px; }
  .shape-2 { width: 200px; height: 200px; bottom: -60px; left: -40px; }
  .shape-3 { width: 120px; height: 120px; top: 30%; left: 10%; }
  .shape-4 { width: 300px; height: 300px; bottom: 10%; right: 5%; opacity: 0.03; }
  .shape-5 { width: 80px; height: 80px; top: 15%; right: 25%; opacity: 0.08; }

  .main {
    position: relative;
    display: flex;
    width: 900px;
    height: 500px;
    background: rgba(20, 35, 58, 0.95);
    border-radius: 16px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    backdrop-filter: blur(10px);
    overflow: hidden;
    z-index: 1;
  }

  /* 左侧品牌区 */
  .left-panel {
    flex: 1;
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: center;
    padding: 60px 40px;
    overflow: hidden;
  }
  .brand-area {
    position: relative;
    z-index: 2;
  }
  .brand-logo {
    width: 100px;
    margin-bottom: 24px;
    filter: brightness(1.2);
  }
  .left-panel h3 {
    font-size: 28px;
    color: #fff;
    margin: 0 0 8px;
    font-weight: 600;
    letter-spacing: 2px;
  }
  .left-panel h4 {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.5);
    margin: 0 0 20px;
    font-weight: 400;
    letter-spacing: 4px;
  }
  .brand-desc {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.4);
    letter-spacing: 1px;
  }

  /* 左侧装饰 */
  .left-decoration {
    position: absolute;
    inset: 0;
    pointer-events: none;
  }
  .deco-circle {
    position: absolute;
    border-radius: 50%;
    border: 1px solid rgba(255, 255, 255, 0.08);
  }
  .deco-circle-1 { width: 200px; height: 200px; bottom: -60px; left: -40px; }
  .deco-circle-2 { width: 120px; height: 120px; top: 20px; right: 30px; }
  .deco-line {
    position: absolute;
    background: linear-gradient(90deg, transparent, rgba(24, 144, 255, 0.2), transparent);
    height: 1px;
  }
  .deco-line-1 { width: 180px; bottom: 80px; left: -20px; transform: rotate(-15deg); }
  .deco-line-2 { width: 120px; top: 120px; right: -10px; transform: rotate(20deg); }

  /* 右侧表单区 */
  .right-panel {
    width: 380px;
    flex-shrink: 0;
    background: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .login-form {
    width: 100%;
    padding: 40px 36px;
  }
  .form-header {
    margin-bottom: 32px;
  }
  .form-header .title {
    font-size: 22px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0 0 6px;
    position: relative;
    display: inline-block;
    padding-bottom: 10px;
  }
  .form-header .title::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    width: 32px;
    height: 3px;
    background: linear-gradient(90deg, #1890ff, #40a9ff);
    border-radius: 2px;
  }
  .form-header .subtitle {
    font-size: 12px;
    color: #bbb;
    margin: 0;
    letter-spacing: 1px;
  }

  /* 输入框 */
  .login-form .el-input {
    height: 42px;
  }
  .login-form .el-input >>> .el-input__inner {
    height: 42px;
    line-height: 42px;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    padding-left: 36px;
    font-size: 14px;
    transition: all 0.3s ease;
    background: #fafbfc;
  }
  .login-form .el-input >>> .el-input__inner:focus {
    border-color: #1890ff;
    background: #fff;
    box-shadow: 0 0 0 3px rgba(24, 144, 255, 0.1);
  }
  .login-form .el-input >>> .el-input__prefix {
    left: 10px;
    color: #bbb;
    font-size: 16px;
    transition: color 0.3s ease;
  }
  .login-form .el-input:focus-within >>> .el-input__prefix {
    color: #1890ff;
  }

  /* 验证码行 */
  .code-row {
    display: flex;
    gap: 12px;
    align-items: center;
  }
  .code-row .el-input {
    flex: 1;
  }
  .login-code {
    flex-shrink: 0;
    img {
      width: 100px;
      height: 42px;
      cursor: pointer;
      border-radius: 8px;
      border: 1px solid #e4e7ed;
      vertical-align: middle;
      transition: border-color 0.3s;
      &:hover {
        border-color: #1890ff;
      }
    }
  }

  .remember-me {
    margin-bottom: 20px;
    color: #606266;
  }
  .remember-me >>> .el-checkbox__input.is-checked .el-checkbox__inner {
    background-color: #1890ff;
    border-color: #1890ff;
  }

  .login-btn-item {
    margin-bottom: 0;
  }
  .login-btn {
    width: 100%;
    height: 44px;
    font-size: 16px;
    font-weight: 500;
    border: none;
    border-radius: 8px;
    background: linear-gradient(135deg, #1890ff, #40a9ff);
    letter-spacing: 4px;
    transition: all 0.3s ease;
    &:hover {
      background: linear-gradient(135deg, #40a9ff, #69c0ff);
      box-shadow: 0 6px 20px rgba(24, 144, 255, 0.4);
      transform: translateY(-1px);
    }
    &:active {
      transform: translateY(0);
    }
  }

  /* 底部 */
  .el-login-footer {
    position: absolute;
    bottom: 20px;
    width: 100%;
    text-align: center;
    color: rgba(255, 255, 255, 0.35);
    font-size: 12px;
    letter-spacing: 1px;
    z-index: 1;
  }
</style>
