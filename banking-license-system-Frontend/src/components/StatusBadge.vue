<template>
  <span :class="['badge', badgeClass]">{{ label }}</span>
</template>

<script>
export default {
  name: 'StatusBadge',
  props: {
    status: { type: String, required: true },
  },
  computed: {
    label() {
      return this.status
    },
    badgeClass() {
      const map = {
        'Approved': 'badge-approved',
        'Active': 'badge-active',
        'Verified': 'badge-verified',
        'Passed': 'badge-passed',
        'Rejected': 'badge-rejected',
        'Failed': 'badge-failed',
        'Suspended': 'badge-suspended',
        'Pending': 'badge-pending',
        'Submitted': 'badge-submitted',
        'Pending Documents': 'badge-documents',
        'Pending Review': 'badge-pending-review',
        'Under Review': 'badge-review',
        'In Progress': 'badge-in-progress',
        'Compliance Check': 'badge-compliance',
        'Inactive': 'badge-inactive',
        'Admin': 'badge-admin',
        'Approver': 'badge-approver',
        'Reviewer': 'badge-reviewer',
        'Institution User': 'badge-institution-user',
        'High': 'badge-high',
        'Medium': 'badge-medium',
        'Low': 'badge-low',
      }
      return map[this.status] || 'badge-pending'
    },
  },
}
</script>
