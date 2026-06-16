import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// ============================================================
// F1: Case Extend Info
// GET /api/collection-query/case-extend/{caseId}
// ============================================================
const getCaseExtendInfo = http.get(`${localUrl}/api/collection-query/case-extend/:caseId`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      tdrInstallmentPlan: '12 months installment',
      riskLevel: 'High',
      writeOffFlag: 'N',
      writeOffDate: null,
      chargeOffFlag: 'N',
      blockCode: 'B1',
      tdrFlag: 'Y',
      firstPaymentDefault: 'N',
      applicationScore: 720,
      behaviourScore: 650,
      memo: 'Customer contacted on 2026-03-15, agreed to PTP.',
      ptpBrokenCount: 2
    }
  });
});

// ============================================================
// F6: PTP Date Search
// POST /api/collection-query/search-by-ptp-date
// ============================================================
const searchByPtpDate = http.post(`${localUrl}/api/collection-query/search-by-ptp-date`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      items: [
        { caseId: 'CASE001', accountId: 'ACT001', customerName: 'John Smith', overdueDD: 90, totalOdAmt: 50000, ptpDate: '2026-03-20', ptpResult: 'Committed' },
        { caseId: 'CASE002', accountId: 'ACT002', customerName: 'Jane Doe', overdueDD: 60, totalOdAmt: 25000, ptpDate: '2026-03-22', ptpResult: 'Pending' }
      ],
      total: 2,
      page: 1,
      size: 10,
      pages: 1,
      first: true,
      last: true
    }
  });
});

// ============================================================
// F7: 20-field Sort Case Search
// POST /api/collection-query/cases
// ============================================================
const searchCases = http.post(`${localUrl}/api/collection-query/cases`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      items: [
        { caseId: 'CASE001', accountId: 'ACT001', customerName: 'John Smith', overdueDD: 120, totalOdAmt: 50000, riskScore: '85', riskLevel: 'High', caseDuePhase: 'M4' },
        { caseId: 'CASE002', accountId: 'ACT002', customerName: 'Jane Doe', overdueDD: 60, totalOdAmt: 25000, riskScore: '65', riskLevel: 'Medium', caseDuePhase: 'M2' },
        { caseId: 'CASE003', accountId: 'ACT003', customerName: 'Bob Chen', overdueDD: 30, totalOdAmt: 10000, riskScore: '45', riskLevel: 'Low', caseDuePhase: 'M1' }
      ],
      total: 3,
      page: 1,
      size: 10,
      pages: 1,
      first: true,
      last: true
    }
  });
});

// ============================================================
// F8: Search by Last Action Date
// GET /api/collection-query/search-by-last-action?startDate=&endDate=
// ============================================================
const searchByLastAction = http.get(`${localUrl}/api/collection-query/search-by-last-action`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: [
      { trackId: 1, caseId: 'CASE001', channel: 'PHONE', actionType: 'Outbound Call', actionResult: 'PTP', actionDate: '2026-03-20', operatorId: 'agent001', memo: 'Customer promised to pay on 2026-03-25', phoneNumber: '09171234567' },
      { trackId: 2, caseId: 'CASE001', channel: 'SMS', actionType: 'Reminder', actionResult: 'Sent', actionDate: '2026-03-19', operatorId: 'system', memo: 'Auto reminder sent', phoneNumber: '09171234567' },
      { trackId: 3, caseId: 'CASE002', channel: 'EMAIL', actionType: 'Notice', actionResult: 'Delivered', actionDate: '2026-03-18', operatorId: 'agent002', memo: 'Legal notice email sent', phoneNumber: '' }
    ]
  });
});

// ============================================================
// F10: Operation History
// GET /api/collection-query/operation-history/{caseId}
// ============================================================
const getOperationHistory = http.get(`${localUrl}/api/collection-query/operation-history/:caseId`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: [
      { trackId: 1, caseId: 'CASE001', channel: 'PHONE', actionType: 'Outbound Call', actionResult: 'PTP', actionDate: '2026-03-20 10:30:00', operatorId: 'agent001', memo: 'Customer promised to pay by 2026-03-25', phoneNumber: '09171234567' },
      { trackId: 2, caseId: 'CASE001', channel: 'SMS', actionType: 'Reminder', actionResult: 'Sent', actionDate: '2026-03-19 09:00:00', operatorId: 'system', memo: '5-day overdue reminder sent', phoneNumber: '09171234567' },
      { trackId: 3, caseId: 'CASE001', channel: 'EMAIL', actionType: 'Legal Notice', actionResult: 'Delivered', actionDate: '2026-03-15 14:20:00', operatorId: 'legal_agent', memo: 'Pre-legal notice sent via email', phoneNumber: '' },
      { trackId: 4, caseId: 'CASE001', channel: 'LETTER', actionType: 'Demand Letter', actionResult: 'Mailed', actionDate: '2026-03-10 16:00:00', operatorId: 'legal_agent', memo: 'First demand letter mailed', phoneNumber: '' },
      { trackId: 5, caseId: 'CASE001', channel: 'PUSH', actionType: 'App Notification', actionResult: 'Read', actionDate: '2026-03-08 08:15:00', operatorId: 'system', memo: 'Payment due reminder push notification', phoneNumber: '' },
      { trackId: 6, caseId: 'CASE001', channel: 'PHONE', actionType: 'Inbound Call', actionResult: 'No Answer', actionDate: '2026-03-05 11:45:00', operatorId: 'agent002', memo: 'Customer did not answer', phoneNumber: '09189876543' }
    ]
  });
});

export const collectionQueryApi = [
  getCaseExtendInfo,
  searchByPtpDate,
  searchCases,
  searchByLastAction,
  getOperationHistory
];
