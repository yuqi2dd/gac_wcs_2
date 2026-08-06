#!/usr/bin/env python3
"""云服务器一键部署（系统已预装 nginx + JDK）。

适用：重装后的单机开发环境。本机构建产物 → 上传安装 → 配置 nginx 反代
（80/443）→ 启动 wcs_web（8088）→ 健康检查。

前置（本机）：
  - 已构建 JAR：wcs_backend/wcs_web/target/wcs_web-0.1.0-SNAPSHOT.jar
  - 已构建前端：wcs_frontend/dist/index.html
    （可用 ./scripts/deploy/build-backend.sh 与 build-frontend.sh）
  - Python 依赖：paramiko

前置（服务器，root）：
  - 已安装 nginx、JDK/JRE（建议 21）、curl
  - SSH 密码登录可用

环境变量：
  WCS_DEPLOY_HOST       默认 111.228.24.144
  WCS_DEPLOY_USER       默认 root
  WCS_DEPLOY_PASSWORD   必填（或写在下方默认值，勿提交真实密码到公开仓库）
  WCS_DEPLOY_PORT       默认 22
  WCS_DEPLOY_HTTPS      默认 1（生成自签证书并启用 443）
  WCS_DEPLOY_SKIP_BUILD 默认 0；设为 1 时不检查本机构建产物是否过旧

用法（仓库根目录）：
  set WCS_DEPLOY_PASSWORD=***
  python scripts/deploy/deploy_cloud.py
"""
from __future__ import annotations

import io
import os
import socket
import sys
import tarfile
import time
from pathlib import Path

import paramiko

HOST = os.environ.get("WCS_DEPLOY_HOST", "111.228.24.144")
USER = os.environ.get("WCS_DEPLOY_USER", "root")
PASSWORD = os.environ.get("WCS_DEPLOY_PASSWORD", "Atos@12@34")
PORT = int(os.environ.get("WCS_DEPLOY_PORT", "22"))
ENABLE_HTTPS = os.environ.get("WCS_DEPLOY_HTTPS", "1") != "0"

ROOT = Path(__file__).resolve().parents[2]
BACKEND_JAR = ROOT / "wcs_backend" / "wcs_web" / "target" / "wcs_web-0.1.0-SNAPSHOT.jar"
FRONTEND_DIST = ROOT / "wcs_frontend" / "dist"
DEPLOY_DIR = ROOT / "deploy"
NGINX_CONF = DEPLOY_DIR / "nginx" / "wcs.conf"
WCS_HOME = "/home/wcs"


def connect() -> paramiko.SSHClient:
    """建立 SSH 连接。"""
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(
        HOST,
        port=PORT,
        username=USER,
        password=PASSWORD,
        timeout=30,
        allow_agent=False,
        look_for_keys=False,
    )
    return client


def run(client: paramiko.SSHClient, cmd: str, check: bool = True, timeout: int = 300) -> tuple[int, str]:
    """远程执行命令并打印输出。"""
    display = cmd if len(cmd) < 200 else cmd[:200] + "..."
    print(f"$ {display}")
    _stdin, stdout, stderr = client.exec_command(cmd, get_pty=True, timeout=timeout)
    out = stdout.read().decode("utf-8", errors="replace")
    err = stderr.read().decode("utf-8", errors="replace")
    code = stdout.channel.recv_exit_status()
    text = (out + err).strip()
    if text:
        print(text[-6000:])
    if check and code != 0:
        raise RuntimeError(f"命令失败 ({code}): {cmd}")
    return code, text


def sftp_put(client: paramiko.SSHClient, local: Path, remote: str) -> None:
    """上传文件。"""
    print(f"upload {local} -> {remote} ({local.stat().st_size} bytes)")
    sftp = client.open_sftp()
    try:
        sftp.put(str(local), remote)
    finally:
        sftp.close()


def sftp_put_bytes(client: paramiko.SSHClient, data: bytes, remote: str) -> None:
    """上传字节内容。"""
    print(f"upload bytes -> {remote} ({len(data)} bytes)")
    sftp = client.open_sftp()
    try:
        with sftp.file(remote, "wb") as f:
            f.write(data)
    finally:
        sftp.close()


def require_local_artifacts() -> None:
    """检查本机构建产物是否存在。"""
    if not BACKEND_JAR.is_file():
        raise FileNotFoundError(
            f"缺少后端 JAR: {BACKEND_JAR}\n请先执行: mvn -pl wcs_web -am package \"-Dmaven.test.skip=true\"\n"
            f"或: ./scripts/deploy/build-backend.sh"
        )
    if not (FRONTEND_DIST / "index.html").is_file():
        raise FileNotFoundError(
            f"缺少前端 dist: {FRONTEND_DIST / 'index.html'}\n请先执行: ./scripts/deploy/build-frontend.sh"
        )
    if not NGINX_CONF.is_file():
        raise FileNotFoundError(f"缺少 nginx 配置: {NGINX_CONF}")


def make_backend_tar() -> Path:
    """打包后端 JAR。"""
    out_dir = ROOT / "dist" / "deploy"
    out_dir.mkdir(parents=True, exist_ok=True)
    stamp = time.strftime("%Y%m%d%H%M%S")
    name = f"wcs-web-0.1.0-SNAPSHOT-{stamp}"
    tar_path = out_dir / f"{name}.tar.gz"
    with tarfile.open(tar_path, "w:gz") as tar:
        data = BACKEND_JAR.read_bytes()
        info = tarfile.TarInfo(name=f"{name}/wcs_web.jar")
        info.size = len(data)
        tar.addfile(info, io.BytesIO(data))
    print("后端包:", tar_path)
    return tar_path


def make_frontend_tar() -> Path:
    """打包前端 dist（同域 env.js）。"""
    (FRONTEND_DIST / "env.js").write_text(
        "window.__WCS_ENV__ = {\n  authMode: 'legacy-api',\n  apiBaseUrl: '',\n};\n",
        encoding="utf-8",
    )
    out_dir = ROOT / "dist" / "deploy"
    out_dir.mkdir(parents=True, exist_ok=True)
    stamp = time.strftime("%Y%m%d%H%M%S")
    name = f"wcs-frontend-{stamp}"
    tar_path = out_dir / f"{name}.tar.gz"
    with tarfile.open(tar_path, "w:gz") as tar:
        for path in FRONTEND_DIST.rglob("*"):
            if path.is_file():
                tar.add(path, arcname=f"{name}/{path.relative_to(FRONTEND_DIST).as_posix()}")
    print("前端包:", tar_path)
    return tar_path


def detect_java_home(client: paramiko.SSHClient) -> str:
    """探测远程 JAVA_HOME（输出标记行 JAVA_HOME=...）。"""
    _code, out = run(
        client,
        r"""
set -e
if [ -n "${JAVA_HOME:-}" ] && [ -x "${JAVA_HOME}/bin/java" ]; then
  echo "JAVA_HOME=${JAVA_HOME}"
  "${JAVA_HOME}/bin/java" -version
  exit 0
fi
JAVA_BIN=$(command -v java)
REAL=$(readlink -f "$JAVA_BIN" 2>/dev/null || echo "$JAVA_BIN")
HOME_CAND=$(dirname "$(dirname "$REAL")")
if [ -x "${HOME_CAND}/bin/java" ]; then
  echo "JAVA_HOME=${HOME_CAND}"
else
  echo "JAVA_HOME=$(dirname "$REAL")"
fi
java -version
""",
        check=True,
    )
    java_home = ""
    for ln in out.splitlines():
        s = ln.strip()
        if s.startswith("JAVA_HOME="):
            java_home = s.split("=", 1)[1].strip()
            break
    if not java_home:
        raise RuntimeError("无法探测 JAVA_HOME，请在服务器设置 JAVA_HOME 后重试")
    print("探测到 JAVA_HOME =", java_home)
    return java_home


def env_content(java_home: str) -> str:
    """生成 /home/wcs/config/wcs-web.env。"""
    return f"""SPRING_PROFILES_ACTIVE=dev
WCS_WEB_PORT=8088
WCS_FRONTEND_DIR=/home/wcs/wcs-frontend
JAVA_HOME={java_home}
WCS_CORS_ALLOWED_ORIGIN_PATTERNS=http://localhost:*,http://127.0.0.1:*,http://{HOST},https://{HOST},http://{HOST}:*,https://{HOST}:*,http://*,https://*

WCS_DB_PRIMARY_URL=jdbc:oracle:thin:@//122.152.231.60:1521/wcspdb1
WCS_DB_PRIMARY_USERNAME=gac_wcs
WCS_DB_PRIMARY_PASSWORD=Atos_4321
WCS_DB_ARCHIVE_URL=jdbc:oracle:thin:@//122.152.231.60:1522/wcs_ofl_pdb
WCS_DB_ARCHIVE_USERNAME=gac_wcs
WCS_DB_ARCHIVE_PASSWORD=Atos_4321
WCS_DB_MD_URL=jdbc:oracle:thin:@//122.152.231.60:1521/wcspdb1
WCS_DB_MD_USERNAME=wcsmd
WCS_DB_MD_PASSWORD=Atos_4321
WCS_DB_MD_ARCHIVE_URL=jdbc:oracle:thin:@//122.152.231.60:1522/wcs_ofl_pdb
WCS_DB_MD_ARCHIVE_USERNAME=wcsmd
WCS_DB_MD_ARCHIVE_PASSWORD=Atos_4321

WCS_JWT_SECRET=change-me-dev-secret-at-least-32-chars
WCS_BOOTSTRAP_ADMIN_USER_ID=admin
WCS_BOOTSTRAP_ADMIN_USERNAME=admin
WCS_BOOTSTRAP_ADMIN_PASSWORD=admin

WCS_LOG_PATH=/home/wcs/logs
WCS_ATTACHMENTS_BASE_PATH=/home/wcs/data/wcs_attachments
WCS_LETTER_OUTPUT_PATH=/home/wcs/data/wcs_letter
WCS_FIELD_EXPORT_OUTPUT_PATH=/home/wcs/data/wcs_field_export

JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC"
"""


def prepare_wcs_layout(client: paramiko.SSHClient) -> None:
    """创建 wcs 用户与目录；校验 nginx / java。"""
    run(
        client,
        r"""
set -e
command -v nginx >/dev/null || { echo 'ERROR: nginx 未安装' >&2; exit 1; }
command -v java >/dev/null || { echo 'ERROR: java 未安装' >&2; exit 1; }
command -v curl >/dev/null || { echo 'ERROR: curl 未安装' >&2; exit 1; }
id wcs >/dev/null 2>&1 || useradd -m -d /home/wcs -s /bin/bash wcs
mkdir -p /home/wcs/{releases,logs,data/wcs_attachments,data/wcs_letter,data/wcs_field_export,config,scripts}
chown -R wcs:wcs /home/wcs
nginx -v
java -version
""",
        check=True,
    )


def configure_nginx(client: paramiko.SSHClient) -> None:
    """下发 nginx 反代配置；可选生成自签证书。"""
    sftp_put(client, NGINX_CONF, "/tmp/wcs.conf")

    ssl_block = ""
    if ENABLE_HTTPS:
        ssl_block = r"""
mkdir -p /etc/nginx/ssl
if [ ! -f /etc/nginx/ssl/wcs.crt ] || [ ! -f /etc/nginx/ssl/wcs.key ]; then
  openssl req -x509 -nodes -days 825 -newkey rsa:2048 \
    -keyout /etc/nginx/ssl/wcs.key \
    -out /etc/nginx/ssl/wcs.crt \
    -subj "/CN=%s"
  chmod 600 /etc/nginx/ssl/wcs.key
  echo '已生成自签证书 /etc/nginx/ssl/wcs.crt'
else
  echo '复用已有自签证书'
fi
""" % HOST

    # 部分发行版默认 server 会抢 80，尽量禁用 default 欢迎页冲突
    run(
        client,
        f"""
set -e
{ssl_block}
cp /tmp/wcs.conf /etc/nginx/conf.d/wcs.conf
# 若存在默认站点且冲突，可按需改名禁用
if [ -f /etc/nginx/conf.d/default.conf ]; then
  mv -f /etc/nginx/conf.d/default.conf /etc/nginx/conf.d/default.conf.disabled || true
fi
if [ -f /etc/nginx/sites-enabled/default ]; then
  rm -f /etc/nginx/sites-enabled/default || true
fi
nginx -t
systemctl enable nginx >/dev/null 2>&1 || true
systemctl reload nginx || systemctl restart nginx
# 放行防火墙（若启用）
if command -v firewall-cmd >/dev/null 2>&1 && systemctl is-active --quiet firewalld; then
  firewall-cmd --permanent --add-service=http || true
  firewall-cmd --permanent --add-service=https || true
  firewall-cmd --reload || true
fi
ss -lntp | grep -E ':80|:443' || true
""",
        check=True,
    )


def wait_health(client: paramiko.SSHClient, url: str, attempts: int = 40) -> bool:
    """轮询健康检查。"""
    for i in range(attempts):
        time.sleep(5)
        _code, out = run(client, f"curl -skS -m 3 {url} || true", check=False)
        print(f"health[{i}] {url}: {out.strip()[:160]}")
        if "UP" in out:
            return True
    return False


def main() -> int:
    print("=== WCS 云服务器部署 ===")
    print(f"目标: {USER}@{HOST}:{PORT}")
    print(f"HTTPS 自签: {'开启' if ENABLE_HTTPS else '关闭'}")

    try:
        require_local_artifacts()
    except FileNotFoundError as ex:
        print(ex, file=sys.stderr)
        return 1

    print("连接中...")
    try:
        client = connect()
    except (paramiko.SSHException, socket.error, OSError) as ex:
        print(f"SSH 失败: {ex}", file=sys.stderr)
        return 1

    try:
        prepare_wcs_layout(client)
        java_home = detect_java_home(client)

        # 启停脚本
        for name in ("start_wcs-web.sh", "stop_wcs-web.sh"):
            sftp_put(client, DEPLOY_DIR / name, f"/tmp/{name}")
            run(
                client,
                f"cp /tmp/{name} {WCS_HOME}/scripts/{name} && "
                f"chown wcs:wcs {WCS_HOME}/scripts/{name} && chmod +x {WCS_HOME}/scripts/{name}",
            )

        # env
        sftp_put_bytes(client, env_content(java_home).encode("utf-8"), "/tmp/wcs-web.env")
        run(
            client,
            f"cp /tmp/wcs-web.env {WCS_HOME}/config/wcs-web.env && "
            f"chown wcs:wcs {WCS_HOME}/config/wcs-web.env && chmod 600 {WCS_HOME}/config/wcs-web.env",
        )

        # 打包上传安装
        backend_tar = make_backend_tar()
        frontend_tar = make_frontend_tar()
        sftp_put(client, backend_tar, f"/tmp/{backend_tar.name}")
        sftp_put(client, frontend_tar, f"/tmp/{frontend_tar.name}")

        for name in ("install-backend.sh", "install-frontend.sh"):
            sftp_put(client, ROOT / "scripts" / "deploy" / name, f"/tmp/{name}")
            run(client, f"chmod +x /tmp/{name}")

        run(client, f"/tmp/install-backend.sh /tmp/{backend_tar.name}")
        run(client, f"/tmp/install-frontend.sh /tmp/{frontend_tar.name}")

        # nginx
        configure_nginx(client)

        # 启动应用（自动化场景不跟读日志，由下方健康检查等待）
        run(client, f"sudo -u wcs {WCS_HOME}/scripts/stop_wcs-web.sh || true", check=False)
        run(
            client,
            f"sudo -u wcs env WCS_START_FOLLOW=0 {WCS_HOME}/scripts/start_wcs-web.sh",
        )

        print("等待应用就绪...")
        healthy = wait_health(client, "http://127.0.0.1:8088/actuator/health")
        if not healthy:
            run(client, f"tail -n 80 {WCS_HOME}/logs/wcs-web.out || true", check=False)
            print("应用健康检查未通过，请查看服务器日志", file=sys.stderr)
            return 2

        run(client, "curl -sS -o /dev/null -w 'app_home=%{http_code}\\n' http://127.0.0.1:8088/", check=False)
        run(client, "curl -sS -o /dev/null -w 'nginx_http=%{http_code}\\n' http://127.0.0.1/", check=False)
        if ENABLE_HTTPS:
            run(
                client,
                "curl -skS -o /dev/null -w 'nginx_https=%{http_code}\\n' https://127.0.0.1/",
                check=False,
            )

        print()
        print("部署完成。")
        print(f"  直连应用:  http://{HOST}:8088/")
        print(f"  Nginx HTTP: http://{HOST}/")
        if ENABLE_HTTPS:
            print(f"  Nginx HTTPS: https://{HOST}/  （自签证书，浏览器需信任）")
        print("  登录默认: admin / admin")
        print("  日志: /home/wcs/logs/wcs-web.out")
        return 0
    finally:
        client.close()


if __name__ == "__main__":
    raise SystemExit(main())
