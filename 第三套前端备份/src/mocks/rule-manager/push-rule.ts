import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getPushRulePreAddRow = http.get(`${localUrl}/sms/dataselector/table/TAB_003/pre-add-row`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      token: 'adminAddObDataSelector26151510345',
      resultList: [
        {
          contentTemplateId: 'PUSH01',
          contentTemplateName: 'Overdue Reminder Push'
        },
        {
          contentTemplateId: 'PUSH02',
          contentTemplateName: 'PTP Reminder Push'
        },
        {
          contentTemplateId: 'PUSH03',
          contentTemplateName: 'Pre Due Date Push'
        }
      ],
      table: {
        tableId: 'TAB_003',
        tableName: 'Push Notification Rule',
        tableType: '1006',
        modifyTime: '2026-03-27T09:00:00.000+00:00',
        rowList: []
      },
      conDef: [
        { name: 'RISK_LEVEL', columnName: 'RISK_LEVEL', des: '风险级别', endes: 'Risk Level', type: 'String', operators: ['='], singleLength: '10', need: true },
        { name: 'OVERDUE_DD1', columnName: 'OVERDUE_DD1', des: '逾期天数', endes: 'Overdue Days', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '4', need: true },
        { name: 'OVERDUE_DD2', columnName: 'OVERDUE_DD2', des: '逾期天数', endes: 'Overdue Days', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '4', need: true },
        { name: 'CLIENT_GROUP_CODE', columnName: 'CLIENT_GROUP_CODE', des: '敏感客户标识', endes: 'Client Group Code', type: 'String', operators: ['='], singleLength: '10', need: true },
        { name: 'NATIONALITY', columnName: 'NATIONALITY', des: '国籍', endes: 'Nationality', type: 'String', operators: ['=', 'in'], singleLength: '50', need: true },
        { name: 'CARD_TYPE', columnName: 'CARD_TYPE', des: '卡类型', endes: 'Card Type', type: 'String', operators: ['=', 'in'], singleLength: '20', need: true },
        { name: 'APPLICATION_SCORE1', columnName: 'APPLICATION_SCORE1', des: '申请评分', endes: 'Application Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'APPLICATION_SCORE2', columnName: 'APPLICATION_SCORE2', des: '申请评分', endes: 'Application Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'BEHAVIOR_SCORE1', columnName: 'BEHAVIOR_SCORE1', des: '行为评分', endes: 'Behavior Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'BEHAVIOR_SCORE2', columnName: 'BEHAVIOR_SCORE2', des: '行为评分', endes: 'Behavior Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'TOTAL_OD_AMT1', columnName: 'TOTAL_OD_AMT1', des: '逾期金额', endes: 'Balance Amount', type: 'BigDecimal', operators: ['=', '>=', '<='], singleLength: '15', need: true },
        { name: 'TOTAL_OD_AMT2', columnName: 'TOTAL_OD_AMT2', des: '逾期金额', endes: 'Balance Amount', type: 'BigDecimal', operators: ['=', '>=', '<='], singleLength: '15', need: true }
      ]
    }
  });
});

const getPushRulePreUpdateRow = http.get(`${localUrl}/sms/dataselector/table/TAB_003/row/*/pre-update`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      token: 'adminAddObDataSelector26160435273',
      resultList: [
        {
          contentTemplateId: 'PUSH01',
          contentTemplateName: 'Overdue Reminder Push'
        },
        {
          contentTemplateId: 'PUSH02',
          contentTemplateName: 'PTP Reminder Push'
        },
        {
          contentTemplateId: 'PUSH03',
          contentTemplateName: 'Pre Due Date Push'
        }
      ],
      table: {
        tableId: 'TAB_003',
        tableName: 'Push Notification Rule',
        tableType: '1006',
        modifyTime: '2026-03-27T09:00:00.000+00:00',
        rowList: []
      },
      row: {
        rowId: 'mock-push-row-001',
        rowResult: 'PUSH01',
        rowResultName: 'Overdue Reminder Push',
        obType: '1006',
        whereSql: "RISK_LEVEL = 'H' and OVERDUE_DD >= 30",
        modifyTime: '2026-03-27T09:00:00.000+00:00',
        createTime: '2026-03-27T09:00:00.000+00:00'
      },
      cols: {
        RISK_LEVEL: {
          columnId: 'mock-col-push-001',
          tableId: 'TAB_003',
          rowId: 'mock-push-row-001',
          columnName: 'RISK_LEVEL',
          columnType: 'String',
          columnOperator: '=',
          columnValue: 'H'
        },
        OVERDUE_DD1: {
          columnId: 'mock-col-push-002',
          tableId: 'TAB_003',
          rowId: 'mock-push-row-001',
          columnName: 'OVERDUE_DD1',
          columnType: 'Integer',
          columnOperator: '>=',
          columnValue: '30'
        }
      },
      conDef: [
        { name: 'RISK_LEVEL', columnName: 'RISK_LEVEL', des: '风险级别', endes: 'Risk Level', type: 'String', operators: ['='], singleLength: '10', need: true },
        { name: 'OVERDUE_DD1', columnName: 'OVERDUE_DD1', des: '逾期天数', endes: 'Overdue Days', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '4', need: true },
        { name: 'OVERDUE_DD2', columnName: 'OVERDUE_DD2', des: '逾期天数', endes: 'Overdue Days', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '4', need: true },
        { name: 'CLIENT_GROUP_CODE', columnName: 'CLIENT_GROUP_CODE', des: '敏感客户标识', endes: 'Client Group Code', type: 'String', operators: ['='], singleLength: '10', need: true },
        { name: 'NATIONALITY', columnName: 'NATIONALITY', des: '国籍', endes: 'Nationality', type: 'String', operators: ['=', 'in'], singleLength: '50', need: true },
        { name: 'CARD_TYPE', columnName: 'CARD_TYPE', des: '卡类型', endes: 'Card Type', type: 'String', operators: ['=', 'in'], singleLength: '20', need: true },
        { name: 'APPLICATION_SCORE1', columnName: 'APPLICATION_SCORE1', des: '申请评分', endes: 'Application Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'APPLICATION_SCORE2', columnName: 'APPLICATION_SCORE2', des: '申请评分', endes: 'Application Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'BEHAVIOR_SCORE1', columnName: 'BEHAVIOR_SCORE1', des: '行为评分', endes: 'Behavior Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'BEHAVIOR_SCORE2', columnName: 'BEHAVIOR_SCORE2', des: '行为评分', endes: 'Behavior Score', type: 'Integer', operators: ['=', '>=', '<='], singleLength: '10', need: true },
        { name: 'TOTAL_OD_AMT1', columnName: 'TOTAL_OD_AMT1', des: '逾期金额', endes: 'Balance Amount', type: 'BigDecimal', operators: ['=', '>=', '<='], singleLength: '15', need: true },
        { name: 'TOTAL_OD_AMT2', columnName: 'TOTAL_OD_AMT2', des: '逾期金额', endes: 'Balance Amount', type: 'BigDecimal', operators: ['=', '>=', '<='], singleLength: '15', need: true }
      ]
    }
  });
});

export const getPushRuleListRequest = [getPushRulePreAddRow, getPushRulePreUpdateRow];
