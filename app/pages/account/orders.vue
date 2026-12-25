<template>
  <main class="min-h-screen bg-stone-50 text-stone-900">
    <div class="bg-stone-950 px-4 py-2 text-center text-[10px] font-semibold tracking-[0.15em] text-white">YOUR SHOPORA ACCOUNT <span class="mx-2 text-rose-300">·</span> YOUR PURCHASES, IN ONE PLACE</div>
    <header class="sticky top-0 z-30 border-b border-stone-200/80 bg-white/95 backdrop-blur">
      <div class="mx-auto flex max-w-7xl items-center justify-between gap-4 px-5 py-4 lg:px-8">
        <NuxtLink to="/" class="text-[1.7rem] font-black tracking-[-0.07em] text-rose-700">shopora<span class="text-stone-900">.</span></NuxtLink>
        <nav class="flex items-center gap-1 rounded-full bg-stone-100 p-1 text-xs font-semibold sm:gap-2 sm:text-sm" aria-label="Account navigation">
          <NuxtLink to="/account" class="rounded-full px-3 py-2 text-stone-600 transition hover:bg-white hover:text-rose-700 sm:px-4">Profile</NuxtLink>
          <NuxtLink to="/account/orders" class="rounded-full bg-white px-3 py-2 text-rose-700 shadow-sm sm:px-4">Orders</NuxtLink>
          <NuxtLink to="/" class="hidden rounded-full px-4 py-2 text-stone-600 transition hover:bg-white hover:text-rose-700 sm:block">Shop</NuxtLink>
        </nav>
      </div>
    </header>
    <div class="mx-auto max-w-7xl px-5 py-8 sm:py-12 lg:px-8">
      <div class="flex flex-wrap items-end justify-between gap-4"><div><p class="text-[11px] font-bold uppercase tracking-[0.22em] text-rose-700">Your account</p>
      <h1 class="mt-2 text-3xl font-black tracking-[-0.05em] sm:text-4xl">My orders</h1>
      <p class="mt-2 text-sm text-stone-600 sm:text-base">A clear view of what you’ve ordered and where it stands.</p></div>
      <span v-if="!loading && !errorMessage" class="rounded-full border border-stone-200 bg-white px-4 py-2 text-xs font-bold text-stone-600">{{ orders.length }} {{ orders.length === 1 ? 'order' : 'orders' }}</span></div>
      <div v-if="loading" class="mt-8 animate-pulse rounded-3xl border border-stone-200 bg-white p-8 text-stone-500">Loading your orders…</div>
      <div v-else-if="errorMessage" class="mt-8 rounded-3xl border border-rose-200 bg-rose-50 p-6 text-rose-900 shadow-sm"><p class="font-semibold">{{ errorMessage }}</p><NuxtLink to="/" class="mt-4 inline-flex rounded-full bg-rose-700 px-5 py-2.5 text-sm font-bold text-white">Return to Shopora</NuxtLink></div>
      <section v-else-if="orders.length" class="mt-8 grid gap-4 lg:grid-cols-2">
        <article v-for="order in orders" :key="order.id" class="rounded-3xl border border-stone-200 bg-white p-5 shadow-sm transition hover:-translate-y-0.5 hover:shadow-lg sm:p-6">
          <div class="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p class="text-xs font-bold uppercase tracking-wider text-stone-400">Order reference</p>
              <p class="mt-1 font-bold">{{ order.orderNumber }}</p><p class="mt-1 text-sm text-stone-500">{{ formatDate(order.createdAt) }}</p>
            </div>
            <span class="rounded-full bg-rose-50 px-3 py-1.5 text-xs font-bold capitalize text-rose-800">{{ readable(order.orderStatus) }}</span>
          </div>
          <div class="mt-5 flex flex-wrap items-end justify-between gap-3 border-t border-stone-100 pt-4 text-sm">
            <div><p class="font-semibold">{{ order.itemCount }} item{{ order.itemCount === 1 ? '' : 's' }}</p><p class="mt-1 text-xs capitalize text-stone-500">Payment {{ readable(order.paymentStatus) }}</p></div>
            <p class="text-lg font-black">{{ formatMoney(order.totalAmount, order.currency) }}</p>
          </div>
        </article>
      </section>
      <section v-else class="mt-8 overflow-hidden rounded-3xl border border-stone-200 bg-white px-6 py-12 text-center shadow-sm sm:py-16">
        <span class="mx-auto flex h-20 w-20 items-center justify-center rounded-[1.7rem] bg-rose-50 text-4xl text-rose-700" aria-hidden="true">⌑</span>
        <p class="mt-6 text-xs font-bold uppercase tracking-[0.18em] text-rose-700">A fresh start</p><h2 class="mt-2 text-2xl font-black tracking-tight">No orders yet</h2>
        <p class="mx-auto mt-2 max-w-md text-sm leading-6 text-stone-500">Your future favorites will show up here. Explore the collections and find something that feels like you.</p>
        <NuxtLink to="/" class="mt-6 inline-flex items-center rounded-full bg-rose-700 px-6 py-3 text-sm font-bold text-white shadow-md shadow-rose-900/10 transition hover:-translate-y-0.5 hover:bg-rose-800">Explore Shopora <span class="ml-2">↗</span></NuxtLink>
      </section>
    </div>
  </main>
</template>

<script setup lang="ts">
type OrderSummary = {
  id: string
  orderNumber: string
  orderStatus: string
  paymentStatus: string
  totalAmount: number
  currency: string
  createdAt: string
  itemCount: number
}

const apiBase = useRuntimeConfig().public.apiBase
const accessToken = useState<string | null>('shopora-access-token', () => null)
const orders = ref<OrderSummary[]>([])
const loading = ref(true)
const errorMessage = ref('')

onMounted(loadOrders)

async function loadOrders() {
  if (!accessToken.value && import.meta.client) {
    accessToken.value = localStorage.getItem('shopora-access-token')
  }
  if (!accessToken.value) {
    errorMessage.value = 'Sign in to view your orders.'
    loading.value = false
    return
  }
  try {
    orders.value = await $fetch<OrderSummary[]>(apiBase + '/account/orders', {
      headers: { Authorization: 'Bearer ' + accessToken.value },
    })
  } catch {
    errorMessage.value = 'We could not load your orders. Please sign in again.'
  } finally {
    loading.value = false
  }
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' }).format(new Date(value))
}

function formatMoney(value: number, currency: string) {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(value)
}

function readable(value: string) {
  return value.toLowerCase().replaceAll('_', ' ')
}
</script>
