import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getSmsRuleList = http.get(`${localUrl}/rule-engine/sms-rules`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      table: {
        tableId: 'TAB_001',
        tableName: 'SMS Reminder Rule',
        tableType: '1003',
        modifyTime: '2014-04-14T09:36:26.000+00:00',
        rowList: [
          {
            rowId: '2c99487a69fbf9be0169fc171c0f0001',
            rowResult: 'S101',
            rowResultName: 'Promise Reminder',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'LL' and OVERDUE_DD >= 1 and OVERDUE_DD <= 5",
            modifyTime: '2019-04-08T08:36:06.000+00:00',
            createTime: '2019-04-08T08:36:06.000+00:00'
          },
          {
            rowId: '2c99487a69fbf9be0169fc17e5620006',
            rowResult: 'S103',
            rowResultName: 'Repayment Approaches',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD >= 6 and OVERDUE_DD <= 14",
            modifyTime: '2019-04-08T08:36:58.000+00:00',
            createTime: '2019-04-08T08:36:58.000+00:00'
          },
          {
            rowId: '2c99487a69fbf9be0169fc1920170013',
            rowResult: 'S004',
            rowResultName: 'DPD_61-90_SMS',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD >= 26 and OVERDUE_DD <= 31",
            modifyTime: '2019-04-08T08:38:19.000+00:00',
            createTime: '2019-04-08T08:38:19.000+00:00'
          },
          {
            rowId: '4028e4d46f171cab016f1729d6400001',
            rowResult: 'S001',
            rowResultName: 'T+1  Overdue Reminder',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD = 1 and OVERDUE_DD = 5",
            modifyTime: '2019-12-18T04:00:15.000+00:00',
            createTime: '2019-12-18T04:00:15.000+00:00'
          }
        ]
      },
      conDef: [
        {
          name: 'RISK_LEVEL',
          columnName: 'RISK_LEVEL',
          des: '风险级别',
          endes: 'Risk Level',
          type: 'String',
          operators: ['='],
          singleLength: '10',
          need: true
        },
        {
          name: 'OVERDUE_DD1',
          columnName: 'OVERDUE_DD1',
          des: '逾期天数',
          endes: 'Overdue Days',
          type: 'Integer',
          operators: ['=', '>=', '<='],
          singleLength: '4',
          need: true
        },
        {
          name: 'OVERDUE_DD2',
          columnName: 'OVERDUE_DD2',
          des: '逾期天数',
          endes: 'Overdue Days',
          type: 'Integer',
          operators: ['=', '>=', '<='],
          singleLength: '4',
          need: true
        },
        {
          name: 'CLIENT_GROUP_CODE',
          columnName: 'CLIENT_GROUP_CODE',
          des: '敏感客户标识',
          endes: 'Client Group Code',
          type: 'String',
          operators: ['='],
          singleLength: '10',
          need: true
        },
        {
          name: 'NATIONALITY',
          columnName: 'NATIONALITY',
          des: '国籍',
          endes: 'Nationality',
          type: 'String',
          operators: ['=', 'in'],
          singleLength: '50',
          need: true
        },
        {
          name: 'CARD_TYPE',
          columnName: 'CARD_TYPE',
          des: '卡类型',
          endes: 'Card Type',
          type: 'String',
          operators: ['=', 'in'],
          singleLength: '20',
          need: true
        },
        {
          name: 'APPLICATION_SCORE1',
          columnName: 'APPLICATION_SCORE1',
          des: '申请评分',
          endes: 'Application Score',
          type: 'Integer',
          operators: ['=', '>=', '<='],
          singleLength: '10',
          need: true
        },
        {
          name: 'APPLICATION_SCORE2',
          columnName: 'APPLICATION_SCORE2',
          des: '申请评分',
          endes: 'Application Score',
          type: 'Integer',
          operators: ['=', '>=', '<='],
          singleLength: '10',
          need: true
        },
        {
          name: 'BEHAVIOR_SCORE1',
          columnName: 'BEHAVIOR_SCORE1',
          des: '行为评分',
          endes: 'Behavior Score',
          type: 'Integer',
          operators: ['=', '>=', '<='],
          singleLength: '10',
          need: true
        },
        {
          name: 'BEHAVIOR_SCORE2',
          columnName: 'BEHAVIOR_SCORE2',
          des: '行为评分',
          endes: 'Behavior Score',
          type: 'Integer',
          operators: ['=', '>=', '<='],
          singleLength: '10',
          need: true
        },
        {
          name: 'TOTAL_OD_AMT1',
          columnName: 'TOTAL_OD_AMT1',
          des: '逾期金额',
          endes: 'Balance Amount',
          type: 'BigDecimal',
          operators: ['=', '>=', '<='],
          singleLength: '15',
          need: true
        },
        {
          name: 'TOTAL_OD_AMT2',
          columnName: 'TOTAL_OD_AMT2',
          des: '逾期金额',
          endes: 'Balance Amount',
          type: 'BigDecimal',
          operators: ['=', '>=', '<='],
          singleLength: '15',
          need: true
        }
      ],
      rows: [
        {
          row: {
            rowId: '2c99487a69fbf9be0169fc171c0f0001',
            rowResult: 'S101',
            rowResultName: 'Promise Reminder',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'LL' and OVERDUE_DD >= 1 and OVERDUE_DD <= 5",
            modifyTime: '2019-04-08T08:36:06.000+00:00',
            createTime: '2019-04-08T08:36:06.000+00:00'
          },
          cols: {
            RISK_LEVEL: {
              columnId: '4028e63a7ae596c1017ae5f1cfaa0001',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc171c0f0001',
              columnName: 'RISK_LEVEL',
              columnType: 'String',
              columnOperator: '=',
              columnValue: 'LL'
            },
            OVERDUE_DD2: {
              columnId: '4028e63a7ae596c1017ae5f1cfab0003',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc171c0f0001',
              columnName: 'OVERDUE_DD2',
              columnType: 'Integer',
              columnOperator: '<=',
              columnValue: '5'
            },
            OVERDUE_DD1: {
              columnId: '4028e63a7ae596c1017ae5f1cfaa0002',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc171c0f0001',
              columnName: 'OVERDUE_DD1',
              columnType: 'Integer',
              columnOperator: '>=',
              columnValue: '1'
            }
          }
        },
        {
          row: {
            rowId: '2c99487a69fbf9be0169fc17e5620006',
            rowResult: 'S103',
            rowResultName: 'Repayment Approaches',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD >= 6 and OVERDUE_DD <= 14",
            modifyTime: '2019-04-08T08:36:58.000+00:00',
            createTime: '2019-04-08T08:36:58.000+00:00'
          },
          cols: {
            RISK_LEVEL: {
              columnId: '2c9996097a04db1a017a0e2872370018',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc17e5620006',
              columnName: 'RISK_LEVEL',
              columnType: 'String',
              columnOperator: '=',
              columnValue: 'L'
            },
            OVERDUE_DD2: {
              columnId: '2c9996097a04db1a017a0e287238001a',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc17e5620006',
              columnName: 'OVERDUE_DD2',
              columnType: 'Integer',
              columnOperator: '<=',
              columnValue: '14'
            },
            OVERDUE_DD1: {
              columnId: '2c9996097a04db1a017a0e2872370019',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc17e5620006',
              columnName: 'OVERDUE_DD1',
              columnType: 'Integer',
              columnOperator: '>=',
              columnValue: '6'
            }
          }
        },
        {
          row: {
            rowId: '2c99487a69fbf9be0169fc1920170013',
            rowResult: 'S004',
            rowResultName: 'DPD_61-90_SMS',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD >= 26 and OVERDUE_DD <= 31",
            modifyTime: '2019-04-08T08:38:19.000+00:00',
            createTime: '2019-04-08T08:38:19.000+00:00'
          },
          cols: {
            RISK_LEVEL: {
              columnId: '4028aa317bba9508017bbaf2ec310009',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc1920170013',
              columnName: 'RISK_LEVEL',
              columnType: 'String',
              columnOperator: '=',
              columnValue: 'L'
            },
            OVERDUE_DD2: {
              columnId: '4028aa317bba9508017bbaf2ec31000b',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc1920170013',
              columnName: 'OVERDUE_DD2',
              columnType: 'Integer',
              columnOperator: '<=',
              columnValue: '31'
            },
            OVERDUE_DD1: {
              columnId: '4028aa317bba9508017bbaf2ec31000a',
              tableId: 'TAB_001',
              rowId: '2c99487a69fbf9be0169fc1920170013',
              columnName: 'OVERDUE_DD1',
              columnType: 'Integer',
              columnOperator: '>=',
              columnValue: '26'
            }
          }
        },
        {
          row: {
            rowId: '4028e4d46f171cab016f1729d6400001',
            rowResult: 'S001',
            rowResultName: 'T+1  Overdue Reminder',
            obType: '1003',
            whereSql: " RISK_LEVEL = 'L' and OVERDUE_DD = 1 and OVERDUE_DD = 5",
            modifyTime: '2019-12-18T04:00:15.000+00:00',
            createTime: '2019-12-18T04:00:15.000+00:00'
          },
          cols: {
            RISK_LEVEL: {
              columnId: '4028e4d46f171cab016f1729d6410002',
              tableId: 'TAB_001',
              rowId: '4028e4d46f171cab016f1729d6400001',
              columnName: 'RISK_LEVEL',
              columnType: 'String',
              columnOperator: '=',
              columnValue: 'L'
            },
            OVERDUE_DD2: {
              columnId: '4028e4d46f171cab016f1729d6410004',
              tableId: 'TAB_001',
              rowId: '4028e4d46f171cab016f1729d6400001',
              columnName: 'OVERDUE_DD2',
              columnType: 'Integer',
              columnOperator: '=',
              columnValue: '5'
            },
            OVERDUE_DD1: {
              columnId: '4028e4d46f171cab016f1729d6410003',
              tableId: 'TAB_001',
              rowId: '4028e4d46f171cab016f1729d6400001',
              columnName: 'OVERDUE_DD1',
              columnType: 'Integer',
              columnOperator: '=',
              columnValue: '1'
            }
          }
        }
      ]
    }
  });
});

const getSmsRulePreAddRow = http.get(`${localUrl}/sms/dataselector/table/TAB_001/pre-add-row`, () => {
  return HttpResponse.json({
    "code": 200,
    "message": 'OK',
    "data" : {
    "token" : "adminAddObDataSelector26151510343",
    "resultList" : [ {
      "contentTemplateId" : "5dayPESO",
      "contentTemplateName" : "PNB 5 Days PESO"
    }, {
      "contentTemplateId" : "S001",
      "contentTemplateName" : "DPD_5-7_SMS"
    }, {
      "contentTemplateId" : "S002",
      "contentTemplateName" : "DPD_1-30_SMS"
    }, {
      "contentTemplateId" : "S003",
      "contentTemplateName" : "DPD_31-60_SMS"
    }, {
      "contentTemplateId" : "S004",
      "contentTemplateName" : "DPD_61-90_SMS"
    }, {
      "contentTemplateId" : "S005",
      "contentTemplateName" : "30DPDEMAIL"
    }, {
      "contentTemplateId" : "S006",
      "contentTemplateName" : "T+45  Eealy Termination Reminder"
    }, {
      "contentTemplateId" : "S007",
      "contentTemplateName" : "T+55  Legal Process Reminder"
    }, {
      "contentTemplateId" : "S008",
      "contentTemplateName" : "T+61  Blick List Reminder"
    }, {
      "contentTemplateId" : "S009",
      "contentTemplateName" : "T+85 Social Publish reminder"
    }, {
      "contentTemplateId" : "S010",
      "contentTemplateName" : "T+95  Legal Measure reminder"
    }, {
      "contentTemplateId" : "S012",
      "contentTemplateName" : "T+175  Illegal and Field Visit Reminder"
    }, {
      "contentTemplateId" : "S101",
      "contentTemplateName" : "Promise Reminder"
    }, {
      "contentTemplateId" : "S102",
      "contentTemplateName" : "Repyament offline"
    }, {
      "contentTemplateId" : "S103",
      "contentTemplateName" : "Repayment Approaches"
    }, {
      "contentTemplateId" : "S104",
      "contentTemplateName" : "M1电话催收话术模板"
    } ],
    "table" : {
      "tableId" : "TAB_001",
      "tableName" : "SMS Reminder Rule",
      "tableType" : "1003",
      "modifyTime" : "2014-04-14T09:36:26.000+00:00",
      "rowList" : [ {
        "rowId" : "2c99487a69fbf9be0169fc171c0f0001",
        "rowResult" : "S101",
        "rowResultName" : "Promise Reminder",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'LL' and OVERDUE_DD >= 1 and OVERDUE_DD <= 5",
        "modifyTime" : "2019-04-08T08:36:06.000+00:00",
        "createTime" : "2019-04-08T08:36:06.000+00:00"
      }, {
        "rowId" : "2c99487a69fbf9be0169fc17e5620006",
        "rowResult" : "S103",
        "rowResultName" : "Repayment Approaches",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD >= 6 and OVERDUE_DD <= 14",
        "modifyTime" : "2019-04-08T08:36:58.000+00:00",
        "createTime" : "2019-04-08T08:36:58.000+00:00"
      }, {
        "rowId" : "2c99487a69fbf9be0169fc1920170013",
        "rowResult" : "S004",
        "rowResultName" : "DPD_61-90_SMS",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD >= 26 and OVERDUE_DD <= 31",
        "modifyTime" : "2019-04-08T08:38:19.000+00:00",
        "createTime" : "2019-04-08T08:38:19.000+00:00"
      }, {
        "rowId" : "4028e4d46f171cab016f1729d6400001",
        "rowResult" : "S001",
        "rowResultName" : "T+1  Overdue Reminder",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD = 1 and OVERDUE_DD = 5",
        "modifyTime" : "2019-12-18T04:00:15.000+00:00",
        "createTime" : "2019-12-18T04:00:15.000+00:00"
      } ]
    },
    "conDef" : [ {
      "name" : "RISK_LEVEL",
      "columnName" : "RISK_LEVEL",
      "des" : "风险级别",
      "endes" : "Risk Level",
      "type" : "String",
      "operators" : [ "=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "OVERDUE_DD1",
      "columnName" : "OVERDUE_DD1",
      "des" : "逾期天数",
      "endes" : "Overdue Days",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "4",
      "need" : true
    }, {
      "name" : "OVERDUE_DD2",
      "columnName" : "OVERDUE_DD2",
      "des" : "逾期天数",
      "endes" : "Overdue Days",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "4",
      "need" : true
    }, {
      "name" : "CLIENT_GROUP_CODE",
      "columnName" : "CLIENT_GROUP_CODE",
      "des" : "敏感客户标识",
      "endes" : "Client Group Code",
      "type" : "String",
      "operators" : [ "=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "NATIONALITY",
      "columnName" : "NATIONALITY",
      "des" : "国籍",
      "endes" : "Nationality",
      "type" : "String",
      "operators" : [ "=", "in" ],
      "singleLength" : "50",
      "need" : true
    }, {
      "name" : "CARD_TYPE",
      "columnName" : "CARD_TYPE",
      "des" : "卡类型",
      "endes" : "Card Type",
      "type" : "String",
      "operators" : [ "=", "in" ],
      "singleLength" : "20",
      "need" : true
    }, {
      "name" : "APPLICATION_SCORE1",
      "columnName" : "APPLICATION_SCORE1",
      "des" : "申请评分",
      "endes" : "Application Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "APPLICATION_SCORE2",
      "columnName" : "APPLICATION_SCORE2",
      "des" : "申请评分",
      "endes" : "Application Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "BEHAVIOR_SCORE1",
      "columnName" : "BEHAVIOR_SCORE1",
      "des" : "行为评分",
      "endes" : "Behavior Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "BEHAVIOR_SCORE2",
      "columnName" : "BEHAVIOR_SCORE2",
      "des" : "行为评分",
      "endes" : "Behavior Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "TOTAL_OD_AMT1",
      "columnName" : "TOTAL_OD_AMT1",
      "des" : "逾期金额",
      "endes" : "Balance Amount",
      "type" : "BigDecimal",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "15",
      "need" : true
    }, {
      "name" : "TOTAL_OD_AMT2",
      "columnName" : "TOTAL_OD_AMT2",
      "des" : "逾期金额",
      "endes" : "Balance Amount",
      "type" : "BigDecimal",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "15",
      "need" : true
    } ]
  }
})
  });

const getSmsRulePreUpdateRow = http.get(`${localUrl}/sms/dataselector/table/TAB_002/row/*/pre-update`, () => {
  return HttpResponse.json({
  "code" : 200,
  "message" : "OK",
  "data" : {
    "token" : "adminAddObDataSelector26160435272",
    "resultList" : [ {
      "templateCode" : "XINHAN01",
      "templateName" : "General Collection Letter1-5",
      "templateType" : "1002",
      "templatePath" : "EMAIL TEMPLATES_Zoe_Test Borrower.docx",
      "updateUserId" : "zx",
      "updateDt" : "2021-07-07T06:10:31.000+00:00",
      "defaultTargetRoleDsc" : null,
      "defaultTargetRoleCde" : null,
      "contentType" : {
        "contentTypeId" : "1002",
        "contentTypeName" : "Letter",
        "contentTypeNameEn" : "Letter Templates",
        "contentTypeDescription" : "信函模板",
        "contentTypeDescriptionEn" : "Letter Templates",
        "isxml" : "Y",
        "contentTypeNameI18N" : "Letter",
        "contentTypeDescriptionI18N" : "信函模板"
      }
    }, {
      "templateCode" : "XINHAN02",
      "templateName" : "General Collection Letter6-30",
      "templateType" : "1002",
      "templatePath" : "EMAIL TEMPLATES_Zoe.docx",
      "updateUserId" : "zx",
      "updateDt" : "2021-07-07T06:08:15.000+00:00",
      "defaultTargetRoleDsc" : null,
      "defaultTargetRoleCde" : null,
      "contentType" : {
        "contentTypeId" : "1002",
        "contentTypeName" : "Letter",
        "contentTypeNameEn" : "Letter Templates",
        "contentTypeDescription" : "信函模板",
        "contentTypeDescriptionEn" : "Letter Templates",
        "isxml" : "Y",
        "contentTypeNameI18N" : "Letter",
        "contentTypeDescriptionI18N" : "信函模板"
      }
    } ],
    "table" : {
      "tableId" : "TAB_002",
      "tableName" : "Letter Reminder Rule",
      "tableType" : "1002",
      "modifyTime" : "2014-04-14T09:36:50.000+00:00",
      "rowList" : [ {
        "rowId" : "2c908da647ab37290147ae1b703c0003",
        "rowResult" : "XINHAN01",
        "rowResultName" : "General Collection Letter1-5",
        "obType" : "1002",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 20",
        "modifyTime" : "2014-08-07T01:35:39.000+00:00",
        "createTime" : "2014-08-07T01:35:39.000+00:00"
      }, {
        "rowId" : "2c908da647ab37290147ae1c9c690007",
        "rowResult" : "XINHAN02",
        "rowResultName" : "General Collection Letter6-30",
        "obType" : "1002",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 30",
        "modifyTime" : "2014-08-07T01:36:56.000+00:00",
        "createTime" : "2014-08-07T01:36:56.000+00:00"
      }, {
        "rowId" : "8a16954b9c27e65e019c27e71b500000",
        "rowResult" : "XINHAN01",
        "rowResultName" : "General Collection Letter1-5",
        "obType" : "1002",
        "whereSql" : "RISK_LEVEL = 'H' and OVERDUE_DD >= 1 and OVERDUE_DD <= 10",
        "modifyTime" : "2026-02-04T09:06:22.000+00:00",
        "createTime" : "2026-02-04T09:06:22.000+00:00"
      } ]
    },
    "row" : {
      "rowId" : "2c908da647ab37290147ae1b703c0003",
      "rowResult" : "XINHAN01",
      "rowResultName" : "General Collection Letter1-5",
      "obType" : "1002",
      "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD = 30 and OVERDUE_DD = 20",
      "modifyTime" : "2014-08-07T01:35:39.000+00:00",
      "createTime" : "2014-08-07T01:35:39.000+00:00"
    },
    "cols" : {
      "RISK_LEVEL" : {
        "columnId" : "4028aa317bba9508017bbaf2b0d60003",
        "tableId" : "TAB_002",
        "rowId" : "2c908da647ab37290147ae1b703c0003",
        "columnName" : "RISK_LEVEL",
        "columnType" : "String",
        "columnOperator" : "=",
        "columnValue" : "L"
      },
      "OVERDUE_DD2" : {
        "columnId" : "4028aa317bba9508017bbaf2b0d60005",
        "tableId" : "TAB_002",
        "rowId" : "2c908da647ab37290147ae1b703c0003",
        "columnName" : "OVERDUE_DD2",
        "columnType" : "Integer",
        "columnOperator" : "=",
        "columnValue" : "20"
      },
      "OVERDUE_DD1" : {
        "columnId" : "4028aa317bba9508017bbaf2b0d60004",
        "tableId" : "TAB_002",
        "rowId" : "2c908da647ab37290147ae1b703c0003",
        "columnName" : "OVERDUE_DD1",
        "columnType" : "Integer",
        "columnOperator" : "=",
        "columnValue" : "30"
      }
    },
    "conDef" : [ {
      "name" : "RISK_LEVEL",
      "columnName" : "RISK_LEVEL",
      "des" : "风险级别",
      "endes" : "Risk Level",
      "type" : "String",
      "operators" : [ "=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "OVERDUE_DD1",
      "columnName" : "OVERDUE_DD1",
      "des" : "逾期天数",
      "endes" : "Overdue Days",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "4",
      "need" : true
    }, {
      "name" : "OVERDUE_DD2",
      "columnName" : "OVERDUE_DD2",
      "des" : "逾期天数",
      "endes" : "Overdue Days",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "4",
      "need" : true
    }, {
      "name" : "CLIENT_GROUP_CODE",
      "columnName" : "CLIENT_GROUP_CODE",
      "des" : "敏感客户标识",
      "endes" : "Client Group Code",
      "type" : "String",
      "operators" : [ "=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "NATIONALITY",
      "columnName" : "NATIONALITY",
      "des" : "国籍",
      "endes" : "Nationality",
      "type" : "String",
      "operators" : [ "=", "in" ],
      "singleLength" : "50",
      "need" : true
    }, {
      "name" : "CARD_TYPE",
      "columnName" : "CARD_TYPE",
      "des" : "卡类型",
      "endes" : "Card Type",
      "type" : "String",
      "operators" : [ "=", "in" ],
      "singleLength" : "20",
      "need" : true
    }, {
      "name" : "APPLICATION_SCORE1",
      "columnName" : "APPLICATION_SCORE1",
      "des" : "申请评分",
      "endes" : "Application Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "APPLICATION_SCORE2",
      "columnName" : "APPLICATION_SCORE2",
      "des" : "申请评分",
      "endes" : "Application Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "BEHAVIOR_SCORE1",
      "columnName" : "BEHAVIOR_SCORE1",
      "des" : "行为评分",
      "endes" : "Behavior Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "BEHAVIOR_SCORE2",
      "columnName" : "BEHAVIOR_SCORE2",
      "des" : "行为评分",
      "endes" : "Behavior Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "TOTAL_OD_AMT1",
      "columnName" : "TOTAL_OD_AMT1",
      "des" : "逾期金额",
      "endes" : "Balance Amount",
      "type" : "BigDecimal",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "15",
      "need" : true
    }, {
      "name" : "TOTAL_OD_AMT2",
      "columnName" : "TOTAL_OD_AMT2",
      "des" : "逾期金额",
      "endes" : "Balance Amount",
      "type" : "BigDecimal",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "15",
      "need" : true
    } ]
  }
})
})

const getSmsRulePreUpdateRow1 = http.get(`${localUrl}/sms/dataselector/table/TAB_001/row/*/pre-update`, () => {
  return HttpResponse.json({
  "code" : 200,
  "message" : "OK",
  "data" : {
    "token" : "adminAddObDataSelector26173802157",
    "resultList" : [ {
      "contentTemplateId" : "5dayPESO",
      "contentTemplateName" : "PNB 5 Days PESO"
    }, {
      "contentTemplateId" : "S001",
      "contentTemplateName" : "DPD_5-7_SMS"
    }, {
      "contentTemplateId" : "S002",
      "contentTemplateName" : "DPD_1-30_SMS"
    }, {
      "contentTemplateId" : "S003",
      "contentTemplateName" : "DPD_31-60_SMS"
    }, {
      "contentTemplateId" : "S004",
      "contentTemplateName" : "DPD_61-90_SMS"
    }, {
      "contentTemplateId" : "S005",
      "contentTemplateName" : "30DPDEMAIL"
    }, {
      "contentTemplateId" : "S006",
      "contentTemplateName" : "T+45  Eealy Termination Reminder"
    }, {
      "contentTemplateId" : "S007",
      "contentTemplateName" : "T+55  Legal Process Reminder"
    }, {
      "contentTemplateId" : "S008",
      "contentTemplateName" : "T+61  Blick List Reminder"
    }, {
      "contentTemplateId" : "S009",
      "contentTemplateName" : "T+85 Social Publish reminder"
    }, {
      "contentTemplateId" : "S010",
      "contentTemplateName" : "T+95  Legal Measure reminder"
    }, {
      "contentTemplateId" : "S012",
      "contentTemplateName" : "T+175  Illegal and Field Visit Reminder"
    }, {
      "contentTemplateId" : "S101",
      "contentTemplateName" : "Promise Reminder"
    }, {
      "contentTemplateId" : "S102",
      "contentTemplateName" : "Repyament offline"
    }, {
      "contentTemplateId" : "S103",
      "contentTemplateName" : "Repayment Approaches"
    }, {
      "contentTemplateId" : "S104",
      "contentTemplateName" : "M1电话催收话术模板"
    } ],
    "table" : {
      "tableId" : "TAB_001",
      "tableName" : "SMS Reminder Rule",
      "tableType" : "1003",
      "modifyTime" : "2014-04-14T09:36:26.000+00:00",
      "rowList" : [ {
        "rowId" : "2c99487a69fbf9be0169fc171c0f0001",
        "rowResult" : "S101",
        "rowResultName" : "Promise Reminder",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'LL' and OVERDUE_DD >= 1 and OVERDUE_DD <= 5",
        "modifyTime" : "2019-04-08T08:36:06.000+00:00",
        "createTime" : "2019-04-08T08:36:06.000+00:00"
      }, {
        "rowId" : "2c99487a69fbf9be0169fc17e5620006",
        "rowResult" : "S103",
        "rowResultName" : "Repayment Approaches",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD >= 6 and OVERDUE_DD <= 14",
        "modifyTime" : "2019-04-08T08:36:58.000+00:00",
        "createTime" : "2019-04-08T08:36:58.000+00:00"
      }, {
        "rowId" : "2c99487a69fbf9be0169fc1920170013",
        "rowResult" : "S004",
        "rowResultName" : "DPD_61-90_SMS",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD >= 26 and OVERDUE_DD <= 31",
        "modifyTime" : "2019-04-08T08:38:19.000+00:00",
        "createTime" : "2019-04-08T08:38:19.000+00:00"
      }, {
        "rowId" : "4028e4d46f171cab016f1729d6400001",
        "rowResult" : "S001",
        "rowResultName" : "T+1  Overdue Reminder",
        "obType" : "1003",
        "whereSql" : " RISK_LEVEL = 'L' and OVERDUE_DD = 1 and OVERDUE_DD = 5",
        "modifyTime" : "2019-12-18T04:00:15.000+00:00",
        "createTime" : "2019-12-18T04:00:15.000+00:00"
      } ]
    },
    "row" : {
      "rowId" : "2c99487a69fbf9be0169fc171c0f0001",
      "rowResult" : "S101",
      "rowResultName" : "Promise Reminder",
      "obType" : "1003",
      "whereSql" : " RISK_LEVEL = 'LL' and OVERDUE_DD >= 1 and OVERDUE_DD <= 5",
      "modifyTime" : "2019-04-08T08:36:06.000+00:00",
      "createTime" : "2019-04-08T08:36:06.000+00:00"
    },
    "cols" : {
      "RISK_LEVEL" : {
        "columnId" : "4028e63a7ae596c1017ae5f1cfaa0001",
        "tableId" : "TAB_001",
        "rowId" : "2c99487a69fbf9be0169fc171c0f0001",
        "columnName" : "RISK_LEVEL",
        "columnType" : "String",
        "columnOperator" : "=",
        "columnValue" : "LL"
      },
      "OVERDUE_DD2" : {
        "columnId" : "4028e63a7ae596c1017ae5f1cfab0003",
        "tableId" : "TAB_001",
        "rowId" : "2c99487a69fbf9be0169fc171c0f0001",
        "columnName" : "OVERDUE_DD2",
        "columnType" : "Integer",
        "columnOperator" : "<=",
        "columnValue" : "5"
      },
      "OVERDUE_DD1" : {
        "columnId" : "4028e63a7ae596c1017ae5f1cfaa0002",
        "tableId" : "TAB_001",
        "rowId" : "2c99487a69fbf9be0169fc171c0f0001",
        "columnName" : "OVERDUE_DD1",
        "columnType" : "Integer",
        "columnOperator" : ">=",
        "columnValue" : "1"
      }
    },
    "conDef" : [ {
      "name" : "RISK_LEVEL",
      "columnName" : "RISK_LEVEL",
      "des" : "风险级别",
      "endes" : "Risk Level",
      "type" : "String",
      "operators" : [ "=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "OVERDUE_DD1",
      "columnName" : "OVERDUE_DD1",
      "des" : "逾期天数",
      "endes" : "Overdue Days",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "4",
      "need" : true
    }, {
      "name" : "OVERDUE_DD2",
      "columnName" : "OVERDUE_DD2",
      "des" : "逾期天数",
      "endes" : "Overdue Days",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "4",
      "need" : true
    }, {
      "name" : "CLIENT_GROUP_CODE",
      "columnName" : "CLIENT_GROUP_CODE",
      "des" : "敏感客户标识",
      "endes" : "Client Group Code",
      "type" : "String",
      "operators" : [ "=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "NATIONALITY",
      "columnName" : "NATIONALITY",
      "des" : "国籍",
      "endes" : "Nationality",
      "type" : "String",
      "operators" : [ "=", "in" ],
      "singleLength" : "50",
      "need" : true
    }, {
      "name" : "CARD_TYPE",
      "columnName" : "CARD_TYPE",
      "des" : "卡类型",
      "endes" : "Card Type",
      "type" : "String",
      "operators" : [ "=", "in" ],
      "singleLength" : "20",
      "need" : true
    }, {
      "name" : "APPLICATION_SCORE1",
      "columnName" : "APPLICATION_SCORE1",
      "des" : "申请评分",
      "endes" : "Application Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "APPLICATION_SCORE2",
      "columnName" : "APPLICATION_SCORE2",
      "des" : "申请评分",
      "endes" : "Application Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "BEHAVIOR_SCORE1",
      "columnName" : "BEHAVIOR_SCORE1",
      "des" : "行为评分",
      "endes" : "Behavior Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "BEHAVIOR_SCORE2",
      "columnName" : "BEHAVIOR_SCORE2",
      "des" : "行为评分",
      "endes" : "Behavior Score",
      "type" : "Integer",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "10",
      "need" : true
    }, {
      "name" : "TOTAL_OD_AMT1",
      "columnName" : "TOTAL_OD_AMT1",
      "des" : "逾期金额",
      "endes" : "Balance Amount",
      "type" : "BigDecimal",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "15",
      "need" : true
    }, {
      "name" : "TOTAL_OD_AMT2",
      "columnName" : "TOTAL_OD_AMT2",
      "des" : "逾期金额",
      "endes" : "Balance Amount",
      "type" : "BigDecimal",
      "operators" : [ "=", ">=", "<=" ],
      "singleLength" : "15",
      "need" : true
    } ]
  }
})
})
const addSmsRuleRow = http.post(`${localUrl}/sms/dataselector/row`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {}
  });
});

const updateSmsRuleRow = http.put(`${localUrl}/sms/dataselector/row/*`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {}
  });
});

export const getSmsRuleListRequest = [getSmsRuleList, getSmsRulePreAddRow, getSmsRulePreUpdateRow,getSmsRulePreUpdateRow1, addSmsRuleRow, updateSmsRuleRow];
