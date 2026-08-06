#!/usr/bin/env python3
"""准备远程主机运行环境：创建 wcs 目录布局，并安装 Temurin JRE 21。

在目标机无法通过 yum/apt 装 Java 时使用：本机下载 JRE 包后上传解压到
/opt/java/current，并链接 /usr/local/bin/java。

环境变量：WCS_DEPLOY_PASSWORD（必填）。
"""
from __future__ import annotations

import os
import sys
import urllib.request
from pathlib import Path

import paramiko

HOST = "111.228.24.144"
USER = "root"
PASSWORD = os.environ["WCS_DEPLOY_PASSWORD"]
ROOT = Path(__file__).resolve().parents[2]
CACHE = ROOT / "dist" / "cache"
JRE_URL = "https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.6%2B7/OpenJDK21U-jre_x64_linux_hotspot_21.0.6_7.tar.gz"
JRE_NAME = "OpenJDK21U-jre_x64_linux_hotspot_21.0.6_7.tar.gz"
ALT_URLS = [
    JRE_URL,
    "https://cdn.npmmirror.com/binaries/temurin/21.0.6%2B7/OpenJDK21U-jre_x64_linux_hotspot_21.0.6_7.tar.gz",
]


def connect() -> paramiko.SSHClient:
    """建立到目标机的 SSH 连接。"""
    c = paramiko.SSHClient()
    c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    c.connect(HOST, username=USER, password=PASSWORD, timeout=30, allow_agent=False, look_for_keys=False)
    return c


def run(c: paramiko.SSHClient, cmd: str, timeout: int = 120) -> tuple[int, str]:
    """在远程执行命令并打印输出。"""
    print("$", cmd[:200])
    _stdin, stdout, stderr = c.exec_command(cmd, get_pty=True, timeout=timeout)
    out = stdout.read().decode("utf-8", errors="replace")
    err = stderr.read().decode("utf-8", errors="replace")
    code = stdout.channel.recv_exit_status()
    text = (out + err).strip()
    if text:
        print(text[-4000:])
    return code, text


def download_jre() -> Path:
    """本机下载（或使用缓存）Temurin JRE 压缩包。"""
    CACHE.mkdir(parents=True, exist_ok=True)
    dest = CACHE / JRE_NAME
    if dest.exists() and dest.stat().st_size > 10_000_000:
        print("Using cached", dest)
        return dest
    last_err = None
    for url in ALT_URLS:
        try:
            print("Downloading", url)
            urllib.request.urlretrieve(url, dest)
            if dest.stat().st_size > 10_000_000:
                return dest
        except Exception as ex:  # noqa: BLE001
            last_err = ex
            print("download failed:", ex)
    raise RuntimeError(f"Failed to download JRE: {last_err}")


def main() -> int:
    """上传并安装 JRE，创建 /home/wcs 基础目录。"""
    jre = download_jre()
    c = connect()
    try:
        run(
            c,
            "id wcs >/dev/null 2>&1 || useradd -m -d /home/wcs -s /bin/bash wcs; "
            "mkdir -p /home/wcs/{releases,logs,data/wcs_attachments,data/wcs_letter,data/wcs_field_export,config,scripts} /opt/java /tmp/wcs-upload; "
            "chown -R wcs:wcs /home/wcs",
        )
        print("Uploading JRE", jre.stat().st_size, "bytes")
        sftp = c.open_sftp()
        sftp.put(str(jre), f"/tmp/{JRE_NAME}")
        sftp.close()
        code, _ = run(
            c,
            f"rm -rf /opt/java/jdk-21* /opt/java/current; "
            f"tar -xzf /tmp/{JRE_NAME} -C /opt/java; "
            f"dir=$(ls -d /opt/java/jdk-21* | head -1); ln -sfn \"$dir\" /opt/java/current; "
            f"ln -sfn /opt/java/current/bin/java /usr/local/bin/java; "
            f"/opt/java/current/bin/java -version",
            timeout=180,
        )
        return 0 if code == 0 else 1
    finally:
        c.close()


if __name__ == "__main__":
    raise SystemExit(main())
