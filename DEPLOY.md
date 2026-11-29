# 部署清单

构建产物：`mvn -DskipTests package` → `target/MinecraftManager-1.1.5.jar`（已验证可构建）
运行要求：JDK 17、MySQL 8、可连通的 Minecraft RCON、可用的 SMTP。

## 1. 建库
```sql
CREATE DATABASE minecraft_manager_ltd DEFAULT CHARSET utf8mb4;
```

## 2. 首次启动建表
`application.yml` 里 `spring.jpa.hibernate.ddl-auto: update`，第一次启动会自动建表。
注意：Hibernate 会把 `player_info_view` 实体建成**表**，必须先删掉再建视图。

## 3. 建视图（必须，否则列表类接口报错）
```sql
DROP TABLE IF EXISTS player_info_view;
```
然后执行 `sql/player_info_view.mysql.sql`。

## 4. 初始化管理员
执行 `sql/init_admin.sql`（默认 admin / ChangeMe123，登录后请立刻改）。

## 5. 必改配置
| 配置项 | 说明 |
|---|---|
| `api.key` 或环境变量 `API_KEY` | 默认值 `changeme-3944realms-whitelist-key` 必须换掉 |
| `spring.datasource.*` | 数据库地址/账号/密码 |
| `spring.mail.*` | 163 邮箱授权码；`email.enable: true` 才会发审核结果邮件 |
| `minecraft.rcon.*` | MC 服务器 RCON 地址/端口/密码，改白名单依赖它 |

**邮件必须真的能发**：玩家交卷后会同步发送确认邮件，发送异常会触发回滚、删除该次申请。

## 6. 启动
```bash
java -jar MinecraftManager-1.1.5.jar --server.port=8484
```
systemd 示例：
```ini
[Unit]
Description=MinecraftManager
After=network.target mysql.service
[Service]
WorkingDirectory=/opt/minecraftmanager
ExecStart=/usr/bin/java -jar /opt/minecraftmanager/MinecraftManager-1.1.5.jar
Restart=on-failure
[Install]
WantedBy=multi-user.target
```

## 7. 上线验证
```bash
curl -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8484/player/login     # 200
curl -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8484/api/whitelist/stats  # 403
curl -H 'X-API-Key: 你的key' http://127.0.0.1:8484/api/whitelist/stats       # 200
```
再用管理员账号登录 `/admin/login`，确认概览页数据正常。

## 8. 安全建议
- 换掉默认 API Key，数据库/邮箱/RCON 口令不要留 123456
- `operators.password` 是明文存储比对（沿用原实现），建议后续改 BCrypt
- 前面挂 Nginx 做 HTTPS 与限流；`/api/whitelist/*` 只对可信客户端开放
- `static/` 下有 21MB 已不再引用的 layui/jQuery/bootstrap，可删
