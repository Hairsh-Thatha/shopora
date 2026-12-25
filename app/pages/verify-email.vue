<template>
  <main class="verify-wash flex min-h-screen items-center justify-center px-5 py-12 text-stone-900">
    <section class="relative w-full max-w-lg overflow-hidden rounded-[2rem] border border-white/70 bg-white/90 p-7 text-center shadow-2xl shadow-stone-900/10 backdrop-blur sm:p-10">
      <div class="absolute inset-x-0 top-0 h-1.5 bg-gradient-to-r from-rose-700 via-rose-400 to-amber-300"></div>
      <NuxtLink to="/" class="text-[1.7rem] font-black tracking-[-0.07em] text-rose-700">shopora<span class="text-stone-900">.</span></NuxtLink>
      <div class="mx-auto mt-8 flex h-16 w-16 items-center justify-center rounded-3xl" :class="title === 'Email verified' ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'">
        <span v-if="title === 'Checking your link…'" class="h-7 w-7 animate-spin rounded-full border-2 border-rose-200 border-t-rose-700"></span>
        <span v-else class="text-3xl" aria-hidden="true">{{ title === 'Email verified' ? '✓' : '✉' }}</span>
      </div>
      <p class="mt-6 text-[11px] font-bold uppercase tracking-[0.2em] text-rose-700">Email verification</p>
      <h1 class="mt-2 text-3xl font-black tracking-[-0.04em]">{{ title }}</h1>
      <p class="mx-auto mt-3 max-w-sm text-sm leading-7 text-stone-600">{{ message }}</p>
      <NuxtLink to="/" class="mt-7 inline-flex items-center rounded-full bg-rose-700 px-6 py-3 text-sm font-bold text-white shadow-md shadow-rose-900/10 transition hover:-translate-y-0.5 hover:bg-rose-800">Return to Shopora <span class="ml-2">↗</span></NuxtLink>
      <p class="mt-6 text-xs text-stone-400">Thanks for joining Shopora.</p>
    </section>
  </main>
</template>

<script setup lang="ts">
const route = useRoute()
const title = ref('Checking your link…')
const message = ref('Please wait while we verify your email address.')
const apiBase = useRuntimeConfig().public.apiBase

onMounted(async () => {
  const token = typeof route.query.token === 'string' ? route.query.token : ''
  if (!token) {
    title.value = 'Link is missing'
    message.value = 'Open the full verification link from your Shopora email.'
    return
  }

  try {
    const result = await $fetch<{ message: string }>(apiBase + '/auth/verify-email', {
      query: { token },
    })
    title.value = 'Email verified'
    message.value = result.message
  } catch (error: unknown) {
    title.value = 'Could not verify email'
    message.value = error && typeof error === 'object' && 'data' in error
      ? (error as { data?: { detail?: string; message?: string } }).data?.detail
        ?? (error as { data?: { message?: string } }).data?.message
        ?? 'This verification link may be expired or already used.'
      : 'This verification link may be expired or already used.'
  }
})
</script>
