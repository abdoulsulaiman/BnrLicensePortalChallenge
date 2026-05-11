<template>
  <div>
    <div class="page-header">
      <h1>Institutions</h1>
    </div>

    <div class="page-body">
      <div class="card">
        <div class="card-header">
          <h2>Financial Institutions ({{ filtered.length }})</h2>
          <div class="toolbar" style="margin-bottom:0">
            <div class="search-box">
              <span class="search-icon material-icons">search</span>
              <input class="form-control" v-model="search" placeholder="Search institutions..." />
            </div>
            <select class="form-control" style="width:160px" v-model="filterType">
              <option value="">All Types</option>
              <option v-for="t in types" :key="t.value" :value="t.value">{{ t.label }}</option>
            </select>
          </div>
        </div>
        <div class="card-body">
          <div v-if="loading" class="empty-state">
            <span class="material-icons spin" style="font-size:32px;color:var(--primary)">autorenew</span>
            <div style="margin-top:12px">Loading institutions...</div>
          </div>
          <div v-else-if="apiError" class="empty-state">
            <div class="empty-icon"><span class="material-icons">wifi_off</span></div>
            <div>{{ apiError }}</div>
          </div>
          <div v-else class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>Institution Name</th>
                  <th>Type</th>
                  <th>Email</th>
                  <th>Phone</th>
                  <th>Address</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="filtered.length === 0">
                  <td colspan="6">
                    <div class="empty-state">
                      <div class="empty-icon"><span class="material-icons">business</span></div>
                      <div>No institutions found</div>
                    </div>
                  </td>
                </tr>
                <tr v-for="(inst, i) in filtered" :key="inst.id">
                  <td class="td-muted">{{ i + 1 }}</td>
                  <td><strong>{{ inst.name }}</strong></td>
                  <td><span class="badge badge-review">{{ formatType(inst.institutionType || inst.type) }}</span></td>
                  <td class="td-muted">{{ inst.email }}</td>
                  <td class="td-muted">{{ inst.phoneNumber }}</td>
                  <td class="td-muted">{{ inst.address }}</td>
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
import { api } from '@/services/api.js'

const TYPE_LABELS = {
  COMMERCIAL_BANK: 'Commercial Bank',
  MICROFINANCE: 'Microfinance',
  SAVINGS_BANK: 'Savings Bank',
  CREDIT_INSTITUTION: 'Credit Institution',
  DIGITAL_BANK: 'Digital Bank',
  DEVELOPMENT_BANK: 'Development Bank',
}

export default {
  name: 'Institutions',
  data() {
    return {
      institutions: [],
      search: '',
      filterType: '',
      loading: true,
      apiError: '',
      types: Object.entries(TYPE_LABELS).map(([value, label]) => ({ value, label })),
    }
  },
  computed: {
    filtered() {
      return this.institutions.filter(i => {
        const matchSearch = !this.search || i.name?.toLowerCase().includes(this.search.toLowerCase())
        const matchType = !this.filterType || (i.institutionType || i.type) === this.filterType
        return matchSearch && matchType
      })
    },
  },
  methods: {
    formatType(type) {
      return TYPE_LABELS[type] || type || '—'
    },
    async fetchInstitutions() {
      try {
        const res = await api.getInstitutions()
        this.institutions = Array.isArray(res) ? res : (res?.content || res?.data || [])
      } catch (err) {
        this.apiError = err.message || 'Failed to load institutions.'
      } finally {
        this.loading = false
      }
    },
  },
  created() {
    this.fetchInstitutions()
  },
}
</script>
