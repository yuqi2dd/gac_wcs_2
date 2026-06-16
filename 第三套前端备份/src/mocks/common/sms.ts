import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 短信模板内容映射
const templateContentMap: Record<string, string> = {
  '5dayPESO': "Please be informed that your PESO account  500101198411196754 is overdue. To avoid any inconvenience, please pay using online banking, through any of our affiliate payment centers or in a PNB branch nearest you today. for inqueries, you may call our collections Dept. at 86632620 to 22 or email us at cbsg_xday@pnb.com.ph. if not the indented recipient or if payment has been made, kindle disregard this message.\r\nThanks!",
  'E001': "Dear Valued Client,\r\nGood day.\r\nYou may have overlooked your billing, please pay immediately to regularize your account500101198411196754.\r\nIf payment has been made, please disregard this notice.\r\nThank you very much.\r\n                     ",
  'S001': "DPD 5-7 SMS Template: Your payment is overdue. Please settle your account immediately to avoid further penalties.",
  'S002': "DPD 1-30 SMS Template: This is a reminder that your account is past due. Please pay at your earliest convenience.",
  'S003': "DPD 31-60 SMS Template: Your account is seriously overdue. Immediate payment is required to avoid collection actions.",
  'S004': "DPD 61-90 SMS Template: Final notice - Your account is severely overdue. Please contact us immediately to arrange payment.",
  'S005': "30 DPD EMAIL: Your account has been overdue for 30 days. Please take immediate action to regularize your account.",
  'S006': "T+45 Early Termination Reminder: Please be advised that your account may be subject to early termination if payment is not received.",
  'S007': "T+55 Legal Process Reminder: Legal proceedings may be initiated if outstanding balance is not settled immediately.",
  'S008': "T+61 Block List Reminder: Your account is at risk of being placed on our blocked list. Please pay now.",
  'S009': "T+85 Social Publish reminder: We may be required to report your delinquency to credit bureaus and other parties.",
  'S010': "T+95 Legal Measure reminder: Legal measures will be taken if payment is not received immediately.",
  'S012': "T+175 Illegal and Field Visit Reminder: A field representative may visit your registered address to discuss your overdue account.",
  'S101': "Promise Reminder: This is a reminder of your promise to pay on the agreed date. Please honor your commitment.",
  'S102': "Repayment offline: Please visit our nearest branch to make your payment. Thank you for your cooperation.",
  'S103': "Repayment Approaches: Multiple payment options are available. Please choose the most convenient method for you.",
  'S104': "M1电话催收话术模板: 尊敬的客户，您好！您的账户已逾期，请尽快还款。如有疑问，请联系我们的客服团队。"
};

// GET: /sms/pre/send - 获取短信发送预览数据
const getSmsSendPreview = http.get(`${localUrl}/sms/pre/send`, ({ request }) => {
  const url = new URL(request.url);
  const caseId = url.searchParams.get('caseId');
  const taskTypeId = url.searchParams.get('taskTypeId');

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "totalOdAmt": 32116.38000,
      "templatelist": [
        {
          "contentTemplateId": "5dayPESO",
          "contentTemplateName": "PNB 5 Days PESO"
        },
        {
          "contentTemplateId": "E001",
          "contentTemplateName": "Email-XDPD"
        },
        {
          "contentTemplateId": "S001",
          "contentTemplateName": "DPD_5-7_SMS"
        },
        {
          "contentTemplateId": "S002",
          "contentTemplateName": "DPD_1-30_SMS"
        },
        {
          "contentTemplateId": "S003",
          "contentTemplateName": "DPD_31-60_SMS"
        },
        {
          "contentTemplateId": "S004",
          "contentTemplateName": "DPD_61-90_SMS"
        },
        {
          "contentTemplateId": "S005",
          "contentTemplateName": "30DPDEMAIL"
        },
        {
          "contentTemplateId": "S006",
          "contentTemplateName": "T+45  Eealy Termination Reminder"
        },
        {
          "contentTemplateId": "S007",
          "contentTemplateName": "T+55  Legal Process Reminder"
        },
        {
          "contentTemplateId": "S008",
          "contentTemplateName": "T+61  Blick List Reminder"
        },
        {
          "contentTemplateId": "S009",
          "contentTemplateName": "T+85 Social Publish reminder"
        },
        {
          "contentTemplateId": "S010",
          "contentTemplateName": "T+95  Legal Measure reminder"
        },
        {
          "contentTemplateId": "S012",
          "contentTemplateName": "T+175  Illegal and Field Visit Reminder"
        },
        {
          "contentTemplateId": "S101",
          "contentTemplateName": "Promise Reminder"
        },
        {
          "contentTemplateId": "S102",
          "contentTemplateName": "Repyament offline"
        },
        {
          "contentTemplateId": "S103",
          "contentTemplateName": "Repayment Approaches"
        },
        {
          "contentTemplateId": "S104",
          "contentTemplateName": "M1电话催收话术模板"
        }
      ],
      "receiverListSMS": [
        {
          "cust_sex": "M",
          "phoneNbr": "81****17",
          "account_id": "102416",
          "bpName": "Customer HSL13",
          "cust_id_nbr": "512326196812030176",
          "case_id": caseId || "15821905938869616158"
        },
        {
          "cust_sex": "M",
          "phoneNbr": "81****17",
          "account_id": "102416",
          "bpName": "Customer HSL13",
          "cust_id_nbr": "512326196812030176",
          "case_id": caseId || "15821905938869616158"
        },
        {
          "cust_sex": "M",
          "phoneNbr": "81****17",
          "account_id": "102416",
          "bpName": "Customer HSL13",
          "cust_id_nbr": "512326196812030176",
          "case_id": caseId || "15821905938869616158"
        }
      ],
      "selectedPhoneNbr": "",
      "hourlist": [
        {
          "id": "h1",
          "desc_en": "09:00",
          "value": "09:00",
          "desc_local": "09:00"
        },
        {
          "id": "h2",
          "desc_en": "14:00",
          "value": "14:00",
          "desc_local": "14:00"
        },
        {
          "id": "h3",
          "desc_en": "18:00",
          "value": "18:00",
          "desc_local": "18:00"
        }
      ],
      "selectedbpName": "Customer HSL13",
      "customerName": "Customer HSL13",
      "content": "Please be informed that your PESO account  500101198411196754 is overdue. To avoid any inconvenience, please pay using online banking, through any of our affiliate payment centers or in a PNB branch nearest you today. for inqueries, you may call our collections Dept. at 86632620 to 22 or email us at cbsg_xday@pnb.com.ph. if not the indented recipient or if payment has been made, kindle disregard this message.\r\nThanks!"
    }
  });
});

// POST: /sms/change/template - 切换短信模板
const changeTemplate = http.post(`${localUrl}/sms/change/template`, async ({ request }) => {
  const body = await request.json() as { caseId: string; contentTemplateId: string };
  const { contentTemplateId } = body;

  // 根据模板ID获取对应的内容
  const content = templateContentMap[contentTemplateId] || "Default SMS content for template " + contentTemplateId;

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "ajaxString": content
    }
  });
});

// POST: /sms/send - 发送短信
const sendSms = http.post(`${localUrl}/sms/send`, async ({ request }) => {
  const body = await request.json() as any;

  return HttpResponse.json({
    "code": 200,
    "message": "SMS sent successfully",
    "data": {
      "success": true,
      "sendTime": new Date().toISOString(),
      "messageId": "MSG" + Date.now()
    }
  });
});

export const sms = [getSmsSendPreview, changeTemplate, sendSms];
