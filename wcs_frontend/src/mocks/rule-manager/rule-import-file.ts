import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

interface MockFileItem {
  fileName: string;
  createTime: string;
  size: string;
}

interface ImportRow {
  row: string[];
  success: boolean;
  totalMessage: string;
}

const storage = new Map<string, MockFileItem[]>();

function getStorageKey(ruleType: string, tableName: string): string {
  return `${ruleType}__${tableName}`;
}

function nowText(): string {
  const now = new Date();
  const yyyy = now.getFullYear();
  const mm = String(now.getMonth() + 1).padStart(2, '0');
  const dd = String(now.getDate()).padStart(2, '0');
  const hh = String(now.getHours()).padStart(2, '0');
  const mi = String(now.getMinutes()).padStart(2, '0');
  const ss = String(now.getSeconds()).padStart(2, '0');
  return `${yyyy}-${mm}-${dd} ${hh}:${mi}:${ss}`;
}

function getDefaultFiles(ruleType: string, tableName: string): MockFileItem[] {
  return [
    {
      fileName: `${ruleType || 'calcCustRule'}_${tableName || 'Table_1'}_ok.csv`,
      createTime: nowText(),
      size: '12 KB'
    },
    {
      fileName: `${ruleType || 'calcCustRule'}_${tableName || 'Table_1'}_fail.csv`,
      createTime: nowText(),
      size: '9 KB'
    }
  ];
}

function ensureFiles(ruleType: string, tableName: string): MockFileItem[] {
  const key = getStorageKey(ruleType, tableName);
  const current = storage.get(key);
  if (current) {
    return current;
  }

  const init = getDefaultFiles(ruleType, tableName);
  storage.set(key, init);
  return init;
}

function buildResultRows(isPass: boolean): ImportRow[] {
  if (!isPass) {
    return [
      {
        row: ['>= 0', '<= 30', '00071'],
        success: false,
        totalMessage: '第1行：条件列格式错误'
      },
      {
        row: ['>= 31', '<= 60', '00072'],
        success: false,
        totalMessage: '第2行：动作值不在字典范围'
      }
    ];
  }

  return [
    {
      row: ['>= 0', '<= 30', '00071'],
      success: true,
      totalMessage: '通过'
    },
    {
      row: ['>= 31', '<= 60', '00072'],
      success: true,
      totalMessage: '通过'
    },
    {
      row: ['>= 61', '<= 90', '00074'],
      success: false,
      totalMessage: '第3行：命中冲突规则'
    }
  ];
}

const getImportFiles = http.get(`${localUrl}/api/ruleSetImport/getImportFiles`, ({ request }) => {
  const url = new URL(request.url);
  const ruleType = url.searchParams.get('ruleType') || '';
  const tableName = url.searchParams.get('tableName') || '';

  const fileList = ensureFiles(ruleType, tableName);

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      fileList,
      error: null
    }
  });
});

const uploadFile = http.post(`${localUrl}/api/ruleSetImport/uploadFile`, async ({ request }) => {
  const form = await request.formData();
  const file = form.get('file') as File | null;
  const ruleType = String(form.get('ruleType') || '');
  const tableName = String(form.get('tableName') || '');

  if (!file) {
    return HttpResponse.json({ code: 400, message: '未选择文件', data: null });
  }

  if (!file.name.toLowerCase().endsWith('.csv')) {
    return HttpResponse.json({ code: 400, message: '仅支持CSV文件', data: null });
  }

  const files = ensureFiles(ruleType, tableName);
  const exists = files.some(item => item.fileName === file.name);
  if (exists) {
    return HttpResponse.json({ code: 409, message: 'duplicate file', data: null });
  }

  files.unshift({
    fileName: file.name,
    createTime: nowText(),
    size: `${Math.max(1, Math.round((file.size || 1024) / 1024))} KB`
  });

  return HttpResponse.json({ code: 200, message: 'OK', data: null });
});

const preImport = http.post(`${localUrl}/api/ruleSetImport/preImport`, async ({ request }) => {
  const body = (await request.json()) as {
    fileName?: string;
    ruleType?: string;
    tableName?: string;
  };

  const fileName = body?.fileName || '';
  const tableName = body?.tableName || 'Table_1';
  const isPass = !fileName.toLowerCase().includes('fail');
  const rows = buildResultRows(isPass);
  const successNum = rows.filter(item => item.success).length;
  const faildNum = rows.length - successNum;

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      checkFlag: isPass,
      message: isPass ? '校验通过' : '校验未通过，请修复后重试',
      tableCheName: tableName,
      conditionNum: 2,
      result: {
        titles: {
          row: ['条件1', '条件2', '动作1'],
          totalMessage: '校验结果'
        },
        rows,
        successNum,
        faildNum,
        flag: isPass
      }
    }
  });
});

const deleteFile = http.post(`${localUrl}/api/ruleSetImport/deleteFile`, async ({ request }) => {
  const body = (await request.json()) as {
    fileName?: string;
    ruleType?: string;
    tableName?: string;
  };

  const fileName = body?.fileName || '';
  const ruleType = body?.ruleType || '';
  const tableName = body?.tableName || '';

  const files = ensureFiles(ruleType, tableName);
  const nextFiles = files.filter(item => item.fileName !== fileName);
  storage.set(getStorageKey(ruleType, tableName), nextFiles);

  return HttpResponse.json({ code: 200, message: 'OK', data: null });
});

const importFile = http.post(`${localUrl}/api/ruleSetImport/import`, async ({ request }) => {
  const body = (await request.json()) as {
    fileName?: string;
  };

  const fileName = body?.fileName || '';
  const success = !fileName.toLowerCase().includes('fail');

  return HttpResponse.json({
    code: success ? 200 : 400,
    message: success ? 'OK' : '导入失败',
    data: {
      success
    }
  });
});

export const getRuleImportFileRequest = [getImportFiles, uploadFile, preImport, deleteFile, importFile];
