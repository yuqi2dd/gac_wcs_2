const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const messagesPath = path.join(root, 'src/assets/i18n/messages.json');
const appRoot = path.join(root, 'src/app');
const reportPath = path.join(__dirname, 'i18n-migration-report.json');

const messages = JSON.parse(fs.readFileSync(messagesPath, 'utf8'));
const oldKeys = Object.keys(messages);

function walk(dir, files = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      walk(fullPath, files);
    } else if (/\.(ts|html)$/.test(entry.name)) {
      files.push(fullPath);
    }
  }
  return files;
}

function escapeRegExp(value) {
  return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

function escapeLiteralValue(value, quote) {
  return value.replace(/\\/g, '\\\\').replace(new RegExp(escapeRegExp(quote), 'g'), `\\${quote}`);
}

function isLikelyLegacyI18nKey(value) {
  return /^[A-Za-z][A-Za-z0-9_-]*(?:\.[A-Za-z0-9_-]+)+$/.test(value);
}

const sourceFiles = walk(appRoot);
const sourceTexts = new Map(sourceFiles.map(file => [file, fs.readFileSync(file, 'utf8')]));
const usageCounts = new Map(oldKeys.map(key => [key, 0]));

for (const text of sourceTexts.values()) {
  for (const key of oldKeys) {
    const escaped = escapeRegExp(key);
    const single = new RegExp(`'${escaped}'`, 'g');
    const double = new RegExp(`"${escaped}"`, 'g');
    usageCounts.set(key, usageCounts.get(key) + (text.match(single)?.length || 0) + (text.match(double)?.length || 0));
  }
}

const zhGroups = new Map();
for (const key of oldKeys) {
  const item = messages[key];
  const zh = item?.['zh-CN'];
  if (!zh) {
    continue;
  }
  if (!zhGroups.has(zh)) {
    zhGroups.set(zh, []);
  }
  zhGroups.get(zh).push(key);
}

function comparePreferredKey(left, right) {
  const leftUsage = usageCounts.get(left) || 0;
  const rightUsage = usageCounts.get(right) || 0;
  if (leftUsage !== rightUsage) {
    return rightUsage - leftUsage;
  }
  const leftCommon = left.startsWith('common.') ? 1 : 0;
  const rightCommon = right.startsWith('common.') ? 1 : 0;
  if (leftCommon !== rightCommon) {
    return rightCommon - leftCommon;
  }
  return oldKeys.indexOf(left) - oldKeys.indexOf(right);
}

const oldToChinese = {};
const newMessages = {};
const duplicateGroups = [];

for (const [zh, keys] of zhGroups) {
  keys.sort(comparePreferredKey);
  const preferredKey = keys[0];
  const preferred = messages[preferredKey];
  newMessages[zh] = {
    'zh-CN': zh,
    'en-US': preferred?.['en-US'] || zh
  };
  for (const key of keys) {
    oldToChinese[key] = zh;
  }
  if (keys.length > 1) {
    duplicateGroups.push({
      zh,
      preferredKey,
      keys,
      enUS: newMessages[zh]['en-US']
    });
  }
}

let replacedLiterals = 0;
for (const [file, originalText] of sourceTexts) {
  let text = originalText;
  for (const [oldKey, zh] of Object.entries(oldToChinese).sort((a, b) => b[0].length - a[0].length)) {
    const escapedKey = escapeRegExp(oldKey);
    text = text.replace(new RegExp(`(['"])${escapedKey}\\1`, 'g'), (_match, quote) => {
      replacedLiterals += 1;
      return `${quote}${escapeLiteralValue(zh, quote)}${quote}`;
    });
  }
  if (text !== originalText) {
    fs.writeFileSync(file, text, 'utf8');
  }
}

fs.writeFileSync(messagesPath, JSON.stringify(newMessages, null, 2) + '\n', 'utf8');

const remainingLegacyKeys = [];
const missingLikelyKeys = [];

for (const file of sourceFiles) {
  const text = fs.readFileSync(file, 'utf8');
  const matches = [...text.matchAll(/['"]([A-Za-z][A-Za-z0-9_-]*(?:\.[A-Za-z0-9_-]+)+)['"]/g)];
  for (const match of matches) {
    const key = match[1];
    const literal = match[0];
    if (!isLikelyLegacyI18nKey(key)) {
      continue;
    }
    remainingLegacyKeys.push({
      file: path.relative(root, file),
      key
    });
    if (text.includes(`${literal} | translate`) || text.includes(`translate(${literal}`)) {
      missingLikelyKeys.push({
        file: path.relative(root, file),
        key
      });
    }
  }
}

const report = {
  messageKeysBefore: oldKeys.length,
  messageKeysAfter: Object.keys(newMessages).length,
  duplicateGroups: duplicateGroups.length,
  replacedLiterals,
  sourceFiles: sourceFiles.length,
  missingLikelyKeys,
  remainingLegacyKeys: remainingLegacyKeys.slice(0, 500),
  duplicateSamples: duplicateGroups.slice(0, 20)
};

fs.writeFileSync(reportPath, JSON.stringify(report, null, 2) + '\n', 'utf8');
console.log(JSON.stringify(report, null, 2));
