<template>
  <div class="app-shell">
    <SiteHeader v-if="showGlobalHeader" />
    <router-view />
    <WideSideWidgets v-if="showWideSideWidgets" />
    <footer class="site-footer">
      <div class="site-footer-inner">
        <p>
          关于影乐淘 |
          <a href="javascript:void(0)">关于我们</a> |
          <a href="javascript:void(0)">商务合作</a> |
          <a href="javascript:void(0)">联系我们</a>
        </p>
        <p>客服邮箱：support@movie-system.local ｜ 客服电话：400-000-0000</p>
        <p>违法和不良信息举报邮箱：report@movie-system.local ｜ 未成年人保护邮箱：guardian@movie-system.local</p>
        <p>本平台所有展示内容仅用于课程设计与学习交流，不用于任何商业用途。</p>
        <p>如有侵权内容，请联系我们处理，我们会在第一时间核实并下线相关信息。</p>
        <p>影乐淘电影票务系统</p>
        <p>©2026 影乐淘 Movie System. All Rights Reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import SiteHeader from '@/components/SiteHeader.vue'
import WideSideWidgets from '@/components/WideSideWidgets.vue'

const route = useRoute()

const showGlobalHeader = computed(() => {
  return route.path !== '/login' && route.path !== '/forgot-password'
})

const showWideSideWidgets = computed(() => {
  return route.path !== '/login' && route.path !== '/forgot-password'
})
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }

html {
  scrollbar-gutter: stable;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  color: #2d3436;
  background:
    radial-gradient(ellipse 120% 80% at 50% 0%, #ffffff 0%, #faf8fc 45%, transparent 70%),
    radial-gradient(ellipse 70% 55% at 0% 100%, rgba(56, 189, 248, 0.35) 0%, transparent 55%),
    radial-gradient(ellipse 65% 50% at 100% 100%, rgba(221, 214, 254, 0.45) 0%, transparent 55%),
    linear-gradient(180deg, #fefefe 0%, #f5f3fa 100%);
  background-attachment: fixed;
}

#app { min-height: 100vh; }

.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.site-footer {
  margin-top: auto;
  background: #1d1d21;
  color: rgba(255, 255, 255, 0.82);
  padding: 28px 20px 24px;
}

.site-footer-inner {
  max-width: 1100px;
  margin: 0 auto;
  text-align: center;
  line-height: 1.9;
  font-size: 14px;
}

.site-footer-inner p {
  margin: 0;
}

.site-footer a {
  color: #ff5d5d;
  text-decoration: none;
}

.site-footer a:hover {
  color: #ff7a7a;
}

/* 滚动条 */
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-track { background: rgba(0,0,0,0.05); border-radius: 3px; }
::-webkit-scrollbar-thumb { background: rgba(37, 99, 235, 0.35); border-radius: 3px; }
::-webkit-scrollbar-thumb:hover { background: rgba(37, 99, 235, 0.6); }

/* ===== 全局导航栏统一样式（各页勿在 scoped 中覆盖 width/padding） ===== */
.el-header {
  background: rgba(255,255,255,0.98) !important;
  backdrop-filter: blur(12px);
  box-shadow: 0 2px 16px rgba(37, 99, 235, 0.12) !important;
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid rgba(59, 130, 246, 0.28);
  height: 60px !important;
  padding: 0 !important;
  box-sizing: border-box;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  box-sizing: border-box;
}

.header-content h1 {
  font-size: 26px;
  font-weight: 800;
  background: linear-gradient(135deg, #06b6d4 0%, #2563eb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  cursor: pointer;
  letter-spacing: -0.5px;
  transition: opacity 0.2s;
}
.header-content h1:hover { opacity: 0.8; }

/* ===== 主内容区：与 .header-content 同一宽度与左右留白，全站路由切换对齐 ===== */
.el-container.is-vertical > .el-main {
  flex: 1;
  width: 100%;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  padding: 24px 24px 40px !important;
  box-sizing: border-box;
  min-width: 0;
}

/* ===== WideSideWidgets（左右挂件）避让：避免在中等屏宽下遮挡主内容 =====
   左右挂件各约 280px + 边距，屏幕不足时收窄主内容；再窄则由组件自身隐藏挂件。 */
@media (max-width: 1760px) {
  .el-container.is-vertical > .el-main {
    max-width: 980px;
  }
}
@media (max-width: 1560px) {
  .el-container.is-vertical > .el-main {
    max-width: 860px;
  }
}
@media (max-width: 1440px) {
  .el-container.is-vertical > .el-main {
    max-width: 800px;
  }
}

/* 需要略窄的正文区：外沿仍在 1200 栅格内居中收窄 */
.layout-narrow {
  width: 100%;
  max-width: 900px;
  margin-left: auto;
  margin-right: auto;
}
.layout-narrow--sm {
  max-width: 860px;
}

/* 后台二级标签：与顶栏主色一致，避免默认蓝色割裂 */
.admin-page-tabs.el-tabs .el-tabs__header {
  margin: 0 0 20px;
}
.admin-page-tabs.el-tabs .el-tabs__nav-wrap::after {
  height: 1px;
  background-color: rgba(59, 130, 246, 0.24);
}
.admin-page-tabs.el-tabs .el-tabs__active-bar {
  height: 3px;
  border-radius: 2px 2px 0 0;
  background: linear-gradient(90deg, #06b6d4 0%, #3b82f6 100%);
}
.admin-page-tabs.el-tabs .el-tabs__item {
  color: #555;
  font-weight: 500;
  font-size: 15px;
  padding: 0 20px;
}
.admin-page-tabs.el-tabs .el-tabs__item:hover {
  color: #2563eb;
}
.admin-page-tabs.el-tabs .el-tabs__item.is-active {
  color: #2563eb;
  font-weight: 600;
}

.nav { display: flex; gap: 4px; align-items: center; }

.nav .el-button.is-text {
  color: #555;
  font-size: 15px;
  font-weight: 500;
  padding: 8px 14px;
  border-radius: 8px;
  transition: all 0.2s;
}
.nav .el-button.is-text:hover {
  color: #2563eb;
  background: rgba(6, 182, 212, 0.12);
}

.nav .el-button--primary {
  background: linear-gradient(135deg, #38bdf8 0%, #c4b5fd 100%) !important;
  border: none !important;
  border-radius: 20px !important;
  padding: 8px 22px !important;
  font-weight: 600;
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.35);
  transition: all 0.2s !important;
}
.nav .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 24px rgba(59, 130, 246, 0.45) !important;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #2563eb;
  font-weight: 600;
  font-size: 14px;
  padding: 7px 14px;
  border-radius: 20px;
  border: 1.5px solid rgba(6, 182, 212, 0.3);
  transition: all 0.2s;
}
.user-info:hover {
  background: rgba(6, 182, 212, 0.1);
  border-color: rgba(37, 99, 235, 0.45);
}

/* ===== 全局 filter-bar ===== */
.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 28px;
  align-items: center;
  flex-wrap: wrap;
  padding: 18px 24px;
  background: white;
  border-radius: 14px;
  box-shadow: 0 2px 16px rgba(0,0,0,0.06);
  border: 1px solid rgba(59, 130, 246, 0.2);
}

/* ===== 全局 radio-button ===== */
.el-radio-button__inner {
  border-radius: 20px !important;
  font-weight: 500;
  transition: all 0.2s !important;
}
.el-radio-button__original-radio:checked + .el-radio-button__inner {
  background: linear-gradient(135deg, #38bdf8 0%, #c4b5fd 100%) !important;
  border-color: #38bdf8 !important;
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.35) !important;
}

/* ===== 全局分页 ===== */
.el-pagination .el-pager li {
  border-radius: 8px !important;
  font-weight: 500;
  transition: all 0.2s !important;
}
.el-pagination .el-pager li.is-active {
  background: linear-gradient(135deg, #38bdf8 0%, #c4b5fd 100%) !important;
  color: white !important;
}
.el-pagination button {
  border-radius: 8px !important;
  transition: all 0.2s !important;
}
.el-pagination button:hover { color: #2563eb !important; }

/* ===== 全局 el-card ===== */
.el-card {
  border-radius: 14px !important;
  border: 1px solid rgba(59, 130, 246, 0.18) !important;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06) !important;
  transition: all 0.3s cubic-bezier(0.4,0,0.2,1) !important;
}
.el-card:hover {
  box-shadow: 0 12px 32px rgba(59, 130, 246, 0.22) !important;
  transform: translateY(-4px);
}

/* ===== 全局 el-input ===== */
.el-input__wrapper {
  border-radius: 10px !important;
  box-shadow: 0 0 0 1px #e4e7ed inset !important;
  transition: all 0.2s !important;
}
.el-input__wrapper:hover { box-shadow: 0 0 0 1px rgba(6, 182, 212, 0.6) inset !important; }
.el-input__wrapper.is-focus { box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.35) inset !important; }

/* ===== 全局 el-tag ===== */
.el-tag {
  border-radius: 10px !important;
  font-weight: 500;
}

/* ===== 全局 el-empty ===== */
.el-empty { padding: 60px 0; }

/* ===== 分页容器 ===== */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  padding: 16px;
}
</style>
