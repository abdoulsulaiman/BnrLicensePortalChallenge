<template>
  <div class="auth-layout">
    <div class="auth-brand">
      <div class="auth-brand-inner">
        <div class="auth-logo">
          <span class="material-icons">account_balance</span>
        </div>
        <h1>BNR LicenseHub</h1>
        <p>Banking Supervision & Licensing Portal</p>
      </div>
      <div class="auth-brand-footer">National Bank of Rwanda &copy; {{ year }}</div>
    </div>

    <div class="auth-form-panel">
      <div class="auth-card">
        <div class="auth-card-header">
          <h2>Sign In</h2>
          <p>Access your BNR LicenseHub account</p>
        </div>

        <div v-if="error" class="auth-error">
          <span class="material-icons">error_outline</span>
          {{ error }}
        </div>

        <form @submit.prevent="handleLogin" class="auth-form">
          <div class="form-group">
            <label class="form-label" for="login-email">Email Address</label>
            <div class="input-icon-wrap">
              <span class="material-icons input-icon">email</span>
              <input
                id="login-email"
                class="form-control input-with-icon"
                type="email"
                v-model="form.email"
                placeholder="name@domain.rw"
                autocomplete="email"
                required
              />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label" for="login-password">Password</label>
            <div class="input-icon-wrap">
              <span class="material-icons input-icon">lock</span>
              <input
                id="login-password"
                class="form-control input-with-icon"
                :type="showPassword ? 'text' : 'password'"
                v-model="form.password"
                placeholder="Enter your password"
                autocomplete="current-password"
                required
              />
              <span class="material-icons input-icon-right" @click="showPassword = !showPassword">
                {{ showPassword ? 'visibility_off' : 'visibility' }}
              </span>
            </div>
          </div>

          <div class="auth-options">
            <label class="remember-me">
              <input type="checkbox" v-model="form.remember" />
              <span>Remember me</span>
            </label>
          </div>

          <button type="submit" class="btn btn-primary auth-submit" :disabled="loading">
            <span v-if="loading" class="material-icons spin">autorenew</span>
            <span v-else class="material-icons">login</span>
            {{ loading ? 'Signing in...' : 'Sign In' }}
          </button>
        </form>

        <p class="auth-footer-link">
          Don't have an account?
          <router-link to="/register">Register an institution</router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import { api } from '@/services/api.js'
import { toast } from '@/services/toast.js'
import { getRedirectAfterLogin } from '@/services/auth.js'

export default {
  name: 'Login',
  data() {
    return {
      form: { email: '', password: '', remember: false },
      error: '',
      loading: false,
      showPassword: false,
    }
  },
  computed: {
    year() {
      return new Date().getFullYear()
    },
  },
  methods: {
    async handleLogin() {
      this.loading = true
      this.error = ''
      try {
        const res = await api.login(this.form.email, this.form.password)
        const token = res?.token || res?.accessToken || res?.access_token
        if (!token) throw new Error('No token received from server.')

        localStorage.setItem('bnr_token', token)

        // Merge login response user (has institutionId) with getMe (has firstName/lastName)
        const loginUser = res?.user || {}
        const meUser = await api.getMe()
        localStorage.setItem('bnr_user', JSON.stringify({ ...loginUser, ...meUser }))

        toast.success('Welcome back! Signing you in...')
        this.$router.push(getRedirectAfterLogin())
      } catch (err) {
        this.error = err.message || 'Invalid email or password.'
        toast.error(this.error)
      } finally {
        this.loading = false
      }
    },
  },
}
</script>
