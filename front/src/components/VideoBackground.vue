<template>
  <div class="video-background">
    <video 
      ref="videoRef"
      :src="videoSrc" 
      autoplay 
      muted 
      loop 
      playsinline
      @loadeddata="onVideoLoaded"
      @error="onVideoError"
    ></video>
    <div class="video-overlay"></div>
    <slot></slot>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const props = defineProps({
  videoSrc: {
    type: String,
    default: '/videos/background.mp4' // 默认视频路径
  },
  overlay: {
    type: Boolean,
    default: true // 是否显示遮罩层
  },
  overlayOpacity: {
    type: Number,
    default: 0.3 // 遮罩层透明度
  }
})

const videoRef = ref()

const onVideoLoaded = () => {
  console.log('视频加载完成')
}

const onVideoError = (error) => {
  console.error('视频加载失败:', error)
  // 视频加载失败时，可以设置一个备用背景
}

onMounted(() => {
  // 确保视频自动播放
  if (videoRef.value) {
    videoRef.value.play().catch(err => {
      console.warn('视频自动播放失败:', err)
    })
  }
})
</script>

<style scoped>
.video-background {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
}

.video-background video {
  position: absolute;
  top: 50%;
  left: 50%;
  min-width: 100%;
  min-height: 100%;
  width: auto;
  height: auto;
  transform: translate(-50%, -50%);
  z-index: -2;
  object-fit: cover;
}

.video-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, v-bind(overlayOpacity));
  z-index: -1;
}

/* 当视频不可用时的备用背景 */
.video-background::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  z-index: -3;
}
</style>