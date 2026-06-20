<template>
  <el-header>
    <div class="header-content">
      <div class="header-left">
        <h1 @click="router.push('/')">🎬 影乐淘</h1>
        <div v-if="showCityPicker" class="header-city">
          <el-select
            v-model="selectedRegion"
            class="header-city-select"
            filterable
            clearable
            placeholder="全国"
            :loading="cityDataLoading"
          >
            <el-option-group
              v-for="[prov, names] in groupedRegions"
              :key="prov"
              :label="prov"
            >
              <el-option v-for="name in names" :key="name" :label="name" :value="name" />
            </el-option-group>
          </el-select>
          <el-button
            type="danger"
            plain
            size="small"
            class="header-locate-btn"
            :loading="locating"
            title="定位到当前城市"
            @click="requestLocation"
          >
            <el-icon><Position /></el-icon>
            <span class="header-locate-text">定位</span>
          </el-button>
        </div>
      </div>
      <div class="nav">
        <el-button
          text
          class="nav-link"
          :class="{ 'nav-link--active': navMatch('home') }"
          @click="router.push('/')"
        >首页</el-button>
        <el-button
          text
          class="nav-link"
          :class="{ 'nav-link--active': navMatch('movies') }"
          @click="router.push('/movies')"
        >电影</el-button>
        <el-button
          text
          class="nav-link"
          :class="{ 'nav-link--active': navMatch('cinemas') }"
          @click="router.push('/cinemas')"
        >影院</el-button>
        <el-button
          text
          class="nav-link"
          :class="{ 'nav-link--active': navMatch('news') }"
          @click="router.push('/news')"
        >影讯</el-button>
        <el-button
          text
          class="nav-link"
          :class="{ 'nav-link--active': navMatch('orders') }"
          @click="goOrders"
        >我的订单</el-button>
        <el-button
          text
          class="nav-link"
          :class="{ 'nav-link--active': navMatch('wishes') }"
          @click="goWishes"
        >我的想看</el-button>
        <template v-if="!isLoggedIn">
          <el-button
            type="primary"
            class="nav-link nav-link--cta"
            :class="{ 'nav-link--active': navMatch('login') }"
            @click="router.push('/login')"
          >登录</el-button>
        </template>
        <template v-else>
          <el-dropdown @command="onCommand">
            <span class="user-info">
              <el-avatar :src="normalizeAvatarSrc(userInfo?.avatar)" :size="24">
                {{ displayName.slice(0, 1) }}
              </el-avatar>
              {{ displayName }}
              <el-tag v-if="adminBadgeLabel" size="small" type="danger" effect="light" class="admin-badge">
                {{ adminBadgeLabel }}
              </el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item v-if="userInfo?.role === 2" command="admin-cinema">影院后台管理</el-dropdown-item>
                <el-dropdown-item v-if="userInfo?.role === 3" command="admin-system">系统后台管理</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Position } from '@element-plus/icons-vue'
import { useSiteRegion } from '@/composables/useSiteRegion'
import { clearUserRuntimeCache } from '@/utils/userSession'
import { onUserInfoChanged } from '@/utils/userInfoEvent'
import { normalizeAvatarSrc } from '@/utils/avatar'

const {
  groupedRegions,
  selectedRegion,
  locating,
  ensureSiteRegionLoaded,
  requestLocation
} = useSiteRegion()

const cityDataLoading = ref(false)

const router = useRouter()
const route = useRoute()

const showCityPicker = computed(
  () => !route.path.startsWith('/admin') && route.path !== '/login'
)

onMounted(async () => {
  if (!showCityPicker.value) return
  cityDataLoading.value = true
  try {
    await ensureSiteRegionLoaded()
  } catch {
    /* 列表页等会再次 ensure */
  } finally {
    cityDataLoading.value = false
  }
})

/** 当前路由对应主导航高亮（含详情页、选座等子流程） */
const navMatch = (key) => {
  const p = route.path
  switch (key) {
    case 'home':
      return p === '/'
    case 'movies':
      return (
        p.startsWith('/movies') ||
        p.startsWith('/schedules') ||
        p.startsWith('/seats')
      )
    case 'cinemas':
      return p.startsWith('/cinemas')
    case 'news':
      return p.startsWith('/news')
    case 'orders':
      return p.startsWith('/orders')
    case 'login':
      return p === '/login'
    case 'admin':
      return p.startsWith('/admin/cinema') || p.startsWith('/admin/system')
    case 'wishes':
      return p.startsWith('/wishes')
    default:
      return false
  }
}

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

const userInfoTick = ref(0)
let offUserInfoChanged = null

onMounted(() => {
  offUserInfoChanged = onUserInfoChanged(() => {
    userInfoTick.value += 1
  })
})

onBeforeUnmount(() => {
  if (offUserInfoChanged) offUserInfoChanged()
  offUserInfoChanged = null
})

const userInfo = computed(() => {
  void route.fullPath
  void userInfoTick.value
  try {
    const str = localStorage.getItem('userInfo')
    return str ? JSON.parse(str) : null
  } catch {
    return null
  }
})

const isAdmin = computed(() => [2, 3].includes(userInfo.value?.role))

const displayName = computed(() => {
  void route.fullPath
  void userInfoTick.value
  return userInfo.value?.nickname || localStorage.getItem('username') || '用户'
})

const adminBadgeLabel = computed(() => {
  const role = userInfo.value?.role
  if (role === 2) return '影院管理员'
  if (role === 3) return '系统管理员'
  return ''
})

const goOrders = () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/orders')
}

const goWishes = () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/wishes')
}

const onCommand = (cmd) => {
  if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'admin-cinema') router.push('/admin/cinema')
  else if (cmd === 'admin-system') router.push('/admin/system')
  else if (cmd === 'logout') {
    clearUserRuntimeCache()
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('userInfo')
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
  flex-shrink: 0;
}

.header-city {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-city-select {
  width: 118px;
}

.header-city-select :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.header-locate-btn {
  flex-shrink: 0;
}

.header-locate-text {
  margin-left: 2px;
}

@media (max-width: 720px) {
  .header-locate-text {
    display: none;
  }
  .header-city-select {
    width: 96px;
  }
}

.nav-link {
  position: relative;
}

.nav :deep(.nav-link.nav-link--active.el-button.is-text) {
  color: #2563eb;
  font-weight: 600;
}

.nav :deep(.nav-link.nav-link--active.el-button.is-text::after) {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 6px;
  transform: translateX(-50%);
  width: 22px;
  height: 3px;
  border-radius: 2px;
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
}

.nav :deep(.nav-link.nav-link--admin.nav-link--active) {
  box-shadow: 0 0 0 2px rgba(255, 255, 255, 0.85) inset;
}

.nav :deep(.nav-link.nav-link--cta.nav-link--active) {
  filter: brightness(1.05);
  box-shadow: 0 0 0 2px rgba(255, 255, 255, 0.35), 0 4px 14px rgba(102, 126, 234, 0.45);
}

.user-info {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.admin-badge {
  margin-left: 2px;
}
</style>
