#!/usr/bin/env bash
# 本机构建前端 dist，并打成发布包（供 install-frontend.sh 安装到 symlink）。
# 会把 dist/env.js 写成 apiBaseUrl: ''，适合与后端同域部署。
#
# 用法（仓库根目录）：
#   ./scripts/deploy/build-frontend.sh
#
# 产物：dist/deploy/wcs-frontend-<sha>-<stamp>.tar.gz
# 服务器安装后 symlink：/home/wcs/wcs-frontend -> releases/<pkg>/
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
FRONTEND_DIR="${ROOT_DIR}/wcs_frontend"
OUT_DIR="${ROOT_DIR}/dist/deploy"

mkdir -p "${OUT_DIR}"
cd "${FRONTEND_DIR}"

if [[ ! -d node_modules ]]; then
  npm ci
else
  npm ci --prefer-offline
fi

npm run build

# 同域部署：去掉本地代理用的 /api 前缀
cat > "${FRONTEND_DIR}/dist/env.js" <<'EOF'
window.__WCS_ENV__ = {
  authMode: 'legacy-api',
  apiBaseUrl: '',
};
EOF

GIT_SHA="$(git -C "${ROOT_DIR}" rev-parse --short HEAD 2>/dev/null || echo nogit)"
STAMP="$(date +%Y%m%d%H%M%S)"
PKG_NAME="wcs-frontend-${GIT_SHA}-${STAMP}"
STAGE="${OUT_DIR}/${PKG_NAME}"
mkdir -p "${STAGE}"
cp -a "${FRONTEND_DIR}/dist/." "${STAGE}/"

TAR="${OUT_DIR}/${PKG_NAME}.tar.gz"
tar -C "${OUT_DIR}" -czf "${TAR}" "${PKG_NAME}"
rm -rf "${STAGE}"

echo "前端发布包: ${TAR}"
echo "请用 install-frontend.sh 安装（symlink: /home/wcs/wcs-frontend）。"
