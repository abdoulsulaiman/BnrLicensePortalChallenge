<template>
  <div>
    <div class="page-header">
      <h1>Workflow History</h1>
    </div>

    <div class="page-body">
      <div class="card">
        <div class="card-header">
          <h2>State Transitions ({{ filtered.length }})</h2>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <div class="search-box">
              <span class="search-icon material-icons">search</span>
              <input class="form-control" v-model="search" placeholder="Search by application or user..." />
            </div>
            <select class="form-control" style="width:180px" v-model="filterApp">
              <option value="">All Applications</option>
              <option v-for="id in appIds" :key="id" :value="id">{{ id.slice(0,8).toUpperCase() }}</option>
            </select>
            <select class="form-control" style="width:150px" v-model="filterAction">
              <option value="">All Actions</option>
              <option value="CREATE_APPLICATION">Created</option>
              <option value="SUBMIT_APPLICATION">Submitted</option>
              <option value="REVIEW_APPLICATION">Reviewed</option>
              <option value="APPROVE_APPLICATION">Approved</option>
              <option value="REJECT_APPLICATION">Rejected</option>
            </select>
          </div>
        </div>
        <div class="card-body">
          <div v-if="loading" class="empty-state">
            <span class="material-icons spin" style="font-size:32px;color:var(--primary)">autorenew</span>
            <div style="margin-top:12px">Loading history...</div>
          </div>
          <div v-else class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Application</th>
                  <th>Action</th>
                  <th>From</th>
                  <th>To</th>
                  <th>Performed By</th>
                  <th>Date &amp; Time</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="filtered.length === 0">
                  <td colspan="6">
                    <div class="empty-state">
                      <div class="empty-icon"><span class="material-icons">history</span></div>
                      <div>No workflow entries found</div>
                    </div>
                  </td>
                </tr>
                <tr v-for="entry in filtered" :key="entry.id">
                  <td>
                    <router-link :to="'/applications/' + entry.entityId" class="font-mono" style="font-weight:600;color:var(--primary)">
                      {{ entry.entityId.slice(0,8).toUpperCase() }}
                    </router-link>
                  </td>
                  <td><StatusBadge :status="entry.action" /></td>
                  <td>
                    <StatusBadge v-if="entry.previousState" :status="entry.previousState" />
                    <span v-else style="font-size:12px;color:var(--text-muted);font-style:italic">—</span>
                  </td>
                  <td><StatusBadge :status="entry.newState" /></td>
                  <td class="td-muted" style="font-size:12px">{{ entry.performedBy }}</td>
                  <td class="td-muted" style="white-space:nowrap">{{ formatDate(entry.createdAt) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Timeline grouped by application -->
      <div v-if="groupedByApp.length > 0" style="margin-top:24px">
        <h2 style="font-size:15px;font-weight:600;margin-bottom:16px">Timeline by Application</h2>
        <div v-for="group in groupedByApp" :key="group.appId" class="card" style="margin-bottom:16px">
          <div class="card-header">
            <div style="display:flex;align-items:center;gap:10px">
              <span class="font-mono" style="font-weight:700;font-size:14px">{{ group.appId.slice(0,8).toUpperCase() }}</span>
            </div>
            <router-link :to="'/applications/' + group.appId" class="btn btn-sm btn-outline">View Application</router-link>
          </div>
          <div class="card-body">
            <div class="timeline">
              <div class="timeline-item" v-for="entry in group.entries" :key="entry.id">
                <div :class="['timeline-dot', entry.newState === 'APPROVED' ? 'success' : entry.newState === 'REJECTED' ? 'danger' : '']"></div>
                <div class="timeline-content">
                  <div class="timeline-meta">
                    <strong>{{ entry.performedBy }}</strong>
                    <span class="tl-date">{{ formatDate(entry.createdAt) }}</span>
                  </div>
                  <div class="timeline-arrow" style="display:flex;align-items:center;gap:6px;margin:6px 0">
                    <StatusBadge v-if="entry.previousState" :status="entry.previousState" />
                    <span v-if="entry.previousState" style="color:var(--text-muted)">→</span>
                    <StatusBadge :status="entry.newState" />
                  </div>
                  <div v-if="entry.description" class="timeline-notes">{{ entry.description }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import StatusBadge from '@/components/StatusBadge.vue'
import { api } from '@/services/api.js'
import { toast } from '@/services/toast.js'

export default {
  name: 'WorkflowHistory',
  components: { StatusBadge },
  data() {
    return {
      history: [],
      loading: true,
      search: '',
      filterApp: '',
      filterAction: '',
    }
  },
  computed: {
    appIds() {
      return [...new Set(this.history.map(h => h.entityId))]
    },
    filtered() {
      return this.history.filter(h => {
        const s = this.search.toLowerCase()
        const matchSearch = !s ||
          h.entityId.toLowerCase().includes(s) ||
          h.performedBy.toLowerCase().includes(s)
        const matchApp = !this.filterApp || h.entityId === this.filterApp
        const matchAction = !this.filterAction || h.action === this.filterAction
        return matchSearch && matchApp && matchAction
      })
    },
    groupedByApp() {
      const groups = {}
      this.history.forEach(entry => {
        if (!groups[entry.entityId]) {
          groups[entry.entityId] = { appId: entry.entityId, entries: [] }
        }
        groups[entry.entityId].entries.push(entry)
      })
      return Object.values(groups)
    },
  },
  methods: {
    formatDate(createdAt) {
      if (!createdAt) return '—'
      // Backend returns LocalDateTime as [year, month, day, hour, min, sec, nano]
      if (Array.isArray(createdAt)) {
        const [y, mo, d, h, mi, s] = createdAt
        return `${y}-${String(mo).padStart(2,'0')}-${String(d).padStart(2,'0')} ${String(h).padStart(2,'0')}:${String(mi).padStart(2,'0')}:${String(s).padStart(2,'0')}`
      }
      return String(createdAt).slice(0, 19).replace('T', ' ')
    },
    async fetchHistory() {
      try {
        const data = await api.getAuditTrail()
        const all = Array.isArray(data) ? data : (data?.content || data?.data || [])
        // Only show APPLICATION workflow transitions
        this.history = all.filter(e => e.entityType === 'APPLICATION')
      } catch (err) {
        toast.error('Failed to load workflow history: ' + (err.message || 'Unknown error'))
      } finally {
        this.loading = false
      }
    },
  },
  created() {
    this.fetchHistory()
  },
}
</script>
