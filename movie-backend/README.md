# 电影资讯和购票系统 - 后端

基于 Spring Boot 3.2 + MyBatis Plus + MySQL + Redis + JWT 的电影购票系统后端服务

## 技术栈

- **框架**: Spring Boot 3.2.3
- **JDK**: 17
- **数据库**: MySQL 8.0
- **ORM**: MyBatis Plus 3.5.5
- **缓存**: Redis
- **认证**: JWT (jjwt 0.12.5)
- **工具**: Hutool 5.8.25, Lombok

## 项目结构

```
movie-backend/
├── src/main/
│   ├── java/com/movie/
│   │   ├── MovieApplication.java          # 启动类
│   │   ├── common/                        # 通用类
│   │   │   └── Result.java               # 统一响应结果
│   │   ├── config/                        # 配置类
│   │   │   └── JwtProperties.java        # JWT配置
│   │   ├── controller/                    # 控制器
│   │   ├── entity/                        # 实体类
│   │   │   ├── User.java                 # 用户实体
│   │   │   └── Movie.java                # 电影实体
│   │   ├── mapper/                        # Mapper接口
│   │   ├── service/                       # 服务层
│   │   ├── dto/                          # 数据传输对象
│   │   ├── vo/                           # 视图对象
│   │   └── utils/                        # 工具类
│   │       └── JwtUtil.java              # JWT工具
│   └── resources/
│       ├── application.yml                # 配置文件
│       └── sql/
│           └── schema.sql                 # 数据库初始化脚本
└── pom.xml                                # Maven配置

```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 2. 数据库初始化

```bash
# 执行数据库初始化脚本
mysql -u root -p < src/main/resources/sql/schema.sql
```

### 3. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库和Redis连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/movie_system
    username: root
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
```

### 4. 启动项目

```bash
# 使用Maven启动
mvn spring-boot:run

# 或者打包后运行
mvn clean package
java -jar target/movie-backend-1.0.0.jar
```

启动成功后访问: http://localhost:8080/api

## 默认账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | 系统管理员 |
| 13800138000 | 123456 | 普通用户 |
| 13900139000 | 123456 | 普通用户 |

## API文档

详细的API接口文档请参考项目根目录下的 `电影资讯和购票系统API接口文档_最终版.docx`

### 主要功能模块

1. **通用模块**
   - 用户注册/登录
   - 个人信息管理
   - 消息通知

2. **用户模块**
   - 电影浏览与筛选
   - 影院查询
   - 场次排期查询
   - 在线选座
   - 订单管理
   - 退票申请

3. **影院管理员模块**
   - 影院信息管理
   - 影厅管理
   - 排期管理
   - 订单管理
   - 票房统计

4. **系统管理员模块**
   - 用户管理
   - 电影管理
   - 资讯管理
   - 影院审核
   - 数据统计

## 开发计划

- [x] 项目初始化
- [x] 数据库设计
- [x] JWT认证工具
- [ ] 用户登录注册接口
- [ ] 电影模块接口
- [ ] 影院模块接口
- [ ] 订单模块接口
- [ ] 管理后台接口

## 注意事项

1. 密码使用BCrypt加密存储
2. JWT令牌有效期为7天
3. 座位锁定时间为15分钟
4. 退票需在开场前1小时
5. 支付超时时间为15分钟

## 联系方式

如有问题，请提交Issue或联系开发团队。
