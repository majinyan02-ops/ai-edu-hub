<template>
  <div class="hero-banner">
    <!-- 背景装饰 -->
    <div class="hero-bg">
      <div class="bg-gradient"></div>
      <div class="floating-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
        <div class="shape shape-4"></div>
        <div class="shape shape-5"></div>
      </div>
      <div class="grid-pattern"></div>
    </div>

    <!-- 轮播内容 -->
    <div class="hero-content">
      <div class="content-wrapper">
        <TransitionGroup name="slide" tag="div" class="slides-container">
          <div v-for="(slide, index) in slides" :key="slide.id" v-show="currentIndex === index" class="slide">
            <div class="slide-text">
              <span class="slide-badge">{{ slide.badge }}</span>
              <h1 class="slide-title">{{ slide.title }}</h1>
              <p class="slide-desc">{{ slide.description }}</p>
              <div class="slide-actions">
                <button class="btn-primary" @click="$emit('explore')">
                  {{ slide.primaryBtn }}
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M5 12h14M12 5l7 7-7 7"/>
                  </svg>
                </button>
                <button class="btn-secondary" @click="$emit('learnMore')">
                  {{ slide.secondaryBtn }}
                </button>
              </div>
              <div class="slide-stats" v-if="slide.stats">
                <div class="stat-item" v-for="stat in slide.stats" :key="stat.label">
                  <span class="stat-value">{{ stat.value }}</span>
                  <span class="stat-label">{{ stat.label }}</span>
                </div>
              </div>
            </div>
            <div class="slide-visual">
              <div class="visual-card" :style="{ background: slide.gradient }">
                <div class="card-icon" v-html="slide.icon"></div>
                <div class="card-glow"></div>
              </div>
            </div>
          </div>
        </TransitionGroup>
      </div>

      <!-- 导航控制 -->
      <div class="hero-nav">
        <div class="nav-dots">
          <button
            v-for="(_, index) in slides"
            :key="index"
            :class="['nav-dot', { active: currentIndex === index }]"
            @click="goToSlide(index)"
          >
            <span class="dot-progress" v-if="currentIndex === index && isPlaying"></span>
          </button>
        </div>
        <div class="nav-arrows">
          <button class="nav-arrow" @click="prevSlide" aria-label="上一张">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M15 18l-6-6 6-6"/>
            </svg>
          </button>
          <button class="nav-arrow" @click="nextSlide" aria-label="下一张">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 18l6-6-6-6"/>
            </svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const emit = defineEmits(['explore', 'learnMore'])

const currentIndex = ref(0)
const isPlaying = ref(true)
let autoplayTimer = null

const slides = [
  {
    id: 1,
    badge: 'AI 驱动',
    title: '智能学习，精准推荐',
    description: '基于 AI 多智能体技术，为你量身定制学习路径，让每一分钟都高效利用',
    primaryBtn: '开始学习',
    secondaryBtn: '了解更多',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    icon: `<svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4M12 8h.01"/><path d="M8 12h8"/></svg>`,
    stats: [
      { value: '10,000+', label: '学员' },
      { value: '500+', label: '课程' },
      { value: '98%', label: '满意度' }
    ]
  },
  {
    id: 2,
    badge: '多智能体',
    title: 'AI 助手，随时答疑',
    description: '专业的多智能体对话系统，24小时在线解答你的技术疑问',
    primaryBtn: '体验对话',
    secondaryBtn: '查看功能',
    gradient: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
    icon: `<svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="1.5"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>`,
    stats: [
      { value: '24/7', label: '在线' },
      { value: '<1s', label: '响应' },
      { value: '95%', label: '解决率' }
    ]
  },
  {
    id: 3,
    badge: '实战项目',
    title: '微服务架构，企业级实战',
    description: 'Spring Cloud + 微服务全栈技术，从零构建真实企业级项目',
    primaryBtn: '查看课程',
    secondaryBtn: '预览项目',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    icon: `<svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="1.5"><rect x="2" y="3" width="20" height="14" rx="2" ry="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>`,
    stats: [
      { value: '50+', label: '项目' },
      { value: '100%', label: '实战' },
      { value: '80%', label: '就业率' }
    ]
  }
]

const goToSlide = (index) => {
  currentIndex.value = index
  resetAutoplay()
}

const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % slides.length
}

const prevSlide = () => {
  currentIndex.value = (currentIndex.value - 1 + slides.length) % slides.length
}

const startAutoplay = () => {
  autoplayTimer = setInterval(() => {
    if (isPlaying.value) {
      nextSlide()
    }
  }, 5000)
}

const resetAutoplay = () => {
  if (autoplayTimer) {
    clearInterval(autoplayTimer)
  }
  startAutoplay()
}

onMounted(() => {
  startAutoplay()
})

onUnmounted(() => {
  if (autoplayTimer) {
    clearInterval(autoplayTimer)
  }
})
</script>

<style scoped>
.hero-banner {
  position: relative;
  width: 100%;
  height: 480px;
  overflow: hidden;
  border-radius: 16px;
  margin-bottom: 32px;
}

/* 背景 */
.hero-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}

.grid-pattern {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
}

/* 浮动几何图形 */
.floating-shapes {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.6;
}

.shape-1 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.3) 0%, transparent 70%);
  top: -100px;
  right: 10%;
  animation: float 8s ease-in-out infinite;
}

.shape-2 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.3) 0%, transparent 70%);
  bottom: -50px;
  left: 5%;
  animation: float 6s ease-in-out infinite reverse;
}

.shape-3 {
  width: 150px;
  height: 150px;
  background: radial-gradient(circle, rgba(6, 182, 212, 0.25) 0%, transparent 70%);
  top: 30%;
  left: 40%;
  animation: float 10s ease-in-out infinite;
}

.shape-4 {
  width: 100px;
  height: 100px;
  background: radial-gradient(circle, rgba(249, 115, 22, 0.2) 0%, transparent 70%);
  top: 20%;
  right: 30%;
  animation: float 7s ease-in-out infinite reverse;
}

.shape-5 {
  width: 250px;
  height: 250px;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.2) 0%, transparent 70%);
  bottom: 10%;
  right: 20%;
  animation: float 9s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-30px) scale(1.05);
  }
}

/* 内容 */
.hero-content {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 48px 60px;
}

.content-wrapper {
  flex: 1;
  position: relative;
}

.slides-container {
  position: relative;
  height: 100%;
}

.slide {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 60px;
}

.slide-text {
  flex: 1;
  max-width: 560px;
  color: white;
}

.slide-badge {
  display: inline-block;
  padding: 6px 14px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  color: #60a5fa;
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
}

.slide-title {
  font-size: 42px;
  font-weight: 700;
  line-height: 1.2;
  margin: 0 0 16px 0;
  letter-spacing: -0.5px;
}

.slide-desc {
  font-size: 16px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.75);
  margin: 0 0 28px 0;
}

.slide-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 32px;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 28px;
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(59, 130, 246, 0.4);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(59, 130, 246, 0.5);
}

.btn-secondary {
  padding: 14px 28px;
  background: rgba(255, 255, 255, 0.1);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.4);
}

.slide-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: white;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

/* 视觉卡片 */
.slide-visual {
  flex-shrink: 0;
  width: 360px;
  height: 360px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.visual-card {
  position: relative;
  width: 280px;
  height: 280px;
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation: cardFloat 4s ease-in-out infinite;
}

@keyframes cardFloat {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-15px) rotate(2deg);
  }
}

.card-icon {
  position: relative;
  z-index: 2;
  animation: iconPulse 3s ease-in-out infinite;
}

@keyframes iconPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.card-glow {
  position: absolute;
  inset: -20px;
  background: inherit;
  border-radius: 32px;
  filter: blur(40px);
  opacity: 0.5;
  z-index: 0;
}

/* 导航控制 */
.hero-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.nav-dots {
  display: flex;
  gap: 8px;
}

.nav-dot {
  width: 32px;
  height: 4px;
  border: none;
  border-radius: 2px;
  background: rgba(255, 255, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
  position: relative;
}

.nav-dot.active {
  background: rgba(255, 255, 255, 0.5);
}

.dot-progress {
  position: absolute;
  inset: 0;
  background: white;
  transform-origin: left;
  animation: progress 5s linear forwards;
}

@keyframes progress {
  from {
    transform: scaleX(0);
  }
  to {
    transform: scaleX(1);
  }
}

.nav-arrows {
  display: flex;
  gap: 8px;
}

.nav-arrow {
  width: 40px;
  height: 40px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.1);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.nav-arrow:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.4);
}

/* 过渡动画 */
.slide-enter-active {
  transition: all 0.6s ease;
}

.slide-leave-active {
  transition: all 0.4s ease;
}

.slide-enter-from {
  opacity: 0;
  transform: translateX(40px);
}

.slide-leave-to {
  opacity: 0;
  transform: translateX(-40px);
}

/* 响应式 */
@media (max-width: 1024px) {
  .hero-content {
    padding: 32px 40px;
  }

  .slide-title {
    font-size: 32px;
  }

  .slide-visual {
    width: 280px;
    height: 280px;
  }

  .visual-card {
    width: 220px;
    height: 220px;
  }
}

@media (max-width: 768px) {
  .hero-banner {
    height: auto;
    min-height: 600px;
  }

  .hero-content {
    padding: 32px 24px;
  }

  .slide {
    flex-direction: column;
    text-align: center;
    gap: 32px;
  }

  .slide-text {
    max-width: 100%;
  }

  .slide-title {
    font-size: 28px;
  }

  .slide-actions {
    justify-content: center;
  }

  .slide-stats {
    justify-content: center;
  }

  .slide-visual {
    width: 200px;
    height: 200px;
  }

  .visual-card {
    width: 180px;
    height: 180px;
  }

  .card-icon svg {
    width: 60px;
    height: 60px;
  }

  .nav-arrows {
    display: none;
  }
}
</style>
