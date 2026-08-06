#!/usr/bin/env bash
# 后台启动 wcs_web（不使用 systemd）。
# 用法（以用户 wcs 执行）：./start_wcs-web.sh
#
# 环境变量：
#   WCS_START_FOLLOW=1   跟读启动日志直到就绪/失败（默认）
#   WCS_START_FOLLOW=0   仅启动，不跟读日志
#   WCS_START_LOG_WAIT   跟读日志最长秒数（默认 120）
set -euo pipefail

WCS_HOME="${WCS_HOME:-/home/wcs}"
ENV_FILE="${WCS_ENV_FILE:-${WCS_HOME}/config/wcs-web.env}"
WEB_LINK="${WCS_WEB_LINK:-wcs-web}"
JAR="${WCS_HOME}/${WEB_LINK}/wcs_web.jar"
PID_FILE="${WCS_HOME}/logs/wcs-web.pid"
OUT_LOG="${WCS_HOME}/logs/wcs-web.out"
FOLLOW="${WCS_START_FOLLOW:-1}"
LOG_WAIT="${WCS_START_LOG_WAIT:-120}"

if [[ ! -f "${ENV_FILE}" ]]; then
  echo "缺少环境文件: ${ENV_FILE}" >&2
  exit 1
fi
if [[ ! -f "${JAR}" ]]; then
  echo "缺少 jar: ${JAR}（请先执行 install-backend.sh）" >&2
  exit 1
fi

mkdir -p "${WCS_HOME}/logs"

# 若已在运行则提示并可选输出最近日志
if [[ -f "${PID_FILE}" ]]; then
  old_pid="$(cat "${PID_FILE}" 2>/dev/null || true)"
  if [[ -n "${old_pid}" ]] && kill -0 "${old_pid}" 2>/dev/null; then
    echo "wcs_web 已在运行（pid ${old_pid}）"
    echo "标准输出/错误日志: ${OUT_LOG}"
    if [[ "${FOLLOW}" != "0" ]]; then
      echo "---- ${OUT_LOG} 最近 40 行 ----"
      tail -n 40 "${OUT_LOG}" 2>/dev/null || true
    fi
    exit 0
  fi
  rm -f "${PID_FILE}"
fi

set -a
# shellcheck disable=SC1090
source "${ENV_FILE}"
set +a

if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
  JAVA_BIN="${JAVA_HOME}/bin/java"
else
  JAVA_BIN=java
fi
if ! command -v "${JAVA_BIN}" >/dev/null 2>&1 && [[ ! -x "${JAVA_BIN}" ]]; then
  echo "未找到 java；请安装 JRE 21 或设置 JAVA_HOME" >&2
  exit 1
fi

JAVA_OPTS="${JAVA_OPTS:--Xms512m -Xmx1024m -XX:+UseG1GC}"

# 记录当前日志偏移，只跟读本次启动后的新内容
: >>"${OUT_LOG}"
log_offset="$(wc -c <"${OUT_LOG}" | tr -d ' ')"

cd "${WCS_HOME}/${WEB_LINK}"
# 脱离 sudo/SSH 会话，避免会话结束时 JVM 被杀掉
# shellcheck disable=SC2086
setsid ${JAVA_BIN} ${JAVA_OPTS} -jar "${JAR}" >>"${OUT_LOG}" 2>&1 < /dev/null &
echo $! >"${PID_FILE}"
disown $! 2>/dev/null || true

pid="$(cat "${PID_FILE}")"
echo "wcs_web 已启动（pid ${pid}）"
echo "标准输出/错误日志: ${OUT_LOG}"
echo "应用日志目录: ${WCS_LOG_PATH:-${WCS_HOME}/logs}"

if [[ "${FOLLOW}" == "0" ]]; then
  exit 0
fi

echo "---- 正在跟读启动日志（最长 ${LOG_WAIT} 秒；Ctrl+C 可退出跟读，进程继续运行）----"

# 跟读启动日志，直到出现成功/失败标志或超时
follow_startup_log() {
  local end=$((SECONDS + LOG_WAIT))
  local offset="${log_offset}"
  local chunk
  local saw_ready=0
  local saw_fail=0

  while (( SECONDS < end )); do
    if ! kill -0 "${pid}" 2>/dev/null; then
      echo "---- 进程 ${pid} 已提前退出 ----" >&2
      if (( offset < $(wc -c <"${OUT_LOG}" | tr -d ' ') )); then
        tail -c +"$((offset + 1))" "${OUT_LOG}" || true
      else
        tail -n 80 "${OUT_LOG}" || true
      fi
      return 1
    fi

    local now
    now="$(wc -c <"${OUT_LOG}" | tr -d ' ')"
    if (( now > offset )); then
      chunk="$(tail -c +"$((offset + 1))" "${OUT_LOG}" || true)"
      offset="${now}"
      printf '%s' "${chunk}"
      if [[ "${chunk}" == *"Started WcsWebApplication"* ]]; then
        saw_ready=1
        break
      fi
      if [[ "${chunk}" == *"APPLICATION FAILED TO START"* ]]; then
        saw_fail=1
        break
      fi
    fi
    sleep 1
  done

  echo
  if (( saw_ready )); then
    echo "---- 启动成功 ----"
    return 0
  fi
  if (( saw_fail )); then
    echo "---- 启动失败（请查看上方日志）----" >&2
    return 1
  fi
  echo "---- 跟读超时（${LOG_WAIT} 秒）；进程仍在运行（pid ${pid}）----" >&2
  echo "可继续查看: tail -f ${OUT_LOG}"
  return 0
}

follow_startup_log
