<template>
  <div :class="isPublic ? 'auth-page-root' : 'app-layout'">
    <AppSidebar v-if="!isPublic" :user="currentUser" @logout="handleLogout" />
    <div v-if="!isPublic" class="main-content">
      <router-view />
    </div>
    <router-view v-else />
    <ToastContainer />
  </div>
</template>

<script>
import AppSidebar from '@/components/AppSidebar.vue'
import ToastContainer from '@/components/ToastContainer.vue'
import { toast } from '@/services/toast.js'

export default {
  name: 'App',
  components: { AppSidebar, ToastContainer },
  computed: {
    isPublic() {
      return !!this.$route.meta.public
    },
    currentUser() {
      const raw = localStorage.getItem('bnr_user')
      return raw ? JSON.parse(raw) : null
    },
  },
  methods: {
    handleLogout() {
      localStorage.removeItem('bnr_token')
      localStorage.removeItem('bnr_user')
      toast.info('You have been signed out.')
      this.$router.push('/login')
    },
  },
}
</script>
