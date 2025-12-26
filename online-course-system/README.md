# 在线课程管理系统

> 云南大学软件学院 - 数据库系统设计及国产数据库系统 期末大作业

## 项目简介

本系统是一个完整的在线教育平台，用于管理课程、教师、学生以及课程安排等信息。系统支持三种用户角色：学生、教师和管理员，各角色拥有不同的功能权限。

## 技术栈

### 后端
- **框架**: Spring Boot 3.2.0
- **构建工具**: Maven
- **ORM**: MyBatis-Plus 3.5.4
- **安全**: Spring Security + JWT
- **数据库**: MySQL 8.0+
- **缓存**: Redis
- **API文档**: Knife4j (Swagger)

### 前端
- **框架**: Vue 3.4
- **构建工具**: Vite 5
- **状态管理**: Pinia
- **UI组件**: Element Plus
- **CSS框架**: TailwindCSS
- **HTTP客户端**: Axios

## 项目结构

```
online-course-system/
├── backend/                    # 后端项目
│   ├── src/main/java/com/onlinecourse/
│   │   ├── common/            # 通用类
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── dto/               # 数据传输对象
│   │   ├── entity/            # 实体类
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── security/          # 安全相关
│   │   └── service/           # 服务层
│   ├── src/main/resources/
│   │   └── application.yml    # 配置文件
│   └── pom.xml                # Maven配置
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── layouts/           # 布局组件
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # Pinia状态管理
│   │   ├── utils/             # 工具函数
│   │   └── views/             # 页面组件
│   ├── package.json           # NPM配置
│   └── vite.config.js         # Vite配置
└── database/                   # 数据库脚本
    └── schema.sql             # 建表语句
```

## 功能模块

### 1. 用户管理
- 用户注册与登录
- 个人信息维护
- 教师认证申请与审核
- 账户状态管理（冻结/解冻）

### 2. 课程管理
- 课程创建与编辑
- 章节和课时管理
- 教学资源上传（视频、文档、PPT等）
- 课程审核与发布

### 3. 课程选修
- 课程浏览与搜索
- 课程报名（支付模拟）
- 学习进度跟踪
- 课程完成记录

### 4. 作业考试
- 作业/考试创建
- 题目管理（选择题、填空题、问答题）
- 学生作答提交
- 教师批改评分

### 5. 讨论区
- 发帖交流
- 回复互动
- 公告发布
- 帖子置顶

### 6. 统计报表
- 管理员仪表盘
- 教师数据概览
- 课程统计分析

## 数据库设计

### 主要数据表
| 表名 | 说明 |
|------|------|
| user | 用户表 |
| category | 课程分类表 |
| course | 课程表 |
| chapter | 章节表 |
| lesson | 课时/资源表 |
| enrollment | 课程报名表 |
| learning_progress | 学习进度表 |
| assignment | 作业/考试表 |
| question | 题目表 |
| submission | 作业提交表 |
| discussion | 讨论区帖子表 |

### ER图关系
- User (1) → (N) Course (教师创建课程)
- User (N) ← → (N) Course (学生报名课程，通过Enrollment关联)
- Course (1) → (N) Chapter → (N) Lesson
- Course (1) → (N) Assignment → (N) Question
- Course (1) → (N) Discussion

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis (可选)
- Maven 3.8+

### 1. 数据库初始化

```bash
# 登录MySQL
mysql -u root -p

# 执行建表脚本
source /path/to/online-course-system/database/schema.sql
```

### 2. 后端启动

```bash
cd backend

# 修改数据库配置
# 编辑 src/main/resources/application.yml
# 修改 spring.datasource.url, username, password

# 编译运行
mvn spring-boot:run
```

后端服务启动于 http://localhost:8080

### 3. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务启动于 http://localhost:3000

### 4. 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 教师 | teacher1 | teacher123 |
| 学生 | student1 | student123 |

## API文档

启动后端后访问：http://localhost:8080/doc.html

## 项目截图

### 首页
- 课程展示
- 分类导航
- 平台特色

### 课程详情
- 课程信息
- 章节目录
- 讨论区

### 学习中心（学生）
- 我的课程
- 学习进度
- 作业考试

### 教学中心（教师）
- 课程管理
- 内容编辑
- 学员管理

### 管理后台（管理员）
- 数据概览
- 用户管理
- 审核管理

## 注意事项

1. 请确保MySQL和Redis服务已启动
2. 如不使用Redis，可在application.yml中禁用
3. 文件上传默认保存在项目根目录的uploads文件夹
4. 生产环境请修改JWT密钥和数据库密码

## 项目成员及分工

| 序号 | 学号 | 姓名 | 工作内容 | 工作量(%) |
|------|------|------|----------|-----------|
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |
| 4 | | | | |
| 5 | | | | |

## 参考资料

1. Spring Boot官方文档: https://spring.io/projects/spring-boot
2. Vue 3官方文档: https://vuejs.org/
3. Element Plus: https://element-plus.org/
4. MyBatis-Plus: https://baomidou.com/

## License

MIT License
