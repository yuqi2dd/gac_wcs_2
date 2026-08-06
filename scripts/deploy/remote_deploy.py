#!/usr/bin/env python3
"""单机 Linux 一键远程部署（密码 SSH）。

流程：准备服务器目录/Java → 上传启停脚本与 env → 本机打包已构建的
JAR/dist → 远程 install-backend / install-frontend → 重启并做健康检查。

前置：本机已有 wcs_web JAR 与 wcs_frontend/dist（可用 build-*.sh 构建）。
环境变量：WCS_DEPLOY_HOST / WCS_DEPLOY_USER / WCS_DEPLOY_PASSWORD / WCS_DEPLOY_PORT。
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

ROOT = Path(__file__).resolve().parents[2]
BACKEND_JAR = ROOT / "wcs_backend" / "wcs_web" / "target" / "wcs_web-0.1.0-SNAPSHOT.jar"
FRONTEND_DIST = ROOT / "wcs_frontend" / "dist"
DEPLOY_DIR = ROOT / "deploy"
ENV_EXAMPLE = DEPLOY_DIR / "env" / "wcs-web.dev.env.example"

WCS_HOME = "/home/wcs"


def connect() -> paramiko.SSHClient:
    """建立到目标机的 SSH 连接。"""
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


def run(client: paramiko.SSHClient, cmd: str, check: bool = True) -> tuple[int, str, str]:
    """在远程执行命令并打印输出。"""
    print(f"$ {cmd}")
    stdin, stdout, stderr = client.exec_command(cmd, get_pty=True)
    out = stdout.read().decode("utf-8", errors="replace")
    err = stderr.read().decode("utf-8", errors="replace")
    code = stdout.channel.recv_exit_status()
    if out.strip():
        print(out.rstrip())
    if err.strip():
        print(err.rstrip(), file=sys.stderr)
    if check and code != 0:
        raise RuntimeError(f"command failed ({code}): {cmd}")
    return code, out, err


def sftp_put(client: paramiko.SSHClient, local: Path, remote: str) -> None:
    """上传本地文件到远程路径。"""
    print(f"upload {local} -> {remote}")
    sftp = client.open_sftp()
    try:
        sftp.put(str(local), remote)
    finally:
        sftp.close()


def sftp_put_bytes(client: paramiko.SSHClient, data: bytes, remote: str) -> None:
    """将内存字节写入远程文件。"""
    print(f"upload bytes -> {remote} ({len(data)} bytes)")
    sftp = client.open_sftp()
    try:
        with sftp.file(remote, "wb") as f:
            f.write(data)
    finally:
        sftp.close()


def make_backend_tar() -> Path:
    """从本机已构建的 JAR 打成 wcs-web-*.tar.gz。"""
    if not BACKEND_JAR.is_file():
        raise FileNotFoundError(BACKEND_JAR)
    out_dir = ROOT / "dist" / "deploy"
    out_dir.mkdir(parents=True, exist_ok=True)
    stamp = time.strftime("%Y%m%d%H%M%S")
    name = f"wcs-web-0.1.0-SNAPSHOT-manual-{stamp}"
    tar_path = out_dir / f"{name}.tar.gz"
    with tarfile.open(tar_path, "w:gz") as tar:
        info = tarfile.TarInfo(name=f"{name}/wcs_web.jar")
        data = BACKEND_JAR.read_bytes()
        info.size = len(data)
        tar.addfile(info, io.BytesIO(data))
    return tar_path


def make_frontend_tar() -> Path:
    """从本机 dist 打成 wcs-frontend-*.tar.gz（同域 env.js）。"""
    if not (FRONTEND_DIST / "index.html").is_file():
        raise FileNotFoundError(FRONTEND_DIST / "index.html")
    # 同域部署：apiBaseUrl 置空
    (FRONTEND_DIST / "env.js").write_text(
        "window.__WCS_ENV__ = {\n  authMode: 'legacy-api',\n  apiBaseUrl: '',\n};\n",
        encoding="utf-8",
    )
    out_dir = ROOT / "dist" / "deploy"
    out_dir.mkdir(parents=True, exist_ok=True)
    stamp = time.strftime("%Y%m%d%H%M%S")
    name = f"wcs-frontend-manual-{stamp}"
    tar_path = out_dir / f"{name}.tar.gz"
    with tarfile.open(tar_path, "w:gz") as tar:
        for path in FRONTEND_DIST.rglob("*"):
            if path.is_file():
                arc = f"{name}/{path.relative_to(FRONTEND_DIST).as_posix()}"
                tar.add(path, arcname=arc)
    return tar_path


def env_content() -> str:
    """生成写入 /home/wcs/config/wcs-web.env 的开发环境配置。"""
    return """SPRING_PROFILES_ACTIVE=dev
WCS_WEB_PORT=8088
WCS_FRONTEND_DIR=/home/wcs/wcs-frontend
JAVA_HOME=/opt/java/current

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


def prepare_server(client: paramiko.SSHClient) -> None:
    """创建 wcs 用户/目录；若无 Java 则尝试用包管理器安装。"""
    run(
        client,
        r"""
set -e
id wcs >/dev/null 2>&1 || useradd -m -d /home/wcs -s /bin/bash wcs
mkdir -p /home/wcs/{releases,logs,data/wcs_attachments,data/wcs_letter,data/wcs_field_export,config,scripts}
chown -R wcs:wcs /home/wcs

if ! command -v java >/dev/null 2>&1; then
  if command -v apt-get >/dev/null 2>&1; then
    export DEBIAN_FRONTEND=noninteractive
    apt-get update -y
    apt-get install -y openjdk-21-jre-headless curl tar
  elif command -v yum >/dev/null 2>&1; then
    yum install -y java-21-openjdk-headless curl tar || yum install -y java-17-openjdk-headless curl tar
  elif command -v dnf >/dev/null 2>&1; then
    dnf install -y java-21-openjdk-headless curl tar || dnf install -y java-17-openjdk-headless curl tar
  else
    echo 'No supported package manager to install Java' >&2
    exit 1
  fi
fi
java -version
# firewall optional
if command -v firewall-cmd >/dev/null 2>&1; then
  firewall-cmd --permanent --add-port=8088/tcp || true
  firewall-cmd --reload || true
fi
""",
        check=True,
    )


def main() -> int:
    """执行完整远程部署流程。"""
    print(f"Connecting to {USER}@{HOST}:{PORT} ...")
    try:
        client = connect()
    except (paramiko.SSHException, socket.error, OSError) as ex:
        print(f"SSH failed: {ex}", file=sys.stderr)
        return 1

    try:
        prepare_server(client)

        # 上传启停脚本
        for name in ("start_wcs-web.sh", "stop_wcs-web.sh"):
            local = DEPLOY_DIR / name
            remote = f"/tmp/{name}"
            sftp_put(client, local, remote)
            run(
                client,
                f"cp /tmp/{name} {WCS_HOME}/scripts/{name} && chown wcs:wcs {WCS_HOME}/scripts/{name} && chmod +x {WCS_HOME}/scripts/{name}",
            )

        sftp_put_bytes(client, env_content().encode("utf-8"), "/tmp/wcs-web.env")
        run(
            client,
            f"cp /tmp/wcs-web.env {WCS_HOME}/config/wcs-web.env && chown wcs:wcs {WCS_HOME}/config/wcs-web.env && chmod 600 {WCS_HOME}/config/wcs-web.env",
        )

        backend_tar = make_backend_tar()
        frontend_tar = make_frontend_tar()
        sftp_put(client, backend_tar, f"/tmp/{backend_tar.name}")
        sftp_put(client, frontend_tar, f"/tmp/{frontend_tar.name}")

        # 上传并执行安装脚本
        for name in ("install-backend.sh", "install-frontend.sh"):
            local = ROOT / "scripts" / "deploy" / name
            sftp_put(client, local, f"/tmp/{name}")
            run(client, f"chmod +x /tmp/{name}")

        run(client, f"/tmp/install-backend.sh /tmp/{backend_tar.name}")
        run(client, f"/tmp/install-frontend.sh /tmp/{frontend_tar.name}")

        # 重启应用
        run(client, f"sudo -u wcs {WCS_HOME}/scripts/stop_wcs-web.sh || true", check=False)
        run(client, f"sudo -u wcs {WCS_HOME}/scripts/start_wcs-web.sh")

        print("Waiting for health...")
        healthy = False
        for i in range(36):
            time.sleep(5)
            code, out, _ = run(
                client,
                "curl -sS -m 3 http://127.0.0.1:8088/actuator/health || true",
                check=False,
            )
            if "UP" in out or '"status":"UP"' in out or "UP" in out.upper():
                healthy = True
                print(f"Health OK after {(i + 1) * 5}s: {out.strip()}")
                break
            print(f"  attempt {i + 1}: {out.strip() or '(empty)'}")

        run(client, "curl -sS -o /dev/null -w '%{http_code}\\n' http://127.0.0.1:8088/", check=False)
        run(client, "curl -sS http://127.0.0.1:8088/env.js || true", check=False)
        run(client, "tail -n 40 /home/wcs/logs/wcs-web.out || true", check=False)

        if not healthy:
            print("WARNING: health check did not report UP yet; check logs on server", file=sys.stderr)
            return 2

        print(f"\nDeployed: http://{HOST}:8088/")
        return 0
    finally:
        client.close()


if __name__ == "__main__":
    raise SystemExit(main())
