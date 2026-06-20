/**
 * 同步 userInfo 变更到页面上（同标签页内 localStorage setItem 不会触发 storage 事件）。
 * SiteHeader 等组件可监听该事件刷新展示。
 */
export const USER_INFO_CHANGED_EVENT = 'userInfoChanged'

export function emitUserInfoChanged() {
  try {
    window.dispatchEvent(new Event(USER_INFO_CHANGED_EVENT))
  } catch {
    // ignore
  }
}

export function onUserInfoChanged(handler) {
  if (typeof handler !== 'function') return () => {}
  window.addEventListener(USER_INFO_CHANGED_EVENT, handler)
  return () => window.removeEventListener(USER_INFO_CHANGED_EVENT, handler)
}
