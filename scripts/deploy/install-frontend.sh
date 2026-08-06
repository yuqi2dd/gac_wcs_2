#!/usr/bin/env bash
# 在服务器安装前端发布包：解压到 /home/wcs/releases/<pkg>/，并切换 symlink /home/wcs/wcs-frontend。
#
# 用法：
#   sudo ./install-frontend.sh /path/to/wcs-frontend-*.tar.gz
#
# 说明：
#   - 环境变量 WCS_FRONTEND_DIR 应指向 /home/wcs/wcs-frontend
#   - 仅切换 symlink 时一般无需重启 JVM，浏览器强刷即可
#   - 若首次从旧路径 /home/wcs/frontend 迁移，需重启一次以加载新目录
set -euo pipefail

TAR_PATH="${1:-}"
WCS_HOME="${WCS_HOME:-/home/wcs}"
WCS_USER="${WCS_USER:-wcs}"
WCS_GROUP="${WCS_GROUP:-wcs}"
LINK_NAME="${WCS_FRONTEND_LINK:-wcs-frontend}"

if [[ -z "${TAR_PATH}" || ! -f "${TAR_PATH}" ]]; then
  echo "用法: $0 /path/to/wcs-frontend-*.tar.gz" >&2
  exit 1
fi

if [[ "$(id -u)" -ne 0 ]]; then
  echo "请以 root 执行（sudo）。" >&2
  exit 1
fi

if ! id "${WCS_USER}" &>/dev/null; then
  echo "用户 ${WCS_USER} 不存在。" >&2
  exit 1
fi

mkdir -p "${WCS_HOME}/releases"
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

inner="$(find "${tmpdir}" -mindepth 1 -maxdepth 1 -type d | head -n 1)"
if [[ -z "${inner}" || ! -f "${inner}/index.html" ]]; then
  echo "无效的发布包: 顶层目录缺少 index.html" >&2
  exit 1
fi

# 一次性迁移旧布局：实目录 /home/wcs/frontend -> releases/
if [[ -d "${WCS_HOME}/frontend" && ! -L "${WCS_HOME}/frontend" ]]; then
  legacy_name="wcs-frontend-legacy-$(date +%Y%m%d%H%M%S)"
  mv "${WCS_HOME}/frontend" "${WCS_HOME}/releases/${legacy_name}"
  echo "已迁移旧版 frontend/ -> releases/${legacy_name}"
fi

mv "${inner}" "${RELEASE_DIR}"
ln -sfn "${RELEASE_DIR}" "${LINK_PATH}"
# 清理旧名称与备份目录
rm -f "${WCS_HOME}/frontend"
find "${WCS_HOME}" -maxdepth 1 -type d -name 'frontend.bak.*' -exec rm -rf {} +

chown -R "${WCS_USER}:${WCS_GROUP}" "${RELEASE_DIR}"
chown -h "${WCS_USER}:${WCS_GROUP}" "${LINK_PATH}"

echo "前端已安装: ${RELEASE_DIR}"
echo "${LINK_NAME} -> ${RELEASE_DIR}"
echo "请确认 WCS_FRONTEND_DIR=${LINK_PATH}（若路径变更需重启 wcs_web）。"
echo "仅切换 symlink 时通常无需重启 JVM；浏览器请强刷。"
