<template>
  <div class="toast-container">
    <transition-group name="toast" tag="div">
      <div
        v-for="t in toast.state.toasts"
        :key="t.id"
        :class="['toast', 'toast-' + t.type]"
      >
        <span class="material-icons toast-icon">{{ icons[t.type] }}</span>
        <span class="toast-msg">{{ t.message }}</span>
        <button class="toast-close" @click="toast.dismiss(t.id)" aria-label="Dismiss">
          <span class="material-icons">close</span>
        </button>
      </div>
    </transition-group>
  </div>
</template>

<script>
import { toast } from '@/services/toast.js'

export default {
  name: 'ToastContainer',
  setup() {
    return { toast }
  },
  data() {
    return {
      icons: {
        success: 'check_circle',
        error: 'error',
        warning: 'warning',
        info: 'info',
      },
    }
  },
}
</script>

<style scoped>
.toast-container {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 9999;
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-width: 300px;
  max-width: 420px;
  pointer-events: none;
}

.toast {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 4px 16px rgba(0,0,0,.14);
  border-left: 4px solid transparent;
  font-size: 13.5px;
  pointer-events: all;
  animation: none;
}

.toast-success { border-left-color: #22c55e; }
.toast-error   { border-left-color: #ef4444; }
.toast-warning { border-left-color: #f59e0b; }
.toast-info    { border-left-color: #3b82f6; }

.toast-icon {
  font-size: 20px;
  flex-shrink: 0;
}
.toast-success .toast-icon { color: #22c55e; }
.toast-error   .toast-icon { color: #ef4444; }
.toast-warning .toast-icon { color: #f59e0b; }
.toast-info    .toast-icon { color: #3b82f6; }

.toast-msg {
  flex: 1;
  color: #1e293b;
  line-height: 1.4;
}

.toast-close {
  background: none;
  border: none;
  cursor: pointer;
  padding: 0;
  display: flex;
  align-items: center;
  color: #94a3b8;
  flex-shrink: 0;
}
.toast-close:hover { color: #475569; }
.toast-close .material-icons { font-size: 18px; }

/* Transition */
.toast-enter-active { transition: all .25s ease; }
.toast-leave-active { transition: all .2s ease; }
.toast-enter-from  { opacity: 0; transform: translateX(30px); }
.toast-leave-to    { opacity: 0; transform: translateX(30px); }
</style>
