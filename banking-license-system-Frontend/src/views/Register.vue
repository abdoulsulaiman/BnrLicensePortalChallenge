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
          <h2>Register Institution</h2>
          <p>Create your institution account</p>
        </div>

        <div v-if="error" class="auth-error">
          <span class="material-icons">error_outline</span>
          {{ error }}
        </div>
        <div v-if="success" class="auth-success">
          <span class="material-icons">check_circle</span>
          Institution registered! Redirecting to login...
        </div>

        <form @submit.prevent="handleRegister" class="auth-form">
          <!-- Institution Info -->
          <div style="font-size:11.5px;font-weight:600;text-transform:uppercase;letter-spacing:.06em;color:var(--text-muted);margin-bottom:10px">Institution Details</div>

          <div class="form-group">
            <label class="form-label" for="reg-inst-name">Institution Name *</label>
            <div class="input-icon-wrap">
              <span class="material-icons input-icon">business</span>
              <input id="reg-inst-name" class="form-control input-with-icon" v-model="form.name" placeholder="e.g. Rwanda Commercial Bank" required />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label" for="reg-inst-type">Institution Type *</label>
            <div class="input-icon-wrap">
              <span class="material-icons input-icon">category</span>
              <select id="reg-inst-type" class="form-control input-with-icon" v-model="form.institutionType" required>
                <option value="">Select type...</option>
                <option value="COMMERCIAL_BANK">Commercial Bank</option>
                <option value="MICROFINANCE">Microfinance</option>
                <option value="SAVINGS_BANK">Savings Bank</option>
                <option value="CREDIT_INSTITUTION">Credit Institution</option>
                <option value="DIGITAL_BANK">Digital Bank</option>
                <option value="DEVELOPMENT_BANK">Development Bank</option>
              </select>
            </div>
          </div>

          <div class="grid-2" style="gap:12px">
            <div class="form-group">
              <label class="form-label" for="reg-phone">Phone Number *</label>
              <input id="reg-phone" class="form-control" v-model="form.phoneNumber" placeholder="07XXXXXXXX" required />
            </div>
            <div class="form-group">
              <label class="form-label" for="reg-address">Address *</label>
              <input id="reg-address" class="form-control" v-model="form.address" placeholder="KN 4 Ave, Kigali" required />
            </div>
          </div>

          <!-- Admin User Info -->
          <div style="font-size:11.5px;font-weight:600;text-transform:uppercase;letter-spacing:.06em;color:var(--text-muted);margin:16px 0 10px">Admin Account</div>

          <div class="grid-2" style="gap:12px">
            <div class="form-group">
              <label class="form-label" for="reg-first-name">First Name *</label>
              <input id="reg-first-name" class="form-control" v-model="form.firstName" placeholder="Jean Pierre" required />
            </div>
            <div class="form-group">
              <label class="form-label" for="reg-last-name">Last Name *</label>
              <input id="reg-last-name" class="form-control" v-model="form.lastName" placeholder="Habimana" required />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label" for="reg-email">Email Address *</label>
            <div class="input-icon-wrap">
              <span class="material-icons input-icon">email</span>
              <input id="reg-email" class="form-control input-with-icon" type="email" v-model="form.email" placeholder="name@institution.rw" autocomplete="email" required />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label" for="reg-password">Password *</label>
            <div class="input-icon-wrap">
              <span class="material-icons input-icon">lock</span>
              <input
                id="reg-password"
                class="form-control input-with-icon"
                :type="showPassword ? 'text' : 'password'"
                v-model="form.password"
                placeholder="Min. 6 characters"
                autocomplete="new-password"
                required
                minlength="6"
              />
              <span class="material-icons input-icon-right" @click="showPassword = !showPassword">
                {{ showPassword ? 'visibility_off' : 'visibility' }}
              </span>
            </div>
          </div>

          <button type="submit" class="btn btn-primary auth-submit" :disabled="loading || success">
            <span v-if="loading" class="material-icons spin">autorenew</span>
            <span v-else class="material-icons">domain_add</span>
            {{ loading ? 'Registering...' : 'Register Institution' }}
          </button>
        </form>

        <p class="auth-footer-link">
          Already have an account?
          <router-link to="/login">Sign in</router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import { api } from '@/services/api.js'
import { toast } from '@/services/toast.js'

export default {
  name: 'Register',
  data() {
    return {
      form: {
        name: '',
        institutionType: '',
        email: '',
        phoneNumber: '',
        address: '',
        firstName: '',
        lastName: '',
        password: '',
      },
      error: '',
      success: false,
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
    async handleRegister() {
      this.error = ''
      this.loading = true
      try {
        await api.registerInstitution(this.form)
        this.success = true
        toast.success('Institution registered successfully! Redirecting to login...')
        setTimeout(() => this.$router.push('/login'), 1500)
      } catch (err) {
        this.error = err.message || 'Registration failed. Please try again.'
        toast.error(this.error)
      } finally {
        this.loading = false
      }
    },
  },
}
</script>
