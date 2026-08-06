#!/usr/bin/env bash
# 停止由 start_wcs-web.sh 拉起的 wcs_web（不使用 systemd）。
# 用法（以用户 wcs 执行）：./stop_wcs-web.sh
#
# 环境变量：
#   WCS_STOP_WAIT   等待优雅退出的秒数（默认 30），超时后 SIGKILL
set -euo pipefail

WCS_HOME="${WCS_HOME:-/home/wcs}"
PID_FILE="${WCS_HOME}/logs/wcs-web.pid"
WAIT_SECONDS="${WCS_STOP_WAIT:-30}"

# 停止指定 pid：先 SIGTERM，超时再 SIGKILL
stop_pid() {
  local pid="$1"
  if [[ -z "${pid}" ]] || ! kill -0 "${pid}" 2>/dev/null; then
    return 0
  fi
  echo "正在停止 wcs_web（pid ${pid}）..."
  kill "${pid}" 2>/dev/null || true
  local i
  for ((i = 0; i < WAIT_SECONDS; i++)); do
    if ! kill -0 "${pid}" 2>/dev/null; then
      echo "wcs_web 已停止"
      return 0
    fi
    sleep 1
  done
  echo "等待 ${WAIT_SECONDS} 秒后仍未退出，发送 SIGKILL"
  kill -9 "${pid}" 2>/dev/null || true
  echo "wcs_web 已强制结束"
}

pid=""
if [[ -f "${PID_FILE}" ]]; then
  pid="$(cat "${PID_FILE}" 2>/dev/null || true)"
fi

if [[ -n "${pid}" ]] && kill -0 "${pid}" 2>/dev/null; then
  stop_pid "${pid}"
else
  if [[ -n "${pid}" ]]; then
    echo "进程 ${pid} 未在运行；已清理 pid 文件"
  else
    echo "无有效 pid 文件；正在查找残留的 wcs_web.jar 进程..."
  fi
  # 回退：清理本机残留的 wcs_web.jar JVM
  orphans="$(pgrep -f '[w]cs_web\.jar' || true)"
  if [[ -n "${orphans}" ]]; then
    while read -r opid; do
      [[ -n "${opid}" ]] || continue
      stop_pid "${opid}"
    done <<<"${orphans}"
  else
    echo "wcs_web 已处于停止状态"
  fi
fi

rm -f "${PID_FILE}"
