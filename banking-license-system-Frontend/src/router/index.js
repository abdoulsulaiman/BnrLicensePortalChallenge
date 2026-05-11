import { createRouter, createWebHistory } from 'vue-router'
import Dashboard        from '@/views/Dashboard.vue'
import Institutions     from '@/views/Institutions.vue'
import Users            from '@/views/Users.vue'
import Applications     from '@/views/Applications.vue'
import ApplicationDetail from '@/views/ApplicationDetail.vue'
import WorkflowHistory  from '@/views/WorkflowHistory.vue'
import Documents        from '@/views/Documents.vue'
import AuditLogs        from '@/views/AuditLogs.vue'
import ComplianceReviews from '@/views/ComplianceReviews.vue'
import Login            from '@/views/Login.vue'
import Register         from '@/views/Register.vue'
import { getCurrentRole, isAuthenticated, getRedirectAfterLogin } from '@/services/auth.js'

const routes = [
  // ── Public routes (no auth required) ──────────────────────────────────────
  { path: '/login',    name: 'Login',    component: Login,    meta: { public: true } },
  { path: '/register', name: 'Register', component: Register, meta: { public: true } },

  // ── Root redirect ──────────────────────────────────────────────────────────
  { path: '/', redirect: '/dashboard' },

  // ── Protected routes ───────────────────────────────────────────────────────
  {
    path: '/dashboard',
    name: 'dashboard',
    component: Dashboard,
    // All authenticated roles can access dashboard
  },
  {
    path: '/institutions',
    name: 'institutions',
    component: Institutions,
    meta: { roles: ['ADMIN'] },
  },
  {
    path: '/users',
    name: 'users',
    component: Users,
    meta: { roles: ['ADMIN'] },
  },
  {
    path: '/applications',
    name: 'applications',
    component: Applications,
    // All roles can access the applications list (filtered per role in the view)
  },
  {
    path: '/applications/:id',
    name: 'ApplicationDetail',
    component: ApplicationDetail,
    // All roles can view a detail page (read-only for those with no actions)
  },
  {
    path: '/workflow-history',
    name: 'workflow-history',
    component: WorkflowHistory,
    meta: { roles: ['ADMIN', 'REVIEWER', 'APPROVER'] },
  },
  {
    path: '/documents',
    name: 'documents',
    component: Documents,
    meta: { roles: ['ADMIN', 'REVIEWER', 'APPROVER', 'APPLICANT'] },
  },
  {
    path: '/compliance-reviews',
    name: 'compliance-reviews',
    component: ComplianceReviews,
    meta: { roles: ['ADMIN', 'REVIEWER', 'APPROVER', 'COMPLIANCE_OFFICER'] },
  },
  {
    path: '/audit-logs',
    name: 'audit-logs',
    component: AuditLogs,
    meta: { roles: ['ADMIN', 'REVIEWER', 'APPROVER', 'COMPLIANCE_OFFICER'] },
  },

  // ── Catch-all: redirect unauthenticated to login, authenticated to dashboard
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const loggedIn = isAuthenticated()
  const role     = getCurrentRole()

  // 1. Public page + already logged in → send to their landing page
  if (to.meta.public && loggedIn) {
    return next(getRedirectAfterLogin())
  }

  // 2. Protected page + not logged in → send to login
  if (!to.meta.public && !loggedIn) {
    return next({ name: 'Login', query: { redirect: to.fullPath } })
  }

  // 3. Route has a roles whitelist → check current role
  if (to.meta.roles && !to.meta.roles.includes(role)) {
    // Silently redirect to dashboard instead of showing a blank/error page
    return next('/dashboard')
  }

  // 4. All good
  next()
})

export default router
