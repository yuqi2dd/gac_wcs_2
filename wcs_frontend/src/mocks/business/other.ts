import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

/*
 * redis超时
 * */
const sessionTimeout = http.get(`${localUrl}/sessionTimeOut/`, () => {
  return HttpResponse.json({ code: 1012, msg: '令牌已过期！', data: null });
});

/*
 * 上传文档
 * */
const uploadDocument = http.post(`${localUrl}/file/test/upload/document/`, () => {
  return HttpResponse.json({
    code: 200,
    msg: 'SUCCESS',
    data: {
      code: 200,
      msg: 'SUCCESS',
      data: 'http://10.0.12.6:8003/api/file/图纸实际材料量导入模板.xlsx'
    }
  });
});

/*
 * 下载文档
 * */
const downloadDocument = http.post(`${localUrl}/file/download/document`, () => {
  return HttpResponse.json({
    code: 200,
    msg: 'SUCCESS',
    data: {
      code: 200,
      msg: 'SUCCESS',
      data: 'http://10.0.12.6:8003/api/file/图纸实际材料量导入模板.xlsx'
    }
  });
});

export const other = [sessionTimeout, uploadDocument, downloadDocument];
