# AI_LOG

本课程允许使用 AI 编程助手，我把实验四到实验七以及整理仓库时用到的实质性协作记在这里。补全、查语法、解释报错这类零散使用不逐条记录，在 README 的“AI 使用声明”里统一说明。模型版本随服务端更新，本机使用时间为 2026-12-01 起。

工具：DeepSeek 编程助手（Web 对话）。使用方式大多是先给它技术基线、类名和已有代码，让它出单文件或一段方案，再复制到 IDEA 里编译、部署、看页面和数据库结果。

截至 2026-12-30 共 12 条：2026-12-01 有 7 条；2026-12-02、2026-12-28、2026-12-29 各 1 条；2026-12-30 有 2 条。后面的重要协助继续往这张表里补，不只在第一轮留痕。

| 时间 | 目的与提示要点 | AI 产出摘要 | 我做了什么修改 | 验证与对应记录 |
| --- | --- | --- | --- | --- |
| 2026-12-01 | 写一个 Java EE 8 + Tomcat 9 的报名 Servlet：接收 `activityId`、`action`，登录用户从 session 的 `loginUser` 取，处理中文编码 | 生成了 `@WebServlet("/signup")` 的 Servlet，含取 session、解析参数、报名/取消分支和 `sendRedirect` | 补 `response.setContentType("text/html;charset=utf-8")`；跳转改用 `request.getContextPath()`；`activityId` 增加 `NumberFormatException` 捕获，避免非法参数直接 500。**这个版本只判断了是否重复报名**，活动状态、报名时间窗、名额上限都没有做 | 学生账号报名、取消各一次，详情页人数 0→1→0；`?activityId=abc` 显示提示而不是 500。快照见 `docs/SignUpServlet_MVP_snapshot.java`，对应提交 `4328e448` |
| 2026-12-01 | 把报名规则从 Servlet 下沉到 Service，要检查活动 `normal`、`sign_start~sign_end`、`max_num`、重复报名，取消只在报名截止前允许 | `SignUpService` 的 R1~R5 检查，返回 `Result(ok, message)`；Servlet 只传参数并把消息写入 session | Servlet 保留参数校验，活动详情页读取 `signMsg` 显示；重复报名同时受业务检查和 `(activity_id, user_id)` 唯一键保护；并发下“先 count 再 insert”会超卖的问题没有解决，只记录在审查文档里 | 重复报名、名额已满、报名截止、未报名签到四类场景用 `sql/demo-data.sql` 做了回归。提交 `c9444494`、`a632545b`、`ee1b2511` |
| 2026-12-01 | 部署加固：数据库连接不能写死在 Java 里，要能换环境；再加一个不依赖 Spring 的探活接口 | 建议用系统属性/环境变量覆盖 `db.properties`，连接池加 `validationQuery`；建议手写 HealthServlet | 采纳。按“系统属性 > `CAMPUS_DB_*` > `db.properties`”实现三级取值，空口令也允许（只把 null 当没配置）；`/health` 数据库连不上时返回 503。AI 提的 Spring Boot Actuator 需要 Jakarta EE 9+，拒绝 | 同一份 WAR 把端口 3306 改成 3307、口令置空后，`/health` 返回 `status:UP`、`database:8.0.28`，登录和报名仍正常。提交 `712f386f`、`8ba848d3` |
| 2026-12-01 | 单独开发 `/health`：不用 Spring，做一个 GET 请求能返回 JSON 的探活接口，正常 200、数据库不可用 503，字段要含状态、Java 版本、Servlet 规范和数据库版本 | AI 给出 `@WebServlet("/health")` 的 HealthServlet 写法：调用 `DBUtil.databaseVersion()`，用 `setStatus` 区分 200/503，用 `PrintWriter` 输出 `status`、`app`、`javaVersion`、`servletApi`、`database`、`time` | 我核对了 `javax.servlet` 依赖和响应类型，把这个组件放在 `src/main/java/com/club/servlet/HealthServlet.java`；数据库连接失败走返回 DOWN 和 HTTP 503 的分支；没有采用 Spring Boot Actuator | Tomcat 9.0.124 部署后访问 `/health` 返回 200，JSON 中 `status=UP`、`javaVersion=11.0.33.1`、`servletApi=4.0`、`database=8.0.28`；503 分支通过代码核对，没有单独截故障图。对应提交 `712f386f` |
| 2026-12-01 | 写 `DEPLOY.md`、`docker-compose.yml`、`deploy/verify.bat`，覆盖建库字符集、HTTP 端口、上下文路径和常见故障 | 给出部署步骤骨架、Docker Compose 和批处理验证脚本；其中出现过 `tomcat:latest`、Tomcat 10 和修改 `web.xml` 版本的写法 | 删掉 Tomcat 10/Jakarta 相关内容，镜像固定为 `tomcat:9.0-jdk11-temurin`；补充 `mysql --default-character-set=utf8mb4` 导入命令；本机没有 Docker，Compose 文件**没有实际运行过**，所以在文件头注明“未验证” | 本机用 Tomcat 9.0.124 手工部署 WAR、`/health` 探活、学生报名与签到均通过；配对同学用 tomcat7-maven-plugin 也跑通了主流程，回执在 `docs/partner/`。提交 `ad334397`、`2aa9f44b`、`16194c5d` |
| 2026-12-01 | 审查 AI 生成的报名代码和 `DBUtil`，按正确性、安全性、可维护性三层看 | 指出报名规则缺失、连接信息硬编码、先 count 再 insert 有并发超卖风险 | 报名规则和连接配置按审查意见改了；并发超卖风险保留并写进 `docs/AI-REVIEW.md`，没有用“加锁”把问题遮过去 | 审查记录见 `docs/AI-REVIEW.md`，提交 `9cdf7f81` |
| 2026-12-01 | 搭档项目部署时 Maven 很慢、接口连不上、登录返回 500，让它帮忙判断原因 | 建议用 `-o` 离线加速、把 `application.yml` 的 URL 改成 3307、检查是否 BCrypt 加密 | 三条都没有直接采纳：本地仓库是空的，离线一定失败，真正原因是 HTTP 镜像；按约定不改搭档源码，启动时用 `--spring.datasource.url` 覆盖；500 是 PowerShell 传 JSON 时引号被吞，改用 `--data-binary @login.json` 后返回 200 | 构建 `BUILD SUCCESS`，`stu001/123456` 登录后任务列表返回 3 条。过程在实验六报告中，接口返回留存于 `reports/evidence` |
| 2026-12-02 | 整理八份实验报告、截图和证据并归档到仓库的 `reports/` 目录 | 给出按报告、证据、截图、实验源码分目录的结构和提交拆分 | 我确认了上传范围，没有把 `_env`、`target`、`.jar`、`.zip` 这些环境和构建产物传上去；回执 PDF 单独保留 | 上传后逐个文件比对远端 blob 哈希，217 个文件一致。提交 `5d905566`、`206fc843`、`c8e478b2` |
| 2026-12-28 | 老师指出仓库名和必备文件不符合课程设计规范，要求补 `AI_LOG`、需求文档、架构与数据库文档，并把仓库迁到 `javaee-cd-2026-24110741098-chenhanfeng` 格式 | 起草了 [需求文档](需求文档.md)、[架构与数据库文档](架构与数据库文档.md) 和本文件，重写了 README 的目录、数据库配置和运行步骤 | 对照 `pom.xml`、`schema.sql`、Servlet/DAO/Service 实际核对后，删掉代码没有实现的功能描述；把密码明文、JSP 跨层调用、活动归属校验不足、并发超卖等问题写进“已知问题”，没有写成已完成。本轮没有改动业务代码 | 文档里的路径、表名、索引、提交号均可对照源码和 Git 历史；本轮提交信息见仓库 `main` 分支最新提交 |
| 2026-12-29 | 按平台第一轮评语补全架构文档 1.1 节，核对 README 和全部 SQL 路径，给活动状态增加数据库 CHECK，并确认 HealthServlet 是否真的存在 | 我先把评语逐条对照仓库和远端；AI 协助起草了 DAO/Service 类级职责表、SQL 路径索引和旧库迁移 SQL | 发现 `HealthServlet` 已在 `src/main/java/com/club/servlet/HealthServlet.java`，没有重复创建，也没有从架构文档删掉；在 `schema.sql` 的 `activity` 表内加 `chk_status`，另写 `sql/migrations/20261229_add_activity_status_check.sql` 给旧库升级；README 改成按实际路径列目录并列出全部 SQL；架构文档补全 DAO/Service 分工，并在待改进项里点名 `SignUpService` 并发。本轮未改 Java 业务代码 | 在 MySQL 8.0.28 的临时库里执行 `schema.sql`：`chk_status` 存在，`normal` 能插入，`bogus` 报 `ERROR 3819 (HY000): Check constraint 'chk_status' is violated`；模拟旧表后执行迁移脚本也能补上约束，临时库已删除 |
| 2026-12-30 | 按第二轮评语补 `demo-data.sql` 的三种状态、HealthServlet 开发记录、并发风险说明和 README 的 SQL 目录说明，并补齐中期演示需要的状态切换、状态标识和禁用报名按钮 | 我先核对源码和远端，确认 HealthServlet、7.1 中的并发说明和 README 的 SQL 路径其实已经存在，但描述不够集中；AI 协助起草 8 条演示活动、状态校验和页面按钮的修改，以及文档重排 | `sql/demo-data.sql` 改成 normal 5 条、end 2 条、cancel 1 条并显式写 `status`；`SignUpService.cancel` 增加活动必须为 `normal` 的校验；`ActivityManageServlet` 校验 `status` 参数；活动详情页显示 `进行中（normal）` 等状态，非 `normal` 显示禁用按钮；管理页增加“取消”和“恢复进行”；架构文档新增 7.1 并补关键路径；README、DEPLOY、需求文档同步。密码明文、JSP 跨层等旧问题没有在这一轮修 | MySQL 8.0.28 临时库执行 `schema.sql` + `demo-data.sql`：8 条演示活动计数为 normal=5、end=2、cancel=1，非法状态被 `chk_status` 拒绝；用临时库调用 `SignUpService.cancel`，end/cancel 状态均拒绝、normal 状态可以取消，取消后还能重新报名；`javac` 全量编译 24 个 class 通过，Tomcat 9 Jasper `JspC` 编译全部 JSP 退出码 0 |
| 2026-12-30 | 按评语检查提交信息，把最近 5 条提交改成更明确的 `type(scope): 说明` | 逐条读了 37 条提交；实际没有单独的 `fix bug` 提交，最近 5 条也不是只有 `update`，但缺少 scope，AI 建议把修改对象和动作写完整 | 本机没有 git，按 `git commit --amend` 的效果用 GitHub Git Data API 重建最近 5 条提交：保留 tree、父链、作者和提交时间，只替换 message，再 force 更新 `main`；旧 head `b5bc4680` 仍可按 SHA 追溯，旧 5 条提交从 main 链上移出 | 旧 `0063ce71`、`32ff70a5`、`6256fa08`、`7c6be25a`、`b5bc4680` 重写为 `5d8029a2`、`9e171858`、`f9aefffc`、`3d6e388f`、`24c3f9da`；新旧 tree 均一致，随后再追加本轮功能和文档提交 |

## 没有采纳的 AI 建议

这几条在实验四到实验七里反复出现，和课程基线或项目实际情况不符，单独列出来方便复核：

1. 升级到 Tomcat 10 / Jakarta EE，把 `javax.servlet.*` 改成 `jakarta.servlet.*`。课程固定 Java EE 8，全工程 60 处 import 会全部失效，拒绝。
2. 改用 Spring Boot 3。它要求 JDK 17 和 Jakarta EE，课程不允许，也超出了本项目的规模，拒绝。
3. Docker 镜像用 `tomcat:latest`，或者用 Spring Boot Actuator 做健康检查。前者会滑到 Tomcat 10 以上，后者与本项目零额外依赖的目标不符，都拒绝。
4. 报名名额用“查一下再插入”就够了。这个写法单线程能跑通，但并发时不安全；本项目暂时保留现状并记录风险，不把“跑通一次”当成正确。

## 说明

表里的时间按 Git 提交日期和实验报告日期填写。功能是否实现以仓库里的代码为准；报告里写的“通过”，对应的截图、JSON 返回和数据库记录在 `reports/evidence` 和 `reports/shots`。本日志的文字由 AI 帮助整理，事实和最终取舍由我核对确认。
