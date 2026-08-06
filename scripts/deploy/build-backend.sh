#!/usr/bin/env bash
# 本机构建后端发布包（wcs_web JAR，可选 wcs_batch）。
# 前端不打进 JAR，请单独用 build-frontend.sh。
#
# 用法（仓库根目录）：
#   ./scripts/deploy/build-backend.sh
#   INCLUDE_BATCH=1 ./scripts/deploy/build-backend.sh   # 同时打包 wcs_batch.jar
#
# 产物：dist/deploy/wcs-web-<version>-<sha>-<stamp>.tar.gz
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BACKEND_DIR="${ROOT_DIR}/wcs_backend"
OUT_DIR="${ROOT_DIR}/dist/deploy"
INCLUDE_BATCH="${INCLUDE_BATCH:-0}"

mkdir -p "${OUT_DIR}"

cd "${BACKEND_DIR}"
if [[ -n "${JAVA_HOME:-}" ]]; then
  export PATH="${JAVA_HOME}/bin:${PATH}"
fi

MODULES="wcs_web"
if [[ "${INCLUDE_BATCH}" == "1" ]]; then
  MODULES="wcs_web,wcs_batch"
fi

# 跳过测试执行（仍可能编译测试源码，视 Maven 配置而定）
mvn -pl "${MODULES}" -am package -DskipTests

VERSION="$(mvn -q -DforceStdout help:evaluate -Dexpression=project.version)"
GIT_SHA="$(git -C "${ROOT_DIR}" rev-parse --short HEAD 2>/dev/null || echo nogit)"
STAMP="$(date +%Y%m%d%H%M%S)"
PKG_NAME="wcs-web-${VERSION}-${GIT_SHA}-${STAMP}"
STAGE="${OUT_DIR}/${PKG_NAME}"
mkdir -p "${STAGE}"

cp "${BACKEND_DIR}/wcs_web/target/wcs_web-${VERSION}.jar" "${STAGE}/wcs_web.jar"
if [[ "${INCLUDE_BATCH}" == "1" && -f "${BACKEND_DIR}/wcs_batch/target/wcs_batch-${VERSION}.jar" ]]; then
  cp "${BACKEND_DIR}/wcs_batch/target/wcs_batch-${VERSION}.jar" "${STAGE}/wcs_batch.jar"
fi

TAR="${OUT_DIR}/${PKG_NAME}.tar.gz"
tar -C "${OUT_DIR}" -czf "${TAR}" "${PKG_NAME}"
rm -rf "${STAGE}"

echo "后端发布包: ${TAR}"
