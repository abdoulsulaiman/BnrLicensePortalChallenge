import { reactive } from 'vue'

const state = reactive({ toasts: [] })
let nextId = 0

function show(message, type = 'success', duration = 4000) {
  const id = ++nextId
  state.toasts.push({ id, message, type })
  setTimeout(() => dismiss(id), duration)
}

function dismiss(id) {
  const idx = state.toasts.findIndex(t => t.id === id)
  if (idx !== -1) state.toasts.splice(idx, 1)
}

export const toast = {
  success: (msg) => show(msg, 'success'),
  error: (msg) => show(msg, 'error'),
  info: (msg) => show(msg, 'info'),
  warning: (msg) => show(msg, 'warning'),
  dismiss,
  state,
}
