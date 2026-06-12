import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRuleEditCondition = http.post(`${localUrl}/ruleset/edit/table-condition-def`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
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
                ],
                "alias": "caseSumNew"
            }
        ],
        "tableNote": "1",
        "ruleType": "calcCustRule",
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
            }
        ],
        "tableName": "2c9996097a57ad13017a5b0cdea100bb"
    }
})
})

const getRuleAddCondition = http.post(`${localUrl}/ruleset/edit/add-condition-def`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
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
                ],
                "alias": "caseSumNew"
            }
        ],
        "tableNote": "1",
        "ruleType": "calcCustRule",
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
            }
        ],
        "tableName": "2c9996097a57ad13017a5b0cdea100bb"
    }
})
})

const getRuleDeleteCondition = http.post(`${localUrl}/ruleset/edit/remove-condition-def`, ({ request })=> {
    return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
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
                ],
                "alias": "caseSumNew"
            }
        ],
        "tableNote": "1",
        "ruleType": "calcCustRule",
        "condDefs": [
            {
                "seq": "2",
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
            }
        ],
        "tableName": "2c9996097a57ad13017a5b0cdea100bb"
    }
})
})

const getRuleConditionUp = http.post(`${localUrl}/ruleset/edit/condition-def-up`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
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
                ],
                "alias": "caseSumNew"
            }
        ],
        "tableNote": "1",
        "ruleType": "calcCustRule",
        "condDefs": [
            {
                "seq": "2",
                "key": "2c9996097a57ad13017a5b0cdea100be",
                "attribute": {
                    "description": "是否承诺还款状态",
                    "note": "ruleWrapper.ptpStatus2",
                    "attr": "caseSumNew.ptpStatus2",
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
                "seq": "1",
                "key": "2c9996097a57ad13017a5b0cdea100be",
                "attribute": {
                    "description": "是否承诺还款状态",
                    "note": "ruleWrapper.ptpStatus1",
                    "attr": "caseSumNew.ptpStatus1",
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
            }
        ],
        "tableName": "2c9996097a57ad13017a5b0cdea100bb"
    }
})
})

const getRuleConditionDown = http.post(`${localUrl}/ruleset/edit/condition-def-down`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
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
                ],
                "alias": "caseSumNew"
            }
        ],
        "tableNote": "1",
        "ruleType": "calcCustRule",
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
            }
        ],
        "tableName": "2c9996097a57ad13017a5b0cdea100bb"
    }
})
})
export const getRuleEditConditionRequest = [
  getRuleEditCondition,
  getRuleAddCondition,
  getRuleDeleteCondition,
  getRuleConditionUp,
  getRuleConditionDown
];



