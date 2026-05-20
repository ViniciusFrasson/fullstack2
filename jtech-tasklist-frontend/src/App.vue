<script setup lang="ts">
import { RouterView, useRoute } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()
const isBlankLayout = computed(() => route.meta?.layout === 'blank')
</script>

<template>
  <v-app>
    <v-main :class="{ 'pa-0': isBlankLayout }">
      <RouterView />
    </v-main>
  </v-app>
</template>
