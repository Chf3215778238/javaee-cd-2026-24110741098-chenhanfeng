# 校园社团活动报名与签到系统

Java EE 及高级开发课程设计（2026）

- 学号：24110741098
- 姓名：陈寒峰
- 班级：24 软件工程 2 班
- 仓库：<https://github.com/Chf3215778238/javaee-cd-2026-24110741098-chenhanfeng>

系统用于发布校园社团活动、学生报名和活动现场签到。学生可以注册、登录、浏览活动、报名或取消报名，在活动进行期间签到；社团管理员维护自己社团的活动并查看报名、签到名单；超级管理员维护社团和社团负责人。项目按 Java EE 8 的 `javax.servlet.*` 技术栈完成，可在 Tomcat 9 中部署。

## 运行环境

| 项目 | 版本或说明 |
| --- | --- |
| JDK | 8 或 11，编译目标为 Java 8 |
| Web 容器 | Tomcat 9.0.x，不能使用 Tomcat 10 及以上版本 |
| 数据库 | MySQL 8，Druid 连接池 |
| 构建 | Maven，`war` 打包 |
| 页面 | JSP + JSTL，未使用前端框架 |

技术栈的选择原因和放弃的方案见 [`架构与数据库文档.md`](架构与数据库文档.md)。

## 仓库目录（按实际路径核对）

主项目和课程设计文档都在仓库根目录；`reports/` 是实验与搭档项目的归档，不要把它和主项目的 SQL 混在一起。

| 路径（相对仓库根目录） | 实际内容 |
| --- | --- |
| `src/main/java/com/club/dao/` | UserDao、ClubDao、ActivityDao、SignUpDao、SignInDao |
| `src/main/java/com/club/entity/` | User、Club、Activity、SignUp、SignIn |
| `src/main/java/com/club/filter/` | EncodingFilter，统一请求和响应编码 |
| `src/main/java/com/club/service/` | SignUpService，报名、取消报名的业务规则 |
| `src/main/java/com/club/servlet/` | 登录、注册、活动、社团、报名、签到等控制器，以及 ActivityStatusServlet、HealthServlet |
| `src/main/java/com/club/util/` | DBUtil，Druid 数据源和连接参数读取 |
| `src/main/webapp/jsp/` | 16 个 JSP 页面 |
| `src/main/webapp/static/` | `style.css` |
| `src/main/webapp/WEB-INF/` | `web.xml`、`classes/db.properties` |
| `schema.sql` | 主项目的建库、建表、示例账号和活动（根目录） |
| `sql/demo-data.sql` | 主项目的报名、签到演示数据 |
| `sql/migrations/` | 旧库升级脚本 |
| `docs/` | 配对部署记录、AI 审查记录、搭档回执 PDF |
| `reports/` | 实验一至八的报告、证据、截图，以及实验和搭档项目源码快照 |
| `deploy/` | `verify.bat` 部署后验证脚本 |

`HealthServlet` 的实际源码是 `src/main/java/com/club/servlet/HealthServlet.java`，映射路径为 `/health`。`reports/` 里没有它的副本，也不需要另建一份。

根目录的 `sql` 目录实际包含下面两个文件：

```text
sql/
├── demo-data.sql
└── migrations/
    └── 20261229_add_activity_status_check.sql
```

### docs 目录里的文件

| 路径 | 用途 |
| --- | --- |
| `docs/AI-REVIEW.md` | AI 生成报名代码和 DBUtil 的三层审查记录 |
| `docs/PAIRING-DEPLOY.md` | 与郑红的配对部署记录和确认单 |
| `docs/partner/部署回执-CampusClubSign-郑红.pdf` | 搭档部署回执原件（3 页） |
| `docs/DBUtil_before_hardening.java` | 数据库连接加固前快照 |
| `docs/SignUpServlet_MVP_snapshot.java` | 报名 Servlet 的 MVP 快照 |

### SQL 脚本位置

仓库里共有下面这些 SQL 脚本，执行前先看用途：

| 脚本（相对仓库根目录） | 用途 | 是否用于主项目初始化 |
| --- | --- | --- |
| `schema.sql` | 主项目 `campus_club` 建库、5 张表、示例账号和活动 | 是 |
| `sql/demo-data.sql` | 主项目的正常报名、已结束、已取消和签到演示数据 | 是，按需执行 |
| `sql/migrations/20261229_add_activity_status_check.sql` | 给旧版 `activity` 表补 `chk_status` 检查约束 | 旧库升级用 |
| `reports/labs/lab2-jdbc-crud/sql/schema.sql` | 实验二的 `jee_lab.t_score` 成绩表 | 否，实验归档 |
| `reports/labs/lab3-session-filter-jstl/sql/schema.sql` | 实验三复用的成绩表建库脚本 | 否，实验归档 |
| `reports/labs/lab3-session-filter-jstl/sql/lab3.sql` | 实验三的 `sys_user` 登录用户表 | 否，实验归档 |
| `reports/partner-project/backend/sql/campus_errand.sql` | 搭档校园跑腿项目的 `campus_errand` 初始化 | 否，搭档项目快照 |
| `reports/partner-project/backend/sql/upgrade_v2_evaluation.sql` | 搭档项目评价模块 v2 升级 | 否，搭档项目快照 |

## 数据库初始化

建表脚本是根目录的 [`schema.sql`](schema.sql)，包含 `user`、`club`、`activity`、`sign_up`、`sign_in` 五张表和三条示例账号。活动表的 `status` 字段有 `chk_status` 检查约束，数据库只接受 `normal`、`end`、`cancel` 三个值。导入时要指定 utf8mb4，否则中文姓名可能报 `ERROR 1406`：

```bash
mysql -u root -p --default-character-set=utf8mb4 < schema.sql
```

需要验证报名时间窗、名额已满、报名截止和现场签到这几条规则时，再执行 `sql/demo-data.sql`。这个脚本会插入 8 个演示活动：`normal` 5 个、`end` 2 个、`cancel` 1 个，用来覆盖三种活动状态的展示和限制。示例账号的密码都是 `123456`：

| 账号 | 角色 | 用途 |
| --- | --- | --- |
| `admin` | 超级管理员 | 维护社团、指定社团负责人 |
| `clubadmin` | 社团管理员 | 维护本社团活动、查看报名和签到名单 |
| `student` | 学生 | 浏览活动、报名、签到、查看个人中心 |

如果数据库是 2026-12-29 之前用旧版脚本建的，`activity` 表还没有 `chk_status` 约束，执行一次 [`sql/migrations/20261229_add_activity_status_check.sql`](sql/migrations/20261229_add_activity_status_check.sql) 即可；新建库直接执行根目录的 `schema.sql`，不需要再执行这个迁移脚本。这个脚本只改约束，不会修改已有的活动数据；旧库里如果有三个值之外的 `status`，`ALTER TABLE` 会失败，要先把那几行改到 `normal`、`end` 或 `cancel`。

## 活动状态和演示

活动状态在数据库和代码里都是 `normal`（进行中）、`end`（已结束）、`cancel`（已取消）三种，`activity.status` 有 `chk_status` 检查约束兜底。

- 社团管理员进入“活动管理”后，每一行有状态下拉框（进行中 / 已结束 / 已取消）和“切换”按钮，提交到 `POST /manage/activity/status`，由 `ActivityStatusServlet` 处理；
- 学生打开活动详情页，标题旁边会显示“进行中（normal）”“已结束（end）”或“已取消（cancel）”；
- 非 `normal` 的活动不再显示“我要报名”，而是显示禁用的“报名已关闭”按钮，服务端也会拒绝报名、取消报名和签到；
- 执行过 `schema.sql` 后，再执行一次 `sql/demo-data.sql`，8 个演示活动会同时覆盖三种状态，可在活动列表和管理页看到。

权限方面，管理 Servlet 和所有管理 JSP 都会检查角色；社团管理页面只允许超级管理员，活动管理、报名名单、签到名单和活动维护页面只允许社团管理员，并且核对活动是否属于当前管理员负责的社团。修改社团时选择的新负责人会写入 `club.admin_id`。

## 数据库连接配置

连接信息不再写死在 Java 代码里。`DBUtil` 按下面的顺序取值，前面的有值就不再看后面的：

1. JVM 系统属性 `campus.db.url`、`campus.db.user`、`campus.db.password`（驱动是 `campus.db.driver`）；
2. 环境变量 `CAMPUS_DB_URL`、`CAMPUS_DB_USER`、`CAMPUS_DB_PASSWORD`；
3. `src/main/webapp/WEB-INF/classes/db.properties`。

本地开发直接改 `db.properties` 即可。当前仓库里的默认值是 `127.0.0.1:3307`、用户 `root`、空密码，换机器时按自己的 MySQL 端口和口令修改。口令允许为空字符串，所以判断“未配置”时只把 `null` 当作没配置。

## 构建与启动

```bash
# 打包 WAR，产物为 target/campus-sign-1.0-SNAPSHOT.war
mvn clean package -DskipTests

# 可选：用内嵌 Tomcat 7 快速看页面，此时上下文路径是 /
mvn clean tomcat7:run
```

课程基线和正式验证使用 Tomcat 9，而不是内嵌的 Tomcat 7：

```bash
copy target\campus-sign-1.0-SNAPSHOT.war %CATALINA_HOME%\webapps\campus-club.war
%CATALINA_HOME%\bin\startup.bat
```

部署完成后访问 <http://127.0.0.1:8080/campus-club/jsp/login.jsp>，或者先看健康检查 <http://127.0.0.1:8080/campus-club/health>。`/health` 返回 JSON，数据库连不上时返回 503。完整的部署步骤、环境变量写法和八类故障处理放在 [`DEPLOY.md`](DEPLOY.md)。

## 课程设计文档

- [`需求文档.md`](需求文档.md)：角色、用例、功能需求、异常流程和验收标准
- [`架构与数据库文档.md`](架构与数据库文档.md)：分层、模块职责、接口、E-R、表结构和已知问题
- [`AI_LOG.md`](AI_LOG.md)：AI 工具、提示要点、产出和人工修改记录
- [`DEPLOY.md`](DEPLOY.md)：从零部署、验证和故障排查
- [`docs/PAIRING-DEPLOY.md`](docs/PAIRING-DEPLOY.md)：与郑红配对部署的过程和确认单
- [`docs/AI-REVIEW.md`](docs/AI-REVIEW.md)：AI 生成代码的三层审查记录

## AI 使用声明

课程允许使用 AI 编程助手，我在实验四到实验七以及后续整理文档时使用了 DeepSeek 编程助手。它主要用来生成 Servlet/DAO 的样板代码、解释报错、补部署脚本和整理文档初稿；包名、版本、数据库约束、业务规则都由我对照课程基线和实际运行结果确认。AI 提出的 Tomcat 10、Jakarta EE、Spring Boot 3 等建议与课程基线冲突，没有采纳，过程记在 `AI_LOG.md` 和实验报告中。

## 目前的不足

这个项目是在实验过程中逐步补起来的，还没到可以直接用于真实社团的完成度：

- 密码目前以明文存入 `user.password`，只适合课程演示，不能直接上线；
- 部分 JSP 为了少写一层代码直接调用 DAO，`activityDetail.jsp` 等页面还存在跨层调用；
- 报名名额的检查是“先 count 再 insert”，并发报名时可能超过 `max_num`；同一用户的重复报名有唯一键兜底；
- `activity.status` 已经有数据库 `chk_status` 约束，但 `max_num`、积分和时间先后的服务端校验还不完整；
- 没有自动化测试，当前验证主要靠页面操作、接口返回和 `schema.sql`/`sql/demo-data.sql` 中的数据。

这些问题的位置、影响和下一步的修改办法写在 [`架构与数据库文档.md`](架构与数据库文档.md) 的“待改进和已知问题”一节。下一轮课程设计会优先处理密码存储和报名并发。
