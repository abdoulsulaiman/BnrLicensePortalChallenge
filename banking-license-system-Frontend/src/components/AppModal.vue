<template>
  <teleport to="body">
    <div class="modal-overlay" @click.self="$emit('close')">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ title }}</h3>
          <button class="modal-close" @click="$emit('close')">✕</button>
        </div>
        <div class="modal-body">
          <slot />
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="$emit('close')">Cancel</button>
          <button class="btn btn-primary" @click="$emit('confirm')">{{ confirmLabel }}</button>
        </div>
      </div>
    </div>
  </teleport>
</template>

<script>
export default {
  name: 'AppModal',
  emits: ['close', 'confirm'],
  props: {
    title: { type: String, default: 'Dialog' },
    confirmLabel: { type: String, default: 'Save' },
  },
}
</script>
