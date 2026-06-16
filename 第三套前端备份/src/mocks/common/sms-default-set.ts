import { http, HttpResponse } from 'msw';

import { localUrl } from '@env/environment';

interface SmsDefaultSetQueryData {
  borName: string;
  mobileList: Array<{
    CONTRACT_ID: string;
    BUSINESS_PARTNER_ROLE_CDE: string;
    PHONE_TYPE_CDE: string;
    BUSINESS_PARTNER_NAME: string;
    CUST_MOBILE_PHONE: string;
  }>;
  mobileWcs: Array<{
    ACCOUNT_ID: string;
    BUSINESS_PARTNER_ROLE_CDE: string;
    PHONE_TYPE_CDE: string;
    PHONE_NBR: string;
  }>;
  accountId: string;
}

interface SmsDefaultSetSaveBody {
  caseId: string;
  taskId?: string;
  accountId: string;
  phoneNo: string;
}

const defaultPhoneStore = new Map<string, string>();

const getSmsDefaultSet = http.get(`${localUrl}/api/sms/default/set`, ({ request }) => {
  const url = new URL(request.url);
  const accountId = url.searchParams.get('accountId') || 'ACTFEE866DE7F85B';

  const borName = 'Card customer 9';
  const queryData: SmsDefaultSetQueryData = {
    borName,
    accountId,
    mobileList: [
      {
        CONTRACT_ID: accountId,
        BUSINESS_PARTNER_ROLE_CDE: '00003',
        PHONE_TYPE_CDE: '00003',
        BUSINESS_PARTNER_NAME: borName,
        CUST_MOBILE_PHONE: '15210966540'
      },
      {
        CONTRACT_ID: accountId,
        BUSINESS_PARTNER_ROLE_CDE: '00003',
        PHONE_TYPE_CDE: '00003',
        BUSINESS_PARTNER_NAME: borName,
        CUST_MOBILE_PHONE: '13812345678'
      }
    ],
    mobileWcs: [
      {
        ACCOUNT_ID: accountId,
        BUSINESS_PARTNER_ROLE_CDE: '00003',
        PHONE_TYPE_CDE: '00003',
        PHONE_NBR: '13987654321'
      }
    ]
  };

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: queryData
  });
});

const saveSmsDefaultSet = http.post(`${localUrl}/api/sms/default/set/save`, async ({ request }) => {
  const body = (await request.json()) as SmsDefaultSetSaveBody;

  if (!body?.accountId || !body?.phoneNo) {
    return HttpResponse.json({
      code: 400,
      message: 'accountId and phoneNo are required',
      data: null
    });
  }

  defaultPhoneStore.set(body.accountId, body.phoneNo);

  return HttpResponse.json({
    code: 200,
    message: '保存成功',
    data: {
      success: true,
      accountId: body.accountId,
      phoneNo: body.phoneNo,
      taskId: body.taskId || '',
      caseId: body.caseId || ''
    }
  });
});

export const smsDefaultSet = [getSmsDefaultSet, saveSmsDefaultSet];

export function getMockDefaultSmsPhone(accountId: string): string {
  return defaultPhoneStore.get(accountId) || '15210966540';
}
