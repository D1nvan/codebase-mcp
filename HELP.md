# Meta Codebase

Meta Codebase 是一个基于 Spring Boot 的代码库管理系统，集成了 AI 能力，用于文档处理、向量存储和相似性搜索。

## 目录

- [项目概述](#项目概述)
- [技术栈](#技术栈)
- [功能特性](#功能特性)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [API 接口](#api-接口)
- [ETL 流程](#etl-流程)
- [开发指南](#开发指南)
- [构建与部署](#构建与部署)
- [许可证](#许可证)

## 项目概述

Meta Codebase 是一个智能化的代码库管理系统，它能够：
- 读取多种格式的文档（PDF、Markdown、TXT、HTML等）
- 将文档内容转换为向量并存储在 Elasticsearch 中
- 提供基于相似性搜索的检索增强生成（RAG）功能
- 支持通过 AI 模型进行智能问答

## 技术栈

- **后端框架**: Spring Boot 3.4.5
- **AI 框架**: Spring AI & Spring AI Alibaba
- **向量数据库**: Elasticsearch 8.17.2
- **文档处理**: PDF、Markdown、TXT、HTML、Office 文档解析
- **语言**: Java 21
- **构建工具**: Maven

## 功能特性

1. **多格式文档支持**: 支持 PDF、Markdown、TXT、HTML、Word、PowerPoint、Excel 等文档格式
2. **智能文档分割**: 使用句子分割器对文档进行智能分块处理
3. **向量存储**: 利用 Elasticsearch 进行高效的向量存储和检索
4. **检索增强生成**: 集成 RAG 技术，提供基于文档内容的智能问答
5. **RESTful API**: 提供简洁的 REST API 接口
6. **MCP 协议支持**: 支持 Model Context Protocol，便于与其他 AI 工具集成

## 项目结构

```
meta-codebase/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com.metadata.codebase/
│   │   │       ├── MetaCodebaseApplication.java     # 应用启动类
│   │   │       ├── config/                         # 配置类
│   │   │       ├── controller/                     # 控制器
│   │   │       ├── etl/                            # ETL 处理流程
│   │   │       └── mcp/                            # MCP 协议实现
│   │   └── resources/
│   │       └── application.yml                     # 应用配置
├── pom.xml                                         # Maven 配置文件
└── HELP.md                                         # 项目说明文档
```

## 环境要求

- Java 21 或更高版本
- Maven 3.6 或更高版本
- Elasticsearch 8.x (本地运行在 9200 端口)
- 访问 DashScope API 的网络权限

## 快速开始

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd meta-codebase
   ```

2. **配置环境**
   - 确保 Elasticsearch 服务正在运行
   - 在 `application.yml` 中配置正确的 Elasticsearch 连接信息

3. **构建项目**
   ```bash
   mvn clean install
   ```

4. **运行应用**
   ```bash
   mvn spring-boot:run
   ```

## 配置说明

在 `src/main/resources/application.yml` 中配置关键参数：

```yaml
server:
  port: 8080

spring:
  application:
    name: meta-codebase
  
  ai:
    openai:
      # DashScope API 配置（用于聊天）
      base-url: https://api-inference.modelscope.cn
      api-key: your-api-key
      chat:
        options:
          model: Qwen/Qwen3-235B-A22B-Instruct-2507
          temperature: 0.7
      embedding:
        # DashScope Embedding API 配置
        api-key: your-embedding-api-key
        base-url: https://dashscope.aliyuncs.com/compatible-mode
        options:
          model: text-embedding-v2
          dimensions: 1536
    
    vectorstore:
      elasticsearch:
        initialize-schema: true
        index-name: codebase
        similarity: cosine
        dimensions: 1536

  elasticsearch:
    uris: http://127.0.0.1:9200
    username: elastic
    password: your-password
```

## API 接口

### 上传文档
```
POST /rag/upload
Content-Type: multipart/form-data

参数:
- file: 要上传的文档文件
```

### 搜索文档
```
GET /rag/search?query={查询内容}

示例:
GET /rag/search?query=如何配置Elasticsearch连接
```

## ETL 流程

项目采用 ETL（Extract, Transform, Load）架构处理文档：

1. **Extract (提取)**: `ResourceReader` 类负责读取不同格式的文档
2. **Transform (转换)**: `ResourceTransformer` 类使用句子分割器对文档进行分块处理
3. **Load (加载)**: `ResourceWriter` 类将处理后的文档存储到 Elasticsearch 向量库中

## 开发指南

### 添加新的文档格式支持

1. 在 `ResourceReader` 类的 `read` 方法中添加新的文件类型处理逻辑
2. 根据需要引入相应的文档读取器依赖

### 自定义文档分割策略

1. 修改 `ResourceTransformer` 类中的分割逻辑
2. 可以使用不同的文本分割器，如 `TokenTextSplitter` 或自定义分割器

### 调整向量存储配置

1. 修改 `ElasticsearchConfig` 类中的向量存储配置
2. 调整 `application.yml` 中的相关参数

## 构建与部署

### 构建项目
```bash
mvn clean install
```

### 运行应用
```bash
mvn spring-boot:run
```

### 打包部署
```bash
mvn clean package
java -jar target/codebase-0.0.1-SNAPSHOT.jar
```

## 许可证

[待补充]