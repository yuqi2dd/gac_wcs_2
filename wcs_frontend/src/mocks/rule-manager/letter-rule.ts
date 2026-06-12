import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getLetterRuleList = http.get(`${localUrl}/rule-engine/letter-rules`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      rules: [
        {
          riskLevel: 'L',
          overdueDaysFrom: 30,
          overdueDaysTo: 20,
          sensitiveCustomerFlag: '',
          resultKey: 'letterRule.result.generalCollection1to5'
        }
      ]
    }
  });
});

const getLetterRulePreAddRow = http.get(`${localUrl}/sms/dataselector/table/TAB_002/pre-add-row`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      token: 'adminAddObDataSelector26151510344',
      resultList: [
        {
          templateCode: 'XINHAN01',
          templateName: 'General Collection Letter1-5'
        },
        {
          templateCode: 'XINHAN02',
          templateName: 'General Collection Letter6-30'
        },
        {
          templateCode: 'XINHAN03',
          templateName: 'General Collection Letter31-60'
        },
        {
          templateCode: 'XINHAN04',
          templateName: 'Final Demand Letter'
        },
        {
          templateCode: 'XINHAN05',
          templateName: 'Legal Notice Letter'
        }
      ],
      table: {
        tableId: 'TAB_002',
        tableName: 'Letter Reminder Rule',
        tableType: '1002',
        modifyTime: '2014-04-14T09:36:50.000+00:00',
        rowList: [
          {
            rowId: '2c908da647ab37290147ae1b703c0003',
            rowResult: 'XINHAN01',
            rowResultName: 'General Collection Letter1-5',
            obType: '1002',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 20",
            modifyTime: '2014-08-07T01:35:39.000+00:00',
            createTime: '2014-08-07T01:35:39.000+00:00'
          },
          {
            rowId: '2c908da647ab37290147ae1c9c690007',
            rowResult: 'XINHAN02',
            rowResultName: 'General Collection Letter6-30',
            obType: '1002',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 30",
            modifyTime: '2014-08-07T01:36:56.000+00:00',
            createTime: '2014-08-07T01:36:56.000+00:00'
          }
        ]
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

const getLetterRulePreUpdateRow = http.get(`${localUrl}/sms/dataselector/table/TAB_002/row/*/pre-update`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      token: 'adminAddObDataSelector26160435272',
      resultList: [
        {
          templateCode: 'XINHAN01',
          templateName: 'General Collection Letter1-5',
          templateType: '1002',
          templatePath: 'EMAIL TEMPLATES_Zoe_Test Borrower.docx',
          updateUserId: 'zx',
          updateDt: '2021-07-07T06:10:31.000+00:00',
          defaultTargetRoleDsc: null,
          defaultTargetRoleCde: null,
          contentType: {
            contentTypeId: '1002',
            contentTypeName: 'Letter',
            contentTypeNameEn: 'Letter Templates',
            contentTypeDescription: '信函模板',
            contentTypeDescriptionEn: 'Letter Templates',
            isxml: 'Y',
            contentTypeNameI18N: 'Letter',
            contentTypeDescriptionI18N: '信函模板'
          }
        },
        {
          templateCode: 'XINHAN02',
          templateName: 'General Collection Letter6-30',
          templateType: '1002',
          templatePath: 'EMAIL TEMPLATES_Zoe.docx',
          updateUserId: 'zx',
          updateDt: '2021-07-07T06:08:15.000+00:00',
          defaultTargetRoleDsc: null,
          defaultTargetRoleCde: null,
          contentType: {
            contentTypeId: '1002',
            contentTypeName: 'Letter',
            contentTypeNameEn: 'Letter Templates',
            contentTypeDescription: '信函模板',
            contentTypeDescriptionEn: 'Letter Templates',
            isxml: 'Y',
            contentTypeNameI18N: 'Letter',
            contentTypeDescriptionI18N: '信函模板'
          }
        }
      ],
      table: {
        tableId: 'TAB_002',
        tableName: 'Letter Reminder Rule',
        tableType: '1002',
        modifyTime: '2014-04-14T09:36:50.000+00:00',
        rowList: [
          {
            rowId: '2c908da647ab37290147ae1b703c0003',
            rowResult: 'XINHAN01',
            rowResultName: 'General Collection Letter1-5',
            obType: '1002',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 20",
            modifyTime: '2014-08-07T01:35:39.000+00:00',
            createTime: '2014-08-07T01:35:39.000+00:00'
          },
          {
            rowId: '2c908da647ab37290147ae1c9c690007',
            rowResult: 'XINHAN02',
            rowResultName: 'General Collection Letter6-30',
            obType: '1002',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 30",
            modifyTime: '2014-08-07T01:36:56.000+00:00',
            createTime: '2014-08-07T01:36:56.000+00:00'
          },
          {
            rowId: '8a16954b9c27e65e019c27e71b500000',
            rowResult: 'XINHAN01',
            rowResultName: 'General Collection Letter1-5',
            obType: '1002',
            whereSql: "RISK_LEVEL = 'H' and OVERDUE_DD >= 1 and OVERDUE_DD <= 10",
            modifyTime: '2026-02-04T09:06:22.000+00:00',
            createTime: '2026-02-04T09:06:22.000+00:00'
          }
        ]
      },
      row: {
        rowId: '2c908da647ab37290147ae1b703c0003',
        rowResult: 'XINHAN01',
        rowResultName: 'General Collection Letter1-5',
        obType: '1002',
        whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 20",
        modifyTime: '2014-08-07T01:35:39.000+00:00',
        createTime: '2014-08-07T01:35:39.000+00:00'
      },
      cols: {
        RISK_LEVEL: {
          columnId: '4028aa317bba9508017bbaf2b0d60003',
          tableId: 'TAB_002',
          rowId: '2c908da647ab37290147ae1b703c0003',
          columnName: 'RISK_LEVEL',
          columnType: 'String',
          columnOperator: '=',
          columnValue: 'L'
        },
        OVERDUE_DD2: {
          columnId: '4028aa317bba9508017bbaf2b0d60005',
          tableId: 'TAB_002',
          rowId: '2c908da647ab37290147ae1b703c0003',
          columnName: 'OVERDUE_DD2',
          columnType: 'Integer',
          columnOperator: '=',
          columnValue: '20'
        },
        OVERDUE_DD1: {
          columnId: '4028aa317bba9508017bbaf2b0d60004',
          tableId: 'TAB_002',
          rowId: '2c908da647ab37290147ae1b703c0003',
          columnName: 'OVERDUE_DD1',
          columnType: 'Integer',
          columnOperator: '=',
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

export const getLetterRuleListRequest = [getLetterRuleList, getLetterRulePreAddRow, getLetterRulePreUpdateRow];
