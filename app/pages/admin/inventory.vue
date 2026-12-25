<template>
  <main class="min-h-screen bg-stone-50 text-stone-900">
    <div class="bg-stone-950 px-4 py-2 text-center text-[10px] font-semibold tracking-[0.15em] text-white">SHOPORA ADMIN <span class="mx-2 text-rose-300">·</span> PRODUCT OPERATIONS</div>
    <header class="sticky top-0 z-30 border-b border-stone-200/80 bg-white/95 backdrop-blur">
      <div class="mx-auto flex max-w-7xl items-center justify-between gap-4 px-5 py-4 lg:px-8">
        <NuxtLink to="/" class="text-[1.7rem] font-black tracking-[-0.07em] text-rose-700">shopora<span class="text-stone-900">.</span></NuxtLink>
        <nav class="flex items-center gap-1 rounded-full bg-stone-100 p-1 text-xs font-semibold sm:text-sm" aria-label="Admin navigation">
          <NuxtLink to="/account" class="rounded-full px-3 py-2 text-stone-600 transition hover:bg-white hover:text-rose-700 sm:px-4">Account</NuxtLink>
          <span class="rounded-full bg-white px-3 py-2 text-rose-700 shadow-sm sm:px-4">Inventory</span>
          <NuxtLink to="/" class="hidden rounded-full px-4 py-2 text-stone-600 transition hover:bg-white hover:text-rose-700 sm:block">Storefront</NuxtLink>
        </nav>
      </div>
    </header>

    <div class="mx-auto max-w-7xl px-5 py-8 sm:py-12 lg:px-8">
      <div class="flex flex-wrap items-end justify-between gap-4">
        <div><p class="text-[11px] font-bold uppercase tracking-[0.22em] text-rose-700">Product operations</p><h1 class="mt-2 text-3xl font-black tracking-[-0.05em] sm:text-4xl">Inventory</h1><p class="mt-2 max-w-xl text-sm leading-6 text-stone-600">Adjust available units for each product variant. Every change is recorded with its time and admin note.</p></div>
        <button type="button" :disabled="loading" class="rounded-full border border-stone-300 bg-white px-5 py-2.5 text-sm font-bold transition hover:border-rose-300 hover:text-rose-700 disabled:opacity-50" @click="loadInventory">↻ <span class="ml-1">Refresh</span></button>
      </div>

      <div v-if="loading" class="mt-8 animate-pulse rounded-3xl border border-stone-200 bg-white p-8 text-stone-500">Loading inventory…</div>
      <section v-else-if="errorMessage" class="mt-8 rounded-3xl border border-rose-200 bg-rose-50 p-6 text-rose-950 sm:p-8">
        <p class="text-xs font-bold uppercase tracking-[0.16em] text-rose-700">Inventory unavailable</p><h2 class="mt-2 text-xl font-black">{{ errorMessage }}</h2>
        <p class="mt-2 text-sm leading-6 text-rose-900/80">Sign in with a Product Manager or Super Admin account to manage stock.</p>
        <NuxtLink to="/account" class="mt-5 inline-flex rounded-full bg-rose-700 px-5 py-3 text-sm font-bold text-white transition hover:bg-rose-800">Go to account</NuxtLink>
      </section>
      <section v-else-if="!items.length" class="mt-8 rounded-3xl border border-stone-200 bg-white px-6 py-12 text-center shadow-sm sm:py-16">
        <span class="mx-auto flex h-16 w-16 items-center justify-center rounded-3xl bg-rose-50 text-3xl text-rose-700">▦</span><p class="mt-5 text-xs font-bold uppercase tracking-[0.18em] text-rose-700">No variants found</p><h2 class="mt-2 text-2xl font-black">There’s no stock to manage yet</h2>
        <p class="mx-auto mt-2 max-w-lg text-sm leading-6 text-stone-500">Create products and their size or color variants first. Once variants exist, they’ll appear here so you can add and remove stock.</p>
        <NuxtLink to="/" class="mt-6 inline-flex rounded-full border border-stone-300 px-5 py-3 text-sm font-bold text-stone-700 transition hover:border-rose-300 hover:text-rose-700">Return to storefront</NuxtLink>
      </section>
      <div v-else class="mt-8 grid items-start gap-5 xl:grid-cols-[minmax(0,1.25fr)_minmax(320px,0.75fr)]">
        <section class="overflow-hidden rounded-3xl border border-stone-200 bg-white shadow-sm">
          <div class="flex flex-wrap items-center justify-between gap-3 border-b border-stone-100 px-5 py-4 sm:px-6">
            <div><h2 class="font-black">Product variants</h2><p class="mt-1 text-xs text-stone-500">{{ filteredItems.length }} shown · {{ totalAvailable }} available units</p></div>
            <label class="relative w-full sm:w-64"><span class="sr-only">Filter variants</span><span class="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-stone-400">⌕</span><input v-model="filter" type="search" placeholder="Search product or SKU" class="w-full rounded-full border border-stone-200 bg-stone-50 py-2.5 pl-9 pr-4 text-sm outline-none transition focus:border-rose-400 focus:bg-white focus:ring-4 focus:ring-rose-100"></label>
          </div>
          <div class="divide-y divide-stone-100">
            <button v-for="item in filteredItems" :key="item.variantId" type="button" class="flex w-full items-center gap-3 px-5 py-4 text-left transition hover:bg-rose-50/50 sm:gap-4 sm:px-6" :class="selected?.variantId === item.variantId ? 'bg-rose-50/70' : ''" @click="selectItem(item)">
              <span class="flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl bg-stone-100 text-xl text-stone-600">◈</span>
              <span class="min-w-0 flex-1"><span class="block truncate text-sm font-bold">{{ item.productName }}</span><span class="mt-1 block truncate text-xs text-stone-500">{{ variantLabel(item) }} · SKU {{ item.sku }}</span></span>
              <span class="shrink-0 text-right"><span class="block text-lg font-black" :class="item.availableQuantity === 0 ? 'text-rose-700' : 'text-stone-900'">{{ item.availableQuantity }}</span><span class="text-[10px] font-semibold uppercase tracking-wide text-stone-400">available</span></span>
            </button>
          </div>
          <p v-if="!filteredItems.length" class="px-6 py-10 text-center text-sm text-stone-500">No variants match “{{ filter }}”.</p>
        </section>

        <div class="space-y-5 xl:sticky xl:top-28">
          <section v-if="selected" class="rounded-3xl border border-stone-200 bg-white p-5 shadow-sm sm:p-6">
            <p class="text-xs font-bold uppercase tracking-[0.16em] text-rose-700">Stock adjustment</p><h2 class="mt-2 text-xl font-black">{{ selected.productName }}</h2><p class="mt-1 text-sm text-stone-500">{{ variantLabel(selected) }} · {{ selected.sku }}</p>
            <div class="mt-5 grid grid-cols-2 gap-3"><div class="rounded-2xl bg-stone-50 p-4"><p class="text-[10px] font-bold uppercase tracking-wider text-stone-400">Available</p><p class="mt-1 text-2xl font-black">{{ selected.availableQuantity }}</p></div><div class="rounded-2xl bg-amber-50 p-4"><p class="text-[10px] font-bold uppercase tracking-wider text-amber-700/70">Reserved</p><p class="mt-1 text-2xl font-black text-amber-900">{{ selected.reservedQuantity }}</p></div></div>
            <form class="mt-5 space-y-4" @submit.prevent="submitAdjustment">
              <div><p class="mb-2 text-sm font-semibold">Change stock</p><div class="grid grid-cols-2 gap-2 rounded-2xl bg-stone-100 p-1"><button type="button" class="rounded-xl px-4 py-2.5 text-sm font-bold transition" :class="direction === 'add' ? 'bg-white text-emerald-800 shadow-sm' : 'text-stone-500'" @click="direction = 'add'">＋ Add units</button><button type="button" class="rounded-xl px-4 py-2.5 text-sm font-bold transition" :class="direction === 'remove' ? 'bg-white text-rose-800 shadow-sm' : 'text-stone-500'" @click="direction = 'remove'">− Remove</button></div></div>
              <label class="block text-sm font-semibold">Quantity<input v-model.number="quantity" required type="number" min="1" max="100000" inputmode="numeric" class="mt-1.5 w-full rounded-xl border border-stone-200 bg-stone-50 px-4 py-3 text-base font-bold outline-none transition focus:border-rose-500 focus:bg-white focus:ring-4 focus:ring-rose-100"></label>
              <label class="block text-sm font-semibold">Note <span class="font-normal text-stone-400">(optional)</span><textarea v-model.trim="note" maxlength="240" rows="2" placeholder="e.g. New shipment received" class="mt-1.5 w-full resize-y rounded-xl border border-stone-200 bg-stone-50 px-4 py-3 text-sm font-normal outline-none transition focus:border-rose-500 focus:bg-white focus:ring-4 focus:ring-rose-100"></textarea></label>
              <p v-if="feedback" class="rounded-xl p-3 text-sm" :class="feedbackError ? 'bg-rose-50 text-rose-900' : 'bg-emerald-50 text-emerald-900'" role="status">{{ feedback }}</p>
              <button type="submit" :disabled="saving || !quantity || quantity < 1" class="w-full rounded-full px-5 py-3.5 text-sm font-bold text-white shadow-sm transition hover:-translate-y-0.5 disabled:cursor-wait disabled:opacity-60" :class="direction === 'add' ? 'bg-emerald-700 hover:bg-emerald-800' : 'bg-rose-700 hover:bg-rose-800'">{{ saving ? 'Saving…' : direction === 'add' ? `Add ${quantity || 0} units` : `Remove ${quantity || 0} units` }}</button>
            </form>
          </section>
          <section v-else class="rounded-3xl border border-dashed border-stone-300 bg-white p-7 text-center"><span class="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-stone-100 text-xl">↖</span><h2 class="mt-3 font-black">Select a variant</h2><p class="mt-1 text-sm leading-6 text-stone-500">Choose a product variant to add or remove available stock.</p></section>

          <section v-if="selected" class="rounded-3xl border border-stone-200 bg-white p-5 shadow-sm sm:p-6">
            <div class="flex items-center justify-between"><div><h2 class="font-black">Stock history</h2><p class="mt-1 text-xs text-stone-500">Recent changes for this variant</p></div><span class="rounded-full bg-stone-100 px-2.5 py-1 text-[10px] font-bold text-stone-500">{{ history.length }} events</span></div>
            <div v-if="!history.length" class="mt-4 rounded-2xl bg-stone-50 p-4 text-sm text-stone-500">No stock changes recorded yet.</div>
            <ol v-else class="mt-4 max-h-64 space-y-3 overflow-y-auto pr-1">
              <li v-for="event in history" :key="event.id" class="flex gap-3 border-b border-stone-100 pb-3 last:border-0">
                <span class="mt-0.5 flex h-7 w-7 shrink-0 items-center justify-center rounded-full text-xs font-black" :class="event.quantityChange > 0 ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'">{{ event.quantityChange > 0 ? '+' : '−' }}</span>
                <div class="min-w-0 flex-1"><div class="flex justify-between gap-2"><span class="text-sm font-bold">{{ Math.abs(event.quantityChange) }} units {{ event.quantityChange > 0 ? 'added' : 'removed' }}</span><time class="shrink-0 text-[10px] text-stone-400">{{ formatDate(event.createdAt) }}</time></div><p v-if="event.note" class="mt-1 break-words text-xs text-stone-500">{{ event.note }}</p><p class="mt-1 text-[10px] text-stone-400">{{ event.actor || 'Admin' }} · {{ readableReason(event.action) }}</p></div>
              </li>
            </ol>
          </section>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup lang="ts">
type InventoryItem = { variantId: string; productId: string; productName: string; sku: string; size: string | null; color: string | null; style: string | null; productActive: boolean; variantActive: boolean; availableQuantity: number; reservedQuantity: number }
type InventoryMovement = { id: string; quantityChange: number; action: string; note: string | null; actor: string | null; createdAt: string }

const apiBase = useRuntimeConfig().public.apiBase
const accessToken = useState<string | null>('shopora-access-token', () => null)
const items = ref<InventoryItem[]>([])
const selected = ref<InventoryItem | null>(null)
const history = ref<InventoryMovement[]>([])
const loading = ref(true)
const saving = ref(false)
const errorMessage = ref('')
const feedback = ref('')
const feedbackError = ref(false)
const filter = ref('')
const direction = ref<'add' | 'remove'>('add')
const quantity = ref(1)
const note = ref('')
const filteredItems = computed(() => {
  const query = filter.value.trim().toLowerCase()
  return query ? items.value.filter(item => `${item.productName} ${item.sku} ${item.size ?? ''} ${item.color ?? ''}`.toLowerCase().includes(query)) : items.value
})
const totalAvailable = computed(() => items.value.reduce((total, item) => total + item.availableQuantity, 0))

onMounted(loadInventory)

async function request<T>(path: string, options: Record<string, unknown> = {}) {
  if (!accessToken.value && import.meta.client) accessToken.value = localStorage.getItem('shopora-access-token')
  if (!accessToken.value) throw new Error('Sign in with a Product Manager or Super Admin account to manage inventory.')
  return await $fetch<T>(apiBase + path, { ...options, headers: { Authorization: `Bearer ${accessToken.value}`, ...(options.headers as Record<string, string> | undefined) } })
}

async function loadInventory() {
  loading.value = true
  errorMessage.value = ''
  try {
    items.value = await request<InventoryItem[]>('/admin/inventory')
    if (selected.value) {
      selected.value = items.value.find(item => item.variantId === selected.value?.variantId) ?? null
      if (selected.value) await loadHistory()
    }
  } catch (error: unknown) {
    errorMessage.value = apiMessage(error, 'We could not load inventory. Please check your connection and try again.')
  } finally {
    loading.value = false
  }
}

async function selectItem(item: InventoryItem) {
  selected.value = item
  history.value = []
  feedback.value = ''
  await loadHistory()
}

async function loadHistory() {
  if (!selected.value) return
  try {
    history.value = await request<InventoryMovement[]>(`/admin/inventory/${selected.value.variantId}/history`)
  } catch {
    history.value = []
  }
}

async function submitAdjustment() {
  if (!selected.value || quantity.value < 1) return
  saving.value = true
  feedback.value = ''
  feedbackError.value = false
  try {
    const change = direction.value === 'add' ? quantity.value : -quantity.value
    const updated = await request<InventoryItem>(`/admin/inventory/${selected.value.variantId}/adjustments`, { method: 'POST', body: { quantityChange: change, note: note.value || null } })
    items.value = items.value.map(item => item.variantId === updated.variantId ? updated : item)
    selected.value = updated
    feedback.value = `${Math.abs(change)} units ${change > 0 ? 'added to' : 'removed from'} available stock.`
    note.value = ''
    await loadHistory()
  } catch (error: unknown) {
    feedbackError.value = true
    feedback.value = apiMessage(error, 'We could not save this stock change. Please try again.')
  } finally {
    saving.value = false
  }
}

function variantLabel(item: InventoryItem) {
  return [item.size, item.color, item.style].filter(Boolean).join(' / ') || 'Standard variant'
}
function formatDate(value: string) {
  return new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value))
}
function readableReason(value: string) {
  return value.toLowerCase().replaceAll('_', ' ')
}
function apiMessage(error: unknown, fallback: string) {
  if (error && typeof error === 'object' && 'data' in error) {
    const data = (error as { data?: { message?: string; detail?: string } }).data
    if (data?.message || data?.detail) return data.message ?? data.detail ?? fallback
  }
  return error instanceof Error ? error.message : fallback
}
</script>
