import { ref } from 'vue'

/**
 * 防抖组合式函数
 * @param {Function} fn - 要防抖的函数
 * @param {number} delay - 延迟时间（毫秒），默认 300ms
 */
export function useDebounce(fn, delay = 300) {
  const timer = ref(null)

  const debouncedFn = (...args) => {
    if (timer.value) clearTimeout(timer.value)
    timer.value = setTimeout(() => fn(...args), delay)
  }

  const cancel = () => {
    if (timer.value) clearTimeout(timer.value)
  }

  return { debouncedFn, cancel }
}
