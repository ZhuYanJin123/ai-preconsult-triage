import { onBeforeUnmount, onMounted, ref } from 'vue'

/**
 * 与 theme.css 中侧栏折叠断点保持一致，供需要按容器宽度调整栅格列数的组件使用。
 */
export function useIsNarrow(breakpoint = 900) {
  const narrow = ref(false)
  let mql

  const sync = (event) => {
    narrow.value = event.matches
  }

  onMounted(() => {
    mql = window.matchMedia(`(max-width: ${breakpoint}px)`)
    narrow.value = mql.matches
    mql.addEventListener('change', sync)
  })

  onBeforeUnmount(() => {
    mql?.removeEventListener('change', sync)
  })

  return narrow
}
