#!/usr/bin/env bash
# 在服务器安装后端发布包：解压到 /home/wcs/releases/<pkg>/，并切换 symlink /home/wcs/wcs-web。
#
# 用法：
#   sudo ./install-backend.sh /path/to/wcs-web-*.tar.gz
#
# 安装后需重启：
#   sudo -u wcs /home/wcs/scripts/stop_wcs-web.sh
#   sudo -u wcs /home/wcs/scripts/start_wcs-web.sh
set -euo pipefail

TAR_PATH="${1:-}"
WCS_HOME="${WCS_HOME:-/home/wcs}"
WCS_USER="${WCS_USER:-wcs}"
WCS_GROUP="${WCS_GROUP:-wcs}"
LINK_NAME="${WCS_WEB_LINK:-wcs-web}"

if [[ -z "${TAR_PATH}" || ! -f "${TAR_PATH}" ]]; then
  echo "用法: $0 /path/to/wcs-web-*.tar.gz" >&2
  exit 1
fi

if [[ "$(id -u)" -ne 0 ]]; then
  echo "请以 root 执行（sudo）。" >&2
  exit 1
fi

if ! id "${WCS_USER}" &>/dev/null; then
  echo "用户 ${WCS_USER} 不存在。可创建: useradd -m -d ${WCS_HOME} -s /bin/bash ${WCS_USER}" >&2
  exit 1
fi

mkdir -p "${WCS_HOME}/releases" "${WCS_HOME}/config" "${WCS_HOME}/logs" "${WCS_HOME}/data"
RELEASE_NAME="$(basename "${TAR_PATH}" .tar.gz)"
RELEASE_DIR="${WCS_HOME}/releases/${RELEASE_NAME}"
LINK_PATH="${WCS_HOME}/${LINK_NAME}"

if [[ -e "${RELEASE_DIR}" ]]; then
  echo "发布目录已存在: ${RELEASE_DIR}" >&2
  exit 1
fi

tmpdir="$(mktemp -d)"
trap 'rm -rf "${tmpdir}"' EXIT
tar -xzf "${TAR_PATH}" -C "${tmpdir}"

# 包内通常有一层顶层目录
inner="$(find "${tmpdir}" -mindepth 1 -maxdepth 1 -type d | head -n 1)"
if [[ -z "${inner}" ]]; then
  echo "无效的发布包: 缺少顶层目录" >&2
  exit 1
fi
if [[ ! -f "${inner}/wcs_web.jar" ]]; then
  echo "无效的发布包: 缺少 wcs_web.jar" >&2
  exit 1
fi

mv "${inner}" "${RELEASE_DIR}"
ln -sfn "${RELEASE_DIR}" "${LINK_PATH}"
# 清理旧版 symlink 名 current
if [[ -L "${WCS_HOME}/current" || -e "${WCS_HOME}/current" ]]; then
  rm -f "${WCS_HOME}/current"
fi
chown -R "${WCS_USER}:${WCS_GROUP}" "${RELEASE_DIR}"
chown -h "${WCS_USER}:${WCS_GROUP}" "${LINK_PATH}"

echo "后端已安装: ${RELEASE_DIR}"
echo "${LINK_NAME} -> ${RELEASE_DIR}"
echo "请重启: ${WCS_HOME}/scripts/stop_wcs-web.sh && ${WCS_HOME}/scripts/start_wcs-web.sh"
