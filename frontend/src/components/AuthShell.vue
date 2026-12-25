<template>
  <section class="auth-page">
    <div class="auth-shell">
      <aside class="auth-promo">
        <p class="promo-eyebrow">LOCAL LIFE</p>
        <h1>发现城市里<br />被低估的好店</h1>
        <p class="promo-copy">从一顿热饭到一杯咖啡，写下真实体验，收藏喜欢的店。</p>
        <div class="promo-points">
          <span>真实评价</span>
          <span>本地好店</span>
          <span>私藏清单</span>
        </div>
      </aside>

      <div class="auth-panel">
        <slot />
      </div>
    </div>
  </section>
</template>
