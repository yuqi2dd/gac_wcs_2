import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRuleApproveDetailList = http.post(`${localUrl}/ruleset/approve/detail`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "note": "calcCustRule",
        "curRuleSetSeq": "2c9996097a57ad13017a5b0cdea000ba",
        "modifyInfo": "zhangaa / 21-06-30 11:53:28",
        "description": "Customer Segement Rule",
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
        ],
        "ruleKey": "2c9996097a57ad13017a5b0cdea000ba",
        "tables": [
            {
                "seq": "1",
                "key": "2c9996097a57ad13017a5b0cdea100bb",
                "name": "1",
                "conditionDefMap": {
                    "2c9996097a57ad13017a5b0cdea100c0": {
                        "seq": "3",
                        "key": "2c9996097a57ad13017a5b0cdea100c0",
                        "attribute": null
                    },
                    "2c9996097a57ad13017a5b0cdea100bd": {
                        "seq": "4",
                        "key": "2c9996097a57ad13017a5b0cdea100bd",
                        "attribute": null
                    },
                    "2c9996097a57ad13017a5b0cdea100be": {
                        "seq": "1",
                        "key": "2c9996097a57ad13017a5b0cdea100be",
                        "attribute": null
                    },
                    "2c9996097a57ad13017a5b0cdea100bc": {
                        "seq": "2",
                        "key": "2c9996097a57ad13017a5b0cdea100bc",
                        "attribute": null
                    },
                    "2c9996097a57ad13017a5b0cdea100bf": {
                        "seq": "5",
                        "key": "2c9996097a57ad13017a5b0cdea100bf",
                        "attribute": null
                    }
                },
                "status": "rule.unmodified",
                "rowMap": {
                    "2c9996097a57ad13017a5b0cdea100c1": {
                        "seq": "6",
                        "key": "2c9996097a57ad13017a5b0cdea100c1",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "30",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00073",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    },
                    "2c9996097a57ad13017a5b0cdea200f2": {
                        "seq": "3",
                        "key": "2c9996097a57ad13017a5b0cdea200f2",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "30",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "Y",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00072",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    },
                    "2c9996097a57ad13017a5b0cdea200eb": {
                        "seq": "5",
                        "key": "2c9996097a57ad13017a5b0cdea200eb",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "90",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "60",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00074",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    },
                    "2c9996097a57ad13017a5b0cdea100d6": {
                        "seq": "8",
                        "key": "2c9996097a57ad13017a5b0cdea100d6",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "60",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00074",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    },
                    "2c9996097a57ad13017a5b0cdea200e4": {
                        "seq": "1",
                        "key": "2c9996097a57ad13017a5b0cdea200e4",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "0",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00071",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    },
                    "2c9996097a57ad13017a5b0cdea100cf": {
                        "seq": "7",
                        "key": "2c9996097a57ad13017a5b0cdea100cf",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "60",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": null,
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "30",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": null,
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00075",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    },
                    "2c9996097a57ad13017a5b0cdea200dd": {
                        "seq": "4",
                        "key": "2c9996097a57ad13017a5b0cdea200dd",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "60",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00071",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    },
                    "2c9996097a57ad13017a5b0cdea100c8": {
                        "seq": "2",
                        "key": "2c9996097a57ad13017a5b0cdea100c8",
                        "conditionCellMap": {
                            "2c9996097a57ad13017a5b0cdea100c0": {
                                "conditionDef": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "seq": "3"
                            },
                            "2c9996097a57ad13017a5b0cdea100bd": {
                                "conditionDef": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "seq": "4"
                            },
                            "2c9996097a57ad13017a5b0cdea100be": {
                                "conditionDef": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "seq": "1"
                            },
                            "2c9996097a57ad13017a5b0cdea100bc": {
                                "conditionDef": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "0",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "seq": "2"
                            },
                            "2c9996097a57ad13017a5b0cdea100bf": {
                                "conditionDef": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                },
                                "operator": null,
                                "value": "",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "seq": "5"
                            }
                        },
                        "resultCellMap": {
                            "1": {
                                "resultDef": {
                                    "seq": null,
                                    "key": "1",
                                    "cls": null,
                                    "description": null,
                                    "note": null,
                                    "unit": null,
                                    "enumKey": null,
                                    "script": null
                                },
                                "value": "00077",
                                "key": "1",
                                "seq": null
                            }
                        },
                        "statusCode": null,
                        "table": {
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "seq": "1",
                            "name": "1"
                        }
                    }
                },
                "rule": {
                    "status": "rule.unmodified",
                    "entityMap": {
                        "caseSumNew": {
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper",
                            "attrList": [
                                {
                                    "description": "系统规则风险等级",
                                    "note": "ruleWrapper.riskLevel",
                                    "attr": "caseSumNew.riskLevel",
                                    "unit": "null",
                                    "enumKey": "riskLevel",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "逾期本金",
                                    "note": "ruleWrapper.capitalOverdueAmt",
                                    "attr": "caseSumNew.capitalOverdueAmt",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.capitalOverdueAmt 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "是否习惯性逾期",
                                    "note": "ruleWrapper.isOffenOverdue",
                                    "attr": "caseSumNew.isOffenOverdue",
                                    "unit": "null",
                                    "enumKey": "YesOrNo",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "是否白名单",
                                    "note": "ruleWrapper.whiteList",
                                    "attr": "caseSumNew.whiteList",
                                    "unit": "null",
                                    "enumKey": "YesOrNo",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "逾期原因",
                                    "note": "ruleWrapper.overdueReason",
                                    "attr": "caseSumNew.reasonCode",
                                    "unit": "null",
                                    "enumKey": "OverdueReason",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "身份证区域-省份",
                                    "note": "ruleWrapper.IDNoAreaProvince",
                                    "attr": "caseSumNew.IDNoAreaProvince",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "是否首次还款违约",
                                    "note": "ruleWrapper.firstBrokenFlag",
                                    "attr": "caseSumNew.firstInputFlag",
                                    "unit": "null",
                                    "enumKey": "YesOrNo",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "是否疑似欺诈",
                                    "note": "ruleWrapper.fraudFlag",
                                    "attr": "caseSumNew.fraudCode",
                                    "unit": "null",
                                    "enumKey": "YesOrNo",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "难联类催记的连续次数",
                                    "note": "ruleWrapper.hardContactFlagNums",
                                    "attr": "caseSumNew.hardContactFlagNums",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.hardContactFlagNums 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "逾期利息",
                                    "note": "ruleWrapper.intersetOverdueAmt",
                                    "attr": "caseSumNew.intersetOverdueAmt",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.intersetOverdueAmt 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "逾期总金额",
                                    "note": "ruleWrapper.totalOdAmt",
                                    "attr": "caseSumNew.totalOdAmt",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.totalOdAmt 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.overdueDD 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "打破承诺天数",
                                    "note": "ruleWrapper.ptpBrokeDays",
                                    "attr": "caseSumNew.breakPtpDays",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.ptpBrokeDays 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "性别",
                                    "note": "ruleWrapper.sex",
                                    "attr": "caseSumNew.sex",
                                    "unit": "null",
                                    "enumKey": "sexStatus",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "身份证区域-城市",
                                    "note": "ruleWrapper.IDNoAreaCity",
                                    "attr": "caseSumNew.IDNoAreaCity",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "失联类催记的连续次数",
                                    "note": "ruleWrapper.lostContactFlagNums",
                                    "attr": "caseSumNew.lostContactFlagNums",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.lostContactFlagNums 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "最近180天逾期入催次数",
                                    "note": "ruleWrapper.inCollectionTimes",
                                    "attr": "caseSumNew.collectSeq",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                            "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.LessThan",
                                            "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.wcs.reui.operator.MoreThan",
                                            "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "NumberEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "NumberNotEqual"
                                            },
                                            {
                                                "note": "&lt;",
                                                "noParams": false,
                                                "operatorKey": "LessThan"
                                            },
                                            {
                                                "note": "&lt;=",
                                                "noParams": false,
                                                "operatorKey": "LessThanOrEqual"
                                            },
                                            {
                                                "note": "&gt;",
                                                "noParams": false,
                                                "operatorKey": "MoreThan"
                                            },
                                            {
                                                "note": "&gt;=",
                                                "noParams": false,
                                                "operatorKey": "MoreThanOrEqual"
                                            }
                                        ]
                                    },
                                    "dataType": "ruleWrapper.inCollectionTimes 类型：Number ",
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                },
                                {
                                    "description": "身份证区域-大区",
                                    "note": "ruleWrapper.IDNoArea",
                                    "attr": "caseSumNew.IDNoArea",
                                    "unit": "null",
                                    "enumKey": "IdCardCodeMap",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.wcs.reui.operator.Others",
                                            "com.worldline.collection.wcs.reui.operator.StringEqual",
                                            "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                            "com.worldline.collection.wcs.reui.operator.Contain",
                                            "com.worldline.collection.wcs.reui.operator.NotContain",
                                            "com.worldline.collection.wcs.reui.operator.StartWith",
                                            "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                            "com.worldline.collection.wcs.reui.operator.EndWith",
                                            "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                            "com.worldline.collection.wcs.reui.operator.StringIn",
                                            "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                            "com.worldline.collection.wcs.reui.operator.StringMatch"
                                        ],
                                        "operatorList": [
                                            {
                                                "note": "None",
                                                "noParams": true,
                                                "operatorKey": "Others"
                                            },
                                            {
                                                "note": "=",
                                                "noParams": false,
                                                "operatorKey": "StringEqual"
                                            },
                                            {
                                                "note": "!=",
                                                "noParams": false,
                                                "operatorKey": "StringNotEqual"
                                            },
                                            {
                                                "note": "Contain",
                                                "noParams": false,
                                                "operatorKey": "Contain"
                                            },
                                            {
                                                "note": "Not contain",
                                                "noParams": false,
                                                "operatorKey": "NotContain"
                                            },
                                            {
                                                "note": "Start with",
                                                "noParams": false,
                                                "operatorKey": "StartWith"
                                            },
                                            {
                                                "note": "Not start with",
                                                "noParams": false,
                                                "operatorKey": "NotStartWith"
                                            },
                                            {
                                                "note": "End with",
                                                "noParams": false,
                                                "operatorKey": "EndWith"
                                            },
                                            {
                                                "note": "Not end with",
                                                "noParams": false,
                                                "operatorKey": "NotEndWith"
                                            },
                                            {
                                                "note": "IN",
                                                "noParams": false,
                                                "operatorKey": "StringIn"
                                            },
                                            {
                                                "note": "NOT IN",
                                                "noParams": false,
                                                "operatorKey": "StringNotIn"
                                            },
                                            {
                                                "note": "Matchs",
                                                "noParams": false,
                                                "operatorKey": "StringMatch"
                                            }
                                        ]
                                    },
                                    "dataType": null,
                                    "entity": {
                                        "alias": "caseSumNew",
                                        "note": "collectionCaseInfo",
                                        "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                    }
                                }
                            ],
                            "alias": "caseSumNew"
                        }
                    },
                    "attributeMap": {
                        "caseSumNew.riskLevel": {
                            "description": "系统规则风险等级",
                            "note": "ruleWrapper.riskLevel",
                            "attr": "caseSumNew.riskLevel",
                            "unit": "null",
                            "enumKey": "riskLevel",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.capitalOverdueAmt": {
                            "description": "逾期本金",
                            "note": "ruleWrapper.capitalOverdueAmt",
                            "attr": "caseSumNew.capitalOverdueAmt",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.capitalOverdueAmt 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.ptpStatus": {
                            "description": "是否承诺还款状态",
                            "note": "ruleWrapper.ptpStatus",
                            "attr": "caseSumNew.ptpStatus",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.isOffenOverdue": {
                            "description": "是否习惯性逾期",
                            "note": "ruleWrapper.isOffenOverdue",
                            "attr": "caseSumNew.isOffenOverdue",
                            "unit": "null",
                            "enumKey": "YesOrNo",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.whiteList": {
                            "description": "是否白名单",
                            "note": "ruleWrapper.whiteList",
                            "attr": "caseSumNew.whiteList",
                            "unit": "null",
                            "enumKey": "YesOrNo",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.loanProduct": {
                            "description": "贷款产品",
                            "note": "CaseSumNew.loanProduct",
                            "attr": "caseSumNew.loanProduct",
                            "unit": "null",
                            "enumKey": "productType",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.reasonCode": {
                            "description": "逾期原因",
                            "note": "ruleWrapper.overdueReason",
                            "attr": "caseSumNew.reasonCode",
                            "unit": "null",
                            "enumKey": "OverdueReason",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.IDNoAreaProvince": {
                            "description": "身份证区域-省份",
                            "note": "ruleWrapper.IDNoAreaProvince",
                            "attr": "caseSumNew.IDNoAreaProvince",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.firstInputFlag": {
                            "description": "是否首次还款违约",
                            "note": "ruleWrapper.firstBrokenFlag",
                            "attr": "caseSumNew.firstInputFlag",
                            "unit": "null",
                            "enumKey": "YesOrNo",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.fraudCode": {
                            "description": "是否疑似欺诈",
                            "note": "ruleWrapper.fraudFlag",
                            "attr": "caseSumNew.fraudCode",
                            "unit": "null",
                            "enumKey": "YesOrNo",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.hardContactFlagNums": {
                            "description": "难联类催记的连续次数",
                            "note": "ruleWrapper.hardContactFlagNums",
                            "attr": "caseSumNew.hardContactFlagNums",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.hardContactFlagNums 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.intersetOverdueAmt": {
                            "description": "逾期利息",
                            "note": "ruleWrapper.intersetOverdueAmt",
                            "attr": "caseSumNew.intersetOverdueAmt",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.intersetOverdueAmt 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.totalOdAmt": {
                            "description": "逾期总金额",
                            "note": "ruleWrapper.totalOdAmt",
                            "attr": "caseSumNew.totalOdAmt",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.totalOdAmt 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.paymentDD": {
                            "description": "还款日",
                            "note": "CaseSumNew.paymentDD",
                            "attr": "caseSumNew.paymentDD",
                            "unit": "null",
                            "enumKey": null,
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.overdueDD": {
                            "description": "逾期天数",
                            "note": "ruleWrapper.overdueDD",
                            "attr": "caseSumNew.overdueDD",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.overdueDD 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.breakPtpDays": {
                            "description": "打破承诺天数",
                            "note": "ruleWrapper.ptpBrokeDays",
                            "attr": "caseSumNew.breakPtpDays",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.ptpBrokeDays 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.sex": {
                            "description": "性别",
                            "note": "ruleWrapper.sex",
                            "attr": "caseSumNew.sex",
                            "unit": "null",
                            "enumKey": "sexStatus",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.IDNoAreaCity": {
                            "description": "身份证区域-城市",
                            "note": "ruleWrapper.IDNoAreaCity",
                            "attr": "caseSumNew.IDNoAreaCity",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.lostContactFlagNums": {
                            "description": "失联类催记的连续次数",
                            "note": "ruleWrapper.lostContactFlagNums",
                            "attr": "caseSumNew.lostContactFlagNums",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.lostContactFlagNums 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.collectSeq": {
                            "description": "最近180天逾期入催次数",
                            "note": "ruleWrapper.inCollectionTimes",
                            "attr": "caseSumNew.collectSeq",
                            "unit": "null",
                            "enumKey": "",
                            "paramType": {
                                "note": "Number",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                    "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.LessThan",
                                    "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                    "com.worldline.collection.wcs.reui.operator.MoreThan",
                                    "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "NumberEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "NumberNotEqual"
                                    },
                                    {
                                        "note": "&lt;",
                                        "noParams": false,
                                        "operatorKey": "LessThan"
                                    },
                                    {
                                        "note": "&lt;=",
                                        "noParams": false,
                                        "operatorKey": "LessThanOrEqual"
                                    },
                                    {
                                        "note": "&gt;",
                                        "noParams": false,
                                        "operatorKey": "MoreThan"
                                    },
                                    {
                                        "note": "&gt;=",
                                        "noParams": false,
                                        "operatorKey": "MoreThanOrEqual"
                                    }
                                ]
                            },
                            "dataType": "ruleWrapper.inCollectionTimes 类型：Number ",
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        },
                        "caseSumNew.IDNoArea": {
                            "description": "身份证区域-大区",
                            "note": "ruleWrapper.IDNoArea",
                            "attr": "caseSumNew.IDNoArea",
                            "unit": "null",
                            "enumKey": "IdCardCodeMap",
                            "paramType": {
                                "note": "String",
                                "operators": [
                                    "com.worldline.collection.wcs.reui.operator.Others",
                                    "com.worldline.collection.wcs.reui.operator.StringEqual",
                                    "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                    "com.worldline.collection.wcs.reui.operator.Contain",
                                    "com.worldline.collection.wcs.reui.operator.NotContain",
                                    "com.worldline.collection.wcs.reui.operator.StartWith",
                                    "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                    "com.worldline.collection.wcs.reui.operator.EndWith",
                                    "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                    "com.worldline.collection.wcs.reui.operator.StringIn",
                                    "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                    "com.worldline.collection.wcs.reui.operator.StringMatch"
                                ],
                                "operatorList": [
                                    {
                                        "note": "None",
                                        "noParams": true,
                                        "operatorKey": "Others"
                                    },
                                    {
                                        "note": "=",
                                        "noParams": false,
                                        "operatorKey": "StringEqual"
                                    },
                                    {
                                        "note": "!=",
                                        "noParams": false,
                                        "operatorKey": "StringNotEqual"
                                    },
                                    {
                                        "note": "Contain",
                                        "noParams": false,
                                        "operatorKey": "Contain"
                                    },
                                    {
                                        "note": "Not contain",
                                        "noParams": false,
                                        "operatorKey": "NotContain"
                                    },
                                    {
                                        "note": "Start with",
                                        "noParams": false,
                                        "operatorKey": "StartWith"
                                    },
                                    {
                                        "note": "Not start with",
                                        "noParams": false,
                                        "operatorKey": "NotStartWith"
                                    },
                                    {
                                        "note": "End with",
                                        "noParams": false,
                                        "operatorKey": "EndWith"
                                    },
                                    {
                                        "note": "Not end with",
                                        "noParams": false,
                                        "operatorKey": "NotEndWith"
                                    },
                                    {
                                        "note": "IN",
                                        "noParams": false,
                                        "operatorKey": "StringIn"
                                    },
                                    {
                                        "note": "NOT IN",
                                        "noParams": false,
                                        "operatorKey": "StringNotIn"
                                    },
                                    {
                                        "note": "Matchs",
                                        "noParams": false,
                                        "operatorKey": "StringMatch"
                                    }
                                ]
                            },
                            "dataType": null,
                            "entity": {
                                "alias": "caseSumNew",
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                            }
                        }
                    },
                    "resultDefMap": {
                        "1": {
                            "seq": "1",
                            "key": "1",
                            "cls": null,
                            "description": "动态客户群",
                            "note": "DynamicCust",
                            "unit": "null",
                            "enumKey": "dynamicCustGroup",
                            "script": "caseSumNew.setClientGroupCode(\"@param\");"
                        }
                    },
                    "ruleSetTypeInfo": {
                        "seq": "calcCustRule",
                        "ruleSetName": "calcCustRule",
                        "description": "Customer Segement Rule",
                        "descriptionEn": "calcCustRule",
                        "curRuleSetSeq": "2c9996097a57ad13017a5b0cdea000ba",
                        "preRuleSetSeq": null,
                        "scriptContent": "package custRule;\n\nimport workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;\n\n// calcCustRule\n// null\n\n//generated from 1\nrule \"TK_2c9996097a514a30017a515f54190002_TR_1\"\n\tsalience 1\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0 && overdueDD < 3)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00071\");\nend\n\n//generated from 2\nrule \"TK_2c9996097a514a30017a515f54190002_TR_2\"\n\tsalience 2\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 0 && overdueDD <= 3)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00077\");\nend\n\n//generated from 3\nrule \"TK_2c9996097a514a30017a515f54190002_TR_3\"\n\tsalience 3\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 3 && ptpStatus == \"Y\" && overdueDD <= 30)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00072\");\nend\n\n//generated from 4\nrule \"TK_2c9996097a514a30017a515f54190002_TR_4\"\n\tsalience 4\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 3 && overdueDD < 60)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00071\");\nend\n\n//generated from 5\nrule \"TK_2c9996097a514a30017a515f54190002_TR_5\"\n\tsalience 5\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 60 && overdueDD < 90)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00074\");\nend\n\n//generated from 6\nrule \"TK_2c9996097a514a30017a515f54190002_TR_6\"\n\tsalience 6\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 3 && overdueDD < 30)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00073\");\nend\n\n//generated from 7\nrule \"TK_2c9996097a514a30017a515f54190002_TR_7\"\n\tsalience 7\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD > 30 && overdueDD <= 60)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00075\");\nend\n\n//generated from 8\nrule \"TK_2c9996097a514a30017a515f54190002_TR_8\"\n\tsalience 8\n\twhen\n\t\tcaseSumNew:CaseSumNewWrapper(overdueDD >= 60)\n\tthen\n\t\tcaseSumNew.setClientGroupCode(\"00074\");\nend\n\n",
                        "descriptionI18N": "Customer Segement Rule"
                    },
                    "ruleSetInfo": {
                        "seq": "2c9996097a57ad13017a5b0cdea000ba",
                        "deployMethod": "0",
                        "deployTime": "2021-06-30T03:53:28.000+00:00",
                        "preDeployTime": null,
                        "modifyUser": "zhangaa",
                        "modifyTime": "2021-06-30T03:53:28.000+00:00",
                        "approveUser": "zx",
                        "approveTime": "2021-06-30T03:53:28.000+00:00"
                    },
                    "ruleSetDef": {
                        "pkg": "custRule",
                        "entitys": [
                            {
                                "note": "collectionCaseInfo",
                                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper",
                                "attrList": [
                                    {
                                        "description": "系统规则风险等级",
                                        "note": "ruleWrapper.riskLevel",
                                        "attr": "caseSumNew.riskLevel",
                                        "unit": "null",
                                        "enumKey": "riskLevel",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "逾期本金",
                                        "note": "ruleWrapper.capitalOverdueAmt",
                                        "attr": "caseSumNew.capitalOverdueAmt",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.capitalOverdueAmt 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "是否承诺还款状态",
                                        "note": "ruleWrapper.ptpStatus",
                                        "attr": "caseSumNew.ptpStatus",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "是否习惯性逾期",
                                        "note": "ruleWrapper.isOffenOverdue",
                                        "attr": "caseSumNew.isOffenOverdue",
                                        "unit": "null",
                                        "enumKey": "YesOrNo",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "是否白名单",
                                        "note": "ruleWrapper.whiteList",
                                        "attr": "caseSumNew.whiteList",
                                        "unit": "null",
                                        "enumKey": "YesOrNo",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "贷款产品",
                                        "note": "CaseSumNew.loanProduct",
                                        "attr": "caseSumNew.loanProduct",
                                        "unit": "null",
                                        "enumKey": "productType",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "逾期原因",
                                        "note": "ruleWrapper.overdueReason",
                                        "attr": "caseSumNew.reasonCode",
                                        "unit": "null",
                                        "enumKey": "OverdueReason",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "身份证区域-省份",
                                        "note": "ruleWrapper.IDNoAreaProvince",
                                        "attr": "caseSumNew.IDNoAreaProvince",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "是否首次还款违约",
                                        "note": "ruleWrapper.firstBrokenFlag",
                                        "attr": "caseSumNew.firstInputFlag",
                                        "unit": "null",
                                        "enumKey": "YesOrNo",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "是否疑似欺诈",
                                        "note": "ruleWrapper.fraudFlag",
                                        "attr": "caseSumNew.fraudCode",
                                        "unit": "null",
                                        "enumKey": "YesOrNo",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "难联类催记的连续次数",
                                        "note": "ruleWrapper.hardContactFlagNums",
                                        "attr": "caseSumNew.hardContactFlagNums",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.hardContactFlagNums 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "逾期利息",
                                        "note": "ruleWrapper.intersetOverdueAmt",
                                        "attr": "caseSumNew.intersetOverdueAmt",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.intersetOverdueAmt 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "逾期总金额",
                                        "note": "ruleWrapper.totalOdAmt",
                                        "attr": "caseSumNew.totalOdAmt",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.totalOdAmt 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "还款日",
                                        "note": "CaseSumNew.paymentDD",
                                        "attr": "caseSumNew.paymentDD",
                                        "unit": "null",
                                        "enumKey": null,
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "逾期天数",
                                        "note": "ruleWrapper.overdueDD",
                                        "attr": "caseSumNew.overdueDD",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.overdueDD 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "打破承诺天数",
                                        "note": "ruleWrapper.ptpBrokeDays",
                                        "attr": "caseSumNew.breakPtpDays",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.ptpBrokeDays 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "性别",
                                        "note": "ruleWrapper.sex",
                                        "attr": "caseSumNew.sex",
                                        "unit": "null",
                                        "enumKey": "sexStatus",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "身份证区域-城市",
                                        "note": "ruleWrapper.IDNoAreaCity",
                                        "attr": "caseSumNew.IDNoAreaCity",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "失联类催记的连续次数",
                                        "note": "ruleWrapper.lostContactFlagNums",
                                        "attr": "caseSumNew.lostContactFlagNums",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.lostContactFlagNums 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "最近180天逾期入催次数",
                                        "note": "ruleWrapper.inCollectionTimes",
                                        "attr": "caseSumNew.collectSeq",
                                        "unit": "null",
                                        "enumKey": "",
                                        "paramType": {
                                            "note": "Number",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "NumberNotEqual"
                                                },
                                                {
                                                    "note": "&lt;",
                                                    "noParams": false,
                                                    "operatorKey": "LessThan"
                                                },
                                                {
                                                    "note": "&lt;=",
                                                    "noParams": false,
                                                    "operatorKey": "LessThanOrEqual"
                                                },
                                                {
                                                    "note": "&gt;",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThan"
                                                },
                                                {
                                                    "note": "&gt;=",
                                                    "noParams": false,
                                                    "operatorKey": "MoreThanOrEqual"
                                                }
                                            ]
                                        },
                                        "dataType": "ruleWrapper.inCollectionTimes 类型：Number ",
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    },
                                    {
                                        "description": "身份证区域-大区",
                                        "note": "ruleWrapper.IDNoArea",
                                        "attr": "caseSumNew.IDNoArea",
                                        "unit": "null",
                                        "enumKey": "IdCardCodeMap",
                                        "paramType": {
                                            "note": "String",
                                            "operators": [
                                                "com.worldline.collection.wcs.reui.operator.Others",
                                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                                "com.worldline.collection.wcs.reui.operator.Contain",
                                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                                            ],
                                            "operatorList": [
                                                {
                                                    "note": "None",
                                                    "noParams": true,
                                                    "operatorKey": "Others"
                                                },
                                                {
                                                    "note": "=",
                                                    "noParams": false,
                                                    "operatorKey": "StringEqual"
                                                },
                                                {
                                                    "note": "!=",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotEqual"
                                                },
                                                {
                                                    "note": "Contain",
                                                    "noParams": false,
                                                    "operatorKey": "Contain"
                                                },
                                                {
                                                    "note": "Not contain",
                                                    "noParams": false,
                                                    "operatorKey": "NotContain"
                                                },
                                                {
                                                    "note": "Start with",
                                                    "noParams": false,
                                                    "operatorKey": "StartWith"
                                                },
                                                {
                                                    "note": "Not start with",
                                                    "noParams": false,
                                                    "operatorKey": "NotStartWith"
                                                },
                                                {
                                                    "note": "End with",
                                                    "noParams": false,
                                                    "operatorKey": "EndWith"
                                                },
                                                {
                                                    "note": "Not end with",
                                                    "noParams": false,
                                                    "operatorKey": "NotEndWith"
                                                },
                                                {
                                                    "note": "IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringIn"
                                                },
                                                {
                                                    "note": "NOT IN",
                                                    "noParams": false,
                                                    "operatorKey": "StringNotIn"
                                                },
                                                {
                                                    "note": "Matchs",
                                                    "noParams": false,
                                                    "operatorKey": "StringMatch"
                                                }
                                            ]
                                        },
                                        "dataType": null,
                                        "entity": {
                                            "alias": "caseSumNew",
                                            "note": "collectionCaseInfo",
                                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                                        }
                                    }
                                ],
                                "alias": "caseSumNew"
                            }
                        ],
                        "resultDefs": [
                            {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            }
                        ]
                    },
                    "ruleSetContent": {
                        "tables": {
                            "2c9996097a57ad13017a5b0cdea100bb": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100bb",
                                "name": "1",
                                "conditionDefMap": {
                                    "2c9996097a57ad13017a5b0cdea100c0": {
                                        "seq": "3",
                                        "key": "2c9996097a57ad13017a5b0cdea100c0",
                                        "attribute": null
                                    },
                                    "2c9996097a57ad13017a5b0cdea100bd": {
                                        "seq": "4",
                                        "key": "2c9996097a57ad13017a5b0cdea100bd",
                                        "attribute": null
                                    },
                                    "2c9996097a57ad13017a5b0cdea100be": {
                                        "seq": "1",
                                        "key": "2c9996097a57ad13017a5b0cdea100be",
                                        "attribute": null
                                    },
                                    "2c9996097a57ad13017a5b0cdea100bc": {
                                        "seq": "2",
                                        "key": "2c9996097a57ad13017a5b0cdea100bc",
                                        "attribute": null
                                    },
                                    "2c9996097a57ad13017a5b0cdea100bf": {
                                        "seq": "5",
                                        "key": "2c9996097a57ad13017a5b0cdea100bf",
                                        "attribute": null
                                    }
                                },
                                "status": "rule.unmodified",
                                "rowMap": {
                                    "2c9996097a57ad13017a5b0cdea100c1": {
                                        "seq": "6",
                                        "key": "2c9996097a57ad13017a5b0cdea100c1",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "30",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00073",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    },
                                    "2c9996097a57ad13017a5b0cdea200f2": {
                                        "seq": "3",
                                        "key": "2c9996097a57ad13017a5b0cdea200f2",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "30",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "Y",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00072",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    },
                                    "2c9996097a57ad13017a5b0cdea200eb": {
                                        "seq": "5",
                                        "key": "2c9996097a57ad13017a5b0cdea200eb",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "90",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "60",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00074",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    },
                                    "2c9996097a57ad13017a5b0cdea100d6": {
                                        "seq": "8",
                                        "key": "2c9996097a57ad13017a5b0cdea100d6",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "60",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00074",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    },
                                    "2c9996097a57ad13017a5b0cdea200e4": {
                                        "seq": "1",
                                        "key": "2c9996097a57ad13017a5b0cdea200e4",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "0",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00071",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    },
                                    "2c9996097a57ad13017a5b0cdea100cf": {
                                        "seq": "7",
                                        "key": "2c9996097a57ad13017a5b0cdea100cf",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "60",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": null,
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "30",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": null,
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00075",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    },
                                    "2c9996097a57ad13017a5b0cdea200dd": {
                                        "seq": "4",
                                        "key": "2c9996097a57ad13017a5b0cdea200dd",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "60",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00071",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    },
                                    "2c9996097a57ad13017a5b0cdea100c8": {
                                        "seq": "2",
                                        "key": "2c9996097a57ad13017a5b0cdea100c8",
                                        "conditionCellMap": {
                                            "2c9996097a57ad13017a5b0cdea100c0": {
                                                "conditionDef": {
                                                    "seq": "3",
                                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "seq": "3"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bd": {
                                                "conditionDef": {
                                                    "seq": "4",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "seq": "4"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100be": {
                                                "conditionDef": {
                                                    "seq": "1",
                                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "seq": "1"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bc": {
                                                "conditionDef": {
                                                    "seq": "2",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "0",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "seq": "2"
                                            },
                                            "2c9996097a57ad13017a5b0cdea100bf": {
                                                "conditionDef": {
                                                    "seq": "5",
                                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                    "attribute": null
                                                },
                                                "operator": null,
                                                "value": "",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "seq": "5"
                                            }
                                        },
                                        "resultCellMap": {
                                            "1": {
                                                "resultDef": {
                                                    "seq": null,
                                                    "key": "1",
                                                    "cls": null,
                                                    "description": null,
                                                    "note": null,
                                                    "unit": null,
                                                    "enumKey": null,
                                                    "script": null
                                                },
                                                "value": "00077",
                                                "key": "1",
                                                "seq": null
                                            }
                                        },
                                        "statusCode": null,
                                        "table": {
                                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                                            "seq": "1",
                                            "name": "1"
                                        }
                                    }
                                },
                                "rule": "rule.unmodified"
                            }
                        }
                    },
                    "pkg": "custRule",
                    "tableMap": {
                        "2c9996097a57ad13017a5b0cdea100bb": {
                            "seq": "1",
                            "key": "2c9996097a57ad13017a5b0cdea100bb",
                            "name": "1",
                            "conditionDefMap": {
                                "2c9996097a57ad13017a5b0cdea100c0": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                                    "attribute": null
                                },
                                "2c9996097a57ad13017a5b0cdea100bd": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                                    "attribute": null
                                },
                                "2c9996097a57ad13017a5b0cdea100be": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea100be",
                                    "attribute": null
                                },
                                "2c9996097a57ad13017a5b0cdea100bc": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                                    "attribute": null
                                },
                                "2c9996097a57ad13017a5b0cdea100bf": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                                    "attribute": null
                                }
                            },
                            "status": "rule.unmodified",
                            "rowMap": {
                                "2c9996097a57ad13017a5b0cdea100c1": {
                                    "seq": "6",
                                    "key": "2c9996097a57ad13017a5b0cdea100c1",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "30",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "3",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00073",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                },
                                "2c9996097a57ad13017a5b0cdea200f2": {
                                    "seq": "3",
                                    "key": "2c9996097a57ad13017a5b0cdea200f2",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "30",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "Y",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "3",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00072",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                },
                                "2c9996097a57ad13017a5b0cdea200eb": {
                                    "seq": "5",
                                    "key": "2c9996097a57ad13017a5b0cdea200eb",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "90",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "60",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00074",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                },
                                "2c9996097a57ad13017a5b0cdea100d6": {
                                    "seq": "8",
                                    "key": "2c9996097a57ad13017a5b0cdea100d6",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "60",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00074",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                },
                                "2c9996097a57ad13017a5b0cdea200e4": {
                                    "seq": "1",
                                    "key": "2c9996097a57ad13017a5b0cdea200e4",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "3",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "0",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00071",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                },
                                "2c9996097a57ad13017a5b0cdea100cf": {
                                    "seq": "7",
                                    "key": "2c9996097a57ad13017a5b0cdea100cf",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "60",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": null,
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "30",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": null,
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00075",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                },
                                "2c9996097a57ad13017a5b0cdea200dd": {
                                    "seq": "4",
                                    "key": "2c9996097a57ad13017a5b0cdea200dd",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "60",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "3",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00071",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                },
                                "2c9996097a57ad13017a5b0cdea100c8": {
                                    "seq": "2",
                                    "key": "2c9996097a57ad13017a5b0cdea100c8",
                                    "conditionCellMap": {
                                        "2c9996097a57ad13017a5b0cdea100c0": {
                                            "conditionDef": {
                                                "seq": "3",
                                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "3",
                                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                                            "seq": "3"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bd": {
                                            "conditionDef": {
                                                "seq": "4",
                                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                                            "seq": "4"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100be": {
                                            "conditionDef": {
                                                "seq": "1",
                                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100be",
                                            "seq": "1"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bc": {
                                            "conditionDef": {
                                                "seq": "2",
                                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "0",
                                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                                            "seq": "2"
                                        },
                                        "2c9996097a57ad13017a5b0cdea100bf": {
                                            "conditionDef": {
                                                "seq": "5",
                                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                                "attribute": null
                                            },
                                            "operator": null,
                                            "value": "",
                                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                                            "seq": "5"
                                        }
                                    },
                                    "resultCellMap": {
                                        "1": {
                                            "resultDef": {
                                                "seq": null,
                                                "key": "1",
                                                "cls": null,
                                                "description": null,
                                                "note": null,
                                                "unit": null,
                                                "enumKey": null,
                                                "script": null
                                            },
                                            "value": "00077",
                                            "key": "1",
                                            "seq": null
                                        }
                                    },
                                    "statusCode": null,
                                    "table": {
                                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                                        "seq": "1",
                                        "name": "1"
                                    }
                                }
                            },
                            "rule": "rule.unmodified"
                        }
                    }
                }
            }
        ],
        "entities": [
            {
                "note": "collectionCaseInfo",
                "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper",
                "attrList": [
                    {
                        "description": "系统规则风险等级",
                        "note": "ruleWrapper.riskLevel",
                        "attr": "caseSumNew.riskLevel",
                        "unit": "null",
                        "enumKey": "riskLevel",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "逾期本金",
                        "note": "ruleWrapper.capitalOverdueAmt",
                        "attr": "caseSumNew.capitalOverdueAmt",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.capitalOverdueAmt 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "是否承诺还款状态",
                        "note": "ruleWrapper.ptpStatus",
                        "attr": "caseSumNew.ptpStatus",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "是否习惯性逾期",
                        "note": "ruleWrapper.isOffenOverdue",
                        "attr": "caseSumNew.isOffenOverdue",
                        "unit": "null",
                        "enumKey": "YesOrNo",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "是否白名单",
                        "note": "ruleWrapper.whiteList",
                        "attr": "caseSumNew.whiteList",
                        "unit": "null",
                        "enumKey": "YesOrNo",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "贷款产品",
                        "note": "CaseSumNew.loanProduct",
                        "attr": "caseSumNew.loanProduct",
                        "unit": "null",
                        "enumKey": "productType",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "逾期原因",
                        "note": "ruleWrapper.overdueReason",
                        "attr": "caseSumNew.reasonCode",
                        "unit": "null",
                        "enumKey": "OverdueReason",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "身份证区域-省份",
                        "note": "ruleWrapper.IDNoAreaProvince",
                        "attr": "caseSumNew.IDNoAreaProvince",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "是否首次还款违约",
                        "note": "ruleWrapper.firstBrokenFlag",
                        "attr": "caseSumNew.firstInputFlag",
                        "unit": "null",
                        "enumKey": "YesOrNo",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "是否疑似欺诈",
                        "note": "ruleWrapper.fraudFlag",
                        "attr": "caseSumNew.fraudCode",
                        "unit": "null",
                        "enumKey": "YesOrNo",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "难联类催记的连续次数",
                        "note": "ruleWrapper.hardContactFlagNums",
                        "attr": "caseSumNew.hardContactFlagNums",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.hardContactFlagNums 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "逾期利息",
                        "note": "ruleWrapper.intersetOverdueAmt",
                        "attr": "caseSumNew.intersetOverdueAmt",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.intersetOverdueAmt 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "逾期总金额",
                        "note": "ruleWrapper.totalOdAmt",
                        "attr": "caseSumNew.totalOdAmt",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.totalOdAmt 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "还款日",
                        "note": "CaseSumNew.paymentDD",
                        "attr": "caseSumNew.paymentDD",
                        "unit": "null",
                        "enumKey": null,
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "逾期天数",
                        "note": "ruleWrapper.overdueDD",
                        "attr": "caseSumNew.overdueDD",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.overdueDD 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "打破承诺天数",
                        "note": "ruleWrapper.ptpBrokeDays",
                        "attr": "caseSumNew.breakPtpDays",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.ptpBrokeDays 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "性别",
                        "note": "ruleWrapper.sex",
                        "attr": "caseSumNew.sex",
                        "unit": "null",
                        "enumKey": "sexStatus",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "身份证区域-城市",
                        "note": "ruleWrapper.IDNoAreaCity",
                        "attr": "caseSumNew.IDNoAreaCity",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "失联类催记的连续次数",
                        "note": "ruleWrapper.lostContactFlagNums",
                        "attr": "caseSumNew.lostContactFlagNums",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.lostContactFlagNums 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "最近180天逾期入催次数",
                        "note": "ruleWrapper.inCollectionTimes",
                        "attr": "caseSumNew.collectSeq",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.NumberEqual",
                                "com.worldline.collection.wcs.reui.operator.NumberNotEqual",
                                "com.worldline.collection.wcs.reui.operator.LessThan",
                                "com.worldline.collection.wcs.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.wcs.reui.operator.MoreThan",
                                "com.worldline.collection.wcs.reui.operator.MoreThanOrEqual"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "NumberEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "NumberNotEqual"
                                },
                                {
                                    "note": "&lt;",
                                    "noParams": false,
                                    "operatorKey": "LessThan"
                                },
                                {
                                    "note": "&lt;=",
                                    "noParams": false,
                                    "operatorKey": "LessThanOrEqual"
                                },
                                {
                                    "note": "&gt;",
                                    "noParams": false,
                                    "operatorKey": "MoreThan"
                                },
                                {
                                    "note": "&gt;=",
                                    "noParams": false,
                                    "operatorKey": "MoreThanOrEqual"
                                }
                            ]
                        },
                        "dataType": "ruleWrapper.inCollectionTimes 类型：Number ",
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    },
                    {
                        "description": "身份证区域-大区",
                        "note": "ruleWrapper.IDNoArea",
                        "attr": "caseSumNew.IDNoArea",
                        "unit": "null",
                        "enumKey": "IdCardCodeMap",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.wcs.reui.operator.Others",
                                "com.worldline.collection.wcs.reui.operator.StringEqual",
                                "com.worldline.collection.wcs.reui.operator.StringNotEqual",
                                "com.worldline.collection.wcs.reui.operator.Contain",
                                "com.worldline.collection.wcs.reui.operator.NotContain",
                                "com.worldline.collection.wcs.reui.operator.StartWith",
                                "com.worldline.collection.wcs.reui.operator.NotStartWith",
                                "com.worldline.collection.wcs.reui.operator.EndWith",
                                "com.worldline.collection.wcs.reui.operator.NotEndWith",
                                "com.worldline.collection.wcs.reui.operator.StringIn",
                                "com.worldline.collection.wcs.reui.operator.StringNotIn",
                                "com.worldline.collection.wcs.reui.operator.StringMatch"
                            ],
                            "operatorList": [
                                {
                                    "note": "None",
                                    "noParams": true,
                                    "operatorKey": "Others"
                                },
                                {
                                    "note": "=",
                                    "noParams": false,
                                    "operatorKey": "StringEqual"
                                },
                                {
                                    "note": "!=",
                                    "noParams": false,
                                    "operatorKey": "StringNotEqual"
                                },
                                {
                                    "note": "Contain",
                                    "noParams": false,
                                    "operatorKey": "Contain"
                                },
                                {
                                    "note": "Not contain",
                                    "noParams": false,
                                    "operatorKey": "NotContain"
                                },
                                {
                                    "note": "Start with",
                                    "noParams": false,
                                    "operatorKey": "StartWith"
                                },
                                {
                                    "note": "Not start with",
                                    "noParams": false,
                                    "operatorKey": "NotStartWith"
                                },
                                {
                                    "note": "End with",
                                    "noParams": false,
                                    "operatorKey": "EndWith"
                                },
                                {
                                    "note": "Not end with",
                                    "noParams": false,
                                    "operatorKey": "NotEndWith"
                                },
                                {
                                    "note": "IN",
                                    "noParams": false,
                                    "operatorKey": "StringIn"
                                },
                                {
                                    "note": "NOT IN",
                                    "noParams": false,
                                    "operatorKey": "StringNotIn"
                                },
                                {
                                    "note": "Matchs",
                                    "noParams": false,
                                    "operatorKey": "StringMatch"
                                }
                            ]
                        },
                        "dataType": null,
                        "entity": {
                            "alias": "caseSumNew",
                            "note": "collectionCaseInfo",
                            "cls": "com.worldline.collection.service.rule.CaseSumNewWrapper"
                        }
                    }
                ],
                "alias": "caseSumNew"
            }
        ],
        "deployMethod": "0",
        "ruleType": "calcCustRule",
        "approveInfo": "zx / 21-06-30 11:53:28",
        "deployTime": "21-06-30 11:53:28",
        "results": [
            {
                "seq": "1",
                "key": "1",
                "cls": null,
                "description": "动态客户群",
                "note": "DynamicCust",
                "unit": "null",
                "enumKey": "dynamicCustGroup",
                "script": "caseSumNew.setClientGroupCode(\"@param\");"
            }
        ],
        "status": "rule.unmodified"
    }
})
   }) ;


export const getRuleApproveDetailListRequest = [
   getRuleApproveDetailList
];
