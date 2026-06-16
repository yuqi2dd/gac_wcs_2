import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRuleTestScriptList = http.post(`${localUrl}/ruleset/approve/script`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      content:
        'package custRule;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcCustRule\n// null\n\n//generated from 1\nrule "TK_2c9996097a514a30017a515f54190002_TR_1"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0 && overdueDD < 3)\n\tthen\n\t\tcaseSumNew.setClientGroupCode("00071");\nend',
      result: '',
      resultEmpty: false,
      headerList: ['Case ID', 'Customer Name', 'Risk Level', 'Overdue Days', 'Task Type', 'Client Group', 'Due Phase'],
      contentList: [
        { code: 'caseId', name: 'caseId', value: 1 },
        { code: 'customerName', name: 'customerName', value: 1 },
        { code: 'riskLevel', name: 'riskLevel', value: 1 },
        { code: 'overdueDD', name: 'overdueDD', value: 1 }
      ],
      resultList: [
        { code: 'taskType', name: 'taskType', value: 1 },
        { code: 'clientGroupCode', name: 'clientGroupCode', value: 1 },
        { code: 'duePhase', name: 'duePhase', value: 1 },
        { code: 'caseDeadEndDate', name: 'caseDeadEndDate', value: 2 }
      ],
      resultValue: [
        {
          caseSumNew: {
            caseId: '16052512261615195321',
            customerName: 'Card customer 2',
            riskLevel: 'LL',
            overdueDD: 0,
            totalOdAmt: 23789.84
          },
          caseSumNewJoin: {
            caseId: '16052512261615195321',
            clientGroupCode: '00071',
            duePhase: 'M1',
            taskType: 'RAMG_01-30',
            caseDeadEndDate: '2021-09-02'
          }
        },
        {
          caseSumNew: {
            caseId: '16052512261428337214',
            customerName: 'Card customer 14',
            riskLevel: 'M',
            overdueDD: 1,
            totalOdAmt: 25901.95
          },
          caseSumNewJoin: {
            caseId: '16052512261428337214',
            clientGroupCode: '00071',
            duePhase: 'M1',
            taskType: 'RAMG_01-30',
            caseDeadEndDate: '2021-09-02'
          }
        },
        {
          caseSumNew: {
            caseId: '15821905938828478895',
            customerName: 'Customer HSL4',
            riskLevel: 'M',
            overdueDD: 2,
            totalOdAmt: 20273.38
          },
          caseSumNewJoin: {
            caseId: '15821905938828478895',
            clientGroupCode: '00071',
            duePhase: 'M1',
            taskType: 'CBSG_01-29',
            caseDeadEndDate: '2021-09-02'
          }
        }
      ]
    }
  });
});

export const getRuleTestScriptListRequest = [getRuleTestScriptList];
