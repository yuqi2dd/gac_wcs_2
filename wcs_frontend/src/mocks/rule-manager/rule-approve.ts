import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRuleApproveList = http.post(`${localUrl}/ruleset/approve/rules`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      rules: [
        {
          seq: '1',
          ruleSetName: '客户评分规则',
          description: '基于客户信用历史的评分规则',
          descriptionEn: 'Customer scoring rule based on credit history',
          curRuleSetSeq: 'v2.1',
          preRuleSetSeq: 'v2.0',
          scriptContent: 'function calculateScore(customer) { /* scoring logic */ }',
          ruleSets: {
            seq: '1001',
            deployMethod: 'AUTO',
            deployTime: { seconds: 1704067200, nanos: 0 },
            preDeployTime: { seconds: 1701388800, nanos: 0 },
            modifyUser: 'admin',
            modifyTime: { seconds: 1704067200, nanos: 0 },
            approveUser: 'supervisor',
            approveTime: { seconds: 1704153600, nanos: 0 }
          },
          displaySeq: 1
        },
        {
          seq: '2',
          ruleSetName: '逾期分类规则',
          description: '根据逾期天数对客户进行分类',
          descriptionEn: 'Customer classification rule based on overdue days',
          curRuleSetSeq: 'v1.5',
          preRuleSetSeq: 'v1.4',
          scriptContent: 'function classifyCustomer(overdueDays) { /* classification logic */ }',
          ruleSets: {
            seq: '1002',
            deployMethod: 'MANUAL',
            deployTime: { seconds: 1703980800, nanos: 0 },
            preDeployTime: { seconds: 1701302400, nanos: 0 },
            modifyUser: 'operator1',
            modifyTime: { seconds: 1703980800, nanos: 0 },
            approveUser: 'supervisor',
            approveTime: { seconds: 1704067200, nanos: 0 }
          },
          displaySeq: 2
        },
        {
          seq: '3',
          ruleSetName: '催收策略规则',
          description: '不同逾期阶段的催收策略',
          descriptionEn: 'Collection strategy rules for different overdue stages',
          curRuleSetSeq: 'v3.0',
          preRuleSetSeq: 'v2.9',
          scriptContent: 'function getCollectionStrategy(stage, amount) { /* strategy logic */ }',
          ruleSets: {
            seq: '1003',
            deployMethod: 'AUTO',
            deployTime: { seconds: 1703894400, nanos: 0 },
            preDeployTime: { seconds: 1701216000, nanos: 0 },
            modifyUser: 'admin',
            modifyTime: { seconds: 1703894400, nanos: 0 },
            approveUser: 'manager',
            approveTime: { seconds: 1703980800, nanos: 0 }
          },
          displaySeq: 3
        },
        {
          seq: '4',
          ruleSetName: '风险预警规则',
          description: '高风险客户识别与预警',
          descriptionEn: 'High-risk customer identification and warning',
          curRuleSetSeq: 'v1.2',
          preRuleSetSeq: 'v1.1',
          scriptContent: 'function detectHighRisk(customer) { /* risk detection logic */ }',
          ruleSets: {
            seq: '1004',
            deployMethod: 'MANUAL',
            deployTime: { seconds: 1703808000, nanos: 0 },
            preDeployTime: { seconds: 1701129600, nanos: 0 },
            modifyUser: 'risk_officer',
            modifyTime: { seconds: 1703808000, nanos: 0 },
            approveUser: 'supervisor',
            approveTime: { seconds: 1703894400, nanos: 0 }
          },
          displaySeq: 4
        },
        {
          seq: '5',
          ruleSetName: '费用计算规则',
          description: '逾期费用和罚息计算规则',
          descriptionEn: 'Overdue fee and penalty calculation rules',
          curRuleSetSeq: 'v2.3',
          preRuleSetSeq: 'v2.2',
          scriptContent: 'function calculateFees(overdueAmount, days) { /* fee calculation logic */ }',
          ruleSets: {
            seq: '1005',
            deployMethod: 'AUTO',
            deployTime: { seconds: 1703721600, nanos: 0 },
            preDeployTime: { seconds: 1701043200, nanos: 0 },
            modifyUser: 'finance_user',
            modifyTime: { seconds: 1703721600, nanos: 0 },
            approveUser: 'supervisor',
            approveTime: { seconds: 1703808000, nanos: 0 }
          },
          displaySeq: 5
        }
      ]
    }
  });
});

export const getRuleApproveListRequest = [getRuleApproveList];
