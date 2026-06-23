# 🛍️ 电商退货智能体系统

## 项目简介

这是一个完整的**AI智能退货处理系统**，采用前后端分离架构：

- **后端**: Spring Boot 2.5.14 + JPA + H2/MySQL
- **前端**: Vue 2.6 + iView 组件库
- **运行环境**: JDK 8+

## 核心功能

✅ **6步智能体流程**
1. 意图识别（NLP）
2. 信息提取
3. 退货规则校验 ⭐ 核心
4. 退货单生成
5. 收货模拟
6. 退款处理

✅ **完整的业务规则**
- 7天无理由退货
- 超期质量问题特殊处理（打8折）
- 自动拒绝机制

✅ **用户友好的界面**
- iView组件美观界面
- 实时日志输出
- 退货单查询

## 项目结构

```
return-agent-system/
├── backend/                          # Spring Boot后端
│   ├── pom.xml                       # Maven配置
│   ├── src/main/java/com/returns/
│   │   ├── controller/
│   │   │   └── ReturnController.java
│   │   ├── model/
│   │   │   ├── Order.java
│   │   │   ├── ReturnRequest.java
│   │   │   └── ReturnStatus.java
│   │   ├── repository/
│   │   │   ├── OrderRepository.java
│   │   │   └── ReturnRequestRepository.java
│   │   ├── service/
│   │   │   └── ReturnAgentService.java
│   │   ├── config/
│   │   │   └── DataInitializer.java
│   │   └── ReturnAgentApplication.java
│   └── src/main/resources/
│       └── application.properties
│
├── frontend/                         # Vue前端
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── api/
│   │   │   └── returnService.js
│   │   ├── router/
│   │   │   └── index.js
│   │   ├── views/
│   │   │   ├── ReturnForm.vue
│   │   │   └── ReturnList.vue
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vue.config.js
│
└── README.md                        # 本文件
```

## 快速开始

### 环境要求

- **Java**: JDK 8+
- **Node.js**: v12+
- **Maven**: 3.6+
- **MySQL**: 5.7+ (可选，默认使用H2)

### 后端启动

```bash
cd backend
mvn clean compile
mvn spring-boot:run
```

后端将运行在 **http://localhost:8080/api**

#### H2数据库控制台
访问 http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:testdb
- 用户名: sa
- 密码: (留空)

### 前端启动

```bash
cd frontend
npm install
npm run serve
```

前端将运行在 **http://localhost:8081**

## 测试场景

### 场景1: 正常退货（应该批准）

| 字段 | 值 |
|------|----|
| 订单 | ORD-001 (跑步鞋 - 2026-06-21收货) |
| 原因 | 穿了一次不合脚 |
| 状态 | 穿过 |
| **结果** | ✅ 批准，退款 ¥599 |

### 场景2: 超期退货（应该拒绝）

| 字段 | 值 |
|------|----|
| 订单 | ORD-003 (短裤 - 2026-04-12收货) |
| 原因 | 穿不了 |
| 状态 | 穿过 |
| **结果** | ❌ 拒绝（已收货超过7天） |

### 场景3: 质量问题（特殊处理）

| 字段 | 值 |
|------|----|
| 订单 | ORD-002 (T恤 - 2026-05-16收货) |
| 原因 | 质量问题，线头散开 |
| 状态 | 穿过 |
| **结果** | ✅ 批准，退款 ¥159.2 (打8折) |

## 技术栈详解

### 后端

- **Spring Boot 2.5.14**: 快速构建应用
- **Spring Data JPA**: ORM框架，简化数据库操作
- **H2 Database**: 内存数据库，开发无需配置
- **MySQL 8.0**: 生产环境数据库（可选）
- **Lombok**: 代码简化
- **FastJSON**: JSON处理

### 前端

- **Vue 2.6**: 渐进式框架
- **iView**: 企业级UI组件库
- **Axios**: HTTP客户端
- **Vue Router**: 路由管理

## 智能体核心逻辑

```
用户输入
   ↓
[第1步] 意图识别 → 识别用户想要退货
   ↓
[第2步] 信息提取 → 提取订单、原因等信息
   ↓
[第3步] 规则校验 → 检查是否符合退货政策 ⭐ 核心
   ├─ Rule 1: 7天内无条件退货
   ├─ Rule 2: 7-30天内质量问题可退（打8折）
   └─ Rule 3: 超过30天拒绝
   ↓
[第4步] 生成退货单 → 创建RET-xxx单号
   ↓
[第5步] 收货模拟 → 模拟仓库收货流程
   ↓
[第6步] 退款处理 → 提交退款请求
   ↓
完成
```

## 数据库设计

### orders 表

```sql
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(50) UNIQUE,
    product_name VARCHAR(255),
    product_sku VARCHAR(100),
    price DECIMAL(10, 2),
    order_date DATE,
    delivery_date DATE,
    refund_policy VARCHAR(100),
    description TEXT
);
```

### return_requests 表

```sql
CREATE TABLE return_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_id VARCHAR(50) UNIQUE,
    order_id VARCHAR(50),
    reason VARCHAR(500),
    condition VARCHAR(50),
    comments TEXT,
    status VARCHAR(50),
    refund_amount DECIMAL(10, 2),
    return_deadline DATE,
    return_address VARCHAR(500),
    tracking_number VARCHAR(100),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    received_date DATE,
    refund_date DATE,
    refund_transaction VARCHAR(100)
);
```

## API文档

### 提交退货申请

```http
POST /api/returns/submit
Content-Type: application/json

{
    "orderId": "ORD-001",
    "reason": "穿了一次不合脚",
    "condition": "穿过",
    "comments": "无"
}
```

**响应成功 (200)**:
```json
{
    "code": 200,
    "message": "退货申请成功",
    "data": {
        "returnId": "RET-20260622-0001",
        "orderId": "ORD-001",
        "status": "已批准",
        "refundAmount": 599.00,
        "returnDeadline": "2026-06-29",
        "trackingNumber": "ZTO123456789",
        "returnAddress": "北京中关村仓库..."
    }
}
```

**响应失败 (400)**:
```json
{
    "code": 400,
    "message": "超出退货期限"
}
```

### 健康检查

```http
GET /api/returns/health
```

**响应**:
```json
{
    "code": 200,
    "message": "系统运行正常",
    "timestamp": 1687425600000
}
```

## 配置说明

### Spring Boot 配置 (application.properties)

#### 开发环境（默认）
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
```

#### 生产环境（MySQL）
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/return_agent_db
spring.datasource.username=root
spring.datasource.password=123456
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

## 常见问题

### Q1: 前端无法连接后端
**A**: 确保后端运行在 http://localhost:8080/api，并检查跨域配置

### Q2: 端口被占用
**A**: 
```bash
# 修改后端端口
server.port=8090

# 修改前端端口
npm run serve -- --port 8091
```

### Q3: 如何使用MySQL？
**A**: 修改 backend/src/main/resources/application.properties，取消MySQL相关注释

### Q4: 如何部署到生产环境？
**A**: 
```bash
# 后端打包
cd backend
mvn clean package
java -jar target/return-agent-system-1.0.0.jar

# 前端构建
cd frontend
npm run build
# 将dist文件夹部署到服务器
```

## 开发指南

### 添加新的业务规则

编辑 `backend/src/main/java/com/returns/service/ReturnAgentService.java` 中的 `validateReturnPolicy()` 方法：

```java
public ReturnValidationResult validateReturnPolicy(ReturnRequest request) {
    // ... 现有规则 ...
    
    // 添加新规则
    if (someCondition) {
        return new ReturnValidationResult(
            true,  // 是否允许退货
            "规则描述",
            refundAmount
        );
    }
}
```

### 自定义前端界面

编辑 `frontend/src/views/ReturnForm.vue` 来修改表单界面

### 添加新的数据字段

1. 在 `backend/src/main/java/com/returns/model/ReturnRequest.java` 添加字段
2. 在 `frontend/src/views/ReturnForm.vue` 添加表单项
3. 在 `ReturnController.java` 中处理新字段

## 许可证

MIT License

## 支持

如有问题，请提交Issue或联系开发者。

---

**祝你开发愉快！🚀**