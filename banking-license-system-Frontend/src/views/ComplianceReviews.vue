<template>
  <div>
    <div class="page-header">
      <h1>Compliance Reviews</h1>
      <button v-if="canManage" class="btn btn-primary" @click="showModal = true">+ Add Review</button>
    </div>

    <div class="page-body">
      <!-- Summary -->
      <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-bottom:24px">
        <div v-for="s in summary" :key="s.label" class="stat-card">
          <div :class="['stat-icon', s.color]"><span class="material-icons">{{ s.icon }}</span></div>
          <div>
            <div class="stat-value">{{ s.count }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-header">
          <h2>Compliance Findings ({{ filtered.length }})</h2>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <div class="search-box">
              <span class="search-icon material-icons">search</span>
              <input class="form-control" v-model="search" placeholder="Search category or findings..." />
            </div>
            <select class="form-control" style="width:150px" v-model="filterStatus">
              <option value="">All Statuses</option>
              <option>Passed</option>
              <option>In Progress</option>
              <option>Failed</option>
            </select>
            <select class="form-control" style="width:130px" v-model="filterRisk">
              <option value="">All Risks</option>
              <option>Low</option>
              <option>Medium</option>
              <option>High</option>
            </select>
          </div>
        </div>
        <div class="card-body">
          <div class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>Application</th>
                  <th>Category</th>
                  <th>Reviewer</th>
                  <th>Findings</th>
                  <th>Risk Level</th>
                  <th>Status</th>
                  <th>Date</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="filtered.length === 0">
                  <td colspan="9"><div class="empty-state"><div class="empty-icon"><span class="material-icons">verified</span></div><div>No compliance reviews found</div></div></td>
                </tr>
                <tr v-for="review in filtered" :key="review.id">
                  <td class="td-muted">{{ review.id }}</td>
                  <td><span class="font-mono" style="font-weight:600">{{ review.ref }}</span></td>
                  <td><strong>{{ review.category }}</strong></td>
                  <td class="td-muted">{{ review.reviewer }}</td>
                  <td style="max-width:240px;font-size:12.5px;color:var(--text-muted)">{{ review.findings }}</td>
                  <td><StatusBadge :status="review.risk_level" /></td>
                  <td><StatusBadge :status="review.status" /></td>
                  <td class="td-muted">{{ review.created_at }}</td>
                  <td>
                    <div style="display:flex;gap:6px">
                      <button v-if="canManage" class="btn btn-sm btn-outline" @click="editReview(review)">Edit</button>
                      <router-link :to="'/applications/' + review.application_id" class="btn btn-sm btn-outline">App</router-link>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <AppModal v-if="showModal" :title="editId ? 'Edit Compliance Review' : 'Add Compliance Review'"
      confirm-label="Save Review" @close="closeModal" @confirm="saveReview">
      <div class="form-group">
        <label class="form-label">Application *</label>
        <select class="form-control" v-model="form.application_id">
          <option value="">Select application...</option>
          <option v-for="app in appList" :key="app.id" :value="app.id">{{ app.ref_number }} — {{ app.institution }}</option>
        </select>
      </div>
      <div class="form-group">
        <label class="form-label">Category *</label>
        <select class="form-control" v-model="form.category">
          <option value="">Select category...</option>
          <option v-for="c in categories" :key="c">{{ c }}</option>
        </select>
      </div>
      <div class="form-group">
        <label class="form-label">Reviewer</label>
        <input class="form-control" v-model="form.reviewer" placeholder="Reviewer name" />
      </div>
      <div class="form-group">
        <label class="form-label">Findings *</label>
        <textarea class="form-control" v-model="form.findings" rows="3" style="resize:vertical" placeholder="Describe the compliance findings..."></textarea>
      </div>
      <div class="grid-2">
        <div class="form-group">
          <label class="form-label">Risk Level</label>
          <select class="form-control" v-model="form.risk_level">
            <option>Low</option>
            <option>Medium</option>
            <option>High</option>
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">Status</label>
          <select class="form-control" v-model="form.status">
            <option>In Progress</option>
            <option>Passed</option>
            <option>Failed</option>
          </select>
        </div>
      </div>
    </AppModal>
  </div>
</template>

<script>
import StatusBadge from '@/components/StatusBadge.vue'
import AppModal from '@/components/AppModal.vue'
import { api } from '@/services/api.js'
import { toast } from '@/services/toast.js'
import { hasPermission } from '@/services/auth.js'

export default {
  name: 'ComplianceReviews',
  components: { StatusBadge, AppModal },
  data() {
    return {
      canManage: hasPermission('MANAGE_COMPLIANCE'),
      reviews: [],
      appList: [],
      search: '',
      filterStatus: '',
      filterRisk: '',
      showModal: false,
      editId: null,
      form: this.emptyForm(),
      categories: ['AML/CFT Compliance', 'Capital Adequacy', 'Corporate Governance', 'Financial Statements', 'Liquidity Risk', 'Operational Risk', 'Cybersecurity', 'Consumer Protection'],
    }
  },
  computed: {
    filtered() {
      return this.reviews.filter(r => {
        const s = this.search.toLowerCase()
        const matchSearch = !s || r.category.toLowerCase().includes(s) || r.findings.toLowerCase().includes(s)
        const matchStatus = !this.filterStatus || r.status === this.filterStatus
        const matchRisk = !this.filterRisk || r.risk_level === this.filterRisk
        return matchSearch && matchStatus && matchRisk
      })
    },
    summary() {
      return [
        { label: 'Total Reviews', count: this.reviews.length, icon: 'rate_review', color: 'blue' },
        { label: 'Passed', count: this.reviews.filter(r => r.status === 'Passed').length, icon: 'verified', color: 'green' },
        { label: 'In Progress', count: this.reviews.filter(r => r.status === 'In Progress').length, icon: 'pending', color: 'amber' },
        { label: 'Failed', count: this.reviews.filter(r => r.status === 'Failed').length, icon: 'cancel', color: 'red' },
      ]
    },
  },
  methods: {
    emptyForm() {
      return { application_id: '', category: '', reviewer: '', findings: '', risk_level: 'Low', status: 'In Progress' }
    },
    editReview(review) {
      this.editId = review.id
      this.form = { ...review }
      this.showModal = true
    },
    closeModal() {
      this.showModal = false
      this.editId = null
      this.form = this.emptyForm()
    },
    async fetchApplications() {
      try {
        const res = await api.getApplications()
        this.appList = Array.isArray(res) ? res : (res?.content || res?.data || [])
      } catch (err) {
        this.appList = []
        toast.error('Failed to load applications: ' + (err.message || 'Unknown error'))
      }
    },
    saveReview() {
      if (!this.form.application_id || !this.form.category || !this.form.findings) {
        toast.warning('Please fill in all required fields.')
        return
      }
      const app = this.appList.find(a => a.id === this.form.application_id)

      if (this.editId) {
        const idx = this.reviews.findIndex(r => r.id === this.editId)
        if (idx !== -1) this.reviews.splice(idx, 1, { ...this.reviews[idx], ...this.form })
        toast.success('Compliance review updated.')
      } else {
        this.reviews.push({
          id: Date.now(),
          ref: app ? app.ref_number : '—',
          ...this.form,
          created_at: new Date().toISOString().slice(0, 10),
        })
        toast.success('Compliance review added.')
      }
      this.closeModal()
    },
  },
  created() {
    this.fetchApplications()
  },
}
</script>
