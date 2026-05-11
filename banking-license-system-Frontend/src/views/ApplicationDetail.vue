<template>
  <div>
    <div class="page-header">
      <div>
        <div class="page-title">{{ app ? (app.referenceNumber || shortId(app.id)) : 'Application' }}</div>
        <div class="breadcrumb">
          <router-link to="/applications">Applications</router-link> › {{ app ? (app.referenceNumber || shortId(app.id)) : '' }}
        </div>
      </div>
      <div class="header-actions" v-if="app">
        <StatusBadge :status="app.status" />
        <button v-if="app.status === 'DRAFT' && role === 'APPLICANT'" class="btn btn-primary" @click="submitApp">Submit</button>
        <button v-if="app.status === 'SUBMITTED' && role === 'REVIEWER'" class="btn btn-outline" @click="showReviewModal = true">Review</button>
        <button v-if="app.status === 'UNDER_REVIEW' && role === 'APPROVER'" class="btn btn-outline" style="color:var(--success)" @click="approveApp">Approve</button>
        <button v-if="app.status === 'UNDER_REVIEW' && role === 'APPROVER'" class="btn btn-outline" style="color:var(--danger)" @click="showRejectModal = true">Reject</button>
      </div>
    </div>

    <div v-if="loading" class="page-body">
      <div class="empty-state">
        <span class="material-icons spin" style="font-size:32px;color:var(--primary)">autorenew</span>
        <div style="margin-top:12px">Loading application...</div>
      </div>
    </div>

    <div class="page-body" v-else-if="app">
      <div class="card" style="margin-bottom:24px">
        <div class="card-header"><h2>Application Details</h2></div>
        <div class="card-body">
          <div class="info-grid" style="margin-bottom:16px">
            <div class="info-item">
              <label>Reference</label>
              <span class="font-mono">{{ app.referenceNumber || shortId(app.id) }}</span>
            </div>
            <div class="info-item">
              <label>Institution</label>
              <span>{{ app.institution?.name || app.institutionName || '—' }}</span>
            </div>
            <div class="info-item">
              <label>License Type</label>
              <span>{{ formatLicenseType(app.licenseType) }}</span>
            </div>
            <div class="info-item">
              <label>Status</label>
              <StatusBadge :status="app.status" />
            </div>
            <div class="info-item">
              <label>Created</label>
              <span>{{ formatDate(app.createdAt) }}</span>
            </div>
            <div class="info-item">
              <label>Updated</label>
              <span>{{ formatDate(app.updatedAt) }}</span>
            </div>
          </div>
          <div v-if="app.description">
            <label style="font-size:11.5px;font-weight:600;text-transform:uppercase;letter-spacing:.06em;color:var(--text-muted)">Description</label>
            <p style="margin-top:6px;font-size:14px;color:var(--text)">{{ app.description }}</p>
          </div>
        </div>
      </div>

      <!-- Documents Tab -->
      <div class="card">
        <div class="card-body" style="padding-top:20px">
          <div class="tabs">
            <button v-for="tab in tabs" :key="tab" :class="['tab-btn', { active: activeTab === tab }]" @click="activeTab = tab">
              {{ tab }}
            </button>
          </div>

          <div v-if="activeTab === 'Documents'">
            <div style="display:flex;justify-content:flex-end;margin-bottom:16px">
              <button class="btn btn-primary btn-sm" @click="showDocModal = true">+ Upload Document</button>
            </div>
            <div v-if="docsLoading" class="empty-state">
              <span class="material-icons spin" style="font-size:24px;color:var(--primary)">autorenew</span>
            </div>
            <div v-else class="table-wrapper">
              <table>
                <thead>
                  <tr><th>File Name</th><th>Type</th><th>Uploaded By</th><th>Status</th><th>Date</th></tr>
                </thead>
                <tbody>
                  <tr v-if="documents.length === 0">
                    <td colspan="5"><div class="empty-state"><div class="empty-icon"><span class="material-icons">folder</span></div><div>No documents uploaded</div></div></td>
                  </tr>
                  <tr v-for="doc in documents" :key="doc.id">
                    <td>
                      <span class="material-icons" style="font-size:16px;margin-right:6px;vertical-align:middle">picture_as_pdf</span>
                      {{ doc.fileName || doc.name }}
                    </td>
                    <td class="td-muted">{{ doc.documentType || doc.type }}</td>
                    <td class="td-muted">{{ doc.uploadedBy || '—' }}</td>
                    <td><StatusBadge :status="doc.status || 'Uploaded'" /></td>
                    <td class="td-muted">{{ formatDate(doc.createdAt || doc.uploadedAt) }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="page-body" v-else>
      <div class="empty-state"><div class="empty-icon"><span class="material-icons">search_off</span></div><div>Application not found</div></div>
    </div>

    <!-- Review Modal -->
    <AppModal v-if="showReviewModal" title="Review Application"
      confirm-label="Submit Review" @close="showReviewModal = false" @confirm="reviewApp">
      <div class="form-group">
        <label class="form-label">Comments *</label>
        <textarea class="form-control" v-model="reviewComments" rows="4" style="resize:vertical" placeholder="Add your review comments..."></textarea>
      </div>
    </AppModal>

    <!-- Reject Modal -->
    <AppModal v-if="showRejectModal" title="Reject Application"
      confirm-label="Reject" @close="showRejectModal = false" @confirm="rejectApp">
      <div class="form-group">
        <label class="form-label">Reason *</label>
        <textarea class="form-control" v-model="rejectComments" rows="4" style="resize:vertical" placeholder="Explain the reason for rejection..."></textarea>
      </div>
    </AppModal>

    <!-- Upload Document Modal -->
    <AppModal v-if="showDocModal" title="Upload Document"
      confirm-label="Upload" @close="showDocModal = false" @confirm="uploadDoc">
      <div class="form-group">
        <label class="form-label">Document Type *</label>
        <select class="form-control" v-model="docForm.documentType">
          <option value="">Select type...</option>
          <option value="BUSINESS_LICENSE">Business License</option>
          <option value="TAX_CERTIFICATE">Tax Certificate</option>
          <option value="COMPLIANCE_DOCUMENT">Compliance Document</option>
          <option value="FINANCIAL_STATEMENT">Financial Statement</option>
        </select>
      </div>
      <div class="form-group">
        <label class="form-label">File *</label>
        <input type="file" class="form-control" @change="docForm.file = $event.target.files[0]" />
      </div>
    </AppModal>
  </div>
</template>

<script>
import StatusBadge from '@/components/StatusBadge.vue'
import AppModal from '@/components/AppModal.vue'
import { api } from '@/services/api.js'
import { getCurrentRole } from '@/services/auth.js'

const LICENSE_TYPE_LABELS = {
  COMMERCIAL_BANK: 'Commercial Bank License',
  MICROFINANCE: 'Microfinance License',
  SAVINGS_BANK: 'Savings Bank License',
  CREDIT_INSTITUTION: 'Credit Institution License',
  DIGITAL_BANK: 'Digital Banking License',
  DEVELOPMENT_BANK: 'Development Bank License',
}

export default {
  name: 'ApplicationDetail',
  components: { StatusBadge, AppModal },
  data() {
    return {
      app: null,
      documents: [],
      role: getCurrentRole(),
      loading: true,
      docsLoading: false,
      activeTab: 'Documents',
      tabs: ['Documents'],
      showReviewModal: false,
      showRejectModal: false,
      showDocModal: false,
      reviewComments: '',
      rejectComments: '',
      docForm: { documentType: '', file: null },
    }
  },
  computed: {
    appId() {
      return this.$route.params.id
    },
  },
  methods: {
    shortId(id) {
      return id ? String(id).slice(0, 8).toUpperCase() : '—'
    },
    formatLicenseType(type) {
      return LICENSE_TYPE_LABELS[type] || type || '—'
    },
    formatDate(date) {
      if (!date) return '—'
      return new Date(date).toLocaleDateString('en-RW')
    },
    async fetchApp() {
      try {
        this.app = await api.getApplication(this.appId)
        this.fetchDocuments()
      } catch (err) {
        this.app = null
      } finally {
        this.loading = false
      }
    },
    async fetchDocuments() {
      this.docsLoading = true
      try {
        const res = await api.getApplicationDocuments(this.appId)
        this.documents = Array.isArray(res) ? res : (res?.content || res?.data || [])
      } catch {
        this.documents = []
      } finally {
        this.docsLoading = false
      }
    },
    async submitApp() {
      try {
        const updated = await api.submitApplication(this.appId)
        this.app = updated || { ...this.app, status: 'SUBMITTED' }
      } catch (err) {
        alert('Failed to submit: ' + err.message)
      }
    },
    async reviewApp() {
      if (!this.reviewComments) return
      try {
        const updated = await api.reviewApplication(this.appId, this.reviewComments)
        this.app = updated || { ...this.app, status: 'UNDER_REVIEW' }
        this.showReviewModal = false
      } catch (err) {
        alert('Failed to review: ' + err.message)
      }
    },
    async approveApp() {
      try {
        const updated = await api.approveApplication(this.appId)
        this.app = updated || { ...this.app, status: 'APPROVED' }
      } catch (err) {
        alert('Failed to approve: ' + err.message)
      }
    },
    async rejectApp() {
      if (!this.rejectComments) return
      try {
        const updated = await api.rejectApplication(this.appId, this.rejectComments)
        this.app = updated || { ...this.app, status: 'REJECTED' }
        this.showRejectModal = false
      } catch (err) {
        alert('Failed to reject: ' + err.message)
      }
    },
    async uploadDoc() {
      if (!this.docForm.documentType || !this.docForm.file) return
      try {
        const doc = await api.uploadDocument(this.appId, this.docForm.file, this.docForm.documentType)
        if (doc) this.documents.push(doc)
        else await this.fetchDocuments()
        this.showDocModal = false
        this.docForm = { documentType: '', file: null }
      } catch (err) {
        alert('Upload failed: ' + err.message)
      }
    },
  },
  created() {
    this.fetchApp()
  },
}
</script>
