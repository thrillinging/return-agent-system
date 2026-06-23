# 快速启动指南

## 系统要求

- **Java**: JDK 8+
- **Node.js**: v12+
- **Maven**: 3.6+
- **MySQL**: 5.7+ (可选，默认使用H2内存数据库)

## 一分钟快速启动

### 第一步: 启动后端 (终端1)

```bash
cd backend
mvn clean compile
mvn spring-boot:run
```

预期输出:
```
2026-06-22 10:00:00 INFO - Started ReturnAgentApplication
Server started on port 8080
```

### 第二步: 启动前端 (终端2)

```bash
cd frontend
npm install
npm run serve
```

预期输出:
```
  App running at:
  - Local:   http://localhost:8081
```

### 第三步: 打开浏览器

访问 **http://localhost:8081**

## 测试

### 测试场景1: 正常退货（应该批准）

```
1. 选择订单: ORD-001
2. 原因: 穿了一次不合脚
3. 状态: 穿过
4. 点击 [提交申请]
```

**期望结果**: ✅ 批准，退款¥599

### 测试场景2: 超期退货（应该拒绝）

```
1. 选择订单: ORD-003
2. 原因: 穿不了
3. 状态: 穿过
4. 点击 [提交申请]
```

**期望结果**: ❌ 拒绝，已超过7天

### 测试场景3: 质量问题（特殊处理）

```
1. 选择订单: ORD-002
2. 原因: 质量问题，线头散开
3. 状态: 穿过
4. 点击 [提交申请]
```

**期望结果**: ✅ 批准，退款¥159.2（打8折）

## 常见问题

### Q1: 前端无法连接后端

**症状**: 提交表单时出现网络错误

**解决**:
```bash
# 确保后端已启动
curl http://localhost:8080/api/returns/health

# 应该返回:
# {"code":200,"message":"系统运行正常"}
```

### Q2: 端口已被占用

**症状**: `Address already in use`

**解决**:
```bash
# 修改后端端口 (backend/src/main/resources/application.properties)
server.port=8090

# 修改前端端口
cd frontend
npm run serve -- --port 8091
```

### Q3: npm install 很慢

**解决**:
```bash
# 使用国内镜像
npm config set registry https://registry.npmmirror.com
npm install
```

### Q4: Maven 依赖下载失败

**解决**: 修改 `backend/pom.xml` 添加阿里云镜像
```xml
<repositories>
    <repository>
        <id>aliyun</id>
        <url>http://maven.aliyun.com/nexus/content/groups/public</url>
    </repository>
</repositories>
```

## 生产部署

### 后端部署

```bash
cd backend

# 打包
mvn clean package

# 运行
java -jar target/return-agent-system-1.0.0.jar
```

### 前端部署

```bash
cd frontend

# 构建
npm run build

# 将 dist 文件夹上传到服务器
# 配置 Nginx 反向代理
```

**Nginx 配置示例**:
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://backend-server:8080/api;
        proxy_set_header Host $host;
    }
}
```

## 数据库配置

### 使用 MySQL（默认使用 H2 内存数据库）

1. 创建数据库
```sql
CREATE DATABASE return_agent_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改 `backend/src/main/resources/application.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/return_agent_db?useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

3. 重启后端
```bash
mvn spring-boot:run
```

## 查看数据库

### H2 数据库控制台

访问: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:testdb`
- 用户名: `sa`
- 密码: (留空)

## 项目结构

```
return-agent-system/
├── backend/                    # Spring Boot 后端
│   ├── pom.xml
│   ├── src/main/java/com/returns/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── model/
│   │   ├── repository/
│   │   └── config/
│   └── src/main/resources/
│       └── application.properties
│
└── frontend/                   # Vue 前端
    ├── package.json
    ├── src/
    │   ├── views/
    │   ├── router/
    │   ├── api/
    │   └── App.vue
    └── public/
        └── index.html
```

## 更多帮助

- [Spring Boot 文档](https://spring.io/projects/spring-boot)
- [Vue.js 文档](https://vuejs.org/)
- [iView 组件库](https://www.iviewui.com/)

---

**祝你开发愉快！🚀**