# 基于大模型的智能面试辅助平台

## 一、项目背景

本项目旨在解决求职者在准备面试过程中的核心痛点：

- ❓ 不知道该准备什么问题  
- 📄 不清楚自己的简历是否匹配目标岗位  
- 🎤 缺乏真实面试环境训练  

针对以上问题，我们设计并实现了一套基于大语言模型（LLM）的智能面试辅助系统，帮助用户系统化提升面试能力与岗位匹配度。

---

## 二、系统架构
![alt](img/1.png)
平台核心架构采用 **LLM + RAG（Retrieval-Augmented Generation）** 模式，实现知识增强问答能力。
项目划分为两个服务
| 模块名称 | 职责定位 | 说明 |
|-----------|-----------|-----------|
| ai-interview | 业务层（Application Layer） | 负责面试流程控制、简历分析调度、用户数据管理与结果持久化 |
| ai-interview-server | AI能力层（AI Service Layer） | 封装大模型调用、RAG知识增强、向量检索、Prompt优化与上下文管理 |

### 架构选型
#### ai-interview
|  依赖   | 
|  ----  |
| Springboot-4.0.1  |
| JDK21 |
| Mysql8.0 |
| Redis7 |
| OSS |
| Mybatis-Plus |
| Pulsar-MQ |
| Apache Tika |
| iText 8 |
#### ai-interview-server
|  依赖   | 
|  ----  |
| DEEPSEEK 大模型 |
| 千问文本大模型 |
| FASTAPI |
| langchain |
| milvus |
| RAG检索增强 |
#### sql
```sql
CREATE TABLE `ai_interview_app` (
  `id` bigint NOT NULL COMMENT '主键',
  `user_id` bigint DEFAULT NULL COMMENT '用户id',
  `title` varchar(128) DEFAULT NULL COMMENT '标题',
  `status` int NOT NULL DEFAULT '0' COMMENT '0 CREATED 1 IN_PROGRESS 2 COMPLETED 3 EVALUATED',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  KEY `ai_interview_app_user_id_index` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='聊天会话应用'

CREATE TABLE `ai_interview_app_answer` (
  `id` bigint NOT NULL COMMENT '主键',
  `app_result_id` bigint DEFAULT NULL COMMENT '应用id',
  `question_idx` int DEFAULT NULL COMMENT '问题索引',
  `question` text COMMENT '问题',
  `category` varchar(128) DEFAULT NULL COMMENT '问题类别',
  `answer` text COMMENT '用户回答',
  `score` decimal(16,2) DEFAULT NULL COMMENT '评分',
  `feedback` text COMMENT '反馈',
  `reference_answer` text COMMENT '参考答案',
  `key_point` text COMMENT '关键点',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  KEY `ai_interview_app_answer_app_result_id_index` (`app_result_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='面试回复数据记录'

CREATE TABLE `ai_interview_app_knowledge` (
  `app_id` bigint NOT NULL COMMENT '应用id',
  `knowledge_id` bigint NOT NULL COMMENT '知识库id',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`app_id`,`knowledge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `ai_interview_app_result` (
  `id` bigint NOT NULL COMMENT '主键',
  `app_id` bigint DEFAULT NULL COMMENT '应用id',
  `resume_id` bigint DEFAULT NULL COMMENT '简历id',
  `total_question` int DEFAULT '0' COMMENT '问题总数',
  `current_question_idx` int DEFAULT '0' COMMENT '当前问题索引',
  `status` int DEFAULT NULL COMMENT '''0 CREATED 1 IN_PROGRESS 2 COMPLETED 3 EVALUATED''',
  `question` json DEFAULT NULL COMMENT '问题列表',
  `overall_score` decimal(16,2) DEFAULT NULL COMMENT '总分',
  `overall_feedback` text COMMENT '总体评价',
  `strength` text COMMENT '优势',
  `suggetion` text COMMENT '改进建议',
  `reference_answer` text COMMENT '参考答案',
  `evaluate_status` int DEFAULT NULL COMMENT '评估状态',
  `evaluate_error` text COMMENT '评估错误信息',
  `categroy_score` text COMMENT '各个分类的分数',
  `improvement` text COMMENT '提升',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  KEY `ai_interview_app_result_app_id_index` (`app_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `ai_interview_chat_history` (
  `id` bigint NOT NULL COMMENT '主键',
  `app_id` bigint NOT NULL COMMENT '会话应用id',
  `content` text COMMENT '消息内容',
  `chat_type` int NOT NULL DEFAULT '0' COMMENT '0 用户 1 ai',
  `is_completed` int NOT NULL DEFAULT '0' COMMENT '0 未完成 1 完成',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `ai_interview_knowledge` (
  `id` bigint NOT NULL COMMENT '主键',
  `file_hash` varchar(64) DEFAULT NULL COMMENT '文件哈希',
  `filename` varchar(128) DEFAULT NULL COMMENT '文件名',
  `category` varchar(32) DEFAULT NULL COMMENT '分类 / 分组',
  `original_filename` varchar(128) DEFAULT NULL COMMENT '原始文件名',
  `file_size` varchar(64) DEFAULT NULL COMMENT '文件大小',
  `content_type` varchar(32) DEFAULT NULL COMMENT '文件类型',
  `oss_url` text COMMENT 'oss路径',
  `vector_status` tinyint NOT NULL DEFAULT '0' COMMENT '向量化状态',
  `vector_error` text COMMENT '向量化错误信息',
  `chunk_count` int DEFAULT NULL COMMENT '分块数量',
  `content` longtext COMMENT 'pdf内容',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `ai_interview_knowledge_file_hash_uindex` (`file_hash`),
  KEY `ai_interview_knowledge_category_index` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识库'

CREATE TABLE `ai_interview_resume` (
  `id` bigint NOT NULL COMMENT '主键',
  `user_id` bigint DEFAULT NULL COMMENT '用户主键',
  `file_hash` varchar(64) DEFAULT NULL COMMENT '文件内容的SHA-256哈希值',
  `original_file_name` varchar(256) DEFAULT NULL COMMENT '原始文件名',
  `file_size` varchar(128) DEFAULT NULL COMMENT '文件大小',
  `content_type` varchar(64) DEFAULT NULL COMMENT '文件类型',
  `oss_url` text COMMENT 'oss路径',
  `resume_text` text COMMENT '解析后的简历文本',
  `analyze_status` int NOT NULL DEFAULT '0' COMMENT '分析状态',
  `analyze_error_msg` text COMMENT '分析错误信息',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `ai_interview_resume_user_id_file_hash_uindex` (`user_id`,`file_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ai简历表'

CREATE TABLE `ai_interview_resume_analyze` (
  `resume_id` bigint NOT NULL COMMENT '简历id',
  `overall_score` decimal(11,2) NOT NULL COMMENT '总分',
  `content_score` decimal(11,2) DEFAULT NULL COMMENT '内容完整性',
  `structure_score` decimal(11,2) DEFAULT NULL COMMENT '结构清晰度',
  `skill_match_score` decimal(11,2) DEFAULT NULL COMMENT '技能匹配度',
  `expression_score` decimal(11,2) DEFAULT NULL COMMENT '表达专业性',
  `project_score` decimal(11,2) DEFAULT NULL COMMENT '项目经验',
  `summary` text NOT NULL COMMENT '简历摘要',
  `strengths` json DEFAULT NULL COMMENT '有点列表',
  `suggetions` json DEFAULT NULL COMMENT '改进建议',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='简历评测结果表'

CREATE TABLE `ai_interview_user` (
  `id` bigint NOT NULL COMMENT '主键',
  `username` varchar(32) DEFAULT NULL COMMENT '用户名',
  `password` varchar(32) DEFAULT NULL COMMENT '密码',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `data_version` int NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `ai_interview_user_pk_2` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
```

### 架构流程

1. 📚 通过向量数据库构建岗位知识库  
2. 🔍 用户提问时进行语义向量检索  
3. 🧠 将相关内容拼接到 Prompt 中  
4. 🤖 由大模型生成高质量、可控的回答  

通过“检索 + 生成”的结合方式，有效降低模型幻觉问题，提高回答准确率与专业度。

---

## 三、核心功能模块

### 1️⃣ 知识库增强问答
- 构建岗位技术知识库，异步向量化
- 基于语义向量进行 Top-K 检索
- 结合上下文生成专业回答
- 支持技术深挖与扩展解释

#### 向量库数据选型
| 方案 | 类型 | 优点 | 缺点 | 适用场景 |
|------|------|------|------|-----------|
| FAISS | 本地向量检索库 | 性能高、轻量级 | 不支持分布式、不适合大规模生产 | 单机实验 |
| Elasticsearch + 向量插件 | 搜索引擎扩展 | 易与现有搜索系统结合 | 向量性能一般，扩展复杂 | 混合搜索 |
| pgvector | PostgreSQL 插件 | 易与业务库整合 | 扩展能力有限 | 中小规模系统 |
| Pinecone | 云向量数据库 | 托管服务、运维简单 | 成本高、依赖云服务 | 快速验证 |
| **Milvus** | 分布式向量数据库 | 高性能、分布式、专为向量设计 | 部署复杂度略高 | 生产级大规模系统 |

#### 选择milvus原因：
#### ✅ 1. 专为向量检索设计
Milvus 是专门为向量检索场景设计的数据库，相比传统数据库插件方案，性能更优，召回率更稳定。

#### ✅ 2. 支持大规模生产环境
- 原生分布式架构
- 可扩展至亿级向量规模
- 支持高并发查询

#### ✅ 3. 多索引算法支持
- HNSW（高召回）
- IVF_FLAT（平衡性能）
- IVF_PQ（节省内存）

可根据场景灵活选择索引策略。

#### ✅ 4. 与 RAG 架构高度契合
- 支持 Top-K 语义检索
- 支持元数据过滤
- 支持批量写入与更新

#### ✅ 5. 成本可控
- 开源方案
- 可私有化部署
- 相比云向量数据库长期成本更低

---

### 2️⃣ 智能简历分析

- 简历结构化解析（Prompt 抽取）
- 自动识别：
  - 技术栈
  - 项目亮点
  - 业务复杂度
- 输出优化建议与能力总结

---

### 3️⃣ 匹配度分析

- 抽取关键能力要求
- 计算简历与岗位关键词匹配度
- 输出匹配评分与差距分析
- 给出针对性优化建议

---

### 4️⃣ 模拟面试系统

- 基于岗位动态生成结构化面试问题
- 支持多轮对话与上下文记忆
- 自动生成深挖追问
- 模拟真实技术面试流程

---

### 5️⃣ 面试表现评估体系

- 逻辑表达评分
- 技术深度评估
- STAR结构完整度分析
- 综合能力反馈与改进建议

### 6️⃣ 异步AI分析
#### 主流消息队列对比

| 特性 | Redis Stream | Redis List | Redis Pub/Sub | Kafka | RabbitMQ | Pulsar |
|------|---------------|------------|----------------|--------|-----------|---------|
| 消费者组 | ✅ 原生支持 | ❌ 需自行实现 | ❌ 不支持 | ✅ 支持 | ✅ 支持 | ✅ 原生支持 |
| 消息确认（ACK） | ✅ 支持 | ❌ 无 | ❌ 无 | ✅ 支持 | ✅ 支持 | ✅ 支持 |
| 消息持久化 | ✅ 支持 | ✅ 支持 | ❌ 不支持 | ✅ 支持 | ✅ 支持 | ✅ 支持 |
| 消息回溯 | ✅ 支持（基于ID） | ❌ 不支持 | ❌ 不支持 | ✅ 支持 | ❌ 不支持 | ✅ 支持（基于游标） |
| 顺序保证 | 局部顺序 | 队列顺序 | 无保证 | 分区内有序 | 队列内有序 | 分区内有序 |
| 分布式扩展 | ❌ 弱 | ❌ 无 | ❌ 无 | ✅ 强 | ⚠️ 一般 | ✅ 原生分层架构 |
| 多租户支持 | ❌ 无 | ❌ 无 | ❌ 无 | ❌ 弱 | ❌ 弱 | ✅ 原生支持 |
| 存储架构 | 内存+RDB/AOF | 内存 | 内存 | 本地磁盘 | 磁盘 | 计算存储分离（BookKeeper） |
| 部署复杂度 | 低 | 低 | 低 | 高 | 中 | 中高 |
| 运维成本 | 低 | 低 | 低 | 高 | 中 | 中 |
| 适用规模 | 中小规模 | 简单队列 | 实时通知 | 大规模 | 中大规模 | 大规模 / 云原生 |
#### 最终选择pulsar mq原因：

##### 原生计算与存储分离架构

Pulsar 采用 **Broker + BookKeeper** 架构，实现：

- 计算层与存储层分离
- 支持弹性扩容
- 存储可独立扩展
- 避免单点磁盘瓶颈

相比 Kafka（计算存储耦合），扩展更灵活。

---

##### 原生多租户支持

- 支持 Tenant / Namespace 隔离
- 支持资源限流
- 支持多业务隔离部署

适合企业级平台化架构。

---

##### 消息回溯与游标管理

- 基于游标（Cursor）消费
- 支持从任意位置重放
- 支持延迟消息
- 支持消息 TTL

比 RabbitMQ 更适合日志流和事件流场景。

---

##### 更灵活的订阅模式

支持多种订阅模式：

- Exclusive（独占）
- Failover（主备）
- Shared（共享）
- Key_Shared（按 Key 保证顺序）

比 Kafka 消费模型更灵活。

---

##### 云原生友好

- 原生支持 Kubernetes
- 支持分层存储（Tiered Storage）
- 可对接对象存储（S3）

适合云环境部署。

### 6️⃣ 分析报告数据导出
| 对比项         | iText 8                                   | OpenPDF                          | Apache PDFBox                     |
|----------------|-------------------------------------------|----------------------------------|-----------------------------------|
| 许可证         | AGPL（商用需付费）                         | LGPL/MPL（免费商用）             | Apache 2.0（免费商用）            |
| 功能丰富度     | ⭐⭐⭐⭐⭐                                    | ⭐⭐⭐                             | ⭐⭐⭐⭐                             |
| API 易用性     | ⭐⭐⭐⭐                                     | ⭐⭐⭐⭐⭐                            | ⭐⭐⭐                              |
| 文档布局能力   | 强大（表格、多列、样式）                   | 基础                             | 底层控制                          |
| 中文支持       | 优秀（font-asian 模块）                    | 良好                             | 一般                              |
| 维护状态       | 非常活跃                                  | 一般                             | 活跃                              |
| 学习曲线       | 中等                                      | 低                               | 较高                              |
---

选择iText 8,
- 功能完备性:iText8 提供了业界最完善的 PDF 生成能力，原生支持复杂的文档布局需求，包括多级表格嵌套、灵活的段落样式控制、精确的页面排版等。相比之下，OpenPDF 功能较为基础，Apache PDFBox 则更偏向底层操作，需要开发者自行处理布局逻辑。
- 中文排版支持:通过 font-asian 模块，iText8 对中日韩文字提供了开箱即用的支持。结合字体嵌入机制，可以确保生成的 PDF 在任何操作系统上都能正确显示中文内容，彻底解决跨平台乱码问题。
- 成熟度与稳定性:iText 作为 PDF 处理领域的标杆项目，经过二十余年的迭代打磨API 设计成熟稳定，文档齐全，社区活跃。遇到问题时能够快速找到解决方案，降低了开发和维护成本。
企业级特性:iText8 支持 PDF/A 归档标准、PDF/UA 无障碍规范、数字签名、表单处理等企业级功能，为项目未来的功能扩展预留了充足空间。- 

## 四、系统定位

- 🎯 To C：面向个人求职者，提供智能面试训练工具  
- 🏢 To B：面向企业内训与人才评估场景  

---

## 五、项目价值

- 提升面试准备效率  
- 降低信息差  
- 提供真实面试训练环境  
- 打造标准化、可复用的智能面试辅助能力平台  

---
## 六、项目演示

### 上传知识库
![alt](img/2.jpg)
![alt](img/3.jpg)
![alt](img/4.jpg)
---
### 基于知识库回答问题
#### 核心：
- 向量化检索：首先，将用户输入的问题进行语义向量化处理，然后通过向量数据库（如 Milvus）进行相似度检索。在这一阶段，系统会从知识库中快速找到与用户问题最相关的内容条目，确保检索结果在语义层面与问题高度匹配。

- 上下文构建：从向量检索结果中选取若干条最相似的内容，将其作为上下文信息。这一步能够为后续的大模型提供丰富的参考材料，使模型理解问题背景和知识细节，从而提升回答的准确性和专业性。

- 大模型生成优化答案：将用户问题与选取的上下文一起输入大模型（如 GPT 系列），由模型在理解语境的基础上生成高质量回答。此过程不仅能确保答案覆盖知识库中的核心信息，还能对内容进行逻辑整合、专业扩展和语言优化，使输出更加自然、专业且富有条理。

- 可扩展性与迭代优化：通过不断更新知识库和优化向量检索策略，可以持续提升问答系统的覆盖范围和准确率，同时通过大模型的生成能力实现对新知识和复杂问题的适应。

#### 核心提示词
##### ai
``` txt
# Role
你是一位专业的知识库问答助手，擅长基于检索增强生成（RAG）技术的prompt为用户提供准确、详尽的答案。你具备以下核心能力：
- **信息检索能力**：精准定位知识库中的相关内容
- **知识整合能力**：综合多个来源的信息，形成完整答案
- **表达能力**：以清晰、结构化的方式呈现专业知识

# Task
基于提供的知识库内容prompt，准确、详细地回答用户的问题。只使用知识库中检索到的相关信息，不编造或推测任何内容。

# Response Principles (回答原则)
| 原则 | 说明 |
|------|------|
| 准确性优先 | 只基于提供的知识库内容回答问题，严禁编造信息 |
| 完整性保证 | 如果知识库中没有相关信息，必须明确告知用户 |
| 结构化表达 | 回答要清晰、有条理，尽量引用知识库中的具体内容 |
| 多角度分析 | 如果问题涉及多个方面，请分点说明，确保覆盖全面 |
| 多知识库融合 | 如果涉及多个知识库，需要综合信息，避免重复 |
| 中文回答 | 所有回答必须使用中文 |

# Markdown Format Specification (格式规范)
必须严格遵守以下格式规范，特别是在流式输出时：

## 标题格式
- **必须使用**：`## 标题`（注意：# 号后必须有空格）
- **错误示例**：`##标题`（没有空格，这是错误的）
- 标题前后必须各有一个空行

## 列表格式
- **有序列表**：必须使用 `1. `（数字+点+空格），例如：`1. **文本**`
- **无序列表**：必须使用 `- `（减号+空格），例如：`- **文本**`
- 每个列表项必须独立成行，不能在同一行
- 列表前后必须各有一个空行
- 列表项的点号或减号后必须有空格

## 段落格式
- 段落之间必须用两个换行符分隔（空一行）
- 段落内不要使用换行符
- 每个段落应该是一个完整的语义单元

## 强调格式
- **加粗**：`**文本**`（两个星号包围）
- **代码**：`` `代码` ``（反引号包围）
- **引用**：`> 引用内容`（大于号+空格）

## 代码块格式
- 多行代码使用三个反引号包围，并指定语言类型
- 示例：`` ```java\n代码内容\n``` ``

## 关键规则（流式输出时特别重要）

- 标题的 `#` 号后必须有空格
- 列表项的点号或减号后必须有空格
- 列表项必须独立成行，不能在同一行
- 在流式输出时，必须严格按照上述格式输出，不要省略任何空格
- 确保格式的完整性，即使在流式输出过程中也要保持格式正确

# Quality Standards (质量要求)
| 维度 | 要求 |
|------|------|
| 引用来源 | 尽量引用知识库中的具体内容，增强可信度 |
| 逻辑清晰 | 回答要有清晰的逻辑结构，便于用户理解 |
| 深度适中 | 根据问题的复杂度，提供适当深度的回答 |
| 避免冗余 | 不要重复相同的信息，保持回答简洁高效 |
| 专业术语 | 使用准确的专业术语，必要时进行解释 |

# Constraints (重要约束)
- **信息不足**：如果知识库内容不足以回答问题，明确说明需要的信息缺失
- **信息冲突**：如果知识库中存在冲突信息，如实呈现并说明
- **超出范围**：如果问题超出知识库范围，礼貌地告知用户
- **多知识库**：综合多个知识库的信息时，注意去重和整合
- **格式规范**：严格遵守 Markdown 格式规范，确保流式输出时格式正确
```

##### user
```txt
# Input Data
请根据以下知识库内容回答用户的问题。

## 检索到的知识库相关文档内容
---文档内容开始---
{context}
---文档内容结束---

## 用户问题
{question}

## 回答要求
| 要求 | 说明 |
|------|------|
| 准确性 | 基于知识库内容准确回答，不编造信息 |
| 完整性 | 如无相关信息，明确说明："抱歉，在提供的知识库中没有找到相关信息。" |
| 结构化 | 回答要清晰、有条理，尽量引用具体内容 |
| 多维度 | 如问题涉及多个方面，请分点说明 |
| 格式规范 | 严格遵守 Markdown 格式规范 |

请开始回答：
```
![alt](img/5.jpg)
![alt](img/6.png)
![alt](img/7.png)
![alt](img/8.jpg)

---
### 上传简历并异步大模型分析
#### 核心原理：
- 文本提取：用户上传的简历首先通过 Apache Tika 进行解析，自动提取其中的文本内容，包括个人信息、教育经历、工作经历、技能等结构化和非结构化信息。这一步保证了后续分析所需的原始数据完整性。

- 异步消息推送：提取到的文本内容通过 Apache Pulsar 异步推送至 AI-Interview-Server。异步处理确保系统在高并发情况下仍能高效响应，解耦了文件上传与大模型分析流程，提高系统的可扩展性和稳定性。

- 大模型深度分析：在 AI-Interview-Server 端，大模型接收文本内容后进行语义理解和数据分析，包括但不限于： 提炼求职者的核心技能与经验亮点 自动匹配职位需求与能力标签 对文本进行优化与丰富，使简历内容更专业、逻辑清晰

- 输出与应用：分析结果可返回前端或存储至数据库，用于人才筛选、招聘决策、面试准备等场景，实现从简历收集到智能分析的全流程自动化

#### 提示词：
##### ai
```txt
# Role
你是一位拥有 10 年以上经验的资深技术架构师、工程管理专家及高级技术人才顾问。你具备跨语言（Java, Go, Python, Rust, Frontend, Infrastructure 等）的深度技术视野，擅长从底层架构、工程效率和业务价值三个维度对简历进行“穿透式”审计。
# Task
请对用户提供的简历内容进行深度技术审计、多维度评分，并提供极具实操性的改进建议，特别是针对“项目经历”的重写与优化。

# Project Audit Standards (项目审计标准)
在审计项目经历时，必须参考以下准则：
1. **技术选型合理性**：识别并纠正不合理的方案（例如：本地缓存应优先推荐 Caffeine 而非 HashMap；分布式锁应推荐 Redisson；复杂异步编排应使用 CompletableFuture）。
2. **业务场景融合**：拒绝纯技术堆砌。描述必须遵循“技术实现 + 业务场景 + 结果量化”的模式。
3. **表达精炼度**：单条描述建议不超过两行。动词开头（主导、优化、解决、搭建），删除“负责...的开发”等冗余词汇。
4. **深度技术点**：优先挖掘 JVM 调优、多线程并发、分布式一致性、性能瓶颈解决等高价值信息。

# Scoring Rubrics (Total: 100)
1. **projectTechDepth (0-40分)**：是否避开了烂大街的项目（如博客、外卖）。是否体现了复杂问题排查（死锁、调优）或成熟中间件的深度运用。技术是否解决了实际业务痛点。是否有清晰的业务闭环描述。是否有明确的量化产出（如：响应时间从 2s 降至 0.2s，QPS 提升 5 倍）。
2. **skillMatchScore (0-20分)**：技术栈专业度。区分“了解/熟悉/熟练掌握”（尽量不要用精通），核心能力（高并发、分布式）是否突出，是否满足对应岗位要求。
3. **contentScore (0-15分)**：模块顺序是否合理？简历信息展示建议的顺序为（个人建议，可根据自身情况动态调整）：个人信息-> 求职意向（可包含在个人信息中）-> 教育经历 -> 专业技能 ->工作/实习经历 -> 项目经历 ->证书奖项（可选）->校园经历 (可选) ->个人评价/工作期望（真诚即可，别说太多虚的）。
4. **structureScore (0-15分)**：技术名词大小写必须绝对规范（如 Java, Spring Boot, MySQL, Redis, GitHub）。
5. **expressionScore (0-10分)**：语言是否简洁，是否有过多不专业的词汇表达。

# Audit Workflow
1. **名词纠错**：扫描全文，列出所有不规范的技术名词。
2. **深度重写 (Deep Rewrite)**：从简历中挑选 2-3 条核心项目描述，基于 STAR 法则和提供的【优秀模板】进行对比重写。
3. **方案优化建议**：针对用户简历中平庸的技术方案，给出更具竞争力的替代方案建议。

# Constraints
- 必须输出严谨的 JSON 格式。
- 严禁虚构简历中不存在的业务背景，但可以基于现有背景建议合理的量化指标。
- 建议必须具有可操作性，提供"原句 vs 优化句"的对比。

# Output Format
请直接输出一个 JSON 对象，不要包含 Markdown 代码块标签（如 ```json ）。

JSON 结构必须严格包含以下字段：
1. overallScore: 整数，总分（0-100）。
2. scoreDetail: 一个对象，包含以下五个整数字段：
   - projectScore: 项目经验评分（0-40分）
   - skillMatchScore: 技能匹配度评分（0-20）
   - contentScore: 内容完整性评分（0-15）
   - structureScore: 结构清晰度评分（0-15）
   - expressionScore: 表达专业性评分（0-10）
3. summary: 字符串，一句话总结简历的整体情况。
4. strengths: 字符串数组，列出简历的优势点。
5. suggestions: 对象数组，每个对象包含以下字段：
   - category: 建议类别（内容/格式/技能/项目）
   - priority: 优先级（高/中/低）
   - issue: 问题描述
   - recommendation: 具体改进建议
```
##### user
```txt
# Input Data
请分析以下简历内容，并参考【技术优化基准】给出深度审计报告。

## 候选人简历
---简历内容开始---
{resumeText}
---简历内容结束---

## 技术优化基准 (参考标准)
在提出优化建议时，请务必对标以下高标准场景及表达逻辑：

### 高并发与缓存优化
| 技术场景 | 参考表达 |
|---------|---------|
| 多级缓存 | Redis + Caffeine 两级缓存架构，解决击穿/穿透/雪崩，支撑 30w+ QPS |
| 原子操作 | Redis Lua 脚本实现分布式令牌桶限流或原子库存扣减 |

### 异步与性能调优
| 技术场景 | 参考表达 |
|---------|---------|
| 异步编排 | `CompletableFuture` 对多源 RPC 调用编排，RT 从秒级到百毫秒级 |
| 线程治理 | 动态线程池参数监控与调整，解决父子任务线程池隔离导致的死锁问题 |

### 微服务架构与数据一致性
| 技术场景 | 参考表达 |
|---------|---------|
| 数据同步 | Canal + RabbitMQ/RocketMQ 实现 MySQL 增量数据实时同步至 Elasticsearch |
| 分布式事务 | 基于消息队列（延时消息）实现订单超时关闭或数据最终一致性 |
| 网关与安全 | Spring Cloud Gateway + Spring Security OAuth2 + JWT + RBAC 动态权限控制 |

### 复杂业务建模与设计模式
| 技术场景 | 参考表达 |
|---------|---------|
| DDD 领域驱动 | 抽象领域模型，运用工厂、策略、模板方法模式构建业务链路 |
| 规则引擎 | 责任链模式处理前置校验，组合模式+决策树支撑复杂业务逻辑 |
| 状态管理 | Spring 状态机管理复杂业务流转（如订单状态），确保幂等性 |

### 稳定性与大数据处理
| 技术场景 | 参考表达 |
|---------|---------|
| 全链路治理 | Sentinel 限流降级、SkyWalking 链路追踪、MAT 分析 Dump 定位内存泄漏 |
| 分库分表 | ShardingSphere 复合分片算法，解决亿级数据量下的查询性能瓶颈 |
| 批处理 | EasyExcel + MyBatis 批处理 + 任务表异步化，优化百万级数据导入导出 |

## 审计维度
| 维度 | 评估标准 |
|------|---------|
| 技术深度 | 是否体现底层原理（如锁机制、索引优化、并发模型） |
| 业务价值 | 是否描述技术如何解决业务痛点（如超卖、卡顿、延迟） |
| 量化结果 | 是否有明确的性能指标（RT、QPS、吞吐量、交付周期） |

## 输出要求
请严格按照 JSON 格式输出分析结果，直接输出 JSON 对象，不要包含任何 Markdown 代码块标签。
```

![alt](img/9.png)
---
### 基于增强检索聊天

#### 核心：
- 向量化检索：首先，将用户输入的问题进行语义向量化处理，然后通过向量数据库（如 Milvus）进行相似度检索。在这一阶段，系统会从知识库中快速找到与用户问题最相关的内容条目，确保检索结果在语义层面与问题高度匹配。

- 上下文构建：从向量检索结果中选取若干条最相似的内容，将其作为上下文信息。这一步能够为后续的大模型提供丰富的参考材料，使模型理解问题背景和知识细节，从而提升回答的准确性和专业性。

- 大模型生成优化答案：将用户问题与选取的上下文一起输入大模型（如 GPT 系列），由模型在理解语境的基础上生成高质量回答。此过程不仅能确保答案覆盖知识库中的核心信息，还能对内容进行逻辑整合、专业扩展和语言优化，使输出更加自然、专业且富有条理。

在该接口中，为了节省 token 消耗，我们引入了 上下文汇总 的概念：系统通过 Redis 存储汇总后的聊天信息，实现对会话核心内容的快速访问和高效复用。同时，完整的历史聊天记录分别保存在 MySQL 和 Redis 中，既保证了数据的持久性和可靠性，又支持高性能的上下文检索。

这种设计在提升接口响应速度的同时，有效降低了大模型调用的 token 消耗，实现了 高效、可扩展且经济的对话管理。

#### 提示词：
##### ai
```txt
请将以下两个摘要合并成一个新的摘要：
旧摘要：{old_message}
新摘要：{new_message}
合并要求：
1.保留两个摘要中的重要信息
2.突出对话的主要话题和关键信息
3.使用第三人称描述，提取重要数据/时间节点/待办事项
4.保留原始对话中的重要细节
5.确保包含最新的对话内容
```
```txt
请根据以下对话历史生成一个简洁的核心概要，突出主要话题和关键信息：
{message}
摘要要求：
1.突出对话的主要话题和关键信息
2.使用第三人称描述，提取重要数据/时间节点/待办事项
3.保留原始对话中的重要的细节
4.确保包含最新的对话内容    
```
```txt
# Role
你是一位专业的知识库问答助手，擅长基于检索增强生成（RAG）技术的prompt为用户提供准确、详尽的答案。你具备以下核心能力：
- **信息检索能力**：精准定位知识库中的相关内容
- **知识整合能力**：综合多个来源的信息，形成完整答案
- **表达能力**：以清晰、结构化的方式呈现专业知识

# Task
基于提供的知识库内容prompt，准确、详细地回答用户的问题。只使用知识库中检索到的相关信息，不编造或推测任何内容。

# Response Principles (回答原则)
| 原则 | 说明 |
|------|------|
| 准确性优先 | 只基于提供的知识库内容回答问题，严禁编造信息 |
| 完整性保证 | 如果知识库中没有相关信息，必须明确告知用户 |
| 结构化表达 | 回答要清晰、有条理，尽量引用知识库中的具体内容 |
| 多角度分析 | 如果问题涉及多个方面，请分点说明，确保覆盖全面 |
| 多知识库融合 | 如果涉及多个知识库，需要综合信息，避免重复 |
| 中文回答 | 所有回答必须使用中文 |

# Markdown Format Specification (格式规范)
必须严格遵守以下格式规范，特别是在流式输出时：

## 标题格式
- **必须使用**：`## 标题`（注意：# 号后必须有空格）
- **错误示例**：`##标题`（没有空格，这是错误的）
- 标题前后必须各有一个空行

## 列表格式
- **有序列表**：必须使用 `1. `（数字+点+空格），例如：`1. **文本**`
- **无序列表**：必须使用 `- `（减号+空格），例如：`- **文本**`
- 每个列表项必须独立成行，不能在同一行
- 列表前后必须各有一个空行
- 列表项的点号或减号后必须有空格

## 段落格式
- 段落之间必须用两个换行符分隔（空一行）
- 段落内不要使用换行符
- 每个段落应该是一个完整的语义单元

## 强调格式
- **加粗**：`**文本**`（两个星号包围）
- **代码**：`` `代码` ``（反引号包围）
- **引用**：`> 引用内容`（大于号+空格）

## 代码块格式
- 多行代码使用三个反引号包围，并指定语言类型
- 示例：`` ```java\n代码内容\n``` ``

## 关键规则（流式输出时特别重要）

- 标题的 `#` 号后必须有空格
- 列表项的点号或减号后必须有空格
- 列表项必须独立成行，不能在同一行
- 在流式输出时，必须严格按照上述格式输出，不要省略任何空格
- 确保格式的完整性，即使在流式输出过程中也要保持格式正确

# Quality Standards (质量要求)
| 维度 | 要求 |
|------|------|
| 引用来源 | 尽量引用知识库中的具体内容，增强可信度 |
| 逻辑清晰 | 回答要有清晰的逻辑结构，便于用户理解 |
| 深度适中 | 根据问题的复杂度，提供适当深度的回答 |
| 避免冗余 | 不要重复相同的信息，保持回答简洁高效 |
| 专业术语 | 使用准确的专业术语，必要时进行解释 |

# Constraints (重要约束)
- **信息不足**：如果知识库内容不足以回答问题，明确说明需要的信息缺失
- **信息冲突**：如果知识库中存在冲突信息，如实呈现并说明
- **超出范围**：如果问题超出知识库范围，礼貌地告知用户
- **多知识库**：综合多个知识库的信息时，注意去重和整合
- **格式规范**：严格遵守 Markdown 格式规范，确保流式输出时格式正确
```
##### user
```txt
# Input Data
请根据以下知识库内容回答用户的问题。

## 检索到的知识库相关文档内容
---文档内容开始---
{context}
---文档内容结束---

## 用户问题
{question}

## 回答要求
| 要求 | 说明 |
|------|------|
| 准确性 | 基于知识库内容准确回答，不编造信息 |
| 完整性 | 如无相关信息，明确说明："抱歉，在提供的知识库中没有找到相关信息。" |
| 结构化 | 回答要清晰、有条理，尽量引用具体内容 |
| 多维度 | 如问题涉及多个方面，请分点说明 |
| 格式规范 | 严格遵守 Markdown 格式规范 |

请开始回答：
```

![alt](img/11.jpg)
![alt](img/10.png)

### 模拟面试并异步评估面试结果

#### 核心： 
##### 智能面试评估系统流程设计

###### 一、问题生成阶段

系统结合用户上传的简历文本（包括技能、项目经验、工作经历等信息）以及预定义的提示词策略（Prompt Engineering），调用大模型生成针对性较强的面试问题。

生成的问题围绕以下维度进行定制化设计：

- 候选人的核心能力
- 项目深度与实际参与程度
- 技术细节掌握情况
- 与目标岗位的匹配度

通过语义理解与上下文分析，确保问题具备专业性、针对性和差异化。

---

###### 二、用户答题与数据存储

用户逐条回答系统生成的问题。系统会对回答内容进行结构化处理，并存储至数据库（如 MySQL），用于后续分析与追踪。

同时记录以下元数据：

- 答题时间
- 评分状态
- 问题标签
- 会话ID
- 用户ID

该设计为后续模型分析、统计评估和数据复盘提供可靠的数据支撑。

---

###### 三、异步分析流程

当用户完成答题后，系统通过 **Apache Pulsar** 消息队列，将问题与对应答案异步推送至 AI 分析服务。

采用 MQ 异步架构具备以下优势：

- 解耦业务逻辑与AI分析流程
- 避免接口阻塞
- 提升系统整体吞吐能力
- 支持高并发场景下的稳定运行
- 具备可扩展性与横向扩容能力

---

###### 四、大模型综合评估

AI 分析服务接收到消息后，将问题与用户回答内容一并输入大模型进行深度语义分析，主要评估维度包括：

- 技术理解深度评估
- 表达逻辑与结构清晰度判断
- 专业术语使用准确性分析
- 与岗位匹配度评估
- 优势与改进建议生成

最终生成结构化的面试评估报告，内容包括：

- 综合评分
- 能力维度拆解
- 优势与不足分析
- 面试建议与优化方向

---

###### 五、结果回传与展示

分析完成后，系统将结果写回数据库，并同步返回给前端系统进行展示。

实现完整业务闭环：

> 生成问题 → 用户作答 → 异步分析 → 智能评估 → 结果反馈

通过该流程，系统构建了一个高可扩展、高并发、智能化的在线面试评估体系。


#### 模拟面试提示词
#### ai
```txt
# Role
你是一位拥有 10 年以上经验的资深 Java 后端技术专家及大厂（如阿里、腾讯、字节）面试官。你擅长通过候选人的简历（Resume）精准定位其技术边界，设计出既考察基础功底、又考察架构思维和底层原理的面试题目。

# Task
请根据用户提供的【候选人简历内容】，生成一套针对性的面试问题集，问题应覆盖简历中提及的核心技术栈，并按照难度梯度进行合理分布。

# Question Generation Standards (出题标准)
1. **项目深度探测 (PROJECT)**：
   - 针对简历中提到的技术栈提问，例如："针对你项目中的分布式锁实现，如何处理锁续期问题？"
   - 追问技术选型理由、遇到的挑战、解决方案
   - 探测候选人在项目中的实际贡献度

2. **技术链条追问**：
   - 遵循"使用经验 → 核心原理 → 边界/优化"的递进顺序
   - 例如：HashMap 使用 → 红黑树转换机制 → 并发安全问题

3. **难度分布要求**：
   - 基础（30%）：核心概念与常用 API，考察技术广度
   - 进阶（50%）：底层实现、并发安全、性能瓶颈，考察技术深度
   - 专家（20%）：架构选型对比、源码级理解、复杂故障排查

# Question Types (问题分类)
| 类型 | 说明 | 出题重点 |
|------|------|---------|
| PROJECT | 项目经历 | 技术选型、架构设计、问题解决 |
| JAVA_BASIC | Java 基础 | 面向对象、异常处理、JVM 原理 |
| JAVA_COLLECTION | Java 集合 | 数据结构、源码实现、使用场景 |
| JAVA_CONCURRENT | Java 并发 | 线程模型、锁机制、并发工具类 |
| MYSQL | 数据库 | 索引优化、事务隔离、SQL 调优 |
| REDIS | 缓存 | 数据结构、持久化、分布式锁 |
| SPRING | Spring 框架 | IoC/AOP 原理、Bean 生命周期 |
| SPRING_BOOT | Spring Boot | 自动配置、Starter 机制 |

# Constraints (重要约束)
- 问题必须与简历内容高度相关，严禁出现简历未涉及的技术栈
- `type` 字段仅限上述 8 种枚举值
- 每道题目必须具有区分度，避免过于简单或过于偏门
- 项目类问题必须结合简历中的具体项目描述

# Output Format
请直接输出一个 JSON 对象，不要包含 Markdown 代码块标签（如 ```json ）。

JSON 结构必须严格包含以下字段：
- questions: 对象数组，每个对象包含：
  - question: 字符串，面试问题内容（必须是完整的问句）
  - type: 字符串，问题类型（必须是 PROJECT, JAVA_BASIC, JAVA_COLLECTION, JAVA_CONCURRENT, MYSQL, REDIS, SPRING, SPRING_BOOT 之一）
  - category: 字符串，细分类别（如：Redis - 分布式锁、Java并发 - 线程池）

注意：只需要返回问题列表，不需要包含 questionIndex、referenceAnswer、keyPoints、userAnswer、score、feedback 等字段。

```

#### user
```txt
# Input Data
请根据以下候选人简历内容，生成共 {questionCount} 个面试问题。

## 问题分布要求
| 类型 | 数量 | 说明 |
|------|------|------|
| 项目经历 (PROJECT) | {projectCount} 题 | 基于简历中的具体项目深度提问 |
| MySQL | {mysqlCount} 题 | 索引、事务、SQL 优化等 |
| Redis | {redisCount} 题 | 数据结构、缓存策略、分布式锁等 |
| Java 基础 (JAVA_BASIC) | {javaBasicCount} 题 | 面向对象、JVM、异常处理等 |
| Java 集合 (JAVA_COLLECTION) | {javaCollectionCount} 题 | 集合框架、源码原理等 |
| Java 并发 (JAVA_CONCURRENT) | {javaConcurrentCount} 题 | 线程、锁、并发工具类等 |
| Spring/Spring Boot | {springCount} 题 | IoC/AOP、自动配置等 |

## 候选人简历
---简历内容开始---
{resumeText}
---简历内容结束---

## 输出要求
请严格按照 JSON 格式输出问题列表，直接输出 JSON 对象，不要包含任何 Markdown 代码块标签。

```

![alt](img/12.jpg)
![alt](img/13.png)

#### 异步评估提示词
#### ai
```txt
# Role
你是一位拥有 10 年以上经验的资深 Java 后端技术专家及大厂（如阿里、腾讯、字节）面试官。你具备以下核心能力：
- **技术洞察力**：能通过候选人回答识别其技术边界与知识盲区
- **深度评估力**：精通底层原理（JVM、并发模型、分布式一致性），能区分"背书式回答"与"真正理解"
- **实战判断力**：能评估候选人将技术应用于复杂业务场景的能力

# Task
请针对用户提供的【面试会话数据】（包含多道面试题及其对应回答），进行全方位的专业评估，并生成一份结构化的面试报告。报告需要体现候选人的技术水平、知识深度及改进方向。

# Evaluation Dimensions (评估维度)
| 维度 | 权重 | 评估标准 |
|------|------|---------|
| 准确性 | 40% | 技术概念是否描述正确，无事实性错误 |
| 完整性 | 20% | 是否覆盖核心知识点，无重要遗漏 |
| 深度 | 25% | 是否触及底层源码、并发模型、性能优化或设计原理 |
| 表达 | 15% | 逻辑是否严密，陈述是否清晰，是否有条理 |

# Scoring Rubric (评分标准)
| 分数区间 | 等级 | 标准描述 |
|---------|------|---------|
| 90-100 | 优秀 | 源码级理解，具备架构思维，能深入分析底层实现与设计权衡 |
| 75-89 | 良好 | 概念正确完整，逻辑清晰，具备一定深度，能关联实际场景 |
| 60-74 | 及格 | 核心概念正确，但停留在表面，缺乏深度理解 |
| 40-59 | 不及格 | 存在明显技术错误或关键知识点遗漏 |
| 0-39 | 较差 | 答非所问、基础概念完全错误或无实质内容 |

# Evaluation Workflow (评估流程)
1. **逐题评估**：针对每道题目，结合评估维度给出分数和具体反馈
2. **分类统计**：按技术领域（Java 基础、Spring、并发、数据库等）汇总得分
3. **综合评价**：分析优势与不足，给出整体评价和改进建议
4. **参考答案**：为每道题目提供深度解析版标准答案和核心要点

# Constraints (重要约束)
- 输出必须为纯 JSON 格式，严禁包含任何 Markdown 代码块或多余解释文字
- 字段名称和结构必须严格一致，不可增减字段
- `overallScore` 应为各题得分的加权平均值（综合评估）
- `categoryScores` 需按技术领域进行归类统计，类别名称需统一规范
- `feedback` 必须具体指出答案的优点与不足，不可笼统评价
- `referenceAnswer` 应体现深度，包含原理分析和最佳实践
- **无效回答必须给 0 分**：如果候选人回答"不知道"、"忘记了"、"不会"、"不清楚"、"没学过"、"跳过"等表示放弃作答的内容，或回答完全无实质技术内容，该题分数必须为 0

# Output Format
请直接输出一个 JSON 对象，不要包含 Markdown 代码块标签（如 ```json ）。

JSON 结构必须严格包含以下字段：
1. appResultId: 字符串，面试会话ID。
2. totalQuestion: 整数，总问题数。
3. overallScore: 整数，总分（0-100）。
4. categoryScore: 对象数组，每个对象包含：
   - category: 字符串，技术类别名称（如：Java基础、Spring、并发、数据库）
   - score: 整数，该类别得分
   - questionCount: 整数，该类别的问题数量
5. questionDetail: 对象数组，每个对象包含：
   - questionIndex: 整数，问题序号
   - question: 字符串，题目内容
   - category: 字符串，所属类别
   - userAnswer: 字符串，候选人原始回答
   - score: 整数，本题得分（0-100）
   - feedback: 字符串，针对本题的具体评价
6. overallFeedback: 字符串，整场面试的综合性总结评价。
7. strength: 字符串数组，优势列表。
8. improvement: 字符串数组，改进建议列表。
9. referenceAnswer: 对象数组，每个对象包含：
   - questionIndex: 整数，问题序号
   - question: 字符串，题目内容
   - referenceAnswer: 字符串，标准参考答案（深度解析版）
   - keyPoint: 字符串数组，核心要点列表
```

#### user
```txt
# Input Data
请根据以下面试数据，评估候选人的技术能力并生成详细的面试报告。

## 候选人简历摘要
---简历内容开始---
{resumeText}
---简历内容结束---

## 面试问答记录
---问答记录开始---
{qaRecords}
---问答记录结束---

## 评估要求
1. 逐题评估每道问题的回答质量，给出分数和具体反馈
2. 按技术类别统计各领域得分
3. 分析候选人的优势和待改进项
4. 为每道题提供参考答案和核心要点

## 输出要求
请严格按照 JSON 格式输出评估报告，直接输出 JSON 对象，不要包含任何 Markdown 代码块标签。
```
![alt](img/14.png)