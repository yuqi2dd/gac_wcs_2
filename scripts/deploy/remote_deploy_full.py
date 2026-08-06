#!/usr/bin/env python3
"""单机全量远程部署：上传 JRE/Node，本机打后端包，前端源码在远程构建。

适用本机不便跑前端构建的场景：打包 wcs_frontend 源码（不含 node_modules）
上传到服务器，用远程 Node 22 执行 npm install / build，再 install-frontend。

环境变量：WCS_DEPLOY_HOST / WCS_DEPLOY_USER / WCS_DEPLOY_PASSWORD（密码必填）。
前置：本机已有 wcs_web JAR（wcs_backend/wcs_web/target/...）。
"""
from __future__ import annotations

import io
import os
import ssl
import sys
import tarfile
import time
import urllib.request
from pathlib import Path

import paramiko

HOST = os.environ.get("WCS_DEPLOY_HOST", "111.228.24.144")
USER = os.environ.get("WCS_DEPLOY_USER", "root")
PASSWORD = os.environ["WCS_DEPLOY_PASSWORD"]
ROOT = Path(__file__).resolve().parents[2]
JAR = ROOT / "wcs_backend" / "wcs_web" / "target" / "wcs_web-0.1.0-SNAPSHOT.jar"
DEPLOY = ROOT / "deploy"
CACHE = ROOT / "dist" / "cache"
WCS_HOME = "/home/wcs"

JRE_NAME = "OpenJDK21U-jre_x64_linux_hotspot_21.0.6_7.tar.gz"
JRE_URLS = [
    "https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.6%2B7/OpenJDK21U-jre_x64_linux_hotspot_21.0.6_7.tar.gz",
    "https://mirror.ghproxy.com/https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.6%2B7/OpenJDK21U-jre_x64_linux_hotspot_21.0.6_7.tar.gz",
]

NODE_NAME = "node-v22.14.0-linux-x64.tar.xz"
NODE_URLS = [
    "https://nodejs.org/dist/v22.14.0/node-v22.14.0-linux-x64.tar.xz",
    "https://npmmirror.com/mirrors/node/v22.14.0/node-v22.14.0-linux-x64.tar.xz",
    "https://cdn.npmmirror.com/binaries/node/v22.14.0/node-v22.14.0-linux-x64.tar.xz",
]


def ssl_ctx() -> ssl.SSLContext:
    """下载用 SSL 上下文（部分镜像证书不完整时关闭校验）。"""
    ctx = ssl.create_default_context()
    ctx.check_hostname = False
    ctx.verify_mode = ssl.CERT_NONE
    return ctx


def download(urls: list[str], dest: Path, min_size: int) -> Path:
    """按 URL 列表依次下载，命中本地缓存则复用。"""
    CACHE.mkdir(parents=True, exist_ok=True)
    if dest.exists() and dest.stat().st_size > min_size:
        print("cached", dest)
        return dest
    last = None
    for url in urls:
        try:
            print("GET", url)
            req = urllib.request.Request(url, headers={"User-Agent": "wcs-deploy/1.0"})
            with urllib.request.urlopen(req, context=ssl_ctx(), timeout=120) as resp:
                dest.write_bytes(resp.read())
            if dest.stat().st_size > min_size:
                return dest
        except Exception as ex:  # noqa: BLE001
            last = ex
            print("fail:", ex)
    raise RuntimeError(str(last))


def connect() -> paramiko.SSHClient:
    """建立到目标机的 SSH 连接。"""
    c = paramiko.SSHClient()
    c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    c.connect(HOST, username=USER, password=PASSWORD, timeout=30, allow_agent=False, look_for_keys=False)
    return c


def run(c: paramiko.SSHClient, cmd: str, timeout: int = 300) -> tuple[int, str]:
    """在远程执行命令（流式读取输出）。"""
    print("$", cmd if len(cmd) < 180 else cmd[:180] + "...")
    _i, stdout, stderr = c.exec_command(cmd, get_pty=True, timeout=timeout)
    # 流式读取直至命令结束
    chan = stdout.channel
    buf = []
    while True:
        if chan.recv_ready():
            buf.append(chan.recv(65535).decode("utf-8", errors="replace"))
        if chan.recv_stderr_ready():
            buf.append(chan.recv_stderr(65535).decode("utf-8", errors="replace"))
        if chan.exit_status_ready() and not chan.recv_ready() and not chan.recv_stderr_ready():
            break
        time.sleep(0.2)
    code = chan.recv_exit_status()
    text = "".join(buf) + stderr.read().decode("utf-8", errors="replace")
    if text.strip():
        print(text[-5000:])
    return code, text


def put(c: paramiko.SSHClient, local: Path, remote: str) -> None:
    """上传本地文件到远程。"""
    print(f"put {local.name} -> {remote} ({local.stat().st_size} bytes)")
    sftp = c.open_sftp()
    try:
        sftp.put(str(local), remote)
    finally:
        sftp.close()


def put_text(c: paramiko.SSHClient, text: str, remote: str) -> None:
    """将文本写入远程文件。"""
    sftp = c.open_sftp()
    try:
        with sftp.file(remote, "w") as f:
            f.write(text)
    finally:
        sftp.close()


def env_file() -> str:
    """生成写入 /home/wcs/config/wcs-web.env 的开发环境配置。"""
    return """SPRING_PROFILES_ACTIVE=dev
WCS_WEB_PORT=8088
WCS_FRONTEND_DIR=/home/wcs/wcs-frontend
JAVA_HOME=/opt/java/current
PATH=/opt/java/current/bin:/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin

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


def make_backend_tar() -> Path:
    """从本机 JAR 打成后端发布包。"""
    out = ROOT / "dist" / "deploy"
    out.mkdir(parents=True, exist_ok=True)
    name = f"wcs-web-manual-{time.strftime('%Y%m%d%H%M%S')}"
    tar_path = out / f"{name}.tar.gz"
    with tarfile.open(tar_path, "w:gz") as tar:
        data = JAR.read_bytes()
        info = tarfile.TarInfo(f"{name}/wcs_web.jar")
        info.size = len(data)
        tar.addfile(info, io.BytesIO(data))
    return tar_path


def make_frontend_src_tar() -> Path:
    """打包前端源码（不含 node_modules/dist），供远程构建。"""
    src = ROOT / "wcs_frontend"
    out = ROOT / "dist" / "deploy"
    out.mkdir(parents=True, exist_ok=True)
    name = f"wcs-frontend-src-{time.strftime('%Y%m%d%H%M%S')}"
    tar_path = out / f"{name}.tar.gz"
    skip = {"node_modules", "dist", ".umi", ".umi-cache", ".git", "coverage", "node_modules.bak"}
    with tarfile.open(tar_path, "w:gz") as tar:
        for path in src.rglob("*"):
            if not path.is_file():
                continue
            rel = path.relative_to(src)
            if any(p in skip for p in rel.parts):
                continue
            if rel.parts and rel.parts[0].startswith("node_modules.bak"):
                continue
            tar.add(path, arcname=f"{name}/{rel.as_posix()}")
    return tar_path


def main() -> int:
    """下载运行时 → 上传安装后端 → 远程构建前端 → 启动并健康检查。"""
    if not JAR.is_file():
        raise SystemExit(f"missing jar: {JAR}")

    jre = download(JRE_URLS, CACHE / JRE_NAME, 20_000_000)
    node = download(NODE_URLS, CACHE / NODE_NAME, 20_000_000)
    backend_tar = make_backend_tar()
    fe_src_tar = make_frontend_src_tar()

    c = connect()
    try:
        run(
            c,
            "id wcs >/dev/null 2>&1 || useradd -m -d /home/wcs -s /bin/bash wcs; "
            "mkdir -p /home/wcs/{releases,logs,data/wcs_attachments,data/wcs_letter,data/wcs_field_export,config,scripts,build} "
            "/opt/java /opt/node /tmp/wcs-upload; chown -R wcs:wcs /home/wcs",
        )

        put(c, jre, f"/tmp/{JRE_NAME}")
        put(c, node, f"/tmp/{NODE_NAME}")
        put(c, backend_tar, f"/tmp/{backend_tar.name}")
        put(c, fe_src_tar, f"/tmp/{fe_src_tar.name}")
        for name in ("start_wcs-web.sh", "stop_wcs-web.sh"):
            put(c, DEPLOY / name, f"/tmp/{name}")
        put(c, ROOT / "scripts" / "deploy" / "install-backend.sh", "/tmp/install-backend.sh")
        put(c, ROOT / "scripts" / "deploy" / "install-frontend.sh", "/tmp/install-frontend.sh")
        put_text(c, env_file(), "/tmp/wcs-web.env")

        code, _ = run(
            c,
            f"set -e; "
            f"tar -xzf /tmp/{JRE_NAME} -C /opt/java; "
            f"ln -sfn $(ls -d /opt/java/jdk-21* | head -1) /opt/java/current; "
            f"tar -xJf /tmp/{NODE_NAME} -C /opt/node; "
            f"ln -sfn $(ls -d /opt/node/node-v22* | head -1) /opt/node/current; "
            f"ln -sfn /opt/java/current/bin/java /usr/local/bin/java; "
            f"ln -sfn /opt/node/current/bin/node /usr/local/bin/node; "
            f"ln -sfn /opt/node/current/bin/npm /usr/local/bin/npm; "
            f"ln -sfn /opt/node/current/bin/npx /usr/local/bin/npx; "
            f"java -version; node -v; npm -v; "
            f"cp /tmp/start_wcs-web.sh /tmp/stop_wcs-web.sh {WCS_HOME}/scripts/; "
            f"chmod +x {WCS_HOME}/scripts/*.sh /tmp/install-*.sh; "
            f"chown -R wcs:wcs {WCS_HOME}/scripts; "
            f"cp /tmp/wcs-web.env {WCS_HOME}/config/wcs-web.env; chmod 600 {WCS_HOME}/config/wcs-web.env; chown wcs:wcs {WCS_HOME}/config/wcs-web.env; "
            f"/tmp/install-backend.sh /tmp/{backend_tar.name}",
            timeout=600,
        )
        if code != 0:
            return code

        # 在服务器上构建前端并安装
        fe_dir = f"{WCS_HOME}/build/frontend"
        code, _ = run(
            c,
            f"set -e; "
            f"rm -rf {fe_dir}; mkdir -p {fe_dir}; "
            f"tar -xzf /tmp/{fe_src_tar.name} -C /tmp; "
            f"inner=$(find /tmp -maxdepth 1 -type d -name 'wcs-frontend-src-*' | head -1); "
            f"cp -a \"$inner\"/. {fe_dir}/; "
            f"chown -R wcs:wcs {fe_dir}; "
            f"cd {fe_dir}; "
            f"sudo -u wcs env PATH=/opt/node/current/bin:$PATH HUSKY=0 npm install --ignore-scripts --no-fund --no-audit; "
            f"sudo -u wcs env PATH=/opt/node/current/bin:$PATH HUSKY=0 npm run build; "
            f"printf \"%s\\n\" \"window.__WCS_ENV__ = {{ authMode: 'legacy-api', apiBaseUrl: '', }};\" > {fe_dir}/dist/env.js; "
            f"mkdir -p /tmp/fe-pkg/wcs-frontend-built; cp -a {fe_dir}/dist/. /tmp/fe-pkg/wcs-frontend-built/; "
            f"tar -C /tmp/fe-pkg -czf /tmp/wcs-frontend-built.tar.gz wcs-frontend-built; "
            f"/tmp/install-frontend.sh /tmp/wcs-frontend-built.tar.gz",
            timeout=1800,
        )
        if code != 0:
            print("前端远程构建失败；若 frontend 为空将仅有 API", file=sys.stderr)

        run(c, f"sudo -u wcs {WCS_HOME}/scripts/stop_wcs-web.sh || true", timeout=60)
        # 确保 wcs 用户 PATH 含 JAVA_HOME
        run(
            c,
            f"grep -q JAVA_HOME {WCS_HOME}/.bashrc || echo 'export JAVA_HOME=/opt/java/current; export PATH=$JAVA_HOME/bin:$PATH' >> {WCS_HOME}/.bashrc; "
            f"sudo -u wcs bash -lc '{WCS_HOME}/scripts/start_wcs-web.sh'",
            timeout=60,
        )

        healthy = False
        for i in range(40):
            time.sleep(5)
            code, out = run(c, "curl -sS -m 3 http://127.0.0.1:8088/actuator/health || true", timeout=20)
            print(f"health[{i}]:", out.strip()[:200])
            if "UP" in out:
                healthy = True
                break
        run(c, "curl -sS -o /dev/null -w '%{http_code}\\n' http://127.0.0.1:8088/ || true", timeout=20)
        run(c, "curl -sS http://127.0.0.1:8088/env.js || true", timeout=20)
        run(c, f"tail -n 50 {WCS_HOME}/logs/wcs-web.out || true", timeout=20)
        print(f"\nURL: http://{HOST}:8088/")
        return 0 if healthy else 2
    finally:
        c.close()


if __name__ == "__main__":
    raise SystemExit(main())
