# 项目概述

这是一个基于 Spring Boot 3.4.4 和 Spring AI 的图书管理系统。该项目使用 Java 21 构建，集成了 OpenAI API，实现了完整的图书管理功能，包括图书管理、用户管理、借阅管理和分类管理。

## 技术栈

- **框架**: Spring Boot 3.4.4
- **语言**: Java 21
- **构建工具**: Maven
- **数据访问**: Spring Data JPA
- **数据库**: H2（内存数据库）
- **AI 集成**: Spring AI 1.0.0-M6 (OpenAI)
- **工具库**: Lombok
- **验证**: Jakarta Validation
- **测试框架**: JUnit 5

## 项目结构

```
ai/
├── src/
│   ├── main/
│   │   ├── java/com/jimmy/ai/
│   │   │   ├── AiApplication.java           # 主应用程序入口
│   │   │   ├── controller/                   # REST API 控制器层
│   │   │   │   ├── BookController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── CategoryController.java
│   │   │   │   └── BorrowController.java
│   │   │   ├── service/                      # 业务逻辑层
│   │   │   │   ├── BookService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── CategoryService.java
│   │   │   │   └── BorrowService.java
│   │   │   ├── repository/                   # 数据访问层
│   │   │   │   ├── BookRepository.java
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   └── BorrowRecordRepository.java
│   │   │   └── model/                        # 实体类
│   │   │       ├── Book.java
│   │   │       ├── User.java
│   │   │       ├── Category.java
│   │   │       └── BorrowRecord.java
│   │   └── resources/
│   │       ├── application.properties        # 应用配置文件
│   │       ├── static/                       # 静态资源目录
│   │       └── templates/                    # 模板目录
│   └── test/
│       └── java/com/jimmy/ai/
│           └── AiApplicationTests.java      # 测试类
└── pom.xml                                    # Maven 构建配置
```

## 核心功能

### 1. 图书管理
- 图书的增删改查
- 图书搜索（按书名、作者、ISBN、分类）
- 可借阅图书查询
- 库存管理

### 2. 用户管理
- 用户的增删改查
- 用户名、邮箱唯一性验证
- 用户借阅记录查询

### 3. 分类管理
- 图书分类的增删改查
- 分类与图书的关联

### 4. 借阅管理
- 借书功能（自动计算归还日期）
- 还书功能
- 逾期记录查询
- 用户借阅历史查询

## 构建和运行

### 前置条件

- JDK 21 或更高版本
- Maven（或使用 IDE 内置的 Maven）
- IntelliJ IDEA（推荐）

### Maven 常用命令

```bash
# 编译项目
mvn compile

# 运行应用程序
mvn spring-boot:run

# 运行测试
mvn test

# 打包项目
mvn package

# 清理构建产物
mvn clean

# 跳过测试打包
mvn clean package -DskipTests
```

### 在 IntelliJ IDEA 中运行

1. **打开项目**
   - 启动 IntelliJ IDEA
   - 选择 `File` → `Open`
   - 选择项目目录

2. **等待依赖下载**
   - IDEA 会自动识别 Maven 项目
   - 等待右下角进度条完成

3. **运行应用**
   - 找到 `AiApplication.java`
   - 右键点击 → `Run 'AiApplication.main()'`

## 配置说明

应用程序配置文件位于 `src/main/resources/application.properties`：

```properties
spring.application.name=ai

# H2 数据库配置
spring.datasource.url=jdbc:h2:mem:library
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA 配置
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# H2 控制台（调试用）
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

如需配置 OpenAI API，请添加以下配置：

```properties
spring.ai.openai.api-key=your-api-key
spring.ai.openai.chat.options.model=gpt-4
```

## REST API 端点

### 分类管理 (`/api/categories`)
- `GET /api/categories` - 获取所有分类
- `GET /api/categories/{id}` - 获取指定分类
- `POST /api/categories` - 创建分类
- `PUT /api/categories/{id}` - 更新分类
- `DELETE /api/categories/{id}` - 删除分类

### 用户管理 (`/api/users`)
- `GET /api/users` - 获取所有用户
- `GET /api/users/{id}` - 获取指定用户
- `GET /api/users/username/{username}` - 按用户名查询
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户

### 图书管理 (`/api/books`)
- `GET /api/books` - 获取所有图书
- `GET /api/books/{id}` - 获取指定图书
- `GET /api/books/search?keyword=xxx` - 搜索图书
- `GET /api/books/title?title=xxx` - 按书名查询
- `GET /api/books/author?author=xxx` - 按作者查询
- `GET /api/books/category?categoryName=xxx` - 按分类查询
- `GET /api/books/available` - 获取可借阅图书
- `POST /api/books` - 添加图书
- `PUT /api/books/{id}` - 更新图书
- `DELETE /api/books/{id}` - 删除图书

### 借阅管理 (`/api/borrow`)
- `GET /api/borrow` - 获取所有借阅记录
- `GET /api/borrow/{id}` - 获取指定借阅记录
- `GET /api/borrow/user/{userId}` - 获取用户的借阅记录
- `GET /api/borrow/user/{userId}/active` - 获取用户当前借阅中的图书
- `GET /api/borrow/overdue` - 获取逾期记录
- `POST /api/borrow?userId=xxx&bookId=xxx&borrowDays=30` - 借书（borrowDays 可选，默认30天）
- `PUT /api/borrow/{id}/return` - 还书
- `DELETE /api/borrow/{id}` - 删除借阅记录

### H2 数据库控制台
- 访问地址: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:library`
- 用户名: `sa`
- 密码: (空)

## 开发规范

### 架构层次

项目采用典型的三层架构：

1. **Controller 层**: 处理 HTTP 请求和响应，使用 `@RestController` 注解
2. **Service 层**: 实现业务逻辑，使用 `@Service` 注解
3. **Repository 层**: 数据访问，继承 `JpaRepository` 接口
4. **Model 层**: 数据实体，使用 JPA 注解和 Lombok

### 编码风格

- 遵循 Java 标准命名约定
- 使用 Spring Boot 最佳实践
- 依赖注入使用构造函数注入
- 使用 Lombok 减少样板代码（`@Data`, `@RequiredArgsConstructor`, `@AllArgsConstructor` 等）
- 控制器方法返回 `ResponseEntity` 以支持自定义 HTTP 状态码
- Service 层方法添加 `@Transactional` 确保事务一致性
- 使用 Jakarta Validation 进行参数校验

### 异常处理

- Service 层抛出 `RuntimeException` 并附带描述性消息
- Controller 层自动将异常转换为 HTTP 错误响应
- 关键业务操作前进行数据验证（如库存检查、唯一性检查）

### 测试

- 使用 JUnit 5 进行单元测试
- 使用 Spring Boot Test 进行集成测试
- 测试类放在 `src/test/java` 目录下
- 主测试类 `AiApplicationTests` 验证 Spring 上下文加载

## 主要依赖

- `spring-boot-starter-web`: RESTful Web 应用程序支持
- `spring-boot-starter-data-jpa`: JPA 数据访问支持
- `spring-boot-starter-validation`: 数据验证支持
- `spring-boot-starter-test`: 测试支持
- `spring-ai-openai-spring-boot-starter`: OpenAI 集成
- `h2`: H2 内存数据库
- `lombok`: 简化 Java 代码的工具库

## 扩展建议

1. **数据库迁移**: 考虑使用 Flyway 或 Liquibase 管理数据库版本
2. **身份认证**: 添加 Spring Security 实现用户登录和权限管理
3. **文档生成**: 集成 Swagger/SpringDoc 自动生成 API 文档
4. **日志记录**: 完善日志记录和监控
5. **单元测试**: 为 Service 层和 Repository 层编写完整的单元测试
6. **集成测试**: 编写端到端的集成测试
7. **AI 功能**: 利用 Spring AI 实现智能推荐、图书摘要生成等功能
8. **前端界面**: 开发 Web 前端或移动应用