# 智能询价系统 · Spring Boot 版

> 同一业务域的 **Java / Spring Boot** 实现：供应商、物料、询价单、报价单四类主数据管理，配合 Qdrant 向量检索与 Ollama 文本向量化。

这是「智能询价系统」的另一种技术实现。Python 版（FastAPI）是最终交付版本，功能更完整（混合检索、CrossEncoder 精排、属性重排、索引重建等）；本仓库是同一业务模型下的一次 Java 侧工程验证，用于对比两种技术栈在数据访问层与向量检索上的实现差异。

## 技术栈

| 层次 | 技术选型 |
| --- | --- |
| 框架 | Spring Boot 3.2.0 |
| JDK | Java 21 |
| 数据访问 | Spring Data JPA + Hibernate |
| 数据库 | MySQL 8 |
| 向量库 | Qdrant（`qdrant-client` Java SDK，gRPC） |
| 文本向量化 | Ollama（HTTP 调用，默认 `all-minilm`） |
| 其他 | Lombok、OkHttp、Jackson |

## 模块结构

```
src/main/java/com/example/xunjia/
├── XunjiaApplication.java           # 启动类
├── config/
│   ├── QdrantConfig.java            # Qdrant 客户端装配
│   ├── WebConfig.java               # CORS 配置
│   └── GlobalExceptionHandler.java  # 统一异常处理
├── controller/                      # 5 个 REST 控制器
│   ├── SupplierController.java
│   ├── PartController.java
│   ├── InquiryController.java
│   ├── QuotationController.java
│   └── SearchController.java        # /api/search 智能检索
├── dto/                             # 请求响应对象
├── entity/                          # JPA 实体：Supplier / Part / Inquiry / Quotation
├── repository/                      # Spring Data JPA 仓库接口
└── service/
    ├── VectorService.java           # 向量检索抽象
    └── impl/
        ├── VectorServiceImpl.java   # Qdrant gRPC + Ollama HTTP 实现
        └── *ServiceImpl.java        # 四类主数据的业务实现
```

## 接口

| 资源 | 路径 |
| --- | --- |
| 供应商 | `/api/suppliers`、`/api/suppliers/{id}` |
| 物料 | `/api/parts`、`/api/parts/{id}` |
| 询价单 | `/api/inquiries`、`/api/inquiries/{id}` |
| 报价单 | `/api/quotations`、`/api/quotations/{id}` |
| 检索 | `/api/search` |

## 运行

```bash
# 1. 准备 MySQL 数据库
mysql -u root -p -e "CREATE DATABASE xunjia_db DEFAULT CHARSET utf8mb4;"

# 2. 配置连接（通过环境变量覆盖，避免把密码写进仓库）
set DB_USER=root
set DB_PASSWORD=你的密码
rem 可选：set DB_URL / QDRANT_HOST / QDRANT_PORT / OLLAMA_URL / EMBED_MODEL

# 3. 启动
mvnw.cmd spring-boot:run        # Windows
./mvnw spring-boot:run          # Linux / macOS
```

启动后服务监听 `8080`，依赖项：

- MySQL 8（必需）
- Qdrant（默认 `localhost:6333`，用于向量检索）
- Ollama（默认 `localhost:11434`，用于生成文本向量）

## 说明

- 数据库连接已改为环境变量占位（`${DB_USER:root}` / `${DB_PASSWORD:password}`），仓库内不含真实凭据。
- 本仓库**未附带单元测试**，属于技术验证性质的实现；生产可用性请以 Python 版为准。
- 与该工程对应的 Python 版：<https://github.com/ALST2333/intelligent-inquiry-system>
