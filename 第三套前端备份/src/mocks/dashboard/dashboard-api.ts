import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// ─── Mock Collector Data ────────────────────────────────────
const COLLECTORS = [
  { id: 'C001', name: 'Alice Wong' },
  { id: 'C002', name: 'Bob Chen' },
  { id: 'C003', name: 'Charlie Lin' },
  { id: 'C004', name: 'Diana Huang' },
  { id: 'C005', name: 'Edward Li' }
];

const TODAY = new Date().toISOString().slice(0, 10);
const CURRENT_MONTH = new Date().toISOString().slice(0, 7);

// ─── F1: Productivity Dashboard ─────────────────────────────
const getProductivity = http.post(`${localUrl}/api/dashboard/productivity`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      kpi: {
        assigned: 276,
        totalCalls: 1580,
        dailyCalls: 79.0,
        contacted: 420,
        ptpCount: 85,
        ptpKept: 32,
        collectedAmount: 1250000.50,
        collectedAccounts: 48,
        noActionToday: 15,
        contactRate: 0.2658,
        ptpContactRate: 0.2024,
        ptpKeptRate: 0.3765,
        productivity: 0.78
      },
      collectors: COLLECTORS.map((c, i) => ({
        collectorId: c.id,
        collectorName: c.name,
        calls: 280 + i * 40,
        contacted: 70 + i * 15,
        ptpCount: 12 + i * 4,
        ptpKept: 4 + i * 2,
        collectedAmount: 200000 + i * 50000,
        contactRate: +(0.22 + i * 0.03).toFixed(4),
        noActionToday: 5 - i
      })),
      asOfDate: TODAY
    }
  });
});

const exportProductivity = http.post(`${localUrl}/api/dashboard/productivity/export`, () => {
  const csv = 'Collector ID,Collector Name,Calls,Contacted,PTP,PTP Kept,Collected Amount,Contact Rate,No Action Today\n'
    + COLLECTORS.map((c, i) =>
      `${c.id},${c.name},${280 + i * 40},${70 + i * 15},${12 + i * 4},${4 + i * 2},${200000 + i * 50000},${(0.22 + i * 0.03).toFixed(4)},${5 - i}`
    ).join('\n');
  return new HttpResponse(csv, {
    headers: {
      'Content-Type': 'text/csv',
      'Content-Disposition': 'attachment; filename="productivity_dashboard.csv"'
    }
  });
});

// ─── F2: Collected Amount ───────────────────────────────────
const getCollectedAmount = http.post(`${localUrl}/api/dashboard/collected-amount`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      totalMtdAmount: 1250000.50,
      totalDailyAvgAmount: 62500.03,
      totalMtdAccounts: 48,
      totalDailyAvgAccounts: 2.4,
      collectors: COLLECTORS.map((c, i) => ({
        collectorId: c.id,
        collectorName: c.name,
        paymentDate: TODAY,
        mtdCollectedAmount: 200000 + i * 50000,
        dailyAvgCollectedAmount: 10000 + i * 2500,
        mtdCollectedAccounts: 8 + i * 2,
        dailyAvgCollectedAccounts: +(0.4 + i * 0.1).toFixed(1),
        accountId: `ACT${String(i + 1).padStart(3, '0')}`
      })),
      asOfDate: TODAY,
      month: CURRENT_MONTH
    }
  });
});

// ─── F3: Collector Assignment ───────────────────────────────
const getCollectorAssignment = http.post(`${localUrl}/api/dashboard/collector-assignment`, () => {
  const totalCustomers = 764;
  const totalAccounts = 2513;
  const totalAmount = 85000000;
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      totalCustomers,
      totalAccounts,
      totalAmount,
      collectors: COLLECTORS.map((c, i) => {
        const custPct = +(15 + i * 5).toFixed(1);
        const acctPct = +(14 + i * 6).toFixed(1);
        const amtPct = +(12 + i * 7).toFixed(1);
        return {
          collectorId: c.id,
          collectorName: c.name,
          customerCount: Math.round(totalCustomers * custPct / 100),
          customerPercentage: custPct,
          accountCount: Math.round(totalAccounts * acctPct / 100),
          accountPercentage: acctPct,
          assignedAmount: Math.round(totalAmount * amtPct / 100),
          amountPercentage: amtPct
        };
      }),
      asOfDate: TODAY,
      viewMode: 'DAILY'
    }
  });
});

// ─── F4: Daily Performance ──────────────────────────────────
const getDailyPerformance = http.post(`${localUrl}/api/dashboard/daily-performance`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      totalCalls: 1580,
      dailyCalls: 79,
      contacted: 420,
      contactRate: 0.2658,
      workingDays: 20,
      collectors: COLLECTORS.map((c, i) => ({
        collectorId: c.id,
        collectorName: c.name,
        totalCalls: 280 + i * 40,
        dailyCalls: +(14 + i * 2).toFixed(1),
        contacted: 70 + i * 15,
        contactRate: +(0.22 + i * 0.03).toFixed(4)
      })),
      asOfDate: TODAY,
      viewMode: 'DAILY'
    }
  });
});

// ─── F5: Account Status ─────────────────────────────────────
const getAccountStatus = http.post(`${localUrl}/api/dashboard/account-status`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      totalContacted: 420,
      totalUncontacted: 1856,
      totalPtp: 85,
      totalNoAction: 152,
      totalPtpAmount: 4250000,
      collectors: COLLECTORS.map((c, i) => ({
        collectorId: c.id,
        collectorName: c.name,
        contacted: 70 + i * 15,
        uncontacted: 350 + i * 30,
        ptpCount: 12 + i * 4,
        noAction: 30 - i * 3,
        ptpAmount: 800000 + i * 100000
      })),
      asOfDate: TODAY
    }
  });
});

export const dashboardApi = [
  getProductivity,
  exportProductivity,
  getCollectedAmount,
  getCollectorAssignment,
  getDailyPerformance,
  getAccountStatus
];
