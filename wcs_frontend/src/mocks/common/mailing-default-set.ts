import { http, HttpResponse } from 'msw';

import { localUrl } from '@env/environment';

interface MailingDefaultSetQueryData {
  borName: string;
  addressList: Array<{
    CONTRACT_ID: string;
    BUSINESS_PARTNER_ROLE_CDE: string;
    ADDRESS_TYPE_CDE: string;
    BUSINESS_PARTNER_NAME: string;
    ADDRESS_DETAIL: string;
  }>;
  addressWcs: Array<{
    ACCOUNT_ID: string;
    BUSINESS_PARTNER_ROLE_CDE: string;
    ADDRESS_TYPE_CDE: string;
    ADDRESS_DETAIL: string;
  }>;
  accountId: string;
}

interface MailingDefaultSetSaveBody {
  caseId: string;
  taskId?: string;
  accountId: string;
  addressDetail: string;
}

const defaultAddressStore = new Map<string, string>();

const getMailingDefaultSet = http.get(`${localUrl}/api/mailing/default/set`, ({ request }) => {
  const url = new URL(request.url);
  const accountId = url.searchParams.get('accountId') || 'ACTFEE866DE7F85B';

  const borName = 'Card customer 9';
  const queryData: MailingDefaultSetQueryData = {
    borName,
    accountId,
    addressList: [
      {
        CONTRACT_ID: accountId,
        BUSINESS_PARTNER_ROLE_CDE: '00003',
        ADDRESS_TYPE_CDE: '00003',
        BUSINESS_PARTNER_NAME: borName,
        ADDRESS_DETAIL: '联系地址'
      },
      {
        CONTRACT_ID: accountId,
        BUSINESS_PARTNER_ROLE_CDE: '00003',
        ADDRESS_TYPE_CDE: '00003',
        BUSINESS_PARTNER_NAME: borName,
        ADDRESS_DETAIL: '上海市浦东新区世纪大道100号'
      }
    ],
    addressWcs: [
      {
        ACCOUNT_ID: accountId,
        BUSINESS_PARTNER_ROLE_CDE: '00003',
        ADDRESS_TYPE_CDE: '00003',
        ADDRESS_DETAIL: '北京市朝阳区建国路88号SOHO现代城'
      }
    ]
  };

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: queryData
  });
});

const saveMailingDefaultSet = http.post(`${localUrl}/api/mailing/default/set/save`, async ({ request }) => {
  const body = (await request.json()) as MailingDefaultSetSaveBody;

  if (!body?.accountId || !body?.addressDetail) {
    return HttpResponse.json({
      code: 400,
      message: 'accountId and addressDetail are required',
      data: null
    });
  }

  defaultAddressStore.set(body.accountId, body.addressDetail);

  return HttpResponse.json({
    code: 200,
    message: '保存成功',
    data: {
      success: true,
      accountId: body.accountId,
      addressDetail: body.addressDetail,
      taskId: body.taskId || '',
      caseId: body.caseId || ''
    }
  });
});

export const mailingDefaultSet = [getMailingDefaultSet, saveMailingDefaultSet];

export function getMockDefaultMailingAddress(accountId: string): string {
  return defaultAddressStore.get(accountId) || '联系地址';
}
