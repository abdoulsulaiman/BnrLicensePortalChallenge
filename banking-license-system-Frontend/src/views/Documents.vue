<template>
  <div>
    <div class="page-header">
      <h1>Documents</h1>
    </div>

    <div class="page-body">
      <div class="card">
        <div class="card-header">
          <h2>Uploaded Files ({{ filtered.length }})</h2>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <div class="search-box">
              <span class="search-icon material-icons">search</span>
              <input class="form-control" v-model="search" placeholder="Search by file name or type..." />
            </div>
            <select class="form-control" style="width:200px" v-model="filterType">
              <option value="">All Types</option>
              <option value="BUSINESS_LICENSE">Business License</option>
              <option value="TAX_CERTIFICATE">Tax Certificate</option>
              <option value="COMPLIANCE_DOCUMENT">Compliance Document</option>
              <option value="FINANCIAL_STATEMENT">Financial Statement</option>
            </select>
          </div>
        </div>
        <div class="card-body">
          <div v-if="loading" class="empty-state">
            <span class="material-icons spin" style="font-size:32px;color:var(--primary)">autorenew</span>
            <div style="margin-top:12px">Loading documents...</div>
          </div>
          <div v-else-if="apiError" class="empty-state">
            <div class="empty-icon"><span class="material-icons">wifi_off</span></div>
            <div>{{ apiError }}</div>
          </div>
          <div v-else class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>File Name</th>
                  <th>Type</th>
                  <th>Application</th>
                  <th>Status</th>
                  <th>Date</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="filtered.length === 0">
                  <td colspan="6">
                    <div class="empty-state"><div class="empty-icon"><span class="material-icons">folder</span></div><div>No documents found</div></div>
                  </td>
                </tr>
                <tr v-for="doc in filtered" :key="doc.id">
                  <td>
                    <div style="display:flex;align-items:center;gap:8px">
                      <span class="material-icons" style="font-size:18px;color:var(--danger)">picture_as_pdf</span>
                      <span style="font-size:13px">{{ doc.fileName || doc.name }}</span>
                    </div>
                  </td>
                  <td><span class="badge badge-review" style="font-size:11px">{{ formatType(doc.documentType || doc.type) }}</span></td>
                  <td><span class="font-mono">{{ doc.applicationRef || shortId(doc.applicationId) }}</span></td>
                  <td><StatusBadge :status="doc.status || 'Uploaded'" /></td>
                  <td class="td-muted">{{ formatDate(doc.createdAt || doc.uploadedAt) }}</td>
                  <td>
                    <router-link :to="'/applications/' + doc.applicationId" class="btn btn-sm btn-outline">View App</router-link>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import StatusBadge from '@/components/StatusBadge.vue'
import { api } from '@/services/api.js'

const TYPE_LABELS = {
  BUSINESS_LICENSE: 'Business License',
  TAX_CERTIFICATE: 'Tax Certificate',
  COMPLIANCE_DOCUMENT: 'Compliance Document',
  FINANCIAL_STATEMENT: 'Financial Statement',
}

export default {
  name: 'Documents',
  components: { StatusBadge },
  data() {
    return {
      documents: [],
      search: '',
      filterType: '',
      loading: true,
      apiError: '',
    }
  },
  computed: {
    filtered() {
      return this.documents.filter(d => {
        const name = (d.fileName || d.name || '').toLowerCase()
        const matchSearch = !this.search || name.includes(this.search.toLowerCase())
        const matchType = !this.filterType || (d.documentType || d.type) === this.filterType
        return matchSearch && matchType
      })
    },
  },
  methods: {
    formatType(type) {
      return TYPE_LABELS[type] || type || '—'
    },
    formatDate(date) {
      if (!date) return '—'
      return new Date(date).toLocaleDateString('en-RW')
    },
    shortId(id) {
      return id ? String(id).slice(0, 8).toUpperCase() : '—'
    },
    async fetchDocuments() {
      try {
        const apps = await api.getApplications()
        const appList = Array.isArray(apps) ? apps : (apps?.content || apps?.data || [])

        const docResults = await Promise.allSettled(
          appList.map(app =>
            api.getApplicationDocuments(app.id).then(docs => {
              const list = Array.isArray(docs) ? docs : (docs?.content || docs?.data || [])
              return list.map(d => ({
                ...d,
                applicationId: app.id,
                applicationRef: app.referenceNumber || this.shortId(app.id),
              }))
            })
          )
        )

        this.documents = docResults
          .filter(r => r.status === 'fulfilled')
          .flatMap(r => r.value)
      } catch (err) {
        this.apiError = err.message || 'Failed to load documents.'
      } finally {
        this.loading = false
      }
    },
  },
  created() {
    this.fetchDocuments()
  },
}
</script>
