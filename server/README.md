# Kdaiy 基础开发平台

## 1.项目介绍

Kdaiy 是一个基于 Spring Boot 的基础开发平台，旨在为开发者提供一套预配置、模块化的后端开发基础架构。它整合了企业应用开发中常用的功能模块，如用户认证、权限管理、定时任务、对象存储、消息通知等，帮助开发者快速启动项目，减少重复性工作，专注于业务逻辑的实现。

## 2.技术栈

*   **核心框架**: Spring Boot 2.7.18, Spring Framework 5.3.33
*   **编程语言**: Java 17
*   **构建工具**: Maven
*   **ORM 框架**: MyBatis-Flex 1.11.4
*   **数据库**: PostgreSQL, MySQL
*   **工具库**: Hutool 5.8.18, Lombok, FastJSON2
*   **其他**: Logback (日志), Kaptcha (验证码), Quartz (任务调度可选)

## 3.项目结构

项目采用 Maven 多模块结构进行组织，便于管理和复用。

```
kplus-parent (根项目)
├── kplus-common (公共模块)
│   ├── kplus-common-basic      # 基础工具类
│   ├── kplus-common-boot       # Spring Boot 基础配置
│   ├── kplus-common-captcha    # 验证码功能
│   ├── kplus-common-msg        # 消息服务（邮件、短信等）
│   ├── kplus-common-oss        # 对象存储（如 MinIO）
│   ├── kplus-common-pay        # 支付相关
│   ├── kplus-common-quartz     # 定时任务
│   └── kplus-common-tools      # 其他通用工具
├── kplus-admin-core      # 后台管理功能核心代码（controller/service/domain），供独立管理端和合并部署复用。
├── kplus-admin           # 独立后台管理启动模块，依赖 kplus-admin-core。
├── kplus-futures         # 合并部署入口，包含业务逻辑，并通过依赖 kplus-admin-core 同时提供后台管理接口。
├── assets                # 项目相关资源文件，如sql文件、工具配置文件、项目文档等。
├── pom.xml               # 父 POM，管理所有子模块和公共依赖
└── README.md             # 项目根说明
```

## 4.项目依赖

项目的核心依赖已在根 `pom.xml` 的 `dependencyManagement` 中统一管理，包括 Spring Boot、Spring Framework、MyBatis-Flex、Hutool、数据库驱动等。各子模块根据需要引入具体依赖。

主要公共依赖包括：
*   `kplus-common-boot`: 提供 Spring Boot 的基础自动配置。
*   `kplus-common-basic`: 提供通用的 Java 工具类。
*   `kplus-common-captcha`: 提供图形验证码生成与验证功能。
*   `kplus-common-msg`: 提供邮件、短信等消息发送功能。
*   `kplus-common-oss`: 提供对象存储服务的抽象与实现。
*   `kplus-common-pay`: 提供支付接口的封装。
*   `kplus-common-quartz`: 提供定时任务的集成。
*   `kplus-common-tools`: 提供代码生成等通用工具。

## 5.项目启动

1.  **环境准备**:
    *   安装 JDK 17 或更高版本。
    *   安装 Maven 3.6+。
    *   安装并配置好 PostgreSQL 或 MySQL 数据库。
2.  **配置**:
    *   合并部署时，在 `kplus-futures/src/main/resources` 目录下修改 `application-dev.yaml`、`application-ds.yaml` 等配置。
    *   独立管理端部署时，在 `kplus-admin/src/main/resources` 目录下修改对应配置。
3.  **构建**:
    *   在项目根目录 `kplus-parent` 下打开终端，执行 Maven 命令进行构建：
        ```shell
        mvn clean install
        ```
    *   只构建合并部署包：
        ```shell
        mvn -pl kplus-futures -am clean package -DskipTests
        ```
    *   只构建独立管理端：
        ```shell
        mvn -pl kplus-admin -am clean package -DskipTests
        ```
4.  **运行**:
    *   合并部署：进入 `kplus-parent/kplus-futures/target/release` 目录，执行 `./run.sh start`，只需启动一个应用。
    *   独立管理端：进入 `kplus-parent/kplus-admin/target/release` 目录，执行 `./run.sh start`。
    *   后续需要拆分部署时，分别启动 `kplus-admin` 和 `kplus-futures` 两个 release 包即可。
    *   停止或重启应用可以使用：
        ```shell
        ./run.sh stop
        ./run.sh restart
        ```

> 合并部署默认使用本地文件存储，目录为 `/uploadFiles/kplus-admin`；独立管理端当前仍使用 MinIO。切换部署方式时，注意同步本地文件目录或迁移对象存储中的历史文件。