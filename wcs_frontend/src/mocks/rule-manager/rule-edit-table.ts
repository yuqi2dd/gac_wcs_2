import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getViewTable = http.post(`${localUrl}/ruleset/edit/table`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "tableNote": "1",
        "ruleType": "calcCustRule",
        "resultInputs": [
            {
                "resultDef": {
                    "seq": "1",
                    "key": "1",
                    "cls": null,
                    "description": "动态客户群",
                    "note": "DynamicCust",
                    "unit": "null",
                    "enumKey": "dynamicCustGroup",
                    "script": "caseSumNew.setClientGroupCode(\"@param\");"
                },
                "inputBox": {
                    "label": null,
                    "key": null,
                    "name": "RES_1",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": [
                        {
                            "key": "00071",
                            "value": "00071(New OD Account)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "00072",
                            "value": "00072(PTP Account)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "00073",
                            "value": "00073(BP Account)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "00074",
                            "value": "00074(Lost Contact)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "00075",
                            "value": "00075(Difficult to Contact)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "00076",
                            "value": "00076(No willing to Repay)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "00077",
                            "value": "00077(Other)",
                            "invalidVal": false,
                            "check": false
                        }
                    ],
                    "htmlForm": "<select name=\"RES_1\" ><option  value=\"00071\" >00071(New OD Account)</option><option  value=\"00072\" >00072(PTP Account)</option><option  value=\"00073\" >00073(BP Account)</option><option  value=\"00074\" >00074(Lost Contact)</option><option  value=\"00075\" >00075(Difficult to Contact)</option><option  value=\"00076\" >00076(No willing to Repay)</option><option  value=\"00077\" >00077(Other)</option></select>"
                },
                "formElementName": "RES_1",
                "key": "1",
                "seq": "1"
            }
        ],
        "condInputs": [
            {
                "conditionDef": {
                    "seq": "1",
                    "key": "2c9996097a57ad13017a5b0cdea100be",
                    "attribute": {
                        "description": "是否承诺还款状态",
                        "note": "ruleWrapper.ptpStatus",
                        "attr": "caseSumNew.ptpStatus",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.workbench.functions.reui.operator.Others",
                                "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                "selectBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100be",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": [
                        {
                            "key": "Others",
                            "value": "None",
                            "invalidVal": false,
                            "check": true
                        },
                        {
                            "key": "StringEqual",
                            "value": "=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringNotEqual",
                            "value": "!=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "Contain",
                            "value": "Contain",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotContain",
                            "value": "Not contain",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StartWith",
                            "value": "Start with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotStartWith",
                            "value": "Not start with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "EndWith",
                            "value": "End with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotEndWith",
                            "value": "Not end with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringIn",
                            "value": "IN",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringNotIn",
                            "value": "NOT IN",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringMatch",
                            "value": "Matchs",
                            "invalidVal": false,
                            "check": false
                        }
                    ],
                    "htmlForm": "<select name=\"COND_OP_2c9996097a57ad13017a5b0cdea100be\" ><option  value=\"Others\" selected >None</option><option  value=\"StringEqual\" >=</option><option  value=\"StringNotEqual\" >!=</option><option  value=\"Contain\" >Contain</option><option  value=\"NotContain\" >Not contain</option><option  value=\"StartWith\" >Start with</option><option  value=\"NotStartWith\" >Not start with</option><option  value=\"EndWith\" >End with</option><option  value=\"NotEndWith\" >Not end with</option><option  value=\"StringIn\" >IN</option><option  value=\"StringNotIn\" >NOT IN</option><option  value=\"StringMatch\" >Matchs</option></select>"
                },
                "inputBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100be_OP_PARAM",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": null,
                    "htmlForm": "<input name=\"COND_OP_2c9996097a57ad13017a5b0cdea100be_OP_PARAM\" type=\"text\" >"
                },
                "selectBoxName": "COND_OP_2c9996097a57ad13017a5b0cdea100be",
                "key": "2c9996097a57ad13017a5b0cdea100be",
                "seq": "1"
            },
            {
                "conditionDef": {
                    "seq": "2",
                    "key": "2c9996097a57ad13017a5b0cdea100bc",
                    "attribute": {
                        "description": "逾期天数",
                        "note": "ruleWrapper.overdueDD",
                        "attr": "caseSumNew.overdueDD",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.workbench.functions.reui.operator.Others",
                                "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                    }
                },
                "selectBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100bc",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": [
                        {
                            "key": "Others",
                            "value": "None",
                            "invalidVal": false,
                            "check": true
                        },
                        {
                            "key": "NumberEqual",
                            "value": "=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NumberNotEqual",
                            "value": "!=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "LessThan",
                            "value": "&lt;",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "LessThanOrEqual",
                            "value": "&lt;=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "MoreThan",
                            "value": "&gt;",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "MoreThanOrEqual",
                            "value": "&gt;=",
                            "invalidVal": false,
                            "check": false
                        }
                    ],
                    "htmlForm": "<select name=\"COND_OP_2c9996097a57ad13017a5b0cdea100bc\" ><option  value=\"Others\" selected >None</option><option  value=\"NumberEqual\" >=</option><option  value=\"NumberNotEqual\" >!=</option><option  value=\"LessThan\" >&lt;</option><option  value=\"LessThanOrEqual\" >&lt;=</option><option  value=\"MoreThan\" >&gt;</option><option  value=\"MoreThanOrEqual\" >&gt;=</option></select>"
                },
                "inputBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100bc_OP_PARAM",
                    "value": null,
                    "checked": null,
                    "dataType": "ruleWrapper.overdueDD 类型：Number",
                    "invalidVal": false,
                    "optionList": null,
                    "htmlForm": "<input name=\"COND_OP_2c9996097a57ad13017a5b0cdea100bc_OP_PARAM\" type=\"text\" dataType=\"ruleWrapper.overdueDD 类型：Number\" >"
                },
                "selectBoxName": "COND_OP_2c9996097a57ad13017a5b0cdea100bc",
                "key": "2c9996097a57ad13017a5b0cdea100bc",
                "seq": "2"
            },
            {
                "conditionDef": {
                    "seq": "3",
                    "key": "2c9996097a57ad13017a5b0cdea100c0",
                    "attribute": {
                        "description": "逾期天数",
                        "note": "ruleWrapper.overdueDD",
                        "attr": "caseSumNew.overdueDD",
                        "unit": "null",
                        "enumKey": "",
                        "paramType": {
                            "note": "Number",
                            "operators": [
                                "com.worldline.collection.workbench.functions.reui.operator.Others",
                                "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                    }
                },
                "selectBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100c0",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": [
                        {
                            "key": "Others",
                            "value": "None",
                            "invalidVal": false,
                            "check": true
                        },
                        {
                            "key": "NumberEqual",
                            "value": "=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NumberNotEqual",
                            "value": "!=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "LessThan",
                            "value": "&lt;",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "LessThanOrEqual",
                            "value": "&lt;=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "MoreThan",
                            "value": "&gt;",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "MoreThanOrEqual",
                            "value": "&gt;=",
                            "invalidVal": false,
                            "check": false
                        }
                    ],
                    "htmlForm": "<select name=\"COND_OP_2c9996097a57ad13017a5b0cdea100c0\" ><option  value=\"Others\" selected >None</option><option  value=\"NumberEqual\" >=</option><option  value=\"NumberNotEqual\" >!=</option><option  value=\"LessThan\" >&lt;</option><option  value=\"LessThanOrEqual\" >&lt;=</option><option  value=\"MoreThan\" >&gt;</option><option  value=\"MoreThanOrEqual\" >&gt;=</option></select>"
                },
                "inputBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100c0_OP_PARAM",
                    "value": null,
                    "checked": null,
                    "dataType": "ruleWrapper.overdueDD 类型：Number",
                    "invalidVal": false,
                    "optionList": null,
                    "htmlForm": "<input name=\"COND_OP_2c9996097a57ad13017a5b0cdea100c0_OP_PARAM\" type=\"text\" dataType=\"ruleWrapper.overdueDD 类型：Number\" >"
                },
                "selectBoxName": "COND_OP_2c9996097a57ad13017a5b0cdea100c0",
                "key": "2c9996097a57ad13017a5b0cdea100c0",
                "seq": "3"
            },
            {
                "conditionDef": {
                    "seq": "4",
                    "key": "2c9996097a57ad13017a5b0cdea100bd",
                    "attribute": {
                        "description": "贷款产品",
                        "note": "CaseSumNew.loanProduct",
                        "attr": "caseSumNew.loanProduct",
                        "unit": "null",
                        "enumKey": "productType",
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.workbench.functions.reui.operator.Others",
                                "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                "selectBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100bd",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": [
                        {
                            "key": "Others",
                            "value": "None",
                            "invalidVal": false,
                            "check": true
                        },
                        {
                            "key": "StringEqual",
                            "value": "=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringNotEqual",
                            "value": "!=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "Contain",
                            "value": "Contain",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotContain",
                            "value": "Not contain",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StartWith",
                            "value": "Start with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotStartWith",
                            "value": "Not start with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "EndWith",
                            "value": "End with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotEndWith",
                            "value": "Not end with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringIn",
                            "value": "IN",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringNotIn",
                            "value": "NOT IN",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringMatch",
                            "value": "Matchs",
                            "invalidVal": false,
                            "check": false
                        }
                    ],
                    "htmlForm": "<select name=\"COND_OP_2c9996097a57ad13017a5b0cdea100bd\" ><option  value=\"Others\" selected >None</option><option  value=\"StringEqual\" >=</option><option  value=\"StringNotEqual\" >!=</option><option  value=\"Contain\" >Contain</option><option  value=\"NotContain\" >Not contain</option><option  value=\"StartWith\" >Start with</option><option  value=\"NotStartWith\" >Not start with</option><option  value=\"EndWith\" >End with</option><option  value=\"NotEndWith\" >Not end with</option><option  value=\"StringIn\" >IN</option><option  value=\"StringNotIn\" >NOT IN</option><option  value=\"StringMatch\" >Matchs</option></select>"
                },
                "inputBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100bd_OP_PARAM",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": [
                        {
                            "key": "A",
                            "value": "A(HSL)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "B",
                            "value": "B(MVL)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "250",
                            "value": "250(PNB Essentials Mastercard)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "260",
                            "value": "260(PNB Platinum Mastercard)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "410",
                            "value": "410(PNB Visa Gold)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "400",
                            "value": "400(PNB Visa Classic)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "800",
                            "value": "800(PNB Diamond Unionpay)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "350",
                            "value": "350(PNB DLSZAA)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "280",
                            "value": "280(The Travel Club Platinum Mastercard)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "220",
                            "value": "220(PNB World M3)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "900",
                            "value": "900(PNB Corp MC)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "520",
                            "value": "520(PNB Business Credit Card)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "500",
                            "value": "500(PNB Personal Installment Card)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "900",
                            "value": "900(PNB Corp MC)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "110",
                            "value": "110(PNB Now Card)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "250",
                            "value": "250(PNB Essentials Mastercard)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "260",
                            "value": "260(PNB Platinum Mastercard)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "410",
                            "value": "410(PNB Visa Gold)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "400",
                            "value": "400(PNB Visa Classic)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "800",
                            "value": "800(PNB Diamond Unionpay)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "220",
                            "value": "220(PNB World M3)",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "CreditCard",
                            "value": "CreditCard(CreditCard)",
                            "invalidVal": false,
                            "check": false
                        }
                    ],
                    "htmlForm": "<select name=\"COND_OP_2c9996097a57ad13017a5b0cdea100bd_OP_PARAM\" ><option  value=\"A\" >A(HSL)</option><option  value=\"B\" >B(MVL)</option><option  value=\"250\" >250(PNB Essentials Mastercard)</option><option  value=\"260\" >260(PNB Platinum Mastercard)</option><option  value=\"410\" >410(PNB Visa Gold)</option><option  value=\"400\" >400(PNB Visa Classic)</option><option  value=\"800\" >800(PNB Diamond Unionpay)</option><option  value=\"350\" >350(PNB DLSZAA)</option><option  value=\"280\" >280(The Travel Club Platinum Mastercard)</option><option  value=\"220\" >220(PNB World M3)</option><option  value=\"900\" >900(PNB Corp MC)</option><option  value=\"520\" >520(PNB Business Credit Card)</option><option  value=\"500\" >500(PNB Personal Installment Card)</option><option  value=\"900\" >900(PNB Corp MC)</option><option  value=\"110\" >110(PNB Now Card)</option><option  value=\"250\" >250(PNB Essentials Mastercard)</option><option  value=\"260\" >260(PNB Platinum Mastercard)</option><option  value=\"410\" >410(PNB Visa Gold)</option><option  value=\"400\" >400(PNB Visa Classic)</option><option  value=\"800\" >800(PNB Diamond Unionpay)</option><option  value=\"220\" >220(PNB World M3)</option><option  value=\"CreditCard\" >CreditCard(CreditCard)</option></select>"
                },
                "selectBoxName": "COND_OP_2c9996097a57ad13017a5b0cdea100bd",
                "key": "2c9996097a57ad13017a5b0cdea100bd",
                "seq": "4"
            },
            {
                "conditionDef": {
                    "seq": "5",
                    "key": "2c9996097a57ad13017a5b0cdea100bf",
                    "attribute": {
                        "description": "还款日",
                        "note": "CaseSumNew.paymentDD",
                        "attr": "caseSumNew.paymentDD",
                        "unit": "null",
                        "enumKey": null,
                        "paramType": {
                            "note": "String",
                            "operators": [
                                "com.worldline.collection.workbench.functions.reui.operator.Others",
                                "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                "selectBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100bf",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": [
                        {
                            "key": "Others",
                            "value": "None",
                            "invalidVal": false,
                            "check": true
                        },
                        {
                            "key": "StringEqual",
                            "value": "=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringNotEqual",
                            "value": "!=",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "Contain",
                            "value": "Contain",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotContain",
                            "value": "Not contain",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StartWith",
                            "value": "Start with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotStartWith",
                            "value": "Not start with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "EndWith",
                            "value": "End with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "NotEndWith",
                            "value": "Not end with",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringIn",
                            "value": "IN",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringNotIn",
                            "value": "NOT IN",
                            "invalidVal": false,
                            "check": false
                        },
                        {
                            "key": "StringMatch",
                            "value": "Matchs",
                            "invalidVal": false,
                            "check": false
                        }
                    ],
                    "htmlForm": "<select name=\"COND_OP_2c9996097a57ad13017a5b0cdea100bf\" ><option  value=\"Others\" selected >None</option><option  value=\"StringEqual\" >=</option><option  value=\"StringNotEqual\" >!=</option><option  value=\"Contain\" >Contain</option><option  value=\"NotContain\" >Not contain</option><option  value=\"StartWith\" >Start with</option><option  value=\"NotStartWith\" >Not start with</option><option  value=\"EndWith\" >End with</option><option  value=\"NotEndWith\" >Not end with</option><option  value=\"StringIn\" >IN</option><option  value=\"StringNotIn\" >NOT IN</option><option  value=\"StringMatch\" >Matchs</option></select>"
                },
                "inputBox": {
                    "label": null,
                    "key": null,
                    "name": "COND_OP_2c9996097a57ad13017a5b0cdea100bf_OP_PARAM",
                    "value": null,
                    "checked": null,
                    "dataType": null,
                    "invalidVal": false,
                    "optionList": null,
                    "htmlForm": "<input name=\"COND_OP_2c9996097a57ad13017a5b0cdea100bf_OP_PARAM\" type=\"text\" >"
                },
                "selectBoxName": "COND_OP_2c9996097a57ad13017a5b0cdea100bf",
                "key": "2c9996097a57ad13017a5b0cdea100bf",
                "seq": "5"
            }
        ],
        "rows": [
            {
                "row": {
                    "seq": "1",
                    "key": "2c9996097a57ad13017a5b0cdea200e4",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&lt;",
                                "noParams": false,
                                "operatorKey": "LessThan"
                            },
                            "value": "3",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;=",
                                "noParams": false,
                                "operatorKey": "MoreThanOrEqual"
                            },
                            "value": "0",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00071",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea200e4"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt;= 0",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea200e4"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&lt; 3",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea200e4"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea200e4"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea200e4"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00071",
                        "title": "New OD Account",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea200e4"
                    }
                ]
            },
            {
                "row": {
                    "seq": "2",
                    "key": "2c9996097a57ad13017a5b0cdea100c8",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&lt;=",
                                "noParams": false,
                                "operatorKey": "LessThanOrEqual"
                            },
                            "value": "3",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;=",
                                "noParams": false,
                                "operatorKey": "MoreThanOrEqual"
                            },
                            "value": "0",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00077",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea100c8"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt;= 0",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea100c8"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&lt;= 3",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea100c8"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea100c8"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea100c8"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00077",
                        "title": "Other",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea100c8"
                    }
                ]
            },
            {
                "row": {
                    "seq": "3",
                    "key": "2c9996097a57ad13017a5b0cdea200f2",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&lt;=",
                                "noParams": false,
                                "operatorKey": "LessThanOrEqual"
                            },
                            "value": "30",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "=",
                                "noParams": false,
                                "operatorKey": "StringEqual"
                            },
                            "value": "Y",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;=",
                                "noParams": false,
                                "operatorKey": "MoreThanOrEqual"
                            },
                            "value": "3",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00072",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "= 'Y'",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea200f2"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt;= 3",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea200f2"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&lt;= 30",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea200f2"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea200f2"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea200f2"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00072",
                        "title": "PTP Account",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea200f2"
                    }
                ]
            },
            {
                "row": {
                    "seq": "4",
                    "key": "2c9996097a57ad13017a5b0cdea200dd",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&lt;",
                                "noParams": false,
                                "operatorKey": "LessThan"
                            },
                            "value": "60",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;",
                                "noParams": false,
                                "operatorKey": "MoreThan"
                            },
                            "value": "3",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00071",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea200dd"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt; 3",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea200dd"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&lt; 60",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea200dd"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea200dd"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea200dd"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00071",
                        "title": "New OD Account",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea200dd"
                    }
                ]
            },
            {
                "row": {
                    "seq": "5",
                    "key": "2c9996097a57ad13017a5b0cdea200eb",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&lt;",
                                "noParams": false,
                                "operatorKey": "LessThan"
                            },
                            "value": "90",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;",
                                "noParams": false,
                                "operatorKey": "MoreThan"
                            },
                            "value": "60",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00074",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea200eb"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt; 60",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea200eb"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&lt; 90",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea200eb"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea200eb"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea200eb"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00074",
                        "title": "Lost Contact",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea200eb"
                    }
                ]
            },
            {
                "row": {
                    "seq": "6",
                    "key": "2c9996097a57ad13017a5b0cdea100c1",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&lt;",
                                "noParams": false,
                                "operatorKey": "LessThan"
                            },
                            "value": "30",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;",
                                "noParams": false,
                                "operatorKey": "MoreThan"
                            },
                            "value": "3",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00073",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea100c1"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt; 3",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea100c1"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&lt; 30",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea100c1"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea100c1"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea100c1"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00073",
                        "title": "BP Account",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea100c1"
                    }
                ]
            },
            {
                "row": {
                    "seq": "7",
                    "key": "2c9996097a57ad13017a5b0cdea100cf",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&lt;=",
                                "noParams": false,
                                "operatorKey": "LessThanOrEqual"
                            },
                            "value": "60",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": null,
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;",
                                "noParams": false,
                                "operatorKey": "MoreThan"
                            },
                            "value": "30",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": null,
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00075",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea100cf"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt; 30",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea100cf"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&lt;= 60",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea100cf"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea100cf"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea100cf"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00075",
                        "title": "Difficult to Contact",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea100cf"
                    }
                ]
            },
            {
                "row": {
                    "seq": "8",
                    "key": "2c9996097a57ad13017a5b0cdea100d6",
                    "conditionCellMap": {
                        "2c9996097a57ad13017a5b0cdea100c0": {
                            "conditionDef": {
                                "seq": "3",
                                "key": "2c9996097a57ad13017a5b0cdea100c0",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100c0",
                            "seq": "3"
                        },
                        "2c9996097a57ad13017a5b0cdea100bd": {
                            "conditionDef": {
                                "seq": "4",
                                "key": "2c9996097a57ad13017a5b0cdea100bd",
                                "attribute": {
                                    "description": "贷款产品",
                                    "note": "CaseSumNew.loanProduct",
                                    "attr": "caseSumNew.loanProduct",
                                    "unit": "null",
                                    "enumKey": "productType",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bd",
                            "seq": "4"
                        },
                        "2c9996097a57ad13017a5b0cdea100be": {
                            "conditionDef": {
                                "seq": "1",
                                "key": "2c9996097a57ad13017a5b0cdea100be",
                                "attribute": {
                                    "description": "是否承诺还款状态",
                                    "note": "ruleWrapper.ptpStatus",
                                    "attr": "caseSumNew.ptpStatus",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100be",
                            "seq": "1"
                        },
                        "2c9996097a57ad13017a5b0cdea100bc": {
                            "conditionDef": {
                                "seq": "2",
                                "key": "2c9996097a57ad13017a5b0cdea100bc",
                                "attribute": {
                                    "description": "逾期天数",
                                    "note": "ruleWrapper.overdueDD",
                                    "attr": "caseSumNew.overdueDD",
                                    "unit": "null",
                                    "enumKey": "",
                                    "paramType": {
                                        "note": "Number",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                                }
                            },
                            "operator": {
                                "note": "&gt;=",
                                "noParams": false,
                                "operatorKey": "MoreThanOrEqual"
                            },
                            "value": "60",
                            "key": "2c9996097a57ad13017a5b0cdea100bc",
                            "seq": "2"
                        },
                        "2c9996097a57ad13017a5b0cdea100bf": {
                            "conditionDef": {
                                "seq": "5",
                                "key": "2c9996097a57ad13017a5b0cdea100bf",
                                "attribute": {
                                    "description": "还款日",
                                    "note": "CaseSumNew.paymentDD",
                                    "attr": "caseSumNew.paymentDD",
                                    "unit": "null",
                                    "enumKey": null,
                                    "paramType": {
                                        "note": "String",
                                        "operators": [
                                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
                            "operator": {
                                "note": "None",
                                "noParams": true,
                                "operatorKey": "Others"
                            },
                            "value": "",
                            "key": "2c9996097a57ad13017a5b0cdea100bf",
                            "seq": "5"
                        }
                    },
                    "resultCellMap": {
                        "1": {
                            "resultDef": {
                                "seq": "1",
                                "key": "1",
                                "cls": null,
                                "description": "动态客户群",
                                "note": "DynamicCust",
                                "unit": "null",
                                "enumKey": "dynamicCustGroup",
                                "script": "caseSumNew.setClientGroupCode(\"@param\");"
                            },
                            "value": "00074",
                            "key": "1",
                            "seq": "1"
                        }
                    },
                    "statusCode": null,
                    "table": {
                        "key": "2c9996097a57ad13017a5b0cdea100bb",
                        "seq": "1",
                        "name": "1"
                    }
                },
                "conditionList": [
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100be_2c9996097a57ad13017a5b0cdea100d6"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "&gt;= 60",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bc_2c9996097a57ad13017a5b0cdea100d6"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100c0_2c9996097a57ad13017a5b0cdea100d6"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": "productType",
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bd_2c9996097a57ad13017a5b0cdea100d6"
                    },
                    {
                        "invalidVal": false,
                        "enumKey": null,
                        "value": "",
                        "title": null,
                        "unit": "null",
                        "fieldName": "2c9996097a57ad13017a5b0cdea100bf_2c9996097a57ad13017a5b0cdea100d6"
                    }
                ],
                "resultList": [
                    {
                        "invalidVal": false,
                        "enumKey": "dynamicCustGroup",
                        "value": "00074",
                        "title": "Lost Contact",
                        "unit": "null",
                        "fieldName": "1_2c9996097a57ad13017a5b0cdea100d6"
                    }
                ]
            }
        ],
        "ruleKey": null,
        "colSize": "7",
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
        "condDefs": [
            {
                "seq": "1",
                "key": "2c9996097a57ad13017a5b0cdea100be",
                "attribute": {
                    "description": "是否承诺还款状态",
                    "note": "ruleWrapper.ptpStatus",
                    "attr": "caseSumNew.ptpStatus",
                    "unit": "null",
                    "enumKey": "",
                    "paramType": {
                        "note": "String",
                        "operators": [
                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
            {
                "seq": "2",
                "key": "2c9996097a57ad13017a5b0cdea100bc",
                "attribute": {
                    "description": "逾期天数",
                    "note": "ruleWrapper.overdueDD",
                    "attr": "caseSumNew.overdueDD",
                    "unit": "null",
                    "enumKey": "",
                    "paramType": {
                        "note": "Number",
                        "operators": [
                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                }
            },
            {
                "seq": "3",
                "key": "2c9996097a57ad13017a5b0cdea100c0",
                "attribute": {
                    "description": "逾期天数",
                    "note": "ruleWrapper.overdueDD",
                    "attr": "caseSumNew.overdueDD",
                    "unit": "null",
                    "enumKey": "",
                    "paramType": {
                        "note": "Number",
                        "operators": [
                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                            "com.worldline.collection.workbench.functions.reui.operator.NumberEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.NumberNotEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.LessThan",
                            "com.worldline.collection.workbench.functions.reui.operator.LessThanOrEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.MoreThan",
                            "com.worldline.collection.workbench.functions.reui.operator.MoreThanOrEqual"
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
                }
            },
            {
                "seq": "4",
                "key": "2c9996097a57ad13017a5b0cdea100bd",
                "attribute": {
                    "description": "贷款产品",
                    "note": "CaseSumNew.loanProduct",
                    "attr": "caseSumNew.loanProduct",
                    "unit": "null",
                    "enumKey": "productType",
                    "paramType": {
                        "note": "String",
                        "operators": [
                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
            {
                "seq": "5",
                "key": "2c9996097a57ad13017a5b0cdea100bf",
                "attribute": {
                    "description": "还款日",
                    "note": "CaseSumNew.paymentDD",
                    "attr": "caseSumNew.paymentDD",
                    "unit": "null",
                    "enumKey": null,
                    "paramType": {
                        "note": "String",
                        "operators": [
                            "com.worldline.collection.workbench.functions.reui.operator.Others",
                            "com.worldline.collection.workbench.functions.reui.operator.StringEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.StringNotEqual",
                            "com.worldline.collection.workbench.functions.reui.operator.Contain",
                            "com.worldline.collection.workbench.functions.reui.operator.NotContain",
                            "com.worldline.collection.workbench.functions.reui.operator.StartWith",
                            "com.worldline.collection.workbench.functions.reui.operator.NotStartWith",
                            "com.worldline.collection.workbench.functions.reui.operator.EndWith",
                            "com.worldline.collection.workbench.functions.reui.operator.NotEndWith",
                            "com.worldline.collection.workbench.functions.reui.operator.StringIn",
                            "com.worldline.collection.workbench.functions.reui.operator.StringNotIn",
                            "com.worldline.collection.workbench.functions.reui.operator.StringMatch"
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
            }
        ],
        "tableName": "2c9996097a57ad13017a5b0cdea100bb",
        "scrolltop": null
    }
})
})

const moveTo = http.post(`${localUrl}/ruleset/edit/move-to`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const rowUp = http.post(`${localUrl}/ruleset/edit/row-up`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const rowDown = http.post(`${localUrl}/ruleset/edit/row-down`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const removeRow = http.post(`${localUrl}/ruleset/edit/remove-row`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const recoverRow = http.post(`${localUrl}/ruleset/edit/recover-row`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const addRow = http.post(`${localUrl}/ruleset/edit/add-row`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const editRow = http.post(`${localUrl}/ruleset/edit/edit-row`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const getEditRowView = http.post(`${localUrl}/ruleset/edit/edit-row-view`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      editRow: {
        row: { key: 'row_1' },
        clientX: '100',
        divY: '200',
        conditionList: [
          {
            conditionDef: { attribute: { note: 'Overdue Days' } },
            selectBox: { htmlForm: '<select>...</select>' },
            inputBox: { htmlForm: '<input type="number"/>', invalidVal: false }
          },
          {
            conditionDef: { attribute: { note: 'PTP Status' } },
            selectBox: { htmlForm: '<select>...</select>' },
            inputBox: { htmlForm: '<input type="text"/>', invalidVal: false }
          },
          {
            conditionDef: { attribute: { note: 'Risk Level' } },
            selectBox: { htmlForm: '<select>...</select>' },
            inputBox: { htmlForm: '<input type="text"/>', invalidVal: false }
          }
        ],
        resultList: [
          {
            resultDef: { note: 'Client Group Code' },
            inputBox: { htmlForm: '<input type="text"/>', invalidVal: false }
          },
          {
            resultDef: { note: 'Due Phase' },
            inputBox: { htmlForm: '<input type="text"/>', invalidVal: false }
          },
          {
            resultDef: { note: 'Task Type' },
            inputBox: { htmlForm: '<input type="text"/>', invalidVal: false }
          }
        ]
      },
      clientX: '100',
      divY: '200'
    }
  });
});

const modifyTableName = http.post(`${localUrl}/ruleset/edit/modify-table-name`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      colSize: '3',
      tableNote: 'Customer Segment Rule Table',
      results: [{ note: 'Client Group Code' }, { note: 'Due Phase' }, { note: 'Task Type' }],
      condDefs: [{ attribute: { note: 'Overdue Days' } }, { attribute: { note: 'PTP Status' } }, { attribute: { note: 'Risk Level' } }],
      condInputs: [],
      resultInputs: [],
      rows: [],
      scrolltop: '0'
    }
  });
});

const copyRow = http.post(`${localUrl}/ruleset/edit/copy-row`, ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      ruleKey: 'calcCustRule',
      ruleType: 'calcCustRule',
      tableName: 'Table_0',
      copyRowKey: 'row_1'
    }
  });
});

export const getViewTableRequest = [getViewTable, moveTo, rowUp, rowDown, removeRow, recoverRow, addRow, editRow, getEditRowView, modifyTableName, copyRow];
