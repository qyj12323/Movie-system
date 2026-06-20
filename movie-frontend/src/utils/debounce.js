/**
 * Returns a debounced function. Call cancel() to clear a pending invocation (e.g. on unmount).
 * @param {() => void} fn
 * @param {number} waitMs
 */
export function debounce(fn, waitMs = 350) {
  let timer = null
  const wrapped = () => {
    if (timer != null) clearTimeout(timer)
    timer = setTimeout(() => {
      timer = null
      fn()
    }, waitMs)
  }
  wrapped.cancel = () => {
    if (timer != null) clearTimeout(timer)
    timer = null
  }
  return wrapped
}
