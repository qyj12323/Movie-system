const SESSION_PREFIXES_TO_CLEAR = ['scroll:/', 'state:/']
const SESSION_KEYS_TO_CLEAR = ['routeScrollPositions']

/**
 * 清理用户运行期页面缓存，避免不同账号间串用浏览/筛选状态。
 */
export function clearUserRuntimeCache() {
  try {
    const keys = []
    for (let i = 0; i < sessionStorage.length; i += 1) {
      const key = sessionStorage.key(i)
      if (key) keys.push(key)
    }
    keys.forEach((key) => {
      const shouldClear =
        SESSION_KEYS_TO_CLEAR.includes(key) ||
        SESSION_PREFIXES_TO_CLEAR.some((prefix) => key.startsWith(prefix))
      if (shouldClear) sessionStorage.removeItem(key)
    })
  } catch {
    // ignore storage access errors
  }
}

