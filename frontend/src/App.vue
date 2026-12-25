<template>
  <v-app :class="{ 'bv-dark': ui.darkMode }">
    <router-view />
    <v-snackbar v-model="ui.toastOpen" :color="ui.toastColor" location="bottom right" :timeout="3600" rounded="xl">
      <span class="font-weight-bold">{{ ui.toastMessage }}</span>
      <template #actions>
        <v-btn variant="text" size="small" @click="ui.toastOpen = false">Got it</v-btn>
      </template>
    </v-snackbar>
  </v-app>
</template>
<script setup>
import { onMounted } from 'vue'
import { useTheme } from 'vuetify'
import { useUiStore } from '@/stores/ui'
const ui = useUiStore()
const theme = useTheme()
onMounted(() => {
  theme.global.name.value = ui.darkMode ? 'bookverseDark' : 'bookverseLight'
})
</script>
