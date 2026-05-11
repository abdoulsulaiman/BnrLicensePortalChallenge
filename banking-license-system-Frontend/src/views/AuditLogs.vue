<template>
  <div>
    <div class="page-header">
      <h1>Audit Logs</h1>
      <button v-if="canExport" class="btn btn-outline" @click="exportLogs"><span class="material-icons" style="font-size:16px;vertical-align:middle;margin-right:4px">download</span>Export</button>
    </div>

    <div class="page-body">
      <div class="card">
        <div class="card-header">
          <h2>System Audit Trail ({{ filtered.length }})</h2>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <div class="search-box">
              <span class="search-icon material-icons">search</span>
              <input class="form-control" v-model="search" placeholder="Search user, entity, details..." />
            </div>
            <select class="form-control" style="width:140px" v-model="filterAction">
              <option value="">All Actions</option>
              <option v-for="a in actions" :key="a">{{ a }}</option>
            </select>
            <select class="form-control" style="width:140px" v-model="filterEntity">
              <option value="">All Entities</option>
              <option v-for="e in entities" :key="e">{{ e }}</option>
            </select>
          </div>
        </div>
        <div class="card-body">
          <div class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>User</th>
                  <th>Action</th>
                  <th>Entity</th>
                  <th>Entity ID</th>
                  <th>Details</th>
                  <th>IP Address</th>
                  <th>Timestamp</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="filtered.length === 0">
                  <td colspan="8"><div class="empty-state"><div class="empty-icon"><span class="material-icons">manage_search</span></div><div>No audit logs found</div></div></td>
                </tr>
                <tr v-for="log in filtered" :key="log.id">
                  <td class="td-muted">{{ log.id }}</td>
                  <td><strong>{{ log.user }}</strong></td>
                  <td>
                    <span :class="['badge', actionBadge(log.action)]">{{ log.action }}</span>
                  </td>
                  <td class="td-muted">{{ log.entity }}</td>
                  <td><span class="font-mono">{{ log.entity_id }}</span></td>
                  <td style="max-width:260px;font-size:12.5px;color:var(--text-muted)">{{ log.details }}</td>
                  <td><span class="font-mono td-muted">{{ log.ip_address }}</span></td>
                  <td class="td-muted" style="white-space:nowrap">{{ log.created_at }}</td>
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
import { hasPermission } from '@/services/auth.js'

export default {
  name: 'AuditLogs',
  data() {
    return {
      logs: [],
      search: '',
      filterAction: '',
      filterEntity: '',
      canExport: hasPermission('EXPORT_AUDIT_LOGS'),
    }
  },
  computed: {
    actions() {
      return [...new Set(this.logs.map(l => l.action))]
    },
    entities() {
      return [...new Set(this.logs.map(l => l.entity))]
    },
    filtered() {
      return this.logs.filter(l => {
        const s = this.search.toLowerCase()
        const matchSearch = !s || l.user.toLowerCase().includes(s) || l.details.toLowerCase().includes(s) || l.entity_id.toLowerCase().includes(s)
        const matchAction = !this.filterAction || l.action === this.filterAction
        const matchEntity = !this.filterEntity || l.entity === this.filterEntity
        return matchSearch && matchAction && matchEntity
      })
    },
  },
  methods: {
    actionBadge(action) {
      const map = {
        CREATE: 'badge-active',
        UPLOAD: 'badge-review',
        UPDATE: 'badge-pending',
        APPROVE: 'badge-approved',
        REJECT: 'badge-rejected',
      }
      return map[action] || 'badge-pending'
    },
    exportLogs() {
      const headers = ['ID', 'User', 'Action', 'Entity', 'Entity ID', 'Details', 'IP Address', 'Timestamp']
      const rows = this.filtered.map(l => [l.id, l.user, l.action, l.entity, l.entity_id, l.details, l.ip_address, l.created_at])
      const csv = [headers, ...rows].map(r => r.map(v => `"${v}"`).join(',')).join('\n')
      const blob = new Blob([csv], { type: 'text/csv' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = 'audit_logs.csv'
      a.click()
      URL.revokeObjectURL(url)
    },
  },
}
</script>
