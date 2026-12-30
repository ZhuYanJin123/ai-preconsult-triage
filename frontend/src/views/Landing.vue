<template>
  <main class="landing">
    <div class="mascot">
      <svg viewBox="0 0 220 150" role="img" aria-label="AI 助理小云">
        <defs>
          <linearGradient id="cloudGrad" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stop-color="#7dd3fc" />
            <stop offset="100%" stop-color="#a5b4fc" />
          </linearGradient>
        </defs>
        <circle cx="82" cy="92" r="34" fill="url(#cloudGrad)" />
        <circle cx="132" cy="78" r="42" fill="url(#cloudGrad)" />
        <circle cx="168" cy="102" r="26" fill="url(#cloudGrad)" />
        <rect x="62" y="94" width="128" height="38" rx="19" fill="url(#cloudGrad)" />
        <circle cx="112" cy="104" r="5.5" fill="#0b1220" />
        <circle cx="142" cy="104" r="5.5" fill="#0b1220" />
        <circle cx="114" cy="102" r="1.8" fill="#ffffff" />
        <circle cx="144" cy="102" r="1.8" fill="#ffffff" />
        <path d="M114 116 Q128 130 142 116" stroke="#0b1220" stroke-width="4" fill="none" stroke-linecap="round" />
        <circle cx="86" cy="118" r="7" fill="#fda4af" opacity="0.55" />
        <circle cx="172" cy="120" r="7" fill="#fda4af" opacity="0.55" />
      </svg>
      <div class="mascot-name">小云</div>
      <div class="mascot-tip">你的 AI 就医助手</div>
    </div>
    <div class="hero-badge">ANZHEN CLOUD · AI PRE-CONSULTATION</div>
    <h1>安诊云</h1>
    <p class="subtitle">把病情提前说清楚，就医更高效</p>
    <p class="subtitle note">智能预问诊与分诊建议平台，在线整理病情摘要，为你推荐就诊科室。</p>
    <div class="hero-actions">
      <el-button type="primary" size="large" @click="$router.push('/login')">开始使用</el-button>
    </div>
    <p class="landing-note">本平台提供就医参考，不构成医疗诊断</p>
  </main>
</template>

<script setup>
</script>
