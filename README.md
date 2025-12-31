# 图书馆管理系统

## 项目简介

图书馆管理系统是一个基于Spring Boot + Vue 3的前后端分离应用，用于管理高校图书馆的图书借阅、归还、用户管理等核心业务。

## 技术栈

### 后端
- Spring Boot 2.7.18
- Spring Data JPA
- Spring Security
- JWT 认证
- MySQL 8.0

### 前端
- Vue 3 + TypeScript
- Vite
- Element Plus
- Axios
- Vue Router

## 环境要求

- Java 8+
- Maven 3.6+
- Node.js 14+
- MySQL 8.0+

## 项目结构

```
Library_Management/
├── backend/           # 后端Spring Boot项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/library/  # 后端核心代码
│   │       └── resources/        # 配置文件
│   └── pom.xml                    # Maven依赖
├── frontend/          # 前端Vue 3项目
│   ├── src/
│   │   ├── components/           # Vue组件
│   │   ├── views/                # 页面视图
│   │   ├── api/                  # API请求
│   │   ├── router/               # 路由配置
│   │   └── App.vue               # 根组件
│   └── package.json              # npm依赖
└── README.md           # 项目说明文档
```

## 运行说明

### 1. 数据库准备

1. 创建数据库：
   ```sql
   CREATE DATABASE library_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. 配置数据库连接：
   - 编辑后端配置文件：`backend/src/main/resources/application.properties`
   - 修改数据库用户名和密码：
     ```properties
     spring.datasource.username=your_username
     spring.datasource.password=your_password
     ```

### 2. 后端启动

1. 进入后端目录：
   ```bash
   cd backend
   ```

2. 安装依赖：
   ```bash
   mvn clean install
   ```

3. 启动后端服务：
   ```bash
   mvn spring-boot:run
   ```

4. 后端服务将在 `http://localhost:8080` 启动

### 3. 前端启动

1. 进入前端目录：
   ```bash
   cd frontend
   ```

2. 安装依赖：
   ```bash
   npm install
   ```

3. 启动前端服务：
   ```bash
   npm run dev
   ```

4. 前端服务将在 `http://localhost:5173` 启动

### 4. 访问系统

1. 打开浏览器，访问 `http://localhost:5173`
2. 使用以下默认账号登录：
   - 管理员账号：admin / admin123
   - 普通用户账号：user / user123

## 核心功能

### 用户管理
- 用户注册
- 用户登录
- 个人信息管理
- 角色权限控制

### 图书管理
- 图书录入
- 图书查询
- 图书搜索
- 库存管理

### 借阅管理
- 图书借阅
- 图书归还
- 借阅记录查询

## API文档

后端API接口文档可通过以下方式访问：
- 接口路径：`http://localhost:8080/api`
- 主要接口：
  - 用户接口：`/api/users/*`
  - 图书接口：`/api/books/*`
  - 借阅接口：`/api/borrow/*`

## 测试

### 后端单元测试

进入后端目录，执行测试命令：
```bash
mvn test
```

### 前端测试

进入前端目录，执行测试命令：
```bash
npm test
```

## 部署

### 后端部署

1. 打包后端项目：
   ```bash
   mvn clean package -DskipTests
   ```

2. 运行打包后的jar文件：
   ```bash
   java -jar target/library-management-0.0.1-SNAPSHOT.jar
   ```

### 前端部署

1. 打包前端项目：
   ```bash
   npm run build
   ```

2. 将dist目录下的文件部署到Nginx或其他静态文件服务器

## 常见问题

1. **数据库连接失败**：
   - 检查数据库服务是否启动
   - 检查application.properties中的数据库配置是否正确

2. **前端无法访问后端接口**：
   - 检查后端服务是否正常启动
   - 检查CORS配置是否允许跨域访问

3. **登录失败**：
   - 检查账号密码是否正确
   - 检查JWT令牌是否有效

## 联系方式

如有问题，请联系：
- 项目仓库：https://github.com/era728/Library_Management/tree/master

## 许可证

MIT License
