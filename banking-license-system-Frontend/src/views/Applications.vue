<template>
  <div>
    <div class="page-header">
      <div>
        <h1>{{ pageTitle }}</h1>
        <p style="font-size:13px;color:var(--text-muted);margin-top:2px">{{ pageSubtitle }}</p>
      </div>
      <button v-if="canCreate" class="btn btn-primary" @click="openNewModal">+ New Application</button>
    </div>

    <div class="page-body">

      <!-- Action banner for REVIEWER / APPROVER -->
      <div v-if="actionQueue.length > 0" class="card"
        style="margin-bottom:20px;border-left:4px solid var(--primary);background:var(--primary-light,#eff6ff)">
        <div class="card-body" style="display:flex;align-items:center;justify-content:space-between;padding:14px 20px">
          <div style="display:flex;align-items:center;gap:10px">
            <span class="material-icons" style="color:var(--primary)">notifications_active</span>
            <span style="font-weight:600;font-size:14px">
              {{ actionQueue.length }} application{{ actionQueue.length === 1 ? '' : 's' }} {{ actionBannerText }}
            </span>
          </div>
          <button class="btn btn-sm btn-primary" @click="filterStatus = actionFilterStatus">
            View Queue
          </button>
        </div>
      </div>

      <div class="card">
        <div class="card-header">
          <h2>{{ tableTitle }} ({{ filtered.length }})</h2>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <div class="search-box">
              <span class="search-icon material-icons">search</span>
              <input class="form-control" v-model="search" placeholder="Search by ref or institution..." />
            </div>
            <select class="form-control" style="width:180px" v-model="filterStatus">
              <option v-for="opt in statusOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
            </select>
          </div>
        </div>

        <div class="card-body">
          <div v-if="loading" class="empty-state">
            <span class="material-icons spin" style="font-size:32px;color:var(--primary)">autorenew</span>
            <div style="margin-top:12px">Loading applications...</div>
          </div>
          <div v-else-if="apiError" class="empty-state">
            <div class="empty-icon"><span class="material-icons">wifi_off</span></div>
            <div>{{ apiError }}</div>
          </div>
          <div v-else class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Ref / ID</th>
                  <th v-if="!isApplicant">Institution</th>
                  <th>License Type</th>
                  <th>Status</th>
                  <th>Submitted By</th>
                  <th>Date</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="filtered.length === 0">
                  <td :colspan="isApplicant ? 6 : 7">
                    <div class="empty-state">
                      <div class="empty-icon"><span class="material-icons">description</span></div>
                      <div>{{ emptyMessage }}</div>
                      <button v-if="isApplicant && !filterStatus" class="btn btn-sm btn-primary"
                        style="margin-top:12px" @click="openNewModal">+ New Application</button>
                    </div>
                  </td>
                </tr>
                <tr v-for="app in filtered" :key="app.id">
                  <td><span class="font-mono" style="font-weight:600">{{ app.id.slice(0,8).toUpperCase() }}</span></td>
                  <td v-if="!isApplicant"><strong>{{ institutionName(app.institutionId) }}</strong></td>
                  <td class="td-muted">{{ formatLicenseType(app.licenseType) }}</td>
                  <td><StatusBadge :status="app.status" /></td>
                  <td class="td-muted" style="font-size:12px">{{ app.submittedBy }}</td>
                  <td class="td-muted">{{ app.createdAt }}</td>
                  <td>
                    <div style="display:flex;gap:6px;flex-wrap:wrap">
                      <!-- APPLICANT: submit draft -->
                      <button v-if="isApplicant && app.status === 'DRAFT'"
                        class="btn btn-sm btn-primary" @click="submitApp(app)">
                        Submit
                      </button>
                      <!-- REVIEWER: review submitted -->
                      <button v-if="isReviewer && app.status === 'SUBMITTED'"
                        class="btn btn-sm btn-outline" style="color:var(--primary)" @click="openReview(app)">
                        Review
                      </button>
                      <!-- APPROVER: approve / reject under review -->
                      <button v-if="isApprover && app.status === 'UNDER_REVIEW'"
                        class="btn btn-sm btn-outline" style="color:var(--success)" @click="approveApp(app)">
                        Approve
                      </button>
                      <button v-if="isApprover && app.status === 'UNDER_REVIEW'"
                        class="btn btn-sm btn-outline" style="color:var(--danger)" @click="openReject(app)">
                        Reject
                      </button>
                      <!-- ADMIN: all actions -->
                      <button v-if="isAdmin && app.status === 'DRAFT'"
                        class="btn btn-sm btn-primary" @click="submitApp(app)">Submit</button>
                      <button v-if="isAdmin && app.status === 'SUBMITTED'"
                        class="btn btn-sm btn-outline" @click="openReview(app)">Review</button>
                      <button v-if="isAdmin && app.status === 'UNDER_REVIEW'"
                        class="btn btn-sm btn-outline" style="color:var(--success)" @click="approveApp(app)">Approve</button>
                      <button v-if="isAdmin && app.status === 'UNDER_REVIEW'"
                        class="btn btn-sm btn-outline" style="color:var(--danger)" @click="openReject(app)">Reject</button>
                      <!-- View detail always -->
                      <router-link :to="'/applications/' + app.id" class="btn btn-sm btn-outline">View</router-link>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <!-- New Application Modal -->
    <AppModal v-if="showModal" title="New License Application"
      confirm-label="Create Application" @close="closeModal" @confirm="createApplication">
      <div v-if="!isApplicant" class="form-group">
        <label class="form-label">Institution *</label>
        <select class="form-control" v-model="form.institutionId">
          <option value="">Select institution...</option>
          <option v-for="inst in institutions" :key="inst.id" :value="inst.id">{{ inst.name }}</option>
        </select>
      </div>
      <div v-else class="form-group">
        <label class="form-label">Institution</label>
        <input class="form-control" :value="currentUser.institutionName || '—'" disabled />
      </div>
      <div class="form-group">
        <label class="form-label">License Type *</label>
        <select class="form-control" v-model="form.licenseType">
          <option value="">Select type...</option>
          <option v-for="t in licenseTypes" :key="t.value" :value="t.value">{{ t.label }}</option>
        </select>
      </div>
      <div class="form-group">
        <label class="form-label">Description *</label>
        <textarea class="form-control" v-model="form.description" rows="3"
          style="resize:vertical" placeholder="Brief description of the application..."></textarea>
      </div>
    </AppModal>

    <!-- Review Modal -->
    <AppModal v-if="showReviewModal" title="Submit Review"
      confirm-label="Submit Review" @close="showReviewModal = false" @confirm="confirmReview">
      <p style="font-size:13px;color:var(--text-muted);margin-bottom:16px">
        Application will move to <strong>Under Review</strong> status.
      </p>
      <div class="form-group">
        <label class="form-label">Review Comments *</label>
        <textarea class="form-control" v-model="reviewComments" rows="4"
          style="resize:vertical" placeholder="Describe your review findings..."></textarea>
      </div>
    </AppModal>

    <!-- Reject Modal -->
    <AppModal v-if="showRejectModal" title="Reject Application"
      confirm-label="Confirm Rejection" @close="showRejectModal = false" @confirm="confirmReject">
      <p style="font-size:13px;color:var(--danger);margin-bottom:16px">
        This action will permanently reject the application.
      </p>
      <div class="form-group">
        <label class="form-label">Reason for Rejection *</label>
        <textarea class="form-control" v-model="rejectComments" rows="4"
          style="resize:vertical" placeholder="Explain why this application is being rejected..."></textarea>
      </div>
    </AppModal>
  </div>
</template>

<script>
import StatusBadge from '@/components/StatusBadge.vue'
import AppModal from '@/components/AppModal.vue'
import { api } from '@/services/api.js'
import { getCurrentRole, getCurrentUser } from '@/services/auth.js'
import { toast } from '@/services/toast.js'

const LICENSE_TYPE_LABELS = {
  COMMERCIAL_BANK:  'Commercial Bank',
  MICROFINANCE:     'Microfinance',
  SACCO:            'SACCO',
  PAYMENT_PROVIDER: 'Payment Provider',
  INSURANCE:        'Insurance',
  FOREX_BUREAU:     'Forex Bureau',
}

export default {
  name: 'Applications',
  components: { StatusBadge, AppModal },
  data() {
    const role = getCurrentRole()
    const user = getCurrentUser()
    return {
      applications: [],
      institutions: [],
      search: '',
      filterStatus: '',
      loading: true,
      apiError: '',
      showModal: false,
      showReviewModal: false,
      showRejectModal: false,
      selectedApp: null,
      reviewComments: '',
      rejectComments: '',
      form: { institutionId: '', licenseType: '', description: '' },
      role,
      currentUser: user,
      licenseTypes: Object.entries(LICENSE_TYPE_LABELS).map(([value, label]) => ({ value, label })),
      statusOptions: [
        { value: '', label: 'All Statuses' },
        { value: 'DRAFT', label: 'Draft' },
        { value: 'SUBMITTED', label: 'Submitted' },
        { value: 'UNDER_REVIEW', label: 'Under Review' },
        { value: 'APPROVED', label: 'Approved' },
        { value: 'REJECTED', label: 'Rejected' },
        { value: 'INFO_REQUESTED', label: 'Info Requested' },
      ],
    }
  },
  computed: {
    isAdmin()      { return this.role === 'ADMIN' },
    isReviewer()   { return this.role === 'REVIEWER' },
    isApprover()   { return this.role === 'APPROVER' },
    isCompliance() { return this.role === 'COMPLIANCE_OFFICER' },
    isApplicant()  { return this.role === 'APPLICANT' },
    canCreate()    { return this.isApplicant || this.isAdmin },

    pageTitle() {
      if (this.isApplicant)  return 'My Applications'
      if (this.isReviewer)   return 'Applications to Review'
      if (this.isApprover)   return 'Applications to Approve'
      if (this.isCompliance) return 'All Applications'
      return 'License Applications'
    },
    pageSubtitle() {
      if (this.isApplicant)  return 'Track and manage your institution\'s license applications'
      if (this.isReviewer)   return 'Review submitted applications and forward them for approval'
      if (this.isApprover)   return 'Approve or reject applications that have completed review'
      if (this.isCompliance) return 'Monitor all applications for compliance purposes'
      return 'Manage all license applications in the system'
    },
    tableTitle() {
      if (this.isApplicant)  return 'My Applications'
      if (this.isReviewer)   return 'Applications'
      if (this.isApprover)   return 'Applications'
      return 'All Applications'
    },
    emptyMessage() {
      if (this.filterStatus) return `No ${this.statusLabel(this.filterStatus).toLowerCase()} applications found`
      if (this.isApplicant)  return 'You have no applications yet. Start by creating one.'
      if (this.isReviewer)   return 'No applications are waiting for review'
      if (this.isApprover)   return 'No applications are waiting for approval'
      return 'No applications found'
    },
    actionQueue() {
      if (this.isReviewer) return this.applications.filter(a => a.status === 'SUBMITTED')
      if (this.isApprover) return this.applications.filter(a => a.status === 'UNDER_REVIEW')
      return []
    },
    actionBannerText() {
      if (this.isReviewer) return 'awaiting your review'
      if (this.isApprover) return 'awaiting your approval'
      return ''
    },
    actionFilterStatus() {
      if (this.isReviewer) return 'SUBMITTED'
      if (this.isApprover) return 'UNDER_REVIEW'
      return ''
    },
    institutionMap() {
      const map = {}
      this.institutions.forEach(i => { map[i.id] = i.name })
      return map
    },
    visibleApplications() {
      // APPLICANT sees only their institution's applications
      if (this.isApplicant && this.currentUser?.institutionId) {
        return this.applications.filter(a => a.institutionId === this.currentUser.institutionId)
      }
      return this.applications
    },
    filtered() {
      return this.visibleApplications.filter(a => {
        const matchSearch = !this.search ||
          a.id.toLowerCase().includes(this.search.toLowerCase()) ||
          (this.institutionName(a.institutionId)).toLowerCase().includes(this.search.toLowerCase()) ||
          (a.submittedBy || '').toLowerCase().includes(this.search.toLowerCase())
        const matchStatus = !this.filterStatus || a.status === this.filterStatus
        return matchSearch && matchStatus
      })
    },
  },
  methods: {
    institutionName(id) {
      return this.institutionMap[id] || id?.slice(0, 8) || '—'
    },
    formatLicenseType(type) {
      return LICENSE_TYPE_LABELS[type] || type || '—'
    },
    statusLabel(status) {
      const opt = this.statusOptions.find(o => o.value === status)
      return opt ? opt.label : status
    },
    openNewModal() {
      this.form = {
        institutionId: this.isApplicant ? (this.currentUser?.institutionId || '') : '',
        licenseType: '',
        description: '',
      }
      this.showModal = true
    },
    closeModal() {
      this.showModal = false
      this.form = { institutionId: '', licenseType: '', description: '' }
    },
    async fetchData() {
      try {
        const fetches = [api.getApplications()]
        if (!this.isApplicant) fetches.push(api.getInstitutions())
        const [apps, insts] = await Promise.all(fetches)
        this.applications = Array.isArray(apps) ? apps : (apps?.content || apps?.data || [])
        if (insts) this.institutions = Array.isArray(insts) ? insts : (insts?.content || insts?.data || [])
      } catch (err) {
        this.apiError = err.message || 'Failed to load applications.'
      } finally {
        this.loading = false
      }
    },
    async createApplication() {
      if (!this.form.institutionId || !this.form.licenseType || !this.form.description.trim()) {
        toast.warning('Please fill in all required fields (institution, license type, and description).')
        return
      }
      try {
        const app = await api.createApplication(this.form)
        this.applications.unshift(app)
        this.closeModal()
        toast.success('Application created successfully.')
      } catch (err) {
        toast.error('Failed to create application: ' + err.message)
      }
    },
    async submitApp(app) {
      try {
        const updated = await api.submitApplication(app.id)
        this.updateLocal(app.id, updated || { ...app, status: 'SUBMITTED' })
        toast.success('Application submitted for review.')
      } catch (err) {
        toast.error('Failed to submit: ' + err.message)
      }
    },
    openReview(app) {
      this.selectedApp = app
      this.reviewComments = ''
      this.showReviewModal = true
    },
    async confirmReview() {
      if (!this.reviewComments.trim()) {
        toast.warning('Please enter review comments.')
        return
      }
      try {
        const updated = await api.reviewApplication(this.selectedApp.id, this.reviewComments)
        this.updateLocal(this.selectedApp.id, updated || { ...this.selectedApp, status: 'UNDER_REVIEW' })
        this.showReviewModal = false
        toast.success('Review submitted — application is now under review.')
      } catch (err) {
        toast.error('Failed to submit review: ' + err.message)
      }
    },
    async approveApp(app) {
      try {
        const updated = await api.approveApplication(app.id)
        this.updateLocal(app.id, updated || { ...app, status: 'APPROVED' })
        toast.success('Application approved successfully.')
      } catch (err) {
        toast.error('Failed to approve: ' + err.message)
      }
    },
    openReject(app) {
      this.selectedApp = app
      this.rejectComments = ''
      this.showRejectModal = true
    },
    async confirmReject() {
      if (!this.rejectComments.trim()) {
        toast.warning('Please enter a reason for rejection.')
        return
      }
      try {
        const updated = await api.rejectApplication(this.selectedApp.id, this.rejectComments)
        this.updateLocal(this.selectedApp.id, updated || { ...this.selectedApp, status: 'REJECTED' })
        this.showRejectModal = false
        toast.success('Application rejected.')
      } catch (err) {
        toast.error('Failed to reject: ' + err.message)
      }
    },
    updateLocal(id, updated) {
      const idx = this.applications.findIndex(a => a.id === id)
      if (idx !== -1) this.applications.splice(idx, 1, updated)
    },
  },
  created() {
    this.fetchData()
  },
}
</script>
