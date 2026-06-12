const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const messagesPath = path.join(root, 'src/assets/i18n/messages.json');
const appRoot = path.join(root, 'src/app');

const replacements = {
  'clickToCall.card.callRecords': { zh: '通话记录', en: 'Call records' },
  'relatedcustomer.message.loadError': { zh: '加载关联客户失败', en: 'Failed to load related customers' },
  'outsource.message.loadError': { zh: '加载委外信息失败', en: 'Failed to load outsourcing information' },
  'ruleEditCondition.selectPlaceholder': { zh: '请选择条件', en: 'Please select a condition' },
  'ruleEditCondition.selectToAdd': { zh: '请选择要添加的条件', en: 'Please select a condition to add' },
  'ruleEditCondition.duplicateCondition': { zh: '条件已存在', en: 'Condition already exists' },
  'message.addSuccess': { zh: '添加成功', en: 'Added successfully' },
  'message.addFail': { zh: '添加失败', en: 'Add failed' },
  'message.deleteSuccess': { zh: '删除成功', en: 'Deleted successfully' },
  'message.deleteFail': { zh: '删除失败', en: 'Delete failed' },
  'message.moveSuccess': { zh: '移动成功', en: 'Moved successfully' },
  'message.moveFail': { zh: '移动失败', en: 'Move failed' },
  'ruleTesrscript.message.Success': { zh: '操作成功', en: 'Operation successful' },
  'ruleEditTable.message.enterTableName': { zh: '请输入表格名称', en: 'Please enter table name' },
  'ruleTestScript.scriptContent': { zh: '脚本内容', en: 'Script content' },
  'ruleTestScript.checkResult': { zh: '检查结果', en: 'Check result' },
  'ruletable.message.noruleKeyORruleType': { zh: '缺少规则编号或规则类型', en: 'Missing rule key or rule type' },
  'ruletable.message.loadFailed': { zh: '加载规则信息失败', en: 'Failed to load rule information' },
  'caseApprove.message.getTableFailed': { zh: '获取表格失败', en: 'Failed to get table' }
};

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

const messages = JSON.parse(fs.readFileSync(messagesPath, 'utf8'));
for (const { zh, en } of Object.values(replacements)) {
  if (!messages[zh]) {
    messages[zh] = {
      'zh-CN': zh,
      'en-US': en
    };
  }
}
fs.writeFileSync(messagesPath, JSON.stringify(messages, null, 2) + '\n', 'utf8');

let replaced = 0;
for (const file of walk(appRoot)) {
  const originalText = fs.readFileSync(file, 'utf8');
  let text = originalText;
  for (const [oldKey, { zh }] of Object.entries(replacements)) {
    text = text.replace(new RegExp(`(['"])${escapeRegExp(oldKey)}\\1`, 'g'), (_match, quote) => {
      replaced += 1;
      return `${quote}${zh}${quote}`;
    });
  }
  if (text !== originalText) {
    fs.writeFileSync(file, text, 'utf8');
  }
}

console.log(JSON.stringify({ replaced, addedOrConfirmedMessages: Object.keys(replacements).length }, null, 2));
