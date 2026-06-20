# 电影资讯和购票系统 - 前端

基于 Vue 3 + Vite + Element Plus 的电影购票系统前端应用

## 技术栈

- **框架**: Vue 3.4
- **构建工具**: Vite 5.1
- **UI组件库**: Element Plus 2.6
- **路由**: Vue Router 4.3
- **状态管理**: Pinia 2.1
- **HTTP客户端**: Axios 1.6

## 项目结构

```
movie-frontend/
├── public/                    # 静态资源
├── src/
│   ├── api/                  # API接口
│   ├── assets/               # 资源文件
│   ├── components/           # 公共组件
│   ├── router/               # 路由配置
│   │   └── index.js
│   ├── stores/               # Pinia状态管理
│   ├── utils/                # 工具函数
│   │   └── request.js        # Axios封装
│   ├── views/                # 页面组件
│   │   ├── Home.vue          # 首页
│   │   ├── Login.vue         # 登录页
│   │   ├── Movies.vue        # 电影列表
│   │   ├── MovieDetail.vue   # 电影详情
│   │   ├── Cinemas.vue       # 影院列表
│   │   ├── Orders.vue        # 订单列表
│   │   └── admin/            # 管理后台
│   ├── App.vue               # 根组件
│   └── main.js               # 入口文件
├── index.html                # HTML模板
├── vite.config.js            # Vite配置
└── package.json              # 依赖配置
```

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问: http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

### 4. 预览生产构建

```bash
npm run preview
```

## 功能模块

### 用户端

- **首页**: 系统介绍和快速入口
- **电影列表**: 浏览热映和即将上映的电影
- **电影详情**: 查看电影详细信息、评分、评论
- **影院列表**: 查找附近影院
- **场次选择**: 选择观影场次
- **在线选座**: 可视化选座界面
- **订单管理**: 查看订单、支付、退票
- **个人中心**: 个人信息管理

### 管理端

- **用户管理**: 用户列表、启用/禁用
- **电影管理**: 电影增删改查、上下架
- **影院管理**: 影院审核、信息管理
- **资讯管理**: 发布电影资讯
- **数据统计**: 票房统计、热门电影排行

## 开发规范

### 组件命名

- 页面组件使用 PascalCase: `MovieDetail.vue`
- 公共组件使用 PascalCase: `MovieCard.vue`

### API调用

```javascript
import request from '@/utils/request'

// GET请求
const getMovies = () => {
  return request.get('/movies', { params: { page: 1 } })
}

// POST请求
const login = (data) => {
  return request.post('/login', data)
}
```

### 路由跳转

```javascript
// 编程式导航
router.push('/movies')
router.push({ name: 'MovieDetail', params: { id: 1 } })

// 声明式导航
<router-link to="/movies">电影</router-link>
```

## 环境变量

创建 `.env.development` 和 `.env.production` 文件配置不同环境的变量：

```bash
# .env.development
VITE_API_BASE_URL=http://localhost:8080/api

# .env.production
VITE_API_BASE_URL=https://api.example.com
```

## 注意事项

1. 所有API请求需要在请求头中携带JWT令牌
2. 令牌存储在localStorage中，key为'token'
3. 401错误会自动跳转到登录页
4. 使用Element Plus的消息提示组件显示操作结果

## 浏览器支持

- Chrome >= 87
- Firefox >= 78
- Safari >= 14
- Edge >= 88

## 联系方式

如有问题，请提交Issue或联系开发团队。
