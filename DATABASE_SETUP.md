# 数据库设置说明

## 方式1：使用 MySQL 命令行工具

如果已经安装了 MySQL 并配置了环境变量，可以执行以下命令：

```bash
mysql -u root -p123456 < src/main/resources/schema.sql
```

## 方式2：使用 MySQL Workbench 或其他图形化工具

1. 打开 MySQL Workbench 或其他 MySQL 客户端
2. 连接到 MySQL 服务器（用户名：root，密码：123456）
3. 打开文件：`src/main/resources/schema.sql`
4. 执行该脚本

## 方式3：手动执行 SQL

逐个执行以下 SQL 语句：

### 1. 创建数据库
```sql
CREATE DATABASE IF NOT EXISTS library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library;
```

### 2. 创建分类表
```sql
CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3. 创建用户表
```sql
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 4. 创建图书表
```sql
CREATE TABLE IF NOT EXISTS book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(255) NOT NULL UNIQUE,
    quantity INT NOT NULL DEFAULT 0,
    category_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 5. 创建借阅记录表
```sql
CREATE TABLE IF NOT EXISTS borrow_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrow_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP NOT NULL,
    return_date TIMESTAMP NULL,
    returned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 6. 创建索引
```sql
CREATE INDEX idx_book_isbn ON book(isbn);
CREATE INDEX idx_book_title ON book(title);
CREATE INDEX idx_book_author ON book(author);
CREATE INDEX idx_book_category ON book(category_id);
CREATE INDEX idx_borrow_user ON borrow_record(user_id);
CREATE INDEX idx_borrow_book ON borrow_record(book_id);
CREATE INDEX idx_borrow_returned ON borrow_record(returned);
CREATE INDEX idx_borrow_due_date ON borrow_record(due_date);
```

### 7. 插入示例数据
```sql
INSERT INTO category (name, description) VALUES 
('计算机', '计算机科学与技术相关书籍'),
('文学', '文学小说、散文等'),
('历史', '历史类书籍'),
('科学', '自然科学类书籍'),
('艺术', '艺术类书籍');

INSERT INTO user (username, email) VALUES 
('张三', 'zhangsan@example.com'),
('李四', 'lisi@example.com'),
('王五', 'wangwu@example.com');

INSERT INTO book (title, author, isbn, quantity, category_id) VALUES 
('Java编程思想', 'Bruce Eckel', '9787111213826', 5, 1),
('Spring实战', 'Craig Walls', '9787115417305', 3, 1),
('红楼梦', '曹雪芹', '9787020002207', 8, 2),
('三国演义', '罗贯中', '9787020002191', 6, 2),
('史记', '司马迁', '9787101003048', 4, 3),
('时间简史', '史蒂芬·霍金', '9787535710675', 3, 4);
```

## 验证数据库

执行完成后，可以运行以下 SQL 验证：

```sql
USE library;
SHOW TABLES;
SELECT * FROM category;
SELECT * FROM user;
SELECT * FROM book;
```

## 注意事项

- 确保 MySQL 服务已启动
- 确保 root 用户的密码是 123456（如果不是，请修改 application.properties 中的密码）
- 数据库名称为：library
- 使用 utf8mb4 字符集以支持中文