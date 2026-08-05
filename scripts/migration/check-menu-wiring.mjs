#!/usr/bin/env node
/**
 * 校验 SM_MODEL_NEW / routes.ts / access.ts / menu-permission-map 接线完整性。
 * 用法：node scripts/migration/check-menu-wiring.mjs
 * exit 1 = 发现硬错误
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '../..');

const FOLDED = {
  '/system/position-user': '/system/position',
  '/system/position-role': '/system/position',
  '/biz-parameters/city-region':
    '/biz-parameters/system-entity-manage/city-region',
};

const KNOWN_GAPS = new Set([
  '/biz-parameters/enum-setting',
  '/biz-parameters/waive-off-approval',
]);

function parseNewMenus(sql) {
  const rows = [];
  const re =
    /SELECT\s+'([^']+)'\s+MODEL_ID,\s*'((?:\\'|[^'])*)'\s+MODEL_NAME,\s*'([^']+)'\s+MODEL_URL/g;
  let m;
  while ((m = re.exec(sql))) {
    rows.push({
      modelId: m[1].trim(),
      modelName: m[2],
      url: m[3].trim(),
    });
  }
  return rows;
}

function collectRoutes(routesTs) {
  const paths = new Set();
  const accessKeys = new Set();
  const pathAccess = [];
  const re =
    /path:\s*'([^']+)'[\s\S]*?(?=path:\s*'|export\s+default|$)/g;
  // simpler: line-oriented accumulation
  const lines = routesTs.split(/\r?\n/);
  let current = {};
  for (const line of lines) {
    const pathMatch = line.match(/path:\s*'([^']+)'/);
    if (pathMatch) {
      if (current.path) {
        paths.add(current.path);
        if (current.access) {
          accessKeys.add(current.access);
          pathAccess.push({ path: current.path, access: current.access });
        }
      }
      current = { path: pathMatch[1] };
    }
    const accessMatch = line.match(/access:\s*'([^']+)'/);
    if (accessMatch) current.access = accessMatch[1];
    const componentMatch = line.match(/component:\s*'([^']+)'/);
    if (componentMatch) current.component = componentMatch[1];
  }
  if (current.path) {
    paths.add(current.path);
    if (current.access) {
      accessKeys.add(current.access);
      pathAccess.push({ path: current.path, access: current.access });
    }
  }
  return { paths, accessKeys, pathAccess };
}

function collectAccessKeys(accessTs) {
  const keys = new Set();
  const re = /^\s*(can[A-Za-z0-9]+)\s*:/gm;
  let m;
  while ((m = re.exec(accessTs))) keys.add(m[1]);
  return keys;
}

function collectPermissionPaths(mapTs) {
  const paths = new Set();
  const permissions = new Set();
  // paths: ['/foo'] or paths: ['/a', '/b']
  const pathBlock = /paths:\s*\[([^\]]*)\]/g;
  let m;
  while ((m = pathBlock.exec(mapTs))) {
    const inner = m[1];
    const p = /'([^']+)'/g;
    let pm;
    while ((pm = p.exec(inner))) paths.add(pm[1]);
  }
  const permBlock = /permissions:\s*\[([^\]]*)\]/g;
  while ((m = permBlock.exec(mapTs))) {
    const inner = m[1];
    const p = /'([^']+)'/g;
    let pm;
    while ((pm = p.exec(inner))) permissions.add(pm[1]);
  }
  return { paths, permissions };
}

function pathCovered(routePaths, url) {
  if (routePaths.has(url)) return true;
  const folded = FOLDED[url];
  if (folded && (routePaths.has(folded) || [...routePaths].some((p) => p.startsWith(folded)))) {
    return true;
  }
  return [...routePaths].some((p) => p === url || p.startsWith(`${url}/`));
}

function main() {
  const errors = [];
  const warnings = [];

  const newSql = fs.readFileSync(
    path.join(ROOT, 'db_script/init_sm_model_new_menu.sql'),
    'utf8',
  );
  const routesTs = fs.readFileSync(
    path.join(ROOT, 'wcs_frontend/config/routes.ts'),
    'utf8',
  );
  const accessTs = fs.readFileSync(
    path.join(ROOT, 'wcs_frontend/src/access.ts'),
    'utf8',
  );
  const mapPath = path.join(
    ROOT,
    'wcs_frontend/src/services/auth/provider/menu-permission-map.ts',
  );
  if (!fs.existsSync(mapPath)) {
    errors.push('缺少 menu-permission-map.ts，请先落地权限表驱动映射');
    console.error(errors.join('\n'));
    process.exit(1);
  }
  const mapTs = fs.readFileSync(mapPath, 'utf8');

  const menus = parseNewMenus(newSql);
  const { paths: routePaths, accessKeys: routeAccess, pathAccess } =
    collectRoutes(routesTs);
  const accessKeys = collectAccessKeys(accessTs);
  const { paths: mapPaths, permissions: mapPermissions } =
    collectPermissionPaths(mapTs);

  for (const menu of menus) {
    if (KNOWN_GAPS.has(menu.url)) {
      warnings.push(
        `KNOWN_GAP: ${menu.modelId} ${menu.modelName} → ${menu.url}`,
      );
      continue;
    }
    if (!pathCovered(routePaths, menu.url)) {
      errors.push(
        `SQL_URL_MISSING_ROUTE: ${menu.modelId} ${menu.modelName} → ${menu.url}`,
      );
    }
  }

  for (const { path: p, access } of pathAccess) {
    if (!accessKeys.has(access)) {
      errors.push(`ROUTE_ACCESS_MISSING: path ${p} access=${access}`);
    }
  }

  // SQL business urls (non-gap, non-folded-only) should appear in permission map paths
  // or be folded hosts that inherit another path already mapped.
  for (const menu of menus) {
    if (KNOWN_GAPS.has(menu.url)) continue;
    const effective = FOLDED[menu.url] || menu.url;
    const covered = [...mapPaths].some(
      (mp) =>
        effective === mp ||
        effective.startsWith(`${mp}/`) ||
        mp.startsWith(`${effective}/`) ||
        effective === FOLDED[menu.url],
    );
    // folded menus may rely on host path permissions
    if (FOLDED[menu.url]) {
      const host = FOLDED[menu.url];
      const hostMapped = [...mapPaths].some(
        (mp) => host === mp || host.startsWith(`${mp}/`) || mp === '/system/position',
      );
      if (!hostMapped && !covered) {
        warnings.push(
          `FOLDED_PERM_CHECK: ${menu.modelId} ${menu.url} folds to ${host}`,
        );
      }
      continue;
    }
    // process-definition currently has no access gate — warn only
    if (menu.url === '/system-admin/process-definition') {
      if (![...mapPaths].includes(menu.url)) {
        warnings.push(
          `NO_PERM_MAP: ${menu.url}（路由无 access，权限映射可选）`,
        );
      }
      continue;
    }
    if (![...mapPaths].some((mp) => mp === menu.url || menu.url.startsWith(`${mp}/`))) {
      errors.push(
        `SQL_URL_MISSING_PERM_MAP: ${menu.modelId} ${menu.modelName} → ${menu.url}`,
      );
    }
  }

  // access.ts permission string literals should mostly come from map (soft check)
  const accessPermLiterals = new Set();
  const litRe = /permissions\.includes\(\s*'([^']+)'\s*\)/g;
  let lm;
  while ((lm = litRe.exec(accessTs))) accessPermLiterals.add(lm[1]);
  for (const perm of accessPermLiterals) {
    if (!mapPermissions.has(perm)) {
      warnings.push(`ACCESS_PERM_NOT_IN_MAP: ${perm}`);
    }
  }

  console.log('=== menu wiring check ===');
  console.log(`menus=${menus.length} routePaths=${routePaths.size} routeAccess=${routeAccess.size}`);
  console.log(`mapPaths=${mapPaths.size} mapPermissions=${mapPermissions.size}`);
  if (warnings.length) {
    console.log(`\nWarnings (${warnings.length}):`);
    for (const w of warnings) console.log(`  WARN  ${w}`);
  }
  if (errors.length) {
    console.log(`\nErrors (${errors.length}):`);
    for (const e of errors) console.log(`  ERROR ${e}`);
    process.exit(1);
  }
  console.log('\nOK — no hard wiring errors');
}

main();
