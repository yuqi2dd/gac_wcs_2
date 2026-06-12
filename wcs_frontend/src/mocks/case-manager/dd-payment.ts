import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getDDPaymentView = http.get(`${localUrl}/case/query/ddpayment/view`, ({ request }) => {
  const url = new URL(request.url);
  const caseId = url.searchParams.get('caseId');
  const accountId = url.searchParams.get('accountId');
  const deductionResult = url.searchParams.get('deductionResult') || 'S';

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      chargeList: [
        {
          buckle_time: '2020-07-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2020-06-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2020-05-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2020-04-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2020-03-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2020-02-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2020-01-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2019-12-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2019-11-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2019-10-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        },
        {
          buckle_time: '2019-09-11 16:00:00',
          chargebacks_date: '2019-09-12',
          chargebacks_amount: 2311.72,
          payer: '栗田生',
          bank_number: '17258',
          bank_account: '1123*****3123',
          chargebacks_result: '成功',
          bank_memo: '正常还款',
          bank_summary: '中国银行'
        }
      ],
      accountId: accountId || '145117',
      deductionResult: deductionResult,
      conList: [
        {
          account_id: '145117'
        },
        {
          account_id: '145118'
        },
        {
          account_id: '145119'
        }
      ],
      caseId: '15821905940642248876'
    }
  });
});

export const ddPayment = [getDDPaymentView];
