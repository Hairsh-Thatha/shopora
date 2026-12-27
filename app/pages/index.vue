<template>
  <main class="storefront-page min-h-screen bg-stone-50 text-stone-900" @keyup.esc.window="closePanels">
    <div class="announcement-bar px-4 py-2.5 text-white">
      <div class="mx-auto flex max-w-7xl items-center justify-center gap-2.5 text-[10px] font-semibold tracking-[0.12em] sm:text-[11px]">
        <span class="announcement-mark flex h-5 w-5 items-center justify-center rounded-full text-[10px] text-white" aria-hidden="true">✦</span>
        <span class="hidden sm:inline">STYLE FOR EVERY CHAPTER</span><span class="sm:hidden">EVERYDAY STYLE, ALL IN ONE PLACE</span>
        <span class="text-rose-200">·</span>
        <button type="button" class="announcement-link font-bold tracking-[0.08em]" @click="showNewArrivals">Explore the new season <span aria-hidden="true">↗</span></button>
      </div>
    </div>
    <header class="site-header sticky top-0 z-30 border-b border-stone-200/80 bg-white/95 backdrop-blur">
      <div class="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3.5 sm:px-5 lg:px-8">
        <NuxtLink to="/" aria-label="Shopora home" class="brand-wordmark shrink-0 text-[1.65rem] font-black tracking-[-0.075em] text-rose-700 sm:text-[1.8rem]">shopora<span class="text-stone-900">.</span></NuxtLink>
        <nav class="hidden items-center gap-6 text-[13px] font-semibold text-stone-600 lg:flex" aria-label="Main navigation">
          <button type="button" class="nav-link" :class="showArrivals ? 'nav-link-active' : ''" @click="showNewArrivals">New arrivals</button>
          <button type="button" class="nav-link" :class="selectedCategory === 'Women' ? 'nav-link-active' : ''" @click="showCollection('Women')">Women</button>
          <button type="button" class="nav-link" :class="selectedCategory === 'Men' ? 'nav-link-active' : ''" @click="showCollection('Men')">Men</button>
          <button type="button" class="nav-link" :class="selectedCategory === 'Kids' ? 'nav-link-active' : ''" @click="showCollection('Kids')">Kids</button>
          <button type="button" class="nav-link" :class="selectedCategory === 'Footwear' ? 'nav-link-active' : ''" @click="showCollection('Footwear')">Footwear</button>
        </nav>
        <div class="flex shrink-0 items-center gap-1 text-xs font-semibold sm:gap-2 sm:text-sm">
          <button type="button" aria-label="Search products" class="header-action header-action-pill" @click="openSearch">
            <svg class="h-[17px] w-[17px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><circle cx="10.8" cy="10.8" r="6.8"/><path d="m16 16 4.2 4.2" stroke-linecap="round"/></svg>
            <span class="hidden sm:inline">Search</span>
          </button>
          <button type="button" aria-label="Account information" class="header-action header-action-pill" @click="openAccount">
            <span class="account-avatar" aria-hidden="true">{{ signedInUser ? signedInUser.displayName.charAt(0).toUpperCase() : '' }}
              <svg v-if="!signedInUser" class="h-[15px] w-[15px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><circle cx="12" cy="8" r="3.2"/><path d="M5.5 20c.7-3.3 2.9-5 6.5-5s5.8 1.7 6.5 5" stroke-linecap="round"/></svg>
            </span><span class="hidden sm:inline">Account</span>
          </button>
          <button type="button" aria-label="Open shopping bag" class="bag-action header-action-pill" @click="bagOpen = true">
            <svg class="h-[17px] w-[17px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" aria-hidden="true"><path d="M5.5 8.5h13l1 12h-15l1-12Z" stroke-linejoin="round"/><path d="M9 9V6a3 3 0 0 1 6 0v3" stroke-linecap="round"/></svg>
            <span class="hidden sm:inline">Bag</span><span v-if="cartCount > 0" class="bag-count">{{ cartCount }}</span>
          </button>
        </div>
      </div>
      <nav class="mobile-category-nav flex gap-1 overflow-x-auto border-t border-stone-100 px-4 py-2 lg:hidden" aria-label="Browse collections">
        <button type="button" class="mobile-nav-chip" :class="showArrivals ? 'mobile-nav-chip-active' : ''" @click="showNewArrivals">New in</button>
        <button v-for="category in categories" :key="category.name" type="button" class="mobile-nav-chip" :class="selectedCategory === category.name ? 'mobile-nav-chip-active' : ''" @click="showCollection(category.name)">{{ category.name }}</button>
      </nav>
    </header>
    <section class="hero-wash overflow-hidden">
    <div class="mx-auto grid max-w-7xl gap-10 px-5 py-12 md:grid-cols-[1.02fr_0.98fr] md:items-center md:py-[4.5rem] lg:px-8 lg:py-20">
      <div class="relative z-10">
        <p class="mb-5 flex items-center gap-3 text-[11px] font-bold uppercase tracking-[0.22em] text-rose-700"><span class="h-px w-8 bg-rose-700"></span>Everyday style, all in one place</p>
        <h1 class="hero-title max-w-xl font-black leading-[0.98] tracking-[-0.065em] sm:text-7xl">Find your<br><span class="text-rose-700">next favorite.</span></h1>
        <p class="mt-6 max-w-lg text-base leading-7 text-stone-600 sm:text-lg sm:leading-8">Fresh fits for every age, every day. Discover clothing, footwear, and the little details that make it yours.</p>
        <div class="mt-8 flex flex-wrap items-center gap-4">
          <a href="#categories" class="inline-flex items-center gap-3 rounded-full bg-rose-700 px-7 py-3.5 text-sm font-bold text-white shadow-lg shadow-rose-900/10 transition hover:-translate-y-0.5 hover:bg-rose-800">Explore collections <span aria-hidden="true">↗</span></a>
          <span class="text-xs font-medium text-stone-500">A little something for everyone</span>
        </div>
      </div>
      <div class="hero-art relative flex min-h-[20rem] items-center justify-center overflow-hidden rounded-[2rem] p-6 sm:min-h-[25rem] sm:p-10">
        <div class="absolute -right-12 -top-16 h-56 w-56 rounded-full border border-white/60"></div><div class="absolute -right-4 -top-8 h-40 w-40 rounded-full border border-white/60"></div>
        <div class="relative grid w-full max-w-md grid-cols-2 gap-3 sm:gap-4">
          <div class="hero-tile hero-tile-one flex aspect-[0.9] flex-col justify-between rounded-[1.5rem] p-4 text-white sm:p-5"><span class="text-4xl">✿</span><span class="text-xs font-bold uppercase tracking-[0.16em]">Soft layers<br>for slow days</span></div>
          <div class="hero-tile hero-tile-two mt-8 flex aspect-[0.9] flex-col justify-between rounded-[1.5rem] p-4 text-stone-900 sm:p-5"><span class="self-end text-4xl">◈</span><span class="text-xs font-bold uppercase tracking-[0.16em]">Everyday<br>essentials</span></div>
          <div class="hero-tile hero-tile-three -mt-8 flex aspect-[0.9] flex-col justify-between rounded-[1.5rem] p-4 text-stone-900 sm:p-5"><span class="text-4xl">☼</span><span class="text-xs font-bold uppercase tracking-[0.16em]">Made for<br>little moments</span></div>
          <div class="hero-tile hero-tile-four flex aspect-[0.9] flex-col justify-between rounded-[1.5rem] p-4 text-white sm:p-5"><span class="self-end text-4xl">✧</span><span class="text-xs font-bold uppercase tracking-[0.16em]">The new<br>season edit</span></div>
        </div>
      </div>
    </div>
    </section>
    <section id="categories" class="mx-auto max-w-7xl px-5 pb-16 pt-12 lg:px-8 lg:pb-20">
      <div class="flex items-end justify-between gap-4"><div><p class="text-[11px] font-bold uppercase tracking-[0.22em] text-rose-700">Shop your way</p>
      <h2 class="mt-2 text-3xl font-black tracking-[-0.045em] sm:text-4xl">Explore the collections</h2></div><span class="hidden pb-1 text-sm text-stone-500 sm:block">Find your fit, your way&nbsp; →</span></div>
      <div class="mt-7 grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6 lg:gap-4">
        <button v-for="category in categories" :key="category.name" type="button" :aria-pressed="selectedCategory === category.name" class="category-card group rounded-2xl border border-stone-200 bg-white p-4 text-left transition duration-200 hover:-translate-y-1 hover:border-rose-300 hover:shadow-xl hover:shadow-stone-900/5 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-rose-700 sm:p-5" @click="showCollection(category.name)">
          <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-stone-50 text-2xl transition group-hover:bg-rose-50" aria-hidden="true">{{ category.icon }}</span>
          <h3 class="mt-5 font-bold">{{ category.name }}</h3><p class="mt-1 text-xs leading-5 text-stone-500 sm:text-sm">{{ category.description }}</p>
          <span class="mt-4 block text-xs font-bold text-rose-700 opacity-0 transition group-hover:opacity-100">Explore →</span>
        </button>
      </div>
    </section>
    <section v-if="selectedCategory || showArrivals" id="catalog-results" class="mx-auto max-w-7xl px-5 pb-16" aria-live="polite">
      <div class="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p class="text-sm font-bold uppercase tracking-[0.18em] text-rose-700">{{ showArrivals ? 'Just added' : 'Collection preview' }}</p>
          <h2 class="mt-2 text-3xl font-black tracking-tight">{{ showArrivals ? 'New arrivals' : selectedCategory }}</h2>
          <p class="mt-2 text-stone-600">Preview products are sample data; live listings will connect to the catalog API in a later phase.</p>
        </div>
        <button type="button" class="rounded-full border border-stone-300 px-5 py-2 text-sm font-bold hover:bg-white" @click="closeCatalog">Close preview</button>
      </div>
      <div class="mt-7 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <article v-for="(product, index) in visibleProducts" :key="product.name" class="group overflow-hidden rounded-2xl border border-stone-200 bg-white transition hover:-translate-y-1 hover:shadow-xl hover:shadow-stone-900/5">
          <div class="relative flex h-56 items-center justify-center overflow-hidden" :class="productColors[index % productColors.length]">
            <span class="absolute -bottom-10 h-40 w-40 rounded-full bg-white/45 transition duration-500 group-hover:scale-125"></span>
            <span class="relative text-7xl drop-shadow-sm" aria-hidden="true">{{ product.icon }}</span>
            <img :src="product.image" :alt="product.name" loading="lazy" decoding="async" class="absolute inset-0 h-full w-full object-cover transition duration-500 group-hover:scale-105" @error="hideFailedImage">
            <span class="absolute left-4 top-4 rounded-full bg-white/80 px-3 py-1 text-[10px] font-bold uppercase tracking-wider text-stone-700">New season</span>
          </div>
          <div class="p-5 sm:p-6">
            <p class="text-xs font-bold uppercase tracking-widest text-rose-700">{{ product.category }} collection</p>
            <h3 class="mt-2 text-lg font-bold">{{ product.name }}</h3>
            <div class="mt-4 flex items-center justify-between gap-3">
              <p class="font-semibold">₹{{ product.price }}</p>
              <button type="button" class="rounded-full bg-stone-950 px-4 py-2.5 text-xs font-bold text-white transition hover:bg-rose-700" @click="openSizeSelector(product)">Choose size <span aria-hidden="true">→</span></button>
            </div>
          </div>
        </article>
      </div>
    </section>
    <div v-if="searchOpen" class="fixed inset-0 z-40 flex items-start justify-center bg-stone-950/50 p-3 pt-[max(1rem,env(safe-area-inset-top))] backdrop-blur-sm sm:p-6 sm:pt-24" @click.self="searchOpen = false">
      <section class="search-panel w-full max-w-2xl overflow-hidden rounded-[1.7rem] border border-white/70 bg-white shadow-2xl shadow-stone-950/25" role="dialog" aria-modal="true" aria-labelledby="search-title">
        <div class="border-b border-stone-100 px-5 pb-5 pt-5 sm:px-7 sm:pt-7">
          <div class="flex items-start justify-between gap-4">
            <div><p class="text-[10px] font-bold uppercase tracking-[0.2em] text-rose-700">Discover Shopora</p><h2 id="search-title" class="mt-1 text-2xl font-black tracking-[-0.04em]">Find your next favorite</h2><p class="mt-1 text-sm text-stone-500">Search products or jump into a collection.</p></div>
            <button type="button" aria-label="Close search" title="Close search" class="popup-close" @click="searchOpen = false"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m6 6 12 12M18 6 6 18" /></svg></button>
          </div>
          <label class="search-input-wrap mt-5 flex items-center gap-3 rounded-2xl border border-stone-200 bg-stone-50 px-4 transition focus-within:border-rose-400 focus-within:bg-white focus-within:ring-4 focus-within:ring-rose-100">
            <svg class="h-5 w-5 shrink-0 text-stone-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><circle cx="10.8" cy="10.8" r="6.8"/><path d="m16 16 4.2 4.2" stroke-linecap="round"/></svg>
            <span class="sr-only">Search products</span>
            <input v-model="searchQuery" autofocus type="search" placeholder="Try kurta, shirt, sneakers…" class="min-w-0 flex-1 bg-transparent py-4 text-sm outline-none placeholder:text-stone-400 sm:text-base">
            <button v-if="searchQuery" type="button" aria-label="Clear search" class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-stone-200 text-sm text-stone-600 transition hover:bg-rose-100 hover:text-rose-800" @click="searchQuery = ''">×</button>
          </label>
        </div>
        <div class="search-panel-body px-5 py-5 sm:px-7">
          <template v-if="!searchQuery.trim()">
            <div class="flex items-center justify-between"><p class="text-xs font-bold uppercase tracking-[0.15em] text-stone-400">Explore collections</p><span class="text-xs text-stone-400">{{ categories.length }} categories</span></div>
            <div class="mt-3 grid grid-cols-2 gap-2 sm:grid-cols-3">
              <button v-for="category in categories" :key="category.name" type="button" class="search-category" @click="openSearchCategory(category.name)"><span class="flex h-9 w-9 items-center justify-center rounded-xl bg-white text-xl">{{ category.icon }}</span><span class="min-w-0"><span class="block text-sm font-bold">{{ category.name }}</span><span class="block truncate text-[10px] text-stone-500">{{ category.description }}</span></span><span class="ml-auto text-stone-400">→</span></button>
            </div>
          </template>
          <template v-else>
            <div class="mb-2 flex items-center justify-between"><p class="text-xs font-bold uppercase tracking-[0.15em] text-stone-400">Matching products</p><span class="text-xs text-stone-400">{{ searchResults.length }} {{ searchResults.length === 1 ? 'result' : 'results' }}</span></div>
            <div v-if="searchResults.length" class="space-y-1">
              <button v-for="(product, index) in searchResults" :key="product.name" type="button" class="search-result" @click="openSearchResult(product)">
                <span class="search-result-art relative overflow-hidden" :class="productColors[index % productColors.length]"><span aria-hidden="true">{{ product.icon }}</span><img :src="product.image" :alt="''" loading="lazy" decoding="async" class="absolute inset-0 h-full w-full object-cover" @error="hideFailedImage"></span>
                <span class="min-w-0 flex-1"><span class="block truncate text-sm font-bold text-stone-900">{{ product.name }}</span><span class="mt-1 block text-xs text-stone-500">{{ product.category }} collection</span></span>
                <span class="shrink-0 text-right"><span class="block text-sm font-bold">₹{{ product.price }}</span><span class="text-[10px] font-semibold text-rose-700">View →</span></span>
              </button>
            </div>
            <div v-else class="search-empty py-8 text-center sm:py-10"><span class="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-stone-100 text-2xl text-stone-500">⌕</span><p class="mt-3 font-bold">No matches just yet</p><p class="mt-1 text-sm text-stone-500">Try another name or browse a collection.</p><button type="button" class="mt-4 text-sm font-bold text-rose-700 hover:underline" @click="searchQuery = ''">See all collections</button></div>
          </template>
        </div>
        <div class="flex items-center justify-between border-t border-stone-100 bg-stone-50/70 px-5 py-3 text-[10px] text-stone-400 sm:px-7"><span>Shopora · Style for every chapter</span><span class="hidden sm:inline">Press Esc to close</span></div>
      </section>
    </div>
    <div v-if="selectedProduct" class="fixed inset-0 z-40 flex items-end justify-center bg-stone-950/50 p-0 pb-[env(safe-area-inset-bottom)] backdrop-blur-sm sm:items-center sm:p-6" @click.self="closeSizeSelector">
      <section class="size-dialog w-full max-w-2xl overflow-hidden rounded-t-[1.7rem] rounded-b-none border border-white/70 bg-white shadow-2xl shadow-stone-950/25 sm:rounded-[1.7rem]" role="dialog" aria-modal="true" aria-labelledby="size-title">
        <div class="flex items-start justify-between gap-4 border-b border-stone-100 px-5 py-5 sm:px-7">
          <div><p class="text-[10px] font-bold uppercase tracking-[0.2em] text-rose-700">Choose your fit</p><h2 id="size-title" class="mt-1 text-xl font-black tracking-tight sm:text-2xl">{{ selectedProduct.name }}</h2><p class="mt-1 text-sm text-stone-500">{{ selectedProduct.category }} collection <span class="mx-1">·</span> ₹{{ selectedProduct.price }}</p></div>
          <button type="button" aria-label="Close size selector" title="Close" class="popup-close" @click="closeSizeSelector"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m6 6 12 12M18 6 6 18" /></svg></button>
        </div>
        <div class="size-dialog-body px-5 py-5 sm:px-7">
          <div class="flex items-center justify-between gap-3"><h3 class="text-sm font-bold">Select a size</h3><button type="button" class="text-xs font-bold text-rose-700 underline underline-offset-4" @click="sizeGuideOpen = !sizeGuideOpen">{{ sizeGuideOpen ? 'Hide size guide' : 'Size guide' }}</button></div>
          <div class="mt-3 grid grid-cols-3 gap-2 sm:grid-cols-4">
            <button v-for="size in availableSizes" :key="size.label" type="button" class="size-option" :class="chosenSize === size.label ? 'size-option-selected' : ''" :aria-pressed="chosenSize === size.label" @click="chosenSize = size.label">
              <span class="block text-sm font-black">{{ size.label }}</span><span v-if="selectedProduct.category === 'Footwear'" class="mt-1 block text-[10px] font-medium text-stone-500">UK {{ size.uk }} <span class="mx-0.5">·</span>{{ size.measure }}</span><span v-else-if="size.us || size.uk" class="mt-1 block text-[10px] font-medium text-stone-500">US {{ size.us }} <span class="mx-0.5">·</span> UK {{ size.uk }}</span><span v-else-if="size.measure" class="mt-1 block text-[10px] font-medium text-stone-500">{{ size.measure }}</span>
            </button>
          </div>
        </div>
        <div class="flex flex-col gap-3 border-t border-stone-100 bg-stone-50/70 px-5 py-4 sm:flex-row sm:items-center sm:justify-between sm:px-7">
          <p class="text-xs text-stone-500"><span v-if="chosenSize">Selected: <strong class="text-stone-800">{{ chosenSize }}</strong></span><span v-else>Select a size to continue.</span></p>
          <button type="button" :disabled="!chosenSize" class="rounded-full bg-rose-700 px-6 py-3 text-sm font-bold text-white shadow-sm transition hover:bg-rose-800 disabled:cursor-not-allowed disabled:opacity-40" @click="confirmAddToBag">Add to bag <span class="ml-1">→</span></button>
        </div>
        <section v-if="sizeGuideOpen" class="size-guide-overlay" aria-label="Size guide">
          <header class="flex items-center justify-between gap-3 border-b border-stone-100 px-5 py-4 sm:px-6"><div><p class="text-[10px] font-bold uppercase tracking-[0.16em] text-rose-700">Fit reference</p><h3 class="mt-0.5 text-lg font-black">Size guide</h3></div><button type="button" class="popup-close" aria-label="Close size guide" @click="sizeGuideOpen = false"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m6 6 12 12M18 6 6 18" /></svg></button></header>
          <div class="size-guide-body px-5 py-4 sm:px-6">
            <div class="flex flex-wrap items-center justify-between gap-2"><p class="text-xs leading-5 text-stone-500">A quick fit reference. Brand sizing may vary.</p><span class="rounded-full bg-rose-50 px-2.5 py-1 text-[10px] font-bold text-rose-800">Measurements in cm + inches</span></div>
            <div v-if="selectedProduct.category === 'Women'" class="size-guide-grid mt-4"><article v-for="row in womenChart" :key="row.size" class="size-guide-card"><header class="flex items-center justify-between gap-2"><span class="size-guide-label">{{ row.size }}</span><span class="size-guide-region">US {{ row.us }} <i>·</i> UK {{ row.uk }}</span></header><div class="mt-3 grid grid-cols-2 gap-2"><div class="size-measure"><span>Bust</span><strong>{{ measurementPart(row.bust, 0) }} cm</strong><small>{{ measurementPart(row.bust, 1) }} in</small></div><div class="size-measure"><span>Waist</span><strong>{{ measurementPart(row.waist, 0) }} cm</strong><small>{{ measurementPart(row.waist, 1) }} in</small></div></div></article></div>
            <div v-else-if="selectedProduct.category === 'Men'" class="size-guide-grid mt-4"><article v-for="row in menChart" :key="row.size" class="size-guide-card"><header class="flex items-center justify-between gap-2"><span class="size-guide-label">{{ row.size }}</span><span class="size-guide-region">US {{ row.us }} <i>·</i> UK {{ row.uk }}</span></header><div class="mt-3 size-measure"><span>Chest</span><strong>{{ measurementPart(row.chest, 0) }} cm</strong><small>{{ measurementPart(row.chest, 1) }} in</small></div></article></div>
            <div v-else-if="selectedProduct.category === 'Footwear'" class="size-guide-grid mt-4"><article v-for="row in shoeChart" :key="row.us" class="size-guide-card"><header class="flex items-center justify-between gap-2"><span class="size-guide-label">US {{ row.us }}</span><span class="size-guide-region">UK {{ row.uk }}</span></header><div class="mt-3 size-measure"><span>Foot length</span><strong>{{ row.cm }} cm</strong><small>{{ row.inches }} in</small></div></article></div>
            <div v-else-if="selectedProduct.category === 'Kids'" class="size-guide-grid mt-4"><article v-for="row in kidsChart" :key="row.age" class="size-guide-card"><header class="flex items-center justify-between gap-2"><span class="size-guide-label">{{ row.age }}</span><span class="size-guide-region">US / UK age</span></header><div class="mt-3 size-measure"><span>Height</span><strong>{{ row.cm }} cm</strong><small>{{ row.inches }} in</small></div></article></div>
            <div v-else-if="selectedProduct.category === 'Baby'" class="size-guide-grid mt-4"><article v-for="row in babyChart" :key="row.age" class="size-guide-card"><header><span class="size-guide-label">{{ row.age }}</span></header><div class="mt-3 size-measure"><span>Height</span><strong>{{ row.cm }} cm</strong><small>{{ row.inches }} in</small></div></article></div>
            <div v-else class="mt-4 rounded-2xl border border-stone-200 bg-stone-50 p-5"><span class="text-xs font-bold uppercase tracking-wider text-rose-700">One size</span><p class="mt-1 text-sm text-stone-600">This accessory is offered in one standard size.</p></div>
          </div>
          <footer class="border-t border-stone-100 bg-stone-50/80 px-5 py-3 sm:px-6"><button type="button" class="text-sm font-bold text-rose-700" @click="sizeGuideOpen = false">← Back to size selection</button></footer>
        </section>
      </section>
    </div>
    <div v-if="accountOpen" class="fixed inset-0 z-40 flex items-center justify-center bg-stone-950/45 p-4 backdrop-blur-sm" @click.self="accountOpen = false">
      <section class="max-h-[calc(100dvh-2rem)] w-full max-w-md overflow-y-auto rounded-3xl border border-white/70 bg-white p-5 shadow-2xl shadow-stone-950/20 sm:p-8" role="dialog" aria-modal="true" aria-labelledby="account-title">
        <div class="flex items-start justify-between gap-4">
          <div>
            <p class="text-xs font-bold uppercase tracking-[0.18em] text-rose-700">Welcome to Shopora</p>
            <h2 id="account-title" class="mt-2 text-2xl font-black">{{ accountMode === 'signin' ? 'Sign in to your account' : 'Create your account' }}</h2>
          </div>
          <button type="button" aria-label="Close account dialog" title="Close" class="popup-close" @click="accountOpen = false"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m6 6 12 12M18 6 6 18" /></svg></button>
        </div>
        <p class="mt-3 text-sm leading-6 text-stone-600">Sign in to manage your profile and orders. Guest checkout remains available.</p>
        <div v-if="signedInUser" class="mt-6">
          <p class="rounded-xl bg-emerald-50 p-4 text-sm text-emerald-900">Signed in as <strong>{{ signedInUser.displayName }}</strong><br>{{ signedInUser.email }}</p>
          <button type="button" class="mt-5 w-full rounded-full border border-stone-300 px-5 py-3 text-sm font-bold hover:bg-stone-50" @click="signOut">Sign out</button>
        </div>
        <template v-else>
        <form class="mt-6 space-y-4" @submit.prevent="submitAccount">
          <label v-if="accountMode === 'register'" class="block text-sm font-semibold">
            Full name
            <input v-model.trim="accountName" autocomplete="name" required class="mt-1.5 w-full rounded-xl border border-stone-200 bg-stone-50 px-4 py-3 font-normal outline-none transition focus:border-rose-500 focus:bg-white focus:ring-4 focus:ring-rose-100">
          </label>
          <label class="block text-sm font-semibold">
            Email address
            <input v-model.trim="accountEmail" type="email" autocomplete="email" required class="mt-1.5 w-full rounded-xl border border-stone-200 bg-stone-50 px-4 py-3 font-normal outline-none transition focus:border-rose-500 focus:bg-white focus:ring-4 focus:ring-rose-100">
          </label>
          <label class="block text-sm font-semibold">
            Password
            <input v-model="accountPassword" type="password" :autocomplete="accountMode === 'signin' ? 'current-password' : 'new-password'" minlength="8" required class="mt-1.5 w-full rounded-xl border border-stone-200 bg-stone-50 px-4 py-3 font-normal outline-none transition focus:border-rose-500 focus:bg-white focus:ring-4 focus:ring-rose-100">
          </label>
          <button type="submit" :disabled="accountSubmitting" class="w-full rounded-full bg-rose-700 px-5 py-3.5 text-sm font-bold text-white shadow-md shadow-rose-900/10 transition hover:-translate-y-0.5 hover:bg-rose-800 disabled:cursor-wait disabled:opacity-70">
            {{ accountSubmitting ? 'Please wait…' : accountMode === 'signin' ? 'Sign in' : 'Create account' }}
          </button>
        </form>
        <button type="button" class="mt-3 w-full rounded-full border border-stone-300 px-5 py-3 text-sm font-bold hover:bg-stone-50" @click="accountNotice = 'Google sign-in is not connected yet.'">Continue with Google</button>
        <p class="mt-5 text-center text-sm text-stone-600">
          {{ accountMode === 'signin' ? 'New to Shopora?' : 'Already have an account?' }}
          <button type="button" class="font-bold text-rose-700 hover:underline" @click="toggleAccountMode">
            {{ accountMode === 'signin' ? 'Create an account' : 'Sign in' }}
          </button>
        </p>
        <div class="account-feedback-slot mt-3" role="status" aria-live="polite">
          <div v-if="accountNotice" class="account-feedback-message">
            <span>{{ accountNotice }}</span>
            <a v-if="verificationSent" href="http://localhost:8025" target="_blank" rel="noreferrer" class="ml-1 font-bold text-rose-800 underline underline-offset-2">Open inbox ↗</a>
          </div>
          <p v-else class="account-feedback-hint">Verification emails are delivered to the local development inbox while the app is running locally.</p>
        </div>
        </template>
      </section>
    </div>
    <div v-if="bagOpen" class="fixed inset-0 z-40 flex justify-end bg-stone-950/45 backdrop-blur-sm" @click.self="bagOpen = false">
      <section class="flex h-[100dvh] w-full max-w-md flex-col bg-white p-5 pb-[max(1.25rem,env(safe-area-inset-bottom))] shadow-2xl shadow-stone-950/20 sm:p-7" role="dialog" aria-modal="true" aria-labelledby="bag-title">
        <div class="flex items-center justify-between border-b border-stone-200 pb-5">
          <div><p class="text-[10px] font-bold uppercase tracking-[0.18em] text-rose-700">Your picks</p><h2 id="bag-title" class="mt-1 text-xl font-black">Shopping bag <span v-if="cartCount > 0" class="text-stone-400">({{ cartCount }})</span></h2></div>
          <button type="button" aria-label="Close shopping bag" title="Close" class="popup-close" @click="bagOpen = false"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m6 6 12 12M18 6 6 18" /></svg></button>
        </div>
        <div v-if="!cartItems.length" class="flex flex-1 flex-col items-center justify-center text-center">
          <span class="text-5xl" aria-hidden="true">⌑</span>
          <p class="mt-4 text-lg font-bold">Your bag is empty</p>
          <p class="mt-1 text-sm text-stone-500">Choose a collection and add something you like.</p>
          <button type="button" class="mt-5 rounded-full bg-rose-700 px-5 py-2.5 text-sm font-bold text-white" @click="bagOpen = false; scrollToCategories()">Explore collections</button>
        </div>
        <div v-else class="flex min-h-0 flex-1 flex-col">
          <div class="flex-1 divide-y divide-stone-100 overflow-y-auto">
            <div v-for="item in cartItems" :key="`${item.product.name}-${item.size}`" class="flex items-center justify-between gap-3 py-4">
              <div class="min-w-0"><p class="font-bold">{{ item.product.name }}</p><p class="mt-1 text-xs font-semibold text-rose-700">Size {{ item.size }}</p><p class="mt-1 text-sm text-stone-500">₹{{ item.product.price }} each</p>
                <div class="mt-3 inline-flex items-center rounded-full border border-stone-200">
                  <button type="button" class="h-8 w-9 rounded-l-full text-sm font-bold hover:bg-stone-100" :aria-label="`Decrease ${item.product.name} size ${item.size} quantity`" @click="changeQuantity(item.product.name, item.size, -1)">−</button>
                  <span class="w-7 text-center text-xs font-bold">{{ item.quantity }}</span>
                  <button type="button" class="h-8 w-9 rounded-r-full text-sm font-bold hover:bg-stone-100" :aria-label="`Increase ${item.product.name} size ${item.size} quantity`" @click="changeQuantity(item.product.name, item.size, 1)">+</button>
                </div>
              </div>
              <div class="text-right"><p class="font-bold">₹{{ item.product.price * item.quantity }}</p><button type="button" class="mt-2 text-xs font-semibold text-rose-700 hover:underline" @click="removeFromBag(item.product.name, item.size)">Remove</button></div>
            </div>
          </div>
          <div class="border-t border-stone-200 pt-5">
            <div class="flex justify-between text-sm font-bold"><span>Sample subtotal</span><span class="text-base">₹{{ cartSubtotal }}</span></div>
            <div class="mt-4 rounded-2xl bg-amber-50 p-3.5 text-xs leading-5 text-amber-900"><span class="font-bold">Preview store:</span> checkout and order placement aren’t connected yet.</div>
          </div>
        </div>
      </section>
    </div>
    <footer class="shopora-footer mt-8 text-white">
      <div class="mx-auto grid max-w-7xl gap-10 px-5 py-12 sm:grid-cols-2 lg:grid-cols-[1.35fr_1fr_1fr] lg:gap-16 lg:px-8 lg:py-16">
        <div>
          <NuxtLink to="/" class="text-3xl font-black tracking-[-0.08em] text-white">shopora<span class="text-rose-400">.</span></NuxtLink>
          <p class="mt-4 max-w-sm text-sm leading-7 text-stone-300">Good style for every age and every day. Find the pieces that feel like you.</p>
          <div class="mt-6 inline-flex items-center gap-2 rounded-full border border-white/10 bg-white/5 px-3 py-2 text-xs font-medium text-stone-300"><span class="flex h-6 w-6 items-center justify-center rounded-full bg-rose-500/20 text-rose-300">✦</span>Made for everyday moments</div>
        </div>
        <div>
          <h2 class="text-xs font-bold uppercase tracking-[0.18em] text-stone-400">Explore</h2>
          <div class="mt-4 grid grid-cols-2 gap-x-4 gap-y-3 text-sm font-medium text-stone-200">
            <button type="button" class="text-left transition hover:text-rose-300" @click="showNewArrivals">New arrivals</button>
            <button v-for="category in categories" :key="category.name" type="button" class="text-left transition hover:text-rose-300" @click="showCollection(category.name)">{{ category.name }}</button>
          </div>
        </div>
        <div>
          <h2 class="text-xs font-bold uppercase tracking-[0.18em] text-stone-400">Your Shopora</h2>
          <div class="mt-4 flex flex-col items-start gap-3 text-sm font-medium text-stone-200">
            <button type="button" class="transition hover:text-rose-300" @click="openAccount">Account & sign in <span class="ml-1 text-stone-500">↗</span></button>
            <button type="button" class="transition hover:text-rose-300" @click="bagOpen = true">Your shopping bag <span class="ml-1 text-stone-500">({{ cartCount }})</span></button>
            <a href="#categories" class="transition hover:text-rose-300">Browse collections <span class="ml-1 text-stone-500">↑</span></a>
          </div>
          <p class="mt-6 text-xs leading-5 text-stone-500">India · Prices shown in Indian rupees (INR)</p>
        </div>
      </div>
      <div class="border-t border-white/10">
        <div class="mx-auto flex max-w-7xl flex-col gap-2 px-5 py-5 text-xs text-stone-400 sm:flex-row sm:items-center sm:justify-between lg:px-8">
          <p>© {{ currentYear }} Shopora. All rights reserved.</p><p>Style for every chapter.</p>
        </div>
      </div>
    </footer>
  </main>
</template>
<script setup lang="ts">
import { computed, nextTick, ref } from 'vue'

type CategoryName = 'Women' | 'Men' | 'Kids' | 'Baby' | 'Footwear' | 'Accessories'

const categories = [
  { name: 'Women', description: 'New-season style', icon: '✿' },
  { name: 'Men', description: 'Everyday essentials', icon: '◈' },
  { name: 'Kids', description: 'Made for play', icon: '☼' },
  { name: 'Baby', description: 'Soft beginnings', icon: '♡' },
  { name: 'Footwear', description: 'Step out well', icon: '⌁' },
  { name: 'Accessories', description: 'Finishing touches', icon: '✧' },
] as const

const selectedCategory = ref<CategoryName | null>(null)
const showArrivals = ref(false)
const searchOpen = ref(false)
const accountOpen = ref(false)
const accountMode = ref<'signin' | 'register'>('signin')
const accountName = ref('')
const accountEmail = ref('')
const accountPassword = ref('')
const accountNotice = ref('')
const accountSubmitting = ref(false)
const verificationSent = ref(false)
const signedInUser = useState<{ displayName: string; email: string } | null>('shopora-user', () => null)
const accessToken = useState<string | null>('shopora-access-token', () => null)
const sessionReady = useState<boolean>('shopora-session-ready', () => false)
const apiBase = useRuntimeConfig().public.apiBase
const currentYear = new Date().getFullYear()
const bagOpen = ref(false)
const searchQuery = ref('')
const cartItems = ref<{ product: CatalogProduct; size: string; quantity: number }[]>([])
const selectedProduct = ref<CatalogProduct | null>(null)
const chosenSize = ref('')
const sizeGuideOpen = ref(false)

onMounted(() => {
  if (sessionReady.value) return
  const storedToken = localStorage.getItem('shopora-access-token')
  const storedUser = localStorage.getItem('shopora-user')
  accessToken.value = storedToken
  if (storedUser) {
    try {
      signedInUser.value = JSON.parse(storedUser) as { displayName: string; email: string }
    } catch {
      signedInUser.value = null
      localStorage.removeItem('shopora-user')
    }
  } else {
    signedInUser.value = null
  }
  sessionReady.value = true
})

type CatalogProduct = { name: string; price: number; icon: string; image: string; category: CategoryName }
type SizeOption = { label: string; us?: string; uk?: string; measure?: string }
const products: Record<CategoryName, { name: string; price: number; icon: string }[]> = {
  Women: [
    { name: 'Everyday cotton kurta', price: 899, icon: '✿' },
    { name: 'Relaxed fit shirt', price: 1199, icon: '◈' },
    { name: 'Printed weekend dress', price: 1499, icon: '✧' },
    { name: 'Linen blend wide-leg trousers', price: 1399, icon: '⌁' },
    { name: 'Ribbed everyday tee', price: 649, icon: '✦' },
    { name: 'Lightweight layer cardigan', price: 1699, icon: '♡' },
  ],
  Men: [
    { name: 'Classic cotton shirt', price: 999, icon: '◈' },
    { name: 'Everyday crew tee', price: 599, icon: '✦' },
    { name: 'Straight fit denim', price: 1599, icon: '⌁' },
    { name: 'Textured polo shirt', price: 899, icon: '✧' },
    { name: 'Relaxed jogger pants', price: 1299, icon: '☼' },
    { name: 'Casual overshirt jacket', price: 1899, icon: '◈' },
  ],
  Kids: [
    { name: 'Playday graphic tee', price: 449, icon: '☼' },
    { name: 'Soft cotton set', price: 799, icon: '♡' },
    { name: 'Weekend printed dress', price: 899, icon: '✿' },
    { name: 'Adventure cargo shorts', price: 549, icon: '⌁' },
    { name: 'Cozy zip-up hoodie', price: 999, icon: '✦' },
    { name: 'Everyday denim dungarees', price: 1099, icon: '◈' },
  ],
  Baby: [
    { name: 'Gentle cotton romper', price: 499, icon: '♡' },
    { name: 'Newborn essentials set', price: 999, icon: '☼' },
    { name: 'Soft knit cardigan', price: 699, icon: '✧' },
    { name: 'Cloud-soft sleepsuit', price: 599, icon: '✿' },
    { name: 'Little days bib set', price: 349, icon: '◈' },
    { name: 'Warm cotton leggings', price: 399, icon: '⌁' },
  ],
  Footwear: [
    { name: 'Everyday comfort sneakers', price: 1799, icon: '⌁' },
    { name: 'Easy walk sandals', price: 899, icon: '◈' },
    { name: 'Classic slip-ons', price: 1299, icon: '✦' },
    { name: 'Lightweight running shoes', price: 2199, icon: '☼' },
    { name: 'Soft strap flats', price: 1099, icon: '✿' },
    { name: 'Kids playtime sneakers', price: 999, icon: '♡' },
  ],
  Accessories: [
    { name: 'Canvas everyday tote', price: 699, icon: '✧' },
    { name: 'Minimal watch', price: 1499, icon: '◈' },
    { name: 'Cotton cap', price: 399, icon: '☼' },
    { name: 'Woven crossbody bag', price: 1199, icon: '♡' },
    { name: 'Everyday printed scarf', price: 499, icon: '✿' },
    { name: 'Classic leather-look belt', price: 599, icon: '⌁' },
  ],
}
const productColors = ['bg-rose-100', 'bg-amber-100', 'bg-stone-100']
const productImagePath = (category: CategoryName, productName: string) =>
  `/products/${category.toLowerCase()}/${productName.toLowerCase().replace(/[^a-z0-9]+/g, '-')}.jpg`
const womenSizes: SizeOption[] = [
  { label: 'XS', us: '0–2', uk: '4–6' }, { label: 'S', us: '4–6', uk: '8–10' },
  { label: 'M', us: '8–10', uk: '12–14' }, { label: 'L', us: '12–14', uk: '16–18' },
  { label: 'XL', us: '16–18', uk: '20–22' }, { label: '2XL', us: '20–22', uk: '24–26' }, { label: '3XL', us: '24–26', uk: '28–30' },
]
const menSizes: SizeOption[] = [
  { label: 'XS', us: '34', uk: '34' }, { label: 'S', us: '36', uk: '36' }, { label: 'M', us: '38', uk: '38' },
  { label: 'L', us: '40', uk: '40' }, { label: 'XL', us: '42', uk: '42' }, { label: '2XL', us: '44', uk: '44' }, { label: '3XL', us: '46', uk: '46' },
]
const shoeChart = [
  { us: '6', uk: '5', cm: '24', inches: '9.4' }, { us: '7', uk: '6', cm: '25', inches: '9.8' },
  { us: '8', uk: '7', cm: '26', inches: '10.2' }, { us: '9', uk: '8', cm: '27', inches: '10.6' },
  { us: '10', uk: '9', cm: '28', inches: '11.0' }, { us: '11', uk: '10', cm: '29', inches: '11.4' },
]
const womenChart = [
  { size: 'XS', us: '0–2', uk: '4–6', bust: '80–84 / 31.5–33', waist: '60–64 / 23.5–25' },
  { size: 'S', us: '4–6', uk: '8–10', bust: '85–89 / 33.5–35', waist: '65–69 / 25.5–27' },
  { size: 'M', us: '8–10', uk: '12–14', bust: '90–95 / 35.5–37.5', waist: '70–75 / 27.5–29.5' },
  { size: 'L', us: '12–14', uk: '16–18', bust: '96–103 / 38–40.5', waist: '76–83 / 30–32.5' },
  { size: 'XL', us: '16–18', uk: '20–22', bust: '104–111 / 41–43.5', waist: '84–91 / 33–36' },
  { size: '2XL', us: '20–22', uk: '24–26', bust: '112–119 / 44–47', waist: '92–100 / 36–39.5' },
  { size: '3XL', us: '24–26', uk: '28–30', bust: '120–128 / 47–50.5', waist: '101–109 / 40–43' },
]
const menChart = [
  { size: 'XS', us: '34', uk: '34', chest: '86–91 / 34–36' }, { size: 'S', us: '36', uk: '36', chest: '92–97 / 36–38' },
  { size: 'M', us: '38', uk: '38', chest: '98–103 / 38.5–40.5' }, { size: 'L', us: '40', uk: '40', chest: '104–109 / 41–43' },
  { size: 'XL', us: '42', uk: '42', chest: '110–116 / 43.5–45.5' }, { size: '2XL', us: '44', uk: '44', chest: '117–123 / 46–48.5' },
  { size: '3XL', us: '46', uk: '46', chest: '124–130 / 49–51' },
]
const kidsChart = [
  { age: '2–3Y', cm: '92–98', inches: '36–38.5' }, { age: '4–5Y', cm: '104–110', inches: '41–43.5' },
  { age: '6–7Y', cm: '116–122', inches: '45.5–48' }, { age: '8–9Y', cm: '128–134', inches: '50–52.5' },
  { age: '10–11Y', cm: '140–146', inches: '55–57.5' }, { age: '12–13Y', cm: '152–158', inches: '60–62' },
]
const babyChart = [
  { age: '0–3M', cm: '56–62', inches: '22–24.5' }, { age: '3–6M', cm: '62–68', inches: '24.5–26.5' },
  { age: '6–12M', cm: '68–80', inches: '26.5–31.5' }, { age: '12–18M', cm: '80–86', inches: '31.5–34' },
  { age: '18–24M', cm: '86–92', inches: '34–36' },
]
const allProducts = Object.entries(products).flatMap(([category, items]) =>
  items.map(product => ({
    ...product,
    image: productImagePath(category as CategoryName, product.name),
    category: category as CategoryName,
  })),
)
const visibleProducts = computed(() => showArrivals.value
  ? allProducts.slice(0, 6)
  : selectedCategory.value ? allProducts.filter(product => product.category === selectedCategory.value) : [])
const searchResults = computed(() => {
  const query = searchQuery.value.trim().toLowerCase()
  return allProducts.filter(product => [product.name, product.category].join(' ').toLowerCase().includes(query)).slice(0, 8)
})
const availableSizes = computed<SizeOption[]>(() => {
  if (!selectedProduct.value) return []
  if (selectedProduct.value.category === 'Women') return womenSizes
  if (selectedProduct.value.category === 'Men') return menSizes
  if (selectedProduct.value.category === 'Footwear') return shoeChart.map(row => ({ label: `US ${row.us}`, us: row.us, uk: row.uk, measure: `${row.cm} cm / ${row.inches} in` }))
  if (selectedProduct.value.category === 'Kids') return kidsChart.map(row => ({ label: row.age, measure: `${row.cm} cm / ${row.inches} in tall` }))
  if (selectedProduct.value.category === 'Baby') return babyChart.map(row => ({ label: row.age, measure: `${row.cm} cm / ${row.inches} in tall` }))
  return [{ label: 'One size', measure: 'Standard fit' }]
})
const cartCount = computed(() => cartItems.value.reduce((total, item) => total + item.quantity, 0))
const cartSubtotal = computed(() => cartItems.value.reduce((total, item) => total + item.quantity * item.product.price, 0))

async function scrollToCatalog() {
  await nextTick()
  document.getElementById('catalog-results')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function showCollection(category: CategoryName) {
  selectedCategory.value = category
  showArrivals.value = false
  await scrollToCatalog()
}

async function showNewArrivals() {
  selectedCategory.value = null
  showArrivals.value = true
  await scrollToCatalog()
}

function closeCatalog() {
  selectedCategory.value = null
  showArrivals.value = false
}

function hideFailedImage(event: Event) {
  const image = event.currentTarget
  if (image instanceof HTMLImageElement) image.hidden = true
}

function openSizeSelector(product: CatalogProduct) {
  selectedProduct.value = product
  chosenSize.value = product.category === 'Accessories' ? 'One size' : ''
  sizeGuideOpen.value = false
}

function closeSizeSelector() {
  selectedProduct.value = null
  chosenSize.value = ''
  sizeGuideOpen.value = false
}

function measurementPart(value: string, index: 0 | 1) {
  return value.split('/')[index]?.trim() ?? value
}

function confirmAddToBag() {
  if (!selectedProduct.value || !chosenSize.value) return
  const product = selectedProduct.value
  const size = chosenSize.value
  const existing = cartItems.value.find(item => item.product.name === product.name && item.size === size)
  if (existing) existing.quantity += 1
  else cartItems.value.push({ product, size, quantity: 1 })
  closeSizeSelector()
  bagOpen.value = true
}

function openSearch() {
  searchQuery.value = ''
  searchOpen.value = true
}

function removeFromBag(productName: string, size: string) {
  cartItems.value = cartItems.value.filter(item => item.product.name !== productName || item.size !== size)
}

function changeQuantity(productName: string, size: string, change: number) {
  const item = cartItems.value.find(candidate => candidate.product.name === productName && candidate.size === size)
  if (!item) return
  item.quantity += change
  if (item.quantity <= 0) removeFromBag(productName, size)
}

async function openSearchResult(product: CatalogProduct) {
  searchOpen.value = false
  searchQuery.value = ''
  await showCollection(product.category)
}

async function openSearchCategory(category: CategoryName) {
  searchOpen.value = false
  searchQuery.value = ''
  await showCollection(category)
}

async function openAccount() {
  if (signedInUser.value) {
    await navigateTo('/account')
  } else {
    accountOpen.value = true
  }
}

function closePanels() {
  searchOpen.value = false
  accountOpen.value = false
  bagOpen.value = false
  closeSizeSelector()
}

function toggleAccountMode() {
  accountMode.value = accountMode.value === 'signin' ? 'register' : 'signin'
  accountNotice.value = ''
  verificationSent.value = false
}

async function submitAccount() {
  accountNotice.value = ''
  verificationSent.value = false
  accountSubmitting.value = true
  try {
    if (accountMode.value === 'register') {
      await $fetch(apiBase + '/auth/register', {
        method: 'POST',
        body: {
          displayName: accountName.value,
          email: accountEmail.value,
          password: accountPassword.value,
        },
      })
      accountPassword.value = ''
      verificationSent.value = true
      accountNotice.value = 'Account created. Open the local email inbox to verify your email, then sign in.'
      return
    }

    const result = await $fetch<{
      accessToken: string
      email: string
      displayName: string
    }>(apiBase + '/auth/login', {
      method: 'POST',
      body: { email: accountEmail.value, password: accountPassword.value },
    })
    accessToken.value = result.accessToken
    signedInUser.value = { email: result.email, displayName: result.displayName }
    localStorage.setItem('shopora-access-token', result.accessToken)
    localStorage.setItem('shopora-user', JSON.stringify(signedInUser.value))
    accountPassword.value = ''
    accountNotice.value = ''
    accountOpen.value = false
    await navigateTo('/', { replace: true })
  } catch (error: unknown) {
    const failure = error as {
      data?: { detail?: string; message?: string }
      status?: number
      statusCode?: number
    }
    const status = failure.statusCode ?? failure.status
    const message = failure.data?.detail ?? failure.data?.message
    if (message) {
      accountNotice.value = message
    } else if (status === 401) {
      accountNotice.value = 'Email or password is incorrect.'
    } else if (status === 403) {
      accountNotice.value = 'Verify your email from the message in the local inbox before signing in.'
    } else if (status === 409) {
      accountNotice.value = 'An account with this email already exists. Try signing in instead.'
    } else if (status) {
      accountNotice.value = 'The API returned an error. Please try again.'
    } else {
      accountNotice.value = 'Could not reach the Shopora API. Make sure the backend and database are running, then try again.'
    }
  } finally {
    accountSubmitting.value = false
  }
}

function signOut() {
  signedInUser.value = null
  accessToken.value = null
  localStorage.removeItem('shopora-access-token')
  localStorage.removeItem('shopora-user')
  accountNotice.value = ''
}

async function scrollToCategories() {
  await nextTick()
  document.getElementById('categories')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}
</script>
