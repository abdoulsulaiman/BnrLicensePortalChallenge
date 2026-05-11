<template>
  <div>
    <div class="page-header">
      <h1>Users &amp; Roles</h1>
    </div>

    <div class="page-body">
      <div class="card">
        <div class="card-header">
          <h2>System Users ({{ filtered.length }})</h2>
          <div style="display:flex;gap:10px">
            <div class="search-box">
              <span class="search-icon material-icons">search</span>
              <input class="form-control" v-model="search" placeholder="Search users..." />
            </div>
            <select class="form-control" style="width:160px" v-model="filterRole">
              <option value="">All Roles</option>
              <option>ADMIN</option>
              <option>REVIEWER</option>
              <option>APPROVER</option>
              <option>INSTITUTION_USER</option>
            </select>
          </div>
        </div>
        <div class="card-body">
          <div v-if="loading" class="empty-state">
            <span class="material-icons spin" style="font-size:32px;color:var(--primary)">autorenew</span>
            <div style="margin-top:12px">Loading users...</div>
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
                  <th>Name</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Institution</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="filtered.length === 0">
                  <td colspan="6">
                    <div class="empty-state"><div class="empty-icon"><span class="material-icons">group</span></div><div>No users found</div></div>
                  </td>
                </tr>
                <tr v-for="(user, i) in filtered" :key="user.id">
                  <td class="td-muted">{{ i + 1 }}</td>
                  <td>
                    <div style="display:flex;align-items:center;gap:8px">
                      <div :style="{ background: roleColor(user.role), borderRadius:'50%', width:'30px', height:'30px', display:'flex', alignItems:'center', justifyContent:'center', fontSize:'12px', fontWeight:'600', color:'#fff', flexShrink:0 }">
                        {{ initials(user) }}
                      </div>
                      <strong>{{ fullName(user) }}</strong>
                    </div>
                  </td>
                  <td class="td-muted">{{ user.email }}</td>
                  <td><StatusBadge :status="user.role || user.userRole" /></td>
                  <td class="td-muted">{{ user.institution?.name || user.institutionName || 'BNR' }}</td>
                  <td>
                    <select class="form-control" style="width:160px;font-size:12px" :value="user.role" @change="updateRole(user, $event.target.value)">
                      <option value="ADMIN">Admin</option>
                      <option value="REVIEWER">Reviewer</option>
                      <option value="APPROVER">Approver</option>
                      <option value="INSTITUTION_USER">Institution User</option>
                    </select>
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

const ROLE_COLORS = {
  ADMIN: '#9d174d',
  INSTITUTION_USER: '#166534',
  REVIEWER: '#1d4ed8',
  APPROVER: '#6d28d9',
}

export default {
  name: 'Users',
  components: { StatusBadge },
  data() {
    return {
      users: [],
      search: '',
      filterRole: '',
      loading: true,
      apiError: '',
    }
  },
  computed: {
    filtered() {
      return this.users.filter(u => {
        const name = this.fullName(u).toLowerCase()
        const matchSearch = !this.search || name.includes(this.search.toLowerCase()) || u.email?.toLowerCase().includes(this.search.toLowerCase())
        const matchRole = !this.filterRole || (u.role || u.userRole) === this.filterRole
        return matchSearch && matchRole
      })
    },
  },
  methods: {
    fullName(u) {
      return u.name || `${u.firstName || ''} ${u.lastName || ''}`.trim() || u.email || '—'
    },
    initials(u) {
      return this.fullName(u).split(' ').map(n => n[0]).slice(0, 2).join('').toUpperCase()
    },
    roleColor(role) {
      return ROLE_COLORS[role] || '#475569'
    },
    async fetchUsers() {
      try {
        const res = await api.getUsers()
        this.users = Array.isArray(res) ? res : (res?.content || res?.data || [])
      } catch (err) {
        this.apiError = err.message || 'Failed to load users.'
      } finally {
        this.loading = false
      }
    },
    async updateRole(user, role) {
      try {
        await api.updateUserRole(user.id, role)
        const idx = this.users.findIndex(u => u.id === user.id)
        if (idx !== -1) this.users[idx] = { ...this.users[idx], role }
      } catch (err) {
        alert('Failed to update role: ' + err.message)
      }
    },
  },
  created() {
    this.fetchUsers()
  },
}
</script>
