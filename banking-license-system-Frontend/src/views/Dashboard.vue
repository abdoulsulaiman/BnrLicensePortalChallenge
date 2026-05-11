<template>
  <div>
    <div class="page-header">
      <div>
        <h1>{{ greeting }}, {{ firstName }}</h1>
        <span class="text-muted" style="font-size:13px">{{ today }}</span>
      </div>
      <span class="badge" :class="roleBadgeClass" style="font-size:12px;padding:6px 12px">{{ roleLabel }}</span>
    </div>

    <div class="page-body">
      <div v-if="loading" class="empty-state">
        <span class="material-icons spin" style="font-size:32px;color:var(--primary)">autorenew</span>
        <div style="margin-top:12px">Loading dashboard...</div>
      </div>

      <template v-else>
        <!-- ── STAT CARDS (role-specific) ── -->
        <div class="stats-grid" style="margin-bottom:24px">
          <template v-if="isAdmin">
            <div class="stat-card">
              <div class="stat-icon blue"><span class="material-icons">business</span></div>
              <div><div class="stat-value">{{ institutions.length }}</div><div class="stat-label">Total Institutions</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon amber"><span class="material-icons">description</span></div>
              <div><div class="stat-value">{{ applications.length }}</div><div class="stat-label">Total Applications</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon cyan"><span class="material-icons">group</span></div>
              <div><div class="stat-value">{{ users.length }}</div><div class="stat-label">System Users</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon purple"><span class="material-icons">rate_review</span></div>
              <div><div class="stat-value">{{ count('UNDER_REVIEW') }}</div><div class="stat-label">Under Review</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon green"><span class="material-icons">verified</span></div>
              <div><div class="stat-value">{{ count('APPROVED') }}</div><div class="stat-label">Approved</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon red"><span class="material-icons">cancel</span></div>
              <div><div class="stat-value">{{ count('REJECTED') }}</div><div class="stat-label">Rejected</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon cyan"><span class="material-icons">sync</span></div>
              <div><div class="stat-value">{{ count('SUBMITTED') }}</div><div class="stat-label">Submitted</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon blue"><span class="material-icons">folder</span></div>
              <div><div class="stat-value">{{ count('DRAFT') }}</div><div class="stat-label">Drafts</div></div>
            </div>
          </template>

          <template v-else-if="isReviewer">
            <div class="stat-card" style="border-left:3px solid var(--primary)">
              <div class="stat-icon cyan"><span class="material-icons">inbox</span></div>
              <div><div class="stat-value">{{ count('SUBMITTED') }}</div><div class="stat-label">Awaiting My Review</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon purple"><span class="material-icons">rate_review</span></div>
              <div><div class="stat-value">{{ count('UNDER_REVIEW') }}</div><div class="stat-label">Under Review</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon green"><span class="material-icons">verified</span></div>
              <div><div class="stat-value">{{ count('APPROVED') }}</div><div class="stat-label">Approved</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon red"><span class="material-icons">cancel</span></div>
              <div><div class="stat-value">{{ count('REJECTED') }}</div><div class="stat-label">Rejected</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon amber"><span class="material-icons">description</span></div>
              <div><div class="stat-value">{{ applications.length }}</div><div class="stat-label">Total Applications</div></div>
            </div>
          </template>

          <template v-else-if="isApprover">
            <div class="stat-card" style="border-left:3px solid var(--primary)">
              <div class="stat-icon purple"><span class="material-icons">pending_actions</span></div>
              <div><div class="stat-value">{{ count('UNDER_REVIEW') }}</div><div class="stat-label">Awaiting My Approval</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon green"><span class="material-icons">verified</span></div>
              <div><div class="stat-value">{{ count('APPROVED') }}</div><div class="stat-label">Approved</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon red"><span class="material-icons">cancel</span></div>
              <div><div class="stat-value">{{ count('REJECTED') }}</div><div class="stat-label">Rejected</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon cyan"><span class="material-icons">sync</span></div>
              <div><div class="stat-value">{{ count('SUBMITTED') }}</div><div class="stat-label">Submitted</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon amber"><span class="material-icons">description</span></div>
              <div><div class="stat-value">{{ applications.length }}</div><div class="stat-label">Total Applications</div></div>
            </div>
          </template>

          <template v-else-if="isCompliance">
            <div class="stat-card">
              <div class="stat-icon amber"><span class="material-icons">description</span></div>
              <div><div class="stat-value">{{ applications.length }}</div><div class="stat-label">Total Applications</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon green"><span class="material-icons">verified</span></div>
              <div><div class="stat-value">{{ count('APPROVED') }}</div><div class="stat-label">Approved</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon purple"><span class="material-icons">rate_review</span></div>
              <div><div class="stat-value">{{ count('UNDER_REVIEW') }}</div><div class="stat-label">Under Review</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon red"><span class="material-icons">cancel</span></div>
              <div><div class="stat-value">{{ count('REJECTED') }}</div><div class="stat-label">Rejected</div></div>
            </div>
          </template>

          <template v-else>
            <!-- APPLICANT -->
            <div class="stat-card">
              <div class="stat-icon blue"><span class="material-icons">description</span></div>
              <div><div class="stat-value">{{ applications.length }}</div><div class="stat-label">My Applications</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon amber"><span class="material-icons">folder</span></div>
              <div><div class="stat-value">{{ count('DRAFT') }}</div><div class="stat-label">Drafts</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon cyan"><span class="material-icons">sync</span></div>
              <div><div class="stat-value">{{ count('SUBMITTED') }}</div><div class="stat-label">Submitted</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon purple"><span class="material-icons">rate_review</span></div>
              <div><div class="stat-value">{{ count('UNDER_REVIEW') }}</div><div class="stat-label">Under Review</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon green"><span class="material-icons">verified</span></div>
              <div><div class="stat-value">{{ count('APPROVED') }}</div><div class="stat-label">Approved</div></div>
            </div>
            <div class="stat-card">
              <div class="stat-icon red"><span class="material-icons">cancel</span></div>
              <div><div class="stat-value">{{ count('REJECTED') }}</div><div class="stat-label">Rejected</div></div>
            </div>
          </template>
        </div>

        <!-- ── ACTION REQUIRED BANNER (Reviewer / Approver) ── -->
        <div v-if="actionQueue.length > 0" class="card" style="margin-bottom:24px;border-left:4px solid var(--primary)">
          <div class="card-header">
            <h2 style="display:flex;align-items:center;gap:8px">
              <span class="material-icons" style="color:var(--primary)">notifications_active</span>
              {{ actionBannerTitle }} ({{ actionQueue.length }})
            </h2>
            <router-link to="/applications" class="btn btn-sm btn-primary">Go to Applications</router-link>
          </div>
          <div class="card-body">
            <div class="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Ref</th>
                    <th>Institution</th>
                    <th>Type</th>
                    <th>Status</th>
                    <th>Date</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="app in actionQueue" :key="app.id">
                    <td><span class="font-mono" style="font-weight:600">{{ app.referenceNumber || shortId(app.id) }}</span></td>
                    <td><strong>{{ app.institution?.name || app.institutionName || '—' }}</strong></td>
                    <td class="td-muted">{{ formatLicenseType(app.licenseType) }}</td>
                    <td><StatusBadge :status="app.status" /></td>
                    <td class="td-muted">{{ formatDate(app.createdAt) }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <div style="display:grid;grid-template-columns:1fr 1fr;gap:24px;margin-bottom:24px">
          <!-- Recent Applications -->
          <div class="card">
            <div class="card-header">
              <h2>{{ isApplicant ? 'My Recent Applications' : 'Recent Applications' }}</h2>
              <router-link to="/applications" class="btn btn-sm btn-outline">View All</router-link>
            </div>
            <div class="card-body">
              <div v-if="recentApplications.length === 0" class="empty-state" style="padding:30px">
                <div class="empty-icon"><span class="material-icons">description</span></div>
                <div>{{ isApplicant ? 'No applications submitted yet' : 'No applications found' }}</div>
                <router-link v-if="isApplicant" to="/applications" class="btn btn-sm btn-primary" style="margin-top:12px">
                  + New Application
                </router-link>
              </div>
              <div v-else class="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Ref</th>
                      <th v-if="!isApplicant">Institution</th>
                      <th>Type</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="app in recentApplications" :key="app.id">
                      <td><span class="font-mono">{{ app.referenceNumber || shortId(app.id) }}</span></td>
                      <td v-if="!isApplicant">{{ app.institution?.name || app.institutionName || '—' }}</td>
                      <td class="td-muted">{{ formatLicenseType(app.licenseType) }}</td>
                      <td><StatusBadge :status="app.status" /></td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>

          <!-- Status Breakdown -->
          <div class="card">
            <div class="card-header"><h2>Status Overview</h2></div>
            <div class="card-body">
              <div v-if="applications.length === 0" class="empty-state" style="padding:20px">
                <div>No data yet</div>
              </div>
              <div v-else>
                <div v-for="item in statusBreakdown" :key="item.label" style="margin-bottom:14px">
                  <div style="display:flex;justify-content:space-between;margin-bottom:5px">
                    <span style="font-size:13px;font-weight:500">{{ item.label }}</span>
                    <span style="font-size:13px;color:var(--text-muted)">{{ item.count }}</span>
                  </div>
                  <div style="background:#f1f5f9;border-radius:20px;height:8px;overflow:hidden">
                    <div :style="{ width: item.pct + '%', background: item.color, height: '100%', borderRadius: '20px', transition: 'width .4s' }"></div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Institution Summary (ADMIN only) -->
        <div v-if="isAdmin" class="card">
          <div class="card-header">
            <h2>Institution Summary</h2>
            <router-link to="/institutions" class="btn btn-sm btn-outline">Manage</router-link>
          </div>
          <div class="card-body">
            <div v-if="institutions.length === 0" class="empty-state" style="padding:30px">
              <div>No institutions registered yet</div>
            </div>
            <div v-else class="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Institution</th>
                    <th>Type</th>
                    <th>Email</th>
                    <th>Address</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="inst in institutions" :key="inst.id">
                    <td><strong>{{ inst.name }}</strong></td>
                    <td class="td-muted">{{ formatInstType(inst.institutionType) }}</td>
                    <td class="td-muted">{{ inst.email }}</td>
                    <td class="td-muted">{{ inst.address }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- Quick Actions (APPLICANT only) -->
        <div v-if="isApplicant" class="card">
          <div class="card-header"><h2>Quick Actions</h2></div>
          <div class="card-body" style="display:flex;gap:12px;flex-wrap:wrap">
            <router-link to="/applications" class="btn btn-primary" style="display:flex;align-items:center;gap:6px">
              <span class="material-icons" style="font-size:18px">add_circle</span> New Application
            </router-link>
            <router-link to="/documents" class="btn btn-outline" style="display:flex;align-items:center;gap:6px">
              <span class="material-icons" style="font-size:18px">upload_file</span> Upload Documents
            </router-link>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script>
import StatusBadge from '@/components/StatusBadge.vue'
import { api } from '@/services/api.js'
import { getCurrentRole, getCurrentUser } from '@/services/auth.js'

const LICENSE_LABELS = {
  COMMERCIAL_BANK: 'Commercial Bank',
  MICROFINANCE: 'Microfinance',
  SAVINGS_BANK: 'Savings Bank',
  CREDIT_INSTITUTION: 'Credit Institution',
  DIGITAL_BANK: 'Digital Bank',
  DEVELOPMENT_BANK: 'Development Bank',
}

export default {
  name: 'Dashboard',
  components: { StatusBadge },
  data() {
    return {
      applications: [],
      institutions: [],
      users: [],
      loading: true,
      role: getCurrentRole(),
      currentUser: getCurrentUser(),
    }
  },
  computed: {
    isAdmin()      { return this.role === 'ADMIN' },
    isReviewer()   { return this.role === 'REVIEWER' },
    isApprover()   { return this.role === 'APPROVER' },
    isCompliance() { return this.role === 'COMPLIANCE_OFFICER' },
    isApplicant()  { return this.role === 'APPLICANT' },
    firstName() {
      const u = this.currentUser
      return u?.firstName || u?.name?.split(' ')[0] || 'User'
    },
    greeting() {
      const h = new Date().getHours()
      if (h < 12) return 'Good morning'
      if (h < 17) return 'Good afternoon'
      return 'Good evening'
    },
    roleLabel() {
      const map = { ADMIN: 'Administrator', REVIEWER: 'Reviewer', APPROVER: 'Approver', APPLICANT: 'Institution User', COMPLIANCE_OFFICER: 'Compliance Officer' }
      return map[this.role] || this.role
    },
    roleBadgeClass() {
      const map = { ADMIN: 'badge-approved', REVIEWER: 'badge-review', APPROVER: 'badge-active', APPLICANT: 'badge-pending', COMPLIANCE_OFFICER: 'badge-active' }
      return map[this.role] || 'badge-pending'
    },
    today() {
      return new Date().toLocaleDateString('en-RW', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })
    },
    actionQueue() {
      if (this.isReviewer)  return this.applications.filter(a => a.status === 'SUBMITTED')
      if (this.isApprover)  return this.applications.filter(a => a.status === 'UNDER_REVIEW')
      return []
    },
    actionBannerTitle() {
      if (this.isReviewer) return 'Applications Awaiting Your Review'
      if (this.isApprover) return 'Applications Awaiting Your Approval'
      return ''
    },
    recentApplications() {
      return [...this.applications].slice(0, 5)
    },
    statusBreakdown() {
      const total = this.applications.length || 1
      return [
        { label: 'Approved',     color: '#16a34a', key: 'APPROVED' },
        { label: 'Under Review', color: '#2563eb', key: 'UNDER_REVIEW' },
        { label: 'Submitted',    color: '#0891b2', key: 'SUBMITTED' },
        { label: 'Rejected',     color: '#dc2626', key: 'REJECTED' },
        { label: 'Draft',        color: '#d97706', key: 'DRAFT' },
      ].map(g => ({
        ...g,
        count: this.applications.filter(a => a.status === g.key).length,
        pct: Math.round((this.applications.filter(a => a.status === g.key).length / total) * 100),
      }))
    },
  },
  methods: {
    count(status) {
      return this.applications.filter(a => a.status === status).length
    },
    shortId(id) {
      return id ? String(id).slice(0, 8).toUpperCase() : '—'
    },
    formatLicenseType(type) {
      return LICENSE_LABELS[type] || type || '—'
    },
    formatInstType(type) {
      return LICENSE_LABELS[type] || type || '—'
    },
    formatDate(date) {
      if (!date) return '—'
      return new Date(date).toLocaleDateString('en-RW')
    },
    async fetchData() {
      try {
        const fetches = [api.getApplications().catch(() => [])]
        if (this.isAdmin) {
          fetches.push(api.getInstitutions().catch(() => []))
          fetches.push(api.getUsers().catch(() => []))
        }
        const [apps, insts, usrs] = await Promise.all(fetches)
        this.applications = Array.isArray(apps) ? apps : (apps?.content || apps?.data || [])
        if (insts) this.institutions = Array.isArray(insts) ? insts : (insts?.content || insts?.data || [])
        if (usrs)  this.users       = Array.isArray(usrs)  ? usrs  : (usrs?.content  || usrs?.data  || [])
      } finally {
        this.loading = false
      }
    },
  },
  created() {
    this.fetchData()
  },
}
</script>
