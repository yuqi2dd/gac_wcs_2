import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRuleQueryList = http.get(`${localUrl}/rule-engine/view-rules`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data":{
      "rules": [
         {
             "seq": "calcCustRule",
             "ruleSetName": "calcCustRule",
             "description": "Customer Segement Rule",
             "descriptionEn": "calcCustRule",
             "curRuleSetSeq": "2c9996097a57ad13017a5b0cdea000ba",
             "preRuleSetSeq": null,
             "scriptContent": "package custRule;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcCustRule\n// null\n\n//generated from 1\nrule \"TK_2c9996097a514a30017a515f54190002_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0 && overdueDD < 3)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00071\");\nend\n\n//generated from 2\nrule \"TK_2c9996097a514a30017a515f54190002_TR_2\"\n\tsalience 2\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0 && overdueDD <= 3)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00077\");\nend\n\n//generated from 3\nrule \"TK_2c9996097a514a30017a515f54190002_TR_3\"\n\tsalience 3\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 3 && ptpStatus == \"Y\" && overdueDD <= 30)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00072\");\nend\n\n//generated from 4\nrule \"TK_2c9996097a514a30017a515f54190002_TR_4\"\n\tsalience 4\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 3 && overdueDD < 60)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00071\");\nend\n\n//generated from 5\nrule \"TK_2c9996097a514a30017a515f54190002_TR_5\"\n\tsalience 5\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 60 && overdueDD < 90)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00074\");\nend\n\n//generated from 6\nrule \"TK_2c9996097a514a30017a515f54190002_TR_6\"\n\tsalience 6\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 3 && overdueDD < 30)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00073\");\nend\n\n//generated from 7\nrule \"TK_2c9996097a514a30017a515f54190002_TR_7\"\n\tsalience 7\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 30 && overdueDD <= 60)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00075\");\nend\n\n//generated from 8\nrule \"TK_2c9996097a514a30017a515f54190002_TR_8\"\n\tsalience 8\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 60)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00074\");\nend\n\n",
             "descriptionI18N": "Customer Segement Rule"
         },
         {
             "seq": "calcDuePhaseRule",
             "ruleSetName": "calcDuePhaseRule",
             "description": "Due Phase Rule",
             "descriptionEn": "calcDuePhaseRule",
             "curRuleSetSeq": "4028abb56f2e42b6016f2e93aabb0007",
             "preRuleSetSeq": null,
             "scriptContent": "package duePhaseRule;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcDuePhaseRule\n// null\n\n//generated from 1\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 1 && overdueDD <= 30)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M1\");\nend\n\n//generated from 2\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_2\"\n\tsalience 2\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD <= 60 && overdueDD >= 31)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M2\");\nend\n\n//generated from 3\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_3\"\n\tsalience 3\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD <= 90 && overdueDD >= 61)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M3\");\nend\n\n//generated from 4\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_4\"\n\tsalience 4\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 91 && overdueDD <= 120)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M4\");\nend\n\n//generated from 5\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_5\"\n\tsalience 5\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD <= 150 && overdueDD >= 121)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M5\");\nend\n\n//generated from 6\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_6\"\n\tsalience 6\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD <= 180 && overdueDD >= 151)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M6\");\nend\n\n//generated from 7\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_7\"\n\tsalience 7\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD <= 210 && overdueDD >= 181)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M7\");\nend\n\n//generated from 8\nrule \"TK_2c999cbf6ee876a4016ee89207450020_TR_8\"\n\tsalience 8\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 211)\n\tthen\n\t\tcaseSumNew.setDuePhase(\"M8\");\nend\n\n",
             "descriptionI18N": "Due Phase Rule"
         },
         {
             "seq": "calcGraceRule",
             "ruleSetName": "calcGraceRule",
             "description": "Due Grace Rule",
             "descriptionEn": "calcGraceRule",
             "curRuleSetSeq": "2c9996097a5f9b1d017a61551cfc0066",
             "preRuleSetSeq": null,
             "scriptContent": "package graceRule;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcGraceRule\n// null\n\n//generated from 1\nrule \"TK_4028e78e79f5a12f0179f5a83efe0002_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 60 && totalOdAmt > 10000)\n\tthen\n\t\tcaseSumNew.setTaskType(\"PRE_OUTSOC\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"10\");\nend\n\n",
             "descriptionI18N": "Due Grace Rule"
         },
         {
             "seq": "calcLitDistCaseRule",
             "ruleSetName": "calcLitDistCaseRule",
             "description": "Litigation Distatch Rule",
             "descriptionEn": "calcLitDistCaseRule",
             "curRuleSetSeq": "2c9996097b2f6d40017b34a4124e009c",
             "preRuleSetSeq": null,
             "scriptContent": "package litDistCase;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcLitDistCaseRule\n// null\n\n//generated from 1\nrule \"TK_2c9996097b2f6d40017b349ffb5b0095_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD <= 180)\n\tthen\n\t\tcaseSumNew.setTaskType(\"ECAECAECAE\");\nend\n\n",
             "descriptionI18N": "Litigation Distatch Rule"
         },
         {
             "seq": "calcOutDistCaseRule",
             "ruleSetName": "calcOutDistCaseRule",
             "description": "OutsoureDispatch Rule",
             "descriptionEn": "calcOutDistCaseRule",
             "curRuleSetSeq": "2c9996097b2f6d40017b3494bc280078",
             "preRuleSetSeq": null,
             "scriptContent": "package outDistCase;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcOutDistCaseRule\n// null\n\n//generated from 1\nrule \"TK_2c999d1d7a61afc9017a61be498e0016_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 30)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG-DISPT\");\nend\n\n//generated from 2\nrule \"TK_2c999d1d7a61afc9017a61be498e0016_TR_2\"\n\tsalience 2\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"A\" && overdueDD >= 90)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG-DISPT\");\nend\n\n//generated from 3\nrule \"TK_2c999d1d7a61afc9017a61be498e0016_TR_3\"\n\tsalience 3\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct != \"B\" && overdueDD >= 90)\n\tthen\n\t\tcaseSumNew.setTaskType(\"CBSG-DISPT\");\nend\n\n//generated from 4\nrule \"TK_2c999d1d7a61afc9017a61be498e0016_TR_4\"\n\tsalience 4\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD < 30)\n\tthen\n\t\tcaseSumNew.setTaskType(\"ECAECAECAE\");\nend\n\n",
             "descriptionI18N": "OutsoureDispatch Rule"
         },
         {
             "seq": "calcOutTypeRule",
             "ruleSetName": "calcOutTypeRule",
             "description": "Outsource Type Rule",
             "descriptionEn": "calcOutTypeRule",
             "curRuleSetSeq": "2c999d1d7a61ef05017a6207a1800001",
             "preRuleSetSeq": null,
             "scriptContent": "package outType;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcOutTypeRule\n// null\n\n//generated from 1\nrule \"TK_4028e55c7a1d8afc017a1d940994003e_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0)\n\tthen\n\t\tcaseSumNew.setTaskType(\"A\");\nend\n\n",
             "descriptionI18N": "Outsource Type Rule"
         },
         {
             "seq": "calcOverdueRule",
             "ruleSetName": "calcOverdueRule",
             "description": "Overdue Rule",
             "descriptionEn": "calcOverdueRule",
             "curRuleSetSeq": "4028e55c7a1d8afc017a1d93f5d80029",
             "preRuleSetSeq": null,
             "scriptContent": "package overdueRule;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcOverdueRule\n// null\n\n//generated from 1\nrule \"TK_4028e78e79f4b0170179f4c6311f001a_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 1 && riskLevel == \"LL\" && overdueDD < 10)\n\tthen\n\t\tcaseSumNew.setIsOffenOverdue(\"N\");\nend\n\n//generated from 2\nrule \"TK_4028e78e79f4b0170179f4c6311f001a_TR_2\"\n\tsalience 2\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(riskLevel == \"HH\" && overdueDD >= 10)\n\tthen\n\t\tcaseSumNew.setIsOffenOverdue(\"Y\");\nend\n\n//generated from 3\nrule \"TK_4028e78e79f4b0170179f4c6311f001a_TR_3\"\n\tsalience 3\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD < 10)\n\tthen\n\t\tcaseSumNew.setIsOffenOverdue(\"N\");\nend\n\n",
             "descriptionI18N": "Overdue Rule"
         },
         {
             "seq": "calcPhoneTaskRule",
             "ruleSetName": "calcPhoneTaskRule",
             "description": "Phone Collection Task Rule",
             "descriptionEn": "calcPhoneTaskRule",
             "curRuleSetSeq": "2c9996097b2f6d40017b2f793a6e0001",
             "preRuleSetSeq": null,
             "scriptContent": "package phoneTask;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcPhoneTaskRule\n// null\n\n//generated from 1\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0 && loanProduct == \"B\" && overdueDD <= 30)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG_01-30\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\nend\n\n//generated from 2\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_2\"\n\tsalience 2\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"A\" && overdueDD >= 0 && overdueDD <= 30)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG_01-30\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\nend\n\n//generated from 3\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_3\"\n\tsalience 3\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0 && loanProduct != \"B\" && overdueDD <= 29)\n\tthen\n\t\tcaseSumNew.setTaskType(\"CBSG_01-29\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\nend\n\n//generated from 4\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_4\"\n\tsalience 4\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"B\" && overdueDD <= 60 && overdueDD >= 30)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG_31-60\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\nend\n\n//generated from 5\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_5\"\n\tsalience 5\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"A\" && overdueDD <= 60 && overdueDD >= 30)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG_31-60\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\nend\n\n//generated from 6\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_6\"\n\tsalience 6\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct != \"B\" && overdueDD <= 59 && overdueDD >= 30)\n\tthen\n\t\tcaseSumNew.setTaskType(\"CBSG_30-59\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\nend\n\n//generated from 7\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_7\"\n\tsalience 7\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"B\" && overdueDD <= 89 && overdueDD >= 61)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG_61-90\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"2\");\nend\n\n//generated from 8\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_8\"\n\tsalience 8\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"A\" && overdueDD <= 89 && overdueDD >= 61)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG_61-90\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"2\");\nend\n\n//generated from 9\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_9\"\n\tsalience 9\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct != \"B\" && overdueDD <= 89 && overdueDD >= 60)\n\tthen\n\t\tcaseSumNew.setTaskType(\"CBSG_60-89\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"2\");\nend\n\n//generated from 10\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_10\"\n\tsalience 10\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"B\" && overdueDD >= 90 && overdueDD <= 119)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG91-120\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"4\");\nend\n\n//generated from 11\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_11\"\n\tsalience 11\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"A\" && overdueDD >= 90 && overdueDD <= 119)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAMG91-120\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"4\");\nend\n\n//generated from 12\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_12\"\n\tsalience 12\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct != \"B\" && overdueDD >= 90 && overdueDD <= 119)\n\tthen\n\t\tcaseSumNew.setTaskType(\"CBSG90-119\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"4\");\nend\n\n//generated from 13\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_13\"\n\tsalience 13\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"B\" && overdueDD <= 149 && overdueDD >= 120)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAM121-150\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"5\");\nend\n\n//generated from 14\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_14\"\n\tsalience 14\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct == \"A\" && overdueDD <= 149 && overdueDD >= 120)\n\tthen\n\t\tcaseSumNew.setTaskType(\"RAM121-150\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"5\");\nend\n\n//generated from 15\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_15\"\n\tsalience 15\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(loanProduct != \"B\" && overdueDD <= 149 && overdueDD >= 120)\n\tthen\n\t\tcaseSumNew.setTaskType(\"CBS120-149\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"5\");\nend\n\n//generated from 16\nrule \"TK_2c9996097a5f9b1d017a6155373f0072_TR_16\"\n\tsalience 16\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(paymentDD != \"30\" && overdueDD >= 150)\n\tthen\n\t\tcaseSumNew.setTaskType(\"CBSG_210__\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"5\");\nend\n\n",
             "descriptionI18N": "Phone Collection Task Rule"
         },
         {
             "seq": "calcRiskRule",
             "ruleSetName": "calcRiskRule",
             "description": "Risk Segement Rule",
             "descriptionEn": "calcRiskRule",
             "curRuleSetSeq": "4028e55c7a1d8afc017a1d8f15350001",
             "preRuleSetSeq": null,
             "scriptContent": "package riskRule;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcRiskRule\n// null\n\n//generated from 1\nrule \"TK_2c9996097a0eb2a2017a0ec2211f0008_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(ptpStatus == \"Y\" && breakPtpDays == 1 && overdueDD < 5)\n\tthen\n\t\tcaseSumNew.setRiskLevelCheck(\"LL\");\nend\n\n//generated from 2\nrule \"TK_2c9996097a0eb2a2017a0ec2211f0008_TR_2\"\n\tsalience 2\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(breakPtpDays >= 30)\n\tthen\n\t\tcaseSumNew.setRiskLevelCheck(\"HH\");\nend\n\n//generated from 3\nrule \"TK_2c9996097a0eb2a2017a0ec2211f0008_TR_3\"\n\tsalience 3\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(ptpStatus == \"Y\" && breakPtpDays >= 5 && overdueDD <= 10)\n\tthen\n\t\tcaseSumNew.setRiskLevelCheck(\"M\");\nend\n\n//generated from 4\nrule \"TK_2c9996097a0eb2a2017a0ec2211f0008_TR_4\"\n\tsalience 4\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(ptpStatus == \"Y\" && breakPtpDays >= 10 && overdueDD <= 30)\n\tthen\n\t\tcaseSumNew.setRiskLevelCheck(\"L\");\nend\n\n//generated from 5\nrule \"TK_2c9996097a0eb2a2017a0ec2211f0008_TR_5\"\n\tsalience 5\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 5 && breakPtpDays <= 10)\n\tthen\n\t\tcaseSumNew.setRiskLevelCheck(\"H\");\nend\n\n//generated from 6\nrule \"TK_2c9996097a0eb2a2017a0ec2211f0008_TR_6\"\n\tsalience 6\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 0)\n\tthen\n\t\tcaseSumNew.setRiskLevelCheck(\"M\");\nend\n\n//generated from 7\nrule \"TK_2c9996097a0eb2a2017a0ec2211f0008_TR_7\"\n\tsalience 7\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD == 0)\n\tthen\n\t\tcaseSumNew.setRiskLevelCheck(\"LL\");\nend\n\n",
             "descriptionI18N": "Risk Segement Rule"
         },
         {
             "seq": "calcWriteOfTaskRule",
             "ruleSetName": "calcWriteOfTaskRule",
             "description": "Write-Off Rule",
             "descriptionEn": "calcWriteOfTaskRule",
             "curRuleSetSeq": "2c9996097a5f9b1d017a613aef5b005f",
             "preRuleSetSeq": null,
             "scriptContent": "package writeOfTask;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcWriteOfTaskRule\n// null\n\n//generated from 1\nrule \"TK_4028e4c36f1be581016f1bff7cd50002_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 180)\n\tthen\n\t\tcaseSumNew.setTaskType(\"PRE_WRTOFF\");\nend\n\n",
             "descriptionI18N": "Write-Off Rule"
         },
         {
             "seq": "testPartThree",
             "ruleSetName": "testPartThree",
             "description": "测试用 - 全部的条件和全部的结果3",
             "descriptionEn": null,
             "curRuleSetSeq": "4028e5087c7c4e85017c7c8475340022",
             "preRuleSetSeq": null,
             "scriptContent": "package testPartThree;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// testPartThree\n// null\n\n//generated from 1\nrule \"TK_Table_0_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(firstInputFlag == \"N\" && fraudCode == \"N\" && ptpStatus == \"Y\" && hisMaxOverdueNums == 3 && paymentDD != \"2\" && cityCde == \"00355\")\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00071\");\n\t\tcaseSumNew.setDuePhase(\"M1\");\n\t\tcaseSumNew.setTaskType(\"AAAAAAAAAA\");\n\t\tcaseSumNew.setTaskType(\"A\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\n\t\tcaseSumNew.setRiskLevelCheck(\"HH\");\nend\n\n",
             "descriptionI18N": "测试用 - 全部的条件和全部的结果3"
         },
         {
             "seq": "testPartTwo",
             "ruleSetName": "testPartTwo",
             "description": "测试用 - 全部的条件和全部的结果2【区域代码】",
             "descriptionEn": null,
             "curRuleSetSeq": "4028e5087c7c4e85017c7c7b1e190003",
             "preRuleSetSeq": null,
             "scriptContent": "package testPartTwo;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// testPartTwo\n// null\n\n//generated from 1\nrule \"TK_Table_0_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(breakPtpDays == 3 && sex == \"F\" && collectSeq == 3 && lostContactFlagNums == 2 && overdueDD == 10 && regionCde == \"PHBT\" && stateCde == \"00001\" && occupationCde == \"00001\")\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00071\");\n\t\tcaseSumNew.setDuePhase(\"M1\");\n\t\tcaseSumNew.setTaskType(\"AAAAAAAAAA\");\n\t\tcaseSumNew.setTaskType(\"A\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\n\t\tcaseSumNew.setRiskLevelCheck(\"HH\");\nend\n\n",
             "descriptionI18N": "测试用 - 全部的条件和全部的结果2【区域代码】"
         },
         {
             "seq": "testWriteOfTask3",
             "ruleSetName": "testWriteOfTask3",
             "description": "测试用 - 全部的条件和全部的结果1【逾期总金额】",
             "descriptionEn": null,
             "curRuleSetSeq": "4028e5087c7c4e85017c7c8d7d23003d",
             "preRuleSetSeq": null,
             "scriptContent": "package testWriteOfTask3;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// testWriteOfTask3\n// null\n\n//generated from 1\nrule \"TK_4028e5087c78acf5017c78f769760002_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(unwillingPayFlagNums == 1 && clientGroupCode == \"N\" && loanProduct == \"A\" && riskLevel == \"HH\" && usedPrecent == 10)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00071\");\n\t\tcaseSumNew.setDuePhase(\"M1\");\n\t\tcaseSumNew.setTaskType(\"AAAAAAAAAA\");\n\t\tcaseSumNew.setTaskType(\"A\");\n\t\tcaseSumNew.setCaseDeadEndDate(\"1\");\n\t\tcaseSumNew.setRiskLevelCheck(\"HH\");\nend\n\n",
             "descriptionI18N": "测试用 - 全部的条件和全部的结果1【逾期总金额】"
         }
     ]
    }
    });
});


export const getRuleQueryListRequest = [
  getRuleQueryList
];
