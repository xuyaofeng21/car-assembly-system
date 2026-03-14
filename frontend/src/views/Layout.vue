<template>
  <el-container class="layout-container">
    <el-aside :width="asideWidth" class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="logo" :class="{ compact: isCollapsed }">
        <el-icon size="24"><Setting /></el-icon>
        <span v-if="!isCollapsed" class="logo-text">车间管理系统</span>
      </div>

      <el-menu
        :default-active="$route.path"
        router
        class="sidebar-menu"
        :collapse="isCollapsed"
        background-color="transparent"
        text-color="#4E5969"
        active-text-color="#3370FF"
      >
        <el-menu-item
          v-for="item in menuItems"
          :key="item.path"
          :index="item.path"
          @click="handleMenuClick"
        >
          <el-icon>
            <component :is="item.icon" />
          </el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button
            class="collapse-btn"
            link
            @click="toggleCollapse"
            aria-label="切换导航栏折叠状态"
            :aria-expanded="String(!isCollapsed)"
          >
            <el-icon size="18"><Expand /></el-icon>
          </el-button>
          <h3>{{ $route.meta?.title || '汽车组装车间生产管理系统' }}</h3>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info" role="button" aria-label="用户菜单">
              <el-avatar :size="30" :icon="UserFilled" />
              <span class="username">{{ userStore.username || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <div class="page-container">
          <div class="page-shell">
            <router-view />
          </div>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled, ArrowDown, Setting, Expand } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isMobile = ref(false)
const isCollapsed = ref(false)

const asideWidth = computed(() => (isCollapsed.value ? '72px' : '224px'))

const menuItems = computed(() => {
  return route.matched[0]?.children?.filter(child => !child.meta?.hidden).map(child => ({
    path: '/' + child.path,
    title: child.meta?.title,
    icon: child.meta?.icon
  })) || []
})

const syncLayoutByScreen = () => {
  isMobile.value = window.innerWidth <= 992
  if (isMobile.value) {
    isCollapsed.value = true
  }
}

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleMenuClick = () => {
  if (isMobile.value) {
    isCollapsed.value = true
  }
}

const handleCommand = (command) => {
  switch (command) {
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
        ElMessage.success('退出成功')
        router.push('/login')
      })
      break
    case 'profile':
      ElMessage.info('个人中心功能开发中')
      break
    case 'settings':
      router.push('/settings')
      break
  }
}

onMounted(() => {
  syncLayoutByScreen()
  window.addEventListener('resize', syncLayoutByScreen)
})

onUnmounted(() => {
  window.removeEventListener('resize', syncLayoutByScreen)
})
</script>

<style scoped lang="scss">
.layout-container {
  min-height: 100vh;
  background: transparent;
}

.sidebar {
  background: var(--bg-sidebar);
  border-right: 1px solid var(--line-soft);
  transition: width 220ms ease;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    padding: 0 18px;
    color: #1f2329;
    border-bottom: 1px solid var(--line-soft);
    gap: 10px;

    &.compact {
      justify-content: center;
      padding: 0;
    }
  }

  .logo-text {
    font-size: 16px;
    font-weight: 700;
    letter-spacing: 0.2px;
  }

  .sidebar-menu {
    border-right: none;
    padding: 8px;
  }

  :deep(.el-menu-item) {
    height: 42px;
    margin: 4px 0;
    border-radius: 8px;
    color: #4e5969;
  }

  :deep(.el-menu-item:hover) {
    background: #f2f6ff;
    color: #3370ff;
  }

  :deep(.el-menu-item.is-active) {
    background: #e8f0ff;
    color: #3370ff;
    font-weight: 600;
  }
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px;
  background: #ffffff;
  border-bottom: 1px solid var(--line-soft);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;

  h3 {
    color: var(--text-primary);
    font-size: 17px;
    font-weight: 600;
  }
}

.collapse-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid var(--line-soft);
  color: var(--text-secondary);
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
  color: var(--text-primary);
}

.username {
  font-size: 14px;
  font-weight: 500;
}

.main-content {
  padding: 0;
  background: transparent;
}

@media (max-width: 992px) {
  .header {
    padding: 0 10px;
  }

  .header-left h3 {
    font-size: 15px;
  }

  .username {
    display: none;
  }
}
</style>
