/**
 * 后台入口：影院管理员 → 影院后台；系统管理员 → 系统后台。
 * @param {number|undefined|null} role 用户 role（2 影院 / 3 系统）
 * @returns {string} 路由 path，非管理员返回首页
 */
export function getAdminEntryPath(role) {
  if (role === 2) return '/admin/cinema'
  if (role === 3) return '/admin/system'
  return '/'
}
