#!/usr/bin/env node
/**
 * 生成菜单迁移完成度 ledger、平台债 backlog、剩余迁移队列。
 * 用法：node scripts/migration/generate-progress-ledger.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '../..');
const OUT_DIR = path.join(ROOT, 'docs/migration');

const FOLDED = {
  '/system/position-user': {
    host: '/system/position',
    note: '折叠进岗位管理用户分配',
  },
  '/system/position-role': {
    host: '/system/position',
    note: '折叠进岗位管理角色分配',
  },
  '/biz-parameters/city-region': {
    host: '/biz-parameters/system-entity-manage/city-region',
    note: '折叠进代码表管理子页',
  },
};

const KNOWN_GAPS = {
  '/biz-parameters/enum-setting': 'SQL 已登记，React 路由/feature 尚未接线',
  '/biz-parameters/waive-off-approval': 'SQL 已登记，React 路由/feature 尚未接线',
};

/** 未迁移菜单复杂度启发式（可人工覆盖） */
function inferTier(name, oldUrl) {
  const text = `${name} ${oldUrl}`.toLowerCase();
  if (
    /核销|writeoff|drools|规则引擎|自动派|批处理|batch|审批流程|pboc|monitor|监控/.test(
      text,
    )
  ) {
    return 'L4';
  }
  if (
    /报表|report|诉讼|litigat|派案|分配|assign|导入|export|导出|延案|转派|退案|佣金|invoice/.test(
      text,
    )
  ) {
    return 'L3';
  }
  if (/查询|query|日志|log|记录|列表|list|历史|history/.test(text)) {
    return 'L2';
  }
  if (/管理|配置|维护|setting|manage|代码|参数|模板|映射/.test(text)) {
    return 'L1';
  }
  return 'L3';
}

function businessValue(name, oldUrl) {
  const text = `${name} ${oldUrl}`;
  if (/核销|任务处理|查询|派案|报表|诉讼|登录|用户|岗位|角色/.test(text)) {
    return 'high';
  }
  if (/外包|催收|审批|规则|佣金|监控|批处理/.test(text)) {
    return 'medium';
  }
  return 'low';
}

function platformDependency(tier, name) {
  if (tier === 'L4') return 'high';
  if (/规则|派案|审批|分配|核销/.test(name)) return 'high';
  if (tier === 'L3') return 'medium';
  return 'low';
}

function parseOldMenus(sql) {
  const rows = [];
  const re =
    /VALUES\(\s*'([^']+)'\s*,\s*'([^']+)'\s*,\s*'((?:\\'|[^'])*)'\s*,\s*'((?:\\'|[^'])*)'\s*,\s*(?:'((?:\\'|[^'])*)'|NULL)/g;
  let m;
  while ((m = re.exec(sql))) {
    rows.push({
      modelId: m[1].trim(),
      modelTypeId: m[2].trim(),
      modelName: m[3].replace(/\\'/g, "'"),
      oldUrl: m[4].replace(/\\'/g, "'"),
      modelNameEng: (m[5] || '').replace(/\\'/g, "'"),
    });
  }
  return rows;
}

function parseNewMenus(sql) {
  const map = new Map();
  const re =
    /SELECT\s+'([^']+)'\s+MODEL_ID,\s*'((?:\\'|[^'])*)'\s+MODEL_NAME,\s*'([^']+)'\s+MODEL_URL/g;
  let m;
  while ((m = re.exec(sql))) {
    map.set(m[1].trim(), {
      modelId: m[1].trim(),
      modelName: m[2].replace(/\\'/g, "'"),
      newUrl: m[3].trim(),
    });
  }
  return map;
}

function collectRoutePaths(routesTs) {
  const paths = new Set();
  const components = new Map();
  const accessByPath = new Map();
  const pathRe = /path:\s*'([^']+)'/g;
  const blocks = routesTs.split(/\{\s*\n/).slice(1);
  for (const block of blocks) {
    const pathMatch = block.match(/path:\s*'([^']+)'/);
    if (!pathMatch) continue;
    const p = pathMatch[1];
    paths.add(p);
    const component = block.match(/component:\s*'([^']+)'/);
    if (component) components.set(p, component[1]);
    const access = block.match(/access:\s*'([^']+)'/);
    if (access) accessByPath.set(p, access[1]);
  }
  // fallback simple path scan
  let m;
  while ((m = pathRe.exec(routesTs))) paths.add(m[1]);
  return { paths, components, accessByPath };
}

function featureExists(newUrl) {
  if (!newUrl || !newUrl.startsWith('/')) return false;
  const rel = newUrl.replace(/^\//, '');
  const candidates = [
    path.join(ROOT, 'wcs_frontend/src/features', rel, 'index.tsx'),
    path.join(ROOT, 'wcs_frontend/src/pages', rel, 'index.tsx'),
    path.join(ROOT, 'wcs_frontend/src/features', `${rel}.tsx`),
  ];
  return candidates.some((p) => fs.existsSync(p));
}

function listMigrationLogs() {
  const dir = path.join(ROOT, 'docs/menu_migration_logs');
  if (!fs.existsSync(dir)) return [];
  return fs
    .readdirSync(dir)
    .filter((f) => f.endsWith('.md'))
    .map((f) => {
      const modelId = f.slice(0, 10);
      return { modelId, file: f, full: path.join(dir, f) };
    });
}

function extractDebtFromLog(filePath, modelId, modelName) {
  const text = fs.readFileSync(filePath, 'utf8');
  const lines = text.split(/\r?\n/);
  const debts = [];
  const markers =
    /暂缓|暂不|近似|简化|未迁移|尚未|defer|Deferred|平台|Drools|Assignee|规则引擎|待办|阻塞/i;
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i].trim();
    if (!line || line.startsWith('#') || line.startsWith('|---')) continue;
    if (markers.test(line) && line.length > 8 && line.length < 400) {
      debts.push({
        modelId,
        modelName,
        source: path.basename(filePath),
        line: i + 1,
        text: line.replace(/^\*\*?/, '').replace(/\*\*?$/, '').trim(),
      });
    }
  }
  return debts;
}

function completionLevel({
  inSql,
  inRoutes,
  folded,
  gap,
  hasFeature,
  hasLog,
  debtCount,
}) {
  if (!inSql) return '未迁移';
  if (gap) return '近似债待清';
  if (folded) return hasLog ? '主流程可用' : '壳可点';
  if (!inRoutes || !hasFeature) return '壳可点';
  if (debtCount > 0) return '近似债待清';
  if (hasLog) return '主流程可用';
  return '壳可点';
}

function ensureDir(dir) {
  fs.mkdirSync(dir, { recursive: true });
}

function csvEscape(value) {
  const s = String(value ?? '');
  if (/[",\n\r]/.test(s)) return `"${s.replace(/"/g, '""')}"`;
  return s;
}

function main() {
  ensureDir(OUT_DIR);

  const oldSql = fs.readFileSync(path.join(ROOT, '旧系统菜单l.sql'), 'utf8');
  const newSql = fs.readFileSync(
    path.join(ROOT, 'db_script/init_sm_model_new_menu.sql'),
    'utf8',
  );
  const routesTs = fs.readFileSync(
    path.join(ROOT, 'wcs_frontend/config/routes.ts'),
    'utf8',
  );

  const oldMenus = parseOldMenus(oldSql);
  const newMenus = parseNewMenus(newSql);
  const { paths: routePaths, components } = collectRoutePaths(routesTs);
  const logs = listMigrationLogs();
  const logById = new Map(logs.map((l) => [l.modelId, l]));

  const allDebts = [];
  for (const log of logs) {
    const newMenu = newMenus.get(log.modelId);
    const oldMenu = oldMenus.find((m) => m.modelId === log.modelId);
    const name =
      newMenu?.modelName || oldMenu?.modelName || log.modelId;
    allDebts.push(...extractDebtFromLog(log.full, log.modelId, name));
  }

  const debtCountById = new Map();
  for (const d of allDebts) {
    debtCountById.set(d.modelId, (debtCountById.get(d.modelId) || 0) + 1);
  }

  const header = [
    'MODEL_ID',
    'MODEL_NAME',
    'OLD_URL',
    'NEW_URL',
    'IN_SQL',
    'IN_ROUTES',
    'HAS_COMPONENT',
    'HAS_FEATURE',
    'HAS_LOG',
    'FOLDED_HOST',
    'KNOWN_GAP',
    'COMPLETION',
    'TIER_HINT',
    'BUSINESS_VALUE',
    'PLATFORM_DEP',
    'DEBT_HITS',
  ];

  const rows = [];
  for (const old of oldMenus) {
    const neu = newMenus.get(old.modelId);
    const newUrl = neu?.newUrl || '';
    const folded = FOLDED[newUrl];
    const gap = KNOWN_GAPS[newUrl] || '';
    const effectivePath = folded?.host || newUrl;
    const inRoutes =
      Boolean(newUrl) &&
      (routePaths.has(newUrl) ||
        Boolean(folded && routePaths.has(folded.host)) ||
        [...routePaths].some(
          (p) => effectivePath && p.startsWith(`${effectivePath}`),
        ));
    const hasComponent =
      Boolean(components.get(newUrl)) ||
      Boolean(folded && components.get(folded.host)) ||
      [...components.keys()].some(
        (p) => effectivePath && p.startsWith(effectivePath),
      );
    const hasFeature =
      featureExists(newUrl) ||
      (folded ? featureExists(folded.host.replace(/\/[^/]+$/, '')) || featureExists(folded.host) : false) ||
      (newUrl === '/biz-parameters/city-region' &&
        featureExists('/biz-parameters/system-entity-manage'));
    const hasLog = logById.has(old.modelId);
    const inSql = newMenus.has(old.modelId);
    const debtHits = debtCountById.get(old.modelId) || 0;
    const completion = completionLevel({
      inSql,
      inRoutes,
      folded: Boolean(folded),
      gap: Boolean(gap),
      hasFeature,
      hasLog,
      debtCount: debtHits,
    });
    const tier = inferTier(old.modelName, old.oldUrl);
    rows.push({
      modelId: old.modelId,
      modelName: old.modelName,
      oldUrl: old.oldUrl,
      newUrl,
      inSql: inSql ? 'Y' : 'N',
      inRoutes: inRoutes ? 'Y' : 'N',
      hasComponent: hasComponent ? 'Y' : 'N',
      hasFeature: hasFeature ? 'Y' : 'N',
      hasLog: hasLog ? 'Y' : 'N',
      foldedHost: folded?.host || '',
      knownGap: gap,
      completion,
      tierHint: inSql ? inferTier(neu?.modelName || old.modelName, newUrl || old.oldUrl) : tier,
      businessValue: businessValue(old.modelName, old.oldUrl),
      platformDep: platformDependency(tier, old.modelName),
      debtHits,
    });
  }

  const csv = [
    header.join(','),
    ...rows.map((r) =>
      [
        r.modelId,
        r.modelName,
        r.oldUrl,
        r.newUrl,
        r.inSql,
        r.inRoutes,
        r.hasComponent,
        r.hasFeature,
        r.hasLog,
        r.foldedHost,
        r.knownGap,
        r.completion,
        r.tierHint,
        r.businessValue,
        r.platformDep,
        r.debtHits,
      ]
        .map(csvEscape)
        .join(','),
    ),
  ].join('\n');

  fs.writeFileSync(path.join(OUT_DIR, 'menu-progress-ledger.csv'), `${csv}\n`, 'utf8');

  const migrated = rows.filter((r) => r.inSql === 'Y').length;
  const unmigrated = rows.filter((r) => r.inSql === 'N');
  const byCompletion = {};
  for (const r of rows) {
    byCompletion[r.completion] = (byCompletion[r.completion] || 0) + 1;
  }

  const summaryMd = `# 菜单迁移进度 Ledger

> 由 \`scripts/migration/generate-progress-ledger.mjs\` 生成，勿手改数据区；改完源数据后重新跑脚本。

## 汇总（生成时）

| 指标 | 数量 |
|------|------|
| 旧叶菜单 | ${rows.length} |
| SM_MODEL_NEW 已登记 | ${migrated} |
| 未迁移 | ${unmigrated.length} |
| 迁移日志 | ${logs.length} |
| 平台债命中行 | ${allDebts.length} |

### 完成级分布

${Object.entries(byCompletion)
  .map(([k, v]) => `- **${k}**: ${v}`)
  .join('\n')}

### 完成级定义

| 完成级 | 含义 |
|--------|------|
| 未迁移 | 不在 \`SM_MODEL_NEW\` |
| 壳可点 | SQL 或路由已有，feature/日志不齐或仅折叠入口 |
| 主流程可用 | SQL + 路由/折叠 + feature + 日志，无明显债命中 |
| 近似债待清 | 已知 gap，或迁移日志含暂缓/近似 |
| 验收通过 | 需人工在 ledger 中标注（脚本默认不自动升到此级） |

详细数据见 [menu-progress-ledger.csv](./menu-progress-ledger.csv)。
`;

  fs.writeFileSync(path.join(OUT_DIR, 'README.md'), summaryMd, 'utf8');

  // Platform debt backlog — cluster by keyword
  const clusters = [
    {
      id: 'drools-rules',
      title: '规则引擎 / Drools 事实与执行入口',
      pattern: /Drools|规则引擎|calcOutDist|CaseSum|规则执行/i,
      priority: 1,
    },
    {
      id: 'assignee-decider',
      title: '分配决策器 / AssigneeDecider / 岗位权重',
      pattern: /Assignee|Decider|权重|选人|collector/i,
      priority: 2,
    },
    {
      id: 'approval-todo',
      title: '审批待办列表模式',
      pattern: /审批|Approve|Reject|待办|ProcessInst|procinst/i,
      priority: 3,
    },
    {
      id: 'tab-operate',
      title: '任务详情页签 / 操作按钮',
      pattern: /页签|tab_|operate|操作按钮|暂未迁移/i,
      priority: 4,
    },
    {
      id: 'amount-et',
      title: '金额 / ET 等计算近似',
      pattern: /ET|金额|近似|本息/i,
      priority: 5,
    },
    {
      id: 'import-export',
      title: '导入导出 / 消息入口旁路',
      pattern: /导入|导出|Export|Import|消息入口/i,
      priority: 6,
    },
  ];

  const clustered = new Map(clusters.map((c) => [c.id, []]));
  const other = [];
  for (const debt of allDebts) {
    const hit = clusters.find((c) => c.pattern.test(debt.text));
    if (hit) clustered.get(hit.id).push(debt);
    else other.push(debt);
  }

  let debtMd = `# 平台债 Backlog

> 从 \`docs/menu_migration_logs/\` 自动抽取含暂缓/近似/未迁移等标记的行，按主题聚类。  
> 生成脚本：\`scripts/migration/generate-progress-ledger.mjs\`

## 优先补齐顺序（按 defer 频次与跨菜单影响）

`;

  for (const c of clusters.sort((a, b) => a.priority - b.priority)) {
    const items = clustered.get(c.id) || [];
    debtMd += `\n### ${c.priority}. ${c.title}（${items.length}）\n\n`;
    if (!items.length) {
      debtMd += '_暂无自动命中，可人工补充。_\n';
      continue;
    }
    const byMenu = new Map();
    for (const item of items) {
      const key = `${item.modelId} ${item.modelName}`;
      if (!byMenu.has(key)) byMenu.set(key, []);
      byMenu.get(key).push(item);
    }
    for (const [menu, list] of byMenu) {
      debtMd += `- **${menu}** (\`${list[0].source}\`)\n`;
      for (const item of list.slice(0, 5)) {
        debtMd += `  - L${item.line}: ${item.text}\n`;
      }
      if (list.length > 5) debtMd += `  - …另有 ${list.length - 5} 条\n`;
    }
  }

  debtMd += `\n### 其他命中（${other.length}）\n\n`;
  for (const item of other.slice(0, 40)) {
    debtMd += `- [${item.modelId} ${item.modelName}] ${item.text}\n`;
  }
  if (other.length > 40) {
    debtMd += `\n_…另有 ${other.length - 40} 条未展开，见各菜单迁移日志。_\n`;
  }

  debtMd += `
## 任务详情子迁移（非叶菜单，但阻塞主流程）

| 层 | 旧目录 | 已迁 | 剩余策略 |
|----|--------|------|----------|
| 页签 | \`docs/skills/wcs-tab-page-migration\` / \`old_tab_page.md\` | 约 15/22 | 按业务打开频率补齐；未迁继续占位 Alert |
| 操作按钮 | \`docs/skills/wcs-operate-migration\` / \`old_operate.md\` | 约 10/23 | 优先 SMS/LETTER/ATTACH 类高频操作后的剩余项 |

页签与操作按钮应优先于低价值 L3/L4 叶菜单排期，否则「任务处理」主流程完成度虚高。

## SQL 已登记但未接线（Known Gaps）

${Object.entries(KNOWN_GAPS)
  .map(([url, note]) => `- \`${url}\` — ${note}`)
  .join('\n')}

## 折叠进其他页面（非缺口）

${Object.entries(FOLDED)
  .map(([url, meta]) => `- \`${url}\` → \`${meta.host}\`（${meta.note}）`)
  .join('\n')}
`;

  fs.writeFileSync(path.join(OUT_DIR, 'platform-debt-backlog.md'), debtMd, 'utf8');

  // Remaining queue
  const score = (r) => {
    const v = { high: 30, medium: 20, low: 10 }[r.businessValue] || 10;
    const p = { high: 3, medium: 2, low: 1 }[r.platformDep] || 1;
    // Prefer high value with low platform dep first
    return v * 10 - p * 7 + ({ L1: 5, L2: 4, L3: 2, L4: 0 }[r.tierHint] || 0);
  };

  const remaining = unmigrated
    .map((r) => ({ ...r, score: score(r) }))
    .sort((a, b) => b.score - a.score);

  let queueMd = `# 剩余菜单迁移队列

> 未进入 \`SM_MODEL_NEW\` 的旧叶菜单，按 **业务价值 ×（低平台依赖优先）× 复杂度分级** 排序。  
> 生成脚本：\`scripts/migration/generate-progress-ledger.mjs\`  
> 分级标准见 [../standards/menu-complexity-tiers.md](../standards/menu-complexity-tiers.md)。

## 推荐推进策略

1. 先吃 **L1/L2 + 高业务价值 + 低平台依赖**（配置/查询类）。
2. **L4 / 高平台依赖** 菜单挂起，直到 [platform-debt-backlog.md](./platform-debt-backlog.md) 对应能力就绪。
3. 每完成一批后重跑本脚本刷新排序。

## 队列（${remaining.length}）

| 优先级 | MODEL_ID | 名称 | 建议分级 | 业务价值 | 平台依赖 | 得分 | 旧 URL |
|--------|----------|------|----------|----------|----------|------|--------|
`;

  remaining.forEach((r, idx) => {
    queueMd += `| ${idx + 1} | ${r.modelId} | ${r.modelName} | ${r.tierHint} | ${r.businessValue} | ${r.platformDep} | ${r.score} | \`${r.oldUrl.replace(/\|/g, '\\|')}\` |\n`;
  });

  queueMd += `
## 建议批次

### Batch A — 快赢（L1/L2，平台依赖 low）

${remaining
  .filter((r) => (r.tierHint === 'L1' || r.tierHint === 'L2') && r.platformDep === 'low')
  .slice(0, 15)
  .map((r, i) => `${i + 1}. \`${r.modelId}\` ${r.modelName}`)
  .join('\n') || '_无_'}

### Batch B — 中等（L2/L3，平台依赖 medium）

${remaining
  .filter((r) => r.platformDep === 'medium')
  .slice(0, 15)
  .map((r, i) => `${i + 1}. \`${r.modelId}\` ${r.modelName} (${r.tierHint})`)
  .join('\n') || '_无_'}

### Batch C — 阻塞（L4 或平台依赖 high，先补平台）

${remaining
  .filter((r) => r.tierHint === 'L4' || r.platformDep === 'high')
  .slice(0, 20)
  .map((r, i) => `${i + 1}. \`${r.modelId}\` ${r.modelName} (${r.tierHint}/${r.platformDep})`)
  .join('\n') || '_无_'}
`;

  fs.writeFileSync(path.join(OUT_DIR, 'remaining-menu-queue.md'), queueMd, 'utf8');

  console.log(
    JSON.stringify(
      {
        old: rows.length,
        migrated,
        unmigrated: unmigrated.length,
        logs: logs.length,
        debts: allDebts.length,
        out: OUT_DIR,
      },
      null,
      2,
    ),
  );
}

main();
