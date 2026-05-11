<template>
  <aside class="sidebar">
    <div class="sidebar-brand">
      <router-link to="/dashboard" class="brand-logo">
        <div class="brand-icon"><span class="material-icons">account_balance</span></div>
        <div class="brand-text">
          <strong>BNR LicenseHub</strong>
          <span>Banking Supervision</span>
        </div>
      </router-link>
    </div>

    <nav class="sidebar-nav">
      <div class="nav-section">
        <div class="nav-section-label">Overview</div>
        <router-link to="/dashboard" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">dashboard</span> Dashboard
        </router-link>
      </div>

      <!-- ADMIN only: Management -->
      <div class="nav-section" v-if="isAdmin">
        <div class="nav-section-label">Management</div>
        <router-link to="/institutions" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">business</span> Institutions
        </router-link>
        <router-link to="/users" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">group</span> Users & Roles
        </router-link>
      </div>

      <!-- All roles see Applications -->
      <div class="nav-section">
        <div class="nav-section-label">Applications</div>
        <router-link to="/applications" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">description</span> Applications
        </router-link>

        <!-- Workflow History: ADMIN, REVIEWER, APPROVER only -->
        <router-link v-if="canWorkflow" to="/workflow-history" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">history</span> Workflow History
        </router-link>

        <!-- Documents: ADMIN, REVIEWER, APPROVER, APPLICANT (not COMPLIANCE_OFFICER) -->
        <router-link v-if="canDocuments" to="/documents" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">folder</span> Documents
        </router-link>

        <!-- Compliance Reviews: ADMIN, REVIEWER, APPROVER, COMPLIANCE_OFFICER -->
        <router-link v-if="canCompliance" to="/compliance-reviews" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">verified</span> Compliance Reviews
        </router-link>
      </div>

      <!-- Audit Logs: ADMIN, REVIEWER, APPROVER, COMPLIANCE_OFFICER -->
      <div class="nav-section" v-if="canAudit">
        <div class="nav-section-label">System</div>
        <router-link to="/audit-logs" class="nav-link" active-class="active">
          <span class="nav-icon material-icons">manage_search</span> Audit Logs
        </router-link>
      </div>
    </nav>

    <div class="sidebar-footer">
      <div class="sidebar-user">
        <div class="user-avatar">{{ initials }}</div>
        <div class="user-info">
          <strong>{{ displayName }}</strong>
          <span>{{ displayRole }}</span>
        </div>
      </div>
      <button class="logout-btn" @click="$emit('logout')" title="Sign out">
        <span class="material-icons">logout</span>
      </button>
    </div>
  </aside>
</template>

<script>
const ROLE_LABELS = {
  ADMIN: 'Administrator',
  REVIEWER: 'Reviewer',
  APPROVER: 'Approver',
  APPLICANT: 'Institution User',
  COMPLIANCE_OFFICER: 'Compliance Officer',
}

export default {
  name: 'AppSidebar',
  emits: ['logout'],
  props: {
    user: { type: Object, default: null },
  },
  computed: {
    role() {
      return this.user?.role || this.user?.userRole || ''
    },
    isAdmin()      { return this.role === 'ADMIN' },
    isReviewer()   { return this.role === 'REVIEWER' },
    isApprover()   { return this.role === 'APPROVER' },
    isCompliance() { return this.role === 'COMPLIANCE_OFFICER' },
    isApplicant()  { return this.role === 'APPLICANT' },

    // Nav visibility — mirrors ROLE_ACCESS in auth.js
    canWorkflow()  { return this.isAdmin || this.isReviewer || this.isApprover },
    canDocuments() { return this.isAdmin || this.isReviewer || this.isApprover || this.isApplicant },
    canCompliance(){ return this.isAdmin || this.isReviewer || this.isApprover || this.isCompliance },
    canAudit()     { return this.isAdmin || this.isReviewer || this.isApprover || this.isCompliance },
    displayName() {
      if (!this.user) return '—'
      return this.user.name || `${this.user.firstName || ''} ${this.user.lastName || ''}`.trim() || this.user.email || '—'
    },
    displayRole() {
      return ROLE_LABELS[this.role] || this.role || '—'
    },
    initials() {
      return this.displayName.split(' ').map(n => n[0]).slice(0, 2).join('').toUpperCase()
    },
  },
}
</script>
