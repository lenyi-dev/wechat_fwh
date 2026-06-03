# 微信公众号智能早报助手

## 项目说明

这是一个基于 `Spring Boot + MyBatis + MySQL + Spring Schedule + RestTemplate` 的微信公众号智能助手项目，支持：

- 每天 7:00 自动发送早报
- 雨天提醒
- 公众号文本消息管理提醒事项
- 每分钟扫描并推送到期提醒
- 天气服务封装
- 笑话服务封装，优先调用 OpenAI API
- 微信公众号 access_token 获取、刷新、模板消息、客服消息发送

## 技术栈

- Java 8+
- Spring Boot 2.7.x
- MySQL
- Maven
- MyBatis
- Spring Schedule
- RestTemplate

## 目录结构

```text
src/main/java/com/example/wechatassistant
├── common
├── config
├── controller
├── dto
├── entity
├── exception
├── mapper
├── schedule
├── service
├── service/impl
└── util
```

## 数据库建表

请执行 `src/main/resources/sql/schema.sql`。

## 启动步骤

### 方式一：本机 MySQL

1. 创建 MySQL 数据库，例如 `wechat_assistant`
2. 执行 `src/main/resources/sql/schema.sql`
3. 修改 `src/main/resources/application-dev.yml` 中的数据库、微信公众号、天气、OpenAI 配置
4. 启动项目：

```bash
mvn spring-boot:run
```

### 方式二：Docker Compose 启动 MySQL

1. 确保本机已安装 Docker
2. 启动数据库：

```bash
docker compose up -d
```

3. 这会自动创建 `wechat_assistant` 数据库，并在首次启动时导入建表脚本
4. 修改 `src/main/resources/application-dev.yml` 中的数据库、微信公众号、天气、OpenAI 配置
5. 启动项目：

```bash
mvn spring-boot:run
```

## 公众号接入

在微信公众平台配置服务器地址为：

```text
http(s)://你的域名/wechat/callback
```

并配置 `token`，该值必须与 `application.yml` 中的 `wechat.token` 保持一致。

## 微信指令

- `提醒 2026-06-04 15:00 开项目评审会`
- `我的提醒`
- `删除提醒 123`

## 早报内容

系统会自动拼装：

- 当前日期
- 星期
- 天气
- 最高温度
- 最低温度
- 天气描述
- 空气质量
- 今日待办事项
- 随机笑话

## 说明

如果天气、OpenAI、微信接口尚未配置，项目仍可启动，但对应功能会记录日志并返回降级内容，方便先完成联调。
