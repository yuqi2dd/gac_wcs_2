# 单机开发环境部署（无 nginx / 无 F5）

> 用户 `wcs`，根目录 `/home/wcs/`。`wcs_web` JAR 与前端 dist **分开发布**；前端目录由同一进程 `:8088` 托管。

相关架构：[deploy-architecture-no-nginx.md](./deploy-architecture-no-nginx.md)（生产双机 + F5；本手册为开发单机裁剪）。

## 拓扑

```text
浏览器 → 公网IP:80/443 → nginx → 127.0.0.1:8088 → wcs_web
                                              ├─ REST API
                                              └─ file:/home/wcs/wcs-frontend/   （外置 dist symlink）
               （可选）wcs_batch 旁路 → Oracle
# 也可直连 :8088（不经 nginx）
```

### 一键部署（服务器已装 nginx + JDK）

本机构建后：

```bash
# 仓库根目录；密码用环境变量传入
set WCS_DEPLOY_PASSWORD=***          # PowerShell: $env:WCS_DEPLOY_PASSWORD='***'
python scripts/deploy/deploy_cloud.py
```

脚本会：创建 `wcs` 目录 → 上传安装前后端 → 下发 `deploy/nginx/wcs.conf`（反代 8088，可选自签 HTTPS）→ 启动并健康检查。

## 1. 服务器准备

建议：≥ 2C4G，磁盘 ≥ 40G；JRE/JDK **21**；防火墙/安全组入站 **TCP 8088**，出站可达 Oracle。

```bash
sudo useradd -m -d /home/wcs -s /bin/bash wcs
sudo passwd wcs   # 或配置 SSH 公钥到 /home/wcs/.ssh/authorized_keys

sudo -u wcs mkdir -p \
  /home/wcs/releases \
  /home/wcs/logs \
  /home/wcs/data/wcs_attachments \
  /home/wcs/data/wcs_letter \
  /home/wcs/data/wcs_field_export \
  /home/wcs/config \
  /home/wcs/scripts
```

目录约定：

```text
/home/wcs/
  releases/<pkg>/     # 后端 / 前端版本目录
  wcs-web -> ...      # 当前后端（symlink）
  wcs-frontend -> ... # 当前前端（symlink）
  config/wcs-web.env
  logs/               # 应用日志 + wcs-web.pid / wcs-web.out
  data/
  scripts/            # start_wcs-web.sh / stop_wcs-web.sh
```

安装启停脚本（**不用 systemctl**）：

```bash
sudo cp deploy/start_wcs-web.sh deploy/stop_wcs-web.sh /home/wcs/scripts/
sudo chown wcs:wcs /home/wcs/scripts/start_wcs-web.sh /home/wcs/scripts/stop_wcs-web.sh
sudo chmod +x /home/wcs/scripts/start_wcs-web.sh /home/wcs/scripts/stop_wcs-web.sh
```

## 2. 配置

```bash
sudo cp deploy/env/wcs-web.dev.env.example /home/wcs/config/wcs-web.env
sudo chown wcs:wcs /home/wcs/config/wcs-web.env
sudo chmod 600 /home/wcs/config/wcs-web.env
# 编辑 Oracle / JWT 等真实值
sudo -u wcs vi /home/wcs/config/wcs-web.env
```

关键项：

| 变量 | 说明 |
|------|------|
| `WCS_FRONTEND_DIR` | 固定 `/home/wcs/wcs-frontend`（指向 `releases/` 的 symlink） |
| `WCS_WEB_PORT` | 默认 `8088` |
| `WCS_DB_*` | 四套 Oracle 连接 |
| `WCS_JWT_SECRET` | 开发环境也请改掉默认值 |
| `WCS_LOG_PATH` / `WCS_*_PATH` | 指向 `/home/wcs/logs`、`/home/wcs/data/...` |

## 3. 本机构建

前置：JDK 21、Node ≥ 22、Maven 3.9+。

```bash
# 仓库根目录
chmod +x scripts/deploy/*.sh

./scripts/deploy/build-backend.sh
# 产物：dist/deploy/wcs-web-<version>-<sha>-<stamp>.tar.gz

./scripts/deploy/build-frontend.sh
# 产物：dist/deploy/wcs-frontend-<sha>-<stamp>.tar.gz
# dist/env.js 已写成 apiBaseUrl: ''（同域）
```

可选：`INCLUDE_BATCH=1 ./scripts/deploy/build-backend.sh` 同时打 `wcs_batch.jar`。

**不要**把前端复制进 `wcs_backend/.../static/`。

## 4. 安装与启动

```bash
scp dist/deploy/wcs-web-*.tar.gz dist/deploy/wcs-frontend-*.tar.gz user@host:/tmp/

# 服务器上（仓库脚本可先 scp 到 /home/wcs/scripts）
sudo ./scripts/deploy/install-backend.sh /tmp/wcs-web-*.tar.gz
sudo ./scripts/deploy/install-frontend.sh /tmp/wcs-frontend-*.tar.gz

sudo -u wcs /home/wcs/scripts/start_wcs-web.sh
# 默认会跟读 /home/wcs/logs/wcs-web.out，直到 Started / FAILED 或超时(120s)
# 跳过跟读：WCS_START_FOLLOW=0 sudo -u wcs /home/wcs/scripts/start_wcs-web.sh
# 停止：sudo -u wcs /home/wcs/scripts/stop_wcs-web.sh
```

`wcs-batch`：模块仍为占位，且禁止与旧 Windows batch 双开同一业务任务；本环境不提供 batch 启停脚本，需要时再手工 `java -jar`。

## 5. 验收

```bash
curl -sS http://127.0.0.1:8088/actuator/health
curl -sS -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8088/
curl -sS http://127.0.0.1:8088/env.js
# 期望 apiBaseUrl 为空串

# 浏览器：http://<公网IP>:8088/ → 登录 → 业务页
# 深链刷新前端路由不应 404
```

Swagger（dev）：`http://<IP>:8088/swagger-ui.html`

日志：`/home/wcs/logs/`（见 Log4j2 / `WCS_LOG_PATH`）。

## 6. 日常发版与回滚

**只发前端**

```bash
./scripts/deploy/build-frontend.sh
scp ... user@host:/tmp/
sudo ./scripts/deploy/install-frontend.sh /tmp/wcs-frontend-*.tar.gz
# 一般无需 restart；浏览器强刷即可
```

`install-frontend.sh` 把包解到 `/home/wcs/releases/<pkg>/`，并切换 symlink `/home/wcs/wcs-frontend`。

**只发后端**

```bash
./scripts/deploy/build-backend.sh
sudo ./scripts/deploy/install-backend.sh /tmp/wcs-web-*.tar.gz
sudo -u wcs /home/wcs/scripts/stop_wcs-web.sh
sudo -u wcs /home/wcs/scripts/start_wcs-web.sh
```

**回滚后端**

```bash
sudo ln -sfn /home/wcs/releases/<上一版目录名> /home/wcs/wcs-web
sudo -u wcs /home/wcs/scripts/stop_wcs-web.sh
sudo -u wcs /home/wcs/scripts/start_wcs-web.sh
```

**回滚前端**

```bash
sudo ln -sfn /home/wcs/releases/<上一版前端目录名> /home/wcs/wcs-frontend
# 浏览器强刷；若启动时解析过目录，必要时 restart wcs_web
```

## 7. 与生产「无 nginx」文档的差异

| 项 | 生产文档 | 本开发环境 |
|----|----------|------------|
| 入口 | F5 | 公网 IP:8088 |
| wcs_web | ×2 | ×1 |
| 前端 | 文档写「内嵌」 | **外置** `/home/wcs/wcs-frontend`（symlink），仍由 wcs_web 同端口提供 |
| 用户/目录 | （未约定） | `wcs` / `/home/wcs` |
