<template>
  <main class="min-h-screen bg-stone-50 text-stone-900">
    <div class="bg-stone-950 px-4 py-2 text-center text-[10px] font-semibold tracking-[0.15em] text-white">YOUR SHOPORA ACCOUNT <span class="mx-2 text-rose-300">·</span> STYLE, MADE PERSONAL</div>
    <header class="sticky top-0 z-30 border-b border-stone-200/80 bg-white/95 backdrop-blur">
      <div class="mx-auto flex max-w-7xl items-center justify-between gap-4 px-5 py-4 lg:px-8">
        <NuxtLink to="/" class="text-[1.7rem] font-black tracking-[-0.07em] text-rose-700">shopora<span class="text-stone-900">.</span></NuxtLink>
        <nav class="flex items-center gap-1 rounded-full bg-stone-100 p-1 text-xs font-semibold sm:gap-2 sm:text-sm" aria-label="Account navigation">
          <NuxtLink to="/account" class="rounded-full bg-white px-3 py-2 text-rose-700 shadow-sm sm:px-4">Profile</NuxtLink>
          <NuxtLink to="/account/orders" class="rounded-full px-3 py-2 text-stone-600 transition hover:bg-white hover:text-rose-700 sm:px-4">Orders</NuxtLink>
          <NuxtLink to="/" class="hidden rounded-full px-4 py-2 text-stone-600 transition hover:bg-white hover:text-rose-700 sm:block">Shop</NuxtLink>
        </nav>
      </div>
    </header>
    <div class="mx-auto max-w-7xl px-5 py-8 sm:py-12 lg:px-8">
      <div class="flex flex-wrap items-end justify-between gap-4">
        <div><p class="text-[11px] font-bold uppercase tracking-[0.22em] text-rose-700">Your account</p>
          <h1 class="mt-2 text-3xl font-black tracking-[-0.05em] sm:text-4xl">Profile details</h1>
          <p class="mt-2 text-sm text-stone-600 sm:text-base">Manage the customer details connected to your Shopora account.</p>
        </div>
        <NuxtLink to="/" class="hidden rounded-full border border-stone-300 bg-white px-5 py-2.5 text-sm font-bold transition hover:border-rose-300 hover:text-rose-700 sm:inline-flex">Continue shopping <span class="ml-2">↗</span></NuxtLink>
      </div>

      <section v-if="profile" class="account-banner mt-7 flex items-center gap-4 overflow-hidden rounded-3xl p-5 text-white shadow-lg shadow-rose-900/5 sm:gap-5 sm:p-7">
        <div class="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl bg-white/20 text-2xl font-black ring-1 ring-white/30 sm:h-16 sm:w-16">{{ profile.displayName.charAt(0).toUpperCase() }}</div>
        <div class="min-w-0"><p class="text-xs font-semibold uppercase tracking-[0.16em] text-white/70">Welcome back</p><h2 class="mt-1 truncate text-xl font-black sm:text-2xl">{{ profile.displayName }}</h2><p class="mt-1 truncate text-sm text-white/80">{{ profile.email }}</p></div>
        <span class="ml-auto hidden rounded-full bg-white/15 px-4 py-2 text-xs font-bold sm:inline-flex">{{ profile.emailVerified ? 'Verified account' : 'Verification pending' }}</span>
      </section>

      <div v-if="loading" class="mt-8 animate-pulse rounded-3xl border border-stone-200 bg-white p-8 text-stone-500">Loading your profile…</div>
      <div v-else-if="!accessToken" class="mt-8 rounded-3xl border border-stone-200 bg-white p-8 shadow-sm sm:p-10">
        <h2 class="text-xl font-bold">Please sign in</h2>
        <p class="mt-2 text-stone-600">Sign in to see your profile and orders.</p>
        <NuxtLink to="/" class="mt-5 inline-flex rounded-full bg-rose-700 px-5 py-2.5 text-sm font-bold text-white">Go to Shopora</NuxtLink>
      </div>
      <div v-else-if="errorMessage" class="mt-8 rounded-3xl border border-rose-200 bg-rose-50 p-6 text-rose-900 shadow-sm">
        <p>{{ errorMessage }}</p>
        <NuxtLink to="/" class="mt-4 inline-block font-bold underline">Return home</NuxtLink>
      </div>
      <div v-else-if="profile" class="mt-6 grid gap-5 lg:grid-cols-[1.45fr_0.75fr]">
        <section class="rounded-3xl border border-stone-200 bg-white p-6 shadow-sm sm:p-8">
          <div class="flex items-start justify-between gap-4"><div><p class="text-xs font-bold uppercase tracking-[0.16em] text-stone-400">Account settings</p><h2 class="mt-1 text-xl font-black">Personal information</h2></div><span class="rounded-xl bg-rose-50 px-3 py-2 text-xl text-rose-700">✦</span></div>
          <form class="mt-6 space-y-5" @submit.prevent="saveProfile">
            <label class="block text-sm font-semibold">
              Full name
              <input v-model.trim="displayName" required maxlength="160" class="mt-1.5 w-full rounded-xl border border-stone-200 bg-stone-50 px-4 py-3 font-normal outline-none transition focus:border-rose-500 focus:bg-white focus:ring-4 focus:ring-rose-100">
            </label>
            <div>
              <p class="text-sm font-semibold">Email address</p>
              <p class="mt-1.5 rounded-xl border border-stone-100 bg-stone-50 px-4 py-3 text-stone-700">{{ profile.email }}</p>
              <p class="mt-1.5 text-xs" :class="profile.emailVerified ? 'text-emerald-700' : 'text-amber-700'">
                {{ profile.emailVerified ? 'Email verified' : 'Email verification pending' }}
              </p>
            </div>
            <div>
              <p class="text-sm font-semibold">Shopora member since</p>
              <p class="mt-1.5 rounded-xl border border-stone-100 bg-stone-50 px-4 py-3 text-stone-700">{{ formatDate(profile.createdAt) }}</p>
            </div>
            <button type="submit" :disabled="saving" class="rounded-full bg-rose-700 px-6 py-3 text-sm font-bold text-white shadow-md shadow-rose-900/10 transition hover:-translate-y-0.5 hover:bg-rose-800 disabled:opacity-60">
              {{ saving ? 'Saving…' : 'Save profile' }}
            </button>
          </form>
          <p v-if="notice" role="status" class="mt-4 rounded-2xl border border-emerald-100 bg-emerald-50 p-4 text-sm text-emerald-900">{{ notice }}</p>
        </section>
        <aside class="shopping-card self-start overflow-hidden rounded-3xl border border-stone-200 bg-white shadow-sm">
          <div class="p-5 sm:p-6">
            <div class="flex items-center gap-3">
              <span class="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-rose-50 text-rose-700">
                <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" aria-hidden="true"><path d="M5.5 8.5h13l1 12h-15l1-12Z" stroke-linejoin="round"/><path d="M9 9V6a3 3 0 0 1 6 0v3" stroke-linecap="round"/></svg>
              </span>
              <div><p class="text-[10px] font-bold uppercase tracking-[0.16em] text-rose-700">Your Shopora</p><h2 class="mt-0.5 text-xl font-black tracking-tight">Orders & inventory</h2></div>
            </div>
            <p class="mt-4 text-sm leading-6 text-stone-600">Review your orders or manage store stock from one place.</p>
            <div class="mt-5 space-y-2.5">
              <NuxtLink to="/account/orders" class="shopping-action shopping-action-primary">
                <span class="flex min-w-0 items-center gap-3"><span class="shopping-action-icon">▤</span><span><span class="block">View my orders</span><span class="mt-0.5 block text-[11px] font-medium text-rose-100">Purchases and updates</span></span></span><span class="shopping-action-arrow">→</span>
              </NuxtLink>
              <NuxtLink v-if="canManageInventory" :to="inventoryPath" class="shopping-action shopping-action-secondary">
                <span class="flex min-w-0 items-center gap-3"><span class="shopping-action-icon shopping-action-icon-rose">▦</span><span><span class="block">Manage inventory</span><span class="mt-0.5 block text-[11px] font-medium text-stone-500">Update available stock</span></span></span><span class="shopping-action-arrow shopping-action-arrow-rose">↗</span>
              </NuxtLink>
            </div>
          </div>
          <div class="border-t border-stone-100 bg-stone-50/70 px-5 py-3 sm:px-6">
            <button type="button" class="sign-out-action group" @click="signOut">
              <span class="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-white text-stone-500 ring-1 ring-stone-200 transition group-hover:bg-rose-50 group-hover:text-rose-700 group-hover:ring-rose-200">
                <svg class="h-[18px] w-[18px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" aria-hidden="true"><path d="M10 5H5.8A1.8 1.8 0 0 0 4 6.8v10.4A1.8 1.8 0 0 0 5.8 19H10" stroke-linecap="round"/><path d="M14 8l4 4-4 4M8 12h10" stroke-linecap="round" stroke-linejoin="round"/></svg>
              </span>
              <span class="flex-1 text-left"><span class="block text-sm font-bold">Sign out</span><span class="mt-0.5 block text-xs font-normal text-stone-500">Sign out of this device</span></span>
              <span class="text-stone-400 transition group-hover:translate-x-0.5 group-hover:text-rose-700">→</span>
            </button>
          </div>
        </aside>
      </div>
    </div>
  </main>
</template>

<script setup lang="ts">
type CustomerProfile = {
  id: string
  displayName: string
  email: string
  emailVerified: boolean
  createdAt: string
  roles: string[]
}

const apiBase = useRuntimeConfig().public.apiBase
const inventoryPath = '/admin/inventory'
const accessToken = useState<string | null>('shopora-access-token', () => null)
const signedInUser = useState<{ displayName: string; email: string } | null>('shopora-user', () => null)
const profile = ref<CustomerProfile | null>(null)
const displayName = ref('')
const loading = ref(true)
const saving = ref(false)
const notice = ref('')
const errorMessage = ref('')
const canManageInventory = computed(() => profile.value?.roles.some(role => role === 'SUPER_ADMIN' || role === 'PRODUCT_MANAGER') ?? false)

onMounted(loadProfile)

async function loadProfile() {
  if (!accessToken.value && import.meta.client) {
    accessToken.value = localStorage.getItem('shopora-access-token')
  }
  if (!signedInUser.value && import.meta.client) {
    const storedUser = localStorage.getItem('shopora-user')
    if (storedUser) {
      try { signedInUser.value = JSON.parse(storedUser) as { displayName: string; email: string } } catch {
        localStorage.removeItem('shopora-user')
      }
    }
  }
  if (!accessToken.value) {
    loading.value = false
    return
  }
  try {
    profile.value = await $fetch<CustomerProfile>(apiBase + '/account/profile', {
      headers: { Authorization: 'Bearer ' + accessToken.value },
    })
    displayName.value = profile.value.displayName
  } catch {
    errorMessage.value = 'We could not load your profile. Please sign in again.'
    accessToken.value = null
    signedInUser.value = null
    localStorage.removeItem('shopora-access-token')
    localStorage.removeItem('shopora-user')
  } finally {
    loading.value = false
  }
}

async function saveProfile() {
  if (!accessToken.value) return
  saving.value = true
  notice.value = ''
  try {
    profile.value = await $fetch<CustomerProfile>(apiBase + '/account/profile', {
      method: 'PATCH',
      headers: { Authorization: 'Bearer ' + accessToken.value },
      body: { displayName: displayName.value },
    })
    signedInUser.value = { displayName: profile.value.displayName, email: profile.value.email }
    notice.value = 'Your profile was updated.'
  } catch {
    notice.value = 'We could not save your profile. Please try again.'
  } finally {
    saving.value = false
  }
}

async function signOut() {
  accessToken.value = null
  signedInUser.value = null
  localStorage.removeItem('shopora-access-token')
  localStorage.removeItem('shopora-user')
  await navigateTo('/')
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat('en-IN', { dateStyle: 'long' }).format(new Date(value))
}
</script>
