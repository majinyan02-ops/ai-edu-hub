<template>
  <el-config-provider :locale="zhCn">
    <router-view />
    <AiAssistant />
  </el-config-provider>
</template>

<script setup>
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import AiAssistant from '@/components/AiAssistant.vue'
</script>
