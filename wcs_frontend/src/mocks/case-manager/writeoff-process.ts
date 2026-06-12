// GET： {{domain}}/case/query/writeoff/view/16052512261417237989

// resp:
// {
//     "code": 200,
//     "message": "OK",
//     "data": {
//         "caseId": "16052512261417237989",
//         "writeoffsHisMap": {},
//         "writeoffs": {
//             "writeoffId": "402848ff7a6140a2017a6140eec70008",
//             "caseId": "16052512261417237989",
//             "accountId": "ACTF6DF5802A0A72",
//             "accountNo": "ACTF6DF5802A0A72",
//             "customername": "Card customer 16",
//             "writeOffFlag": "Y",
//             "cmswriteoffdate": null,
//             "ncaWriteoffFlag": "N",
//             "remark": "<?xml version=\"1.0\" encoding=\"GB2312\"?>\r\n<rule package=\"outDistCase\">\r\n\t<entitys>\r\n\t\t<entity note=\"collectionCaseInfo\" cls=\"workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper\" alias=\"caseSumNew\">\r\n\t\t\t<attribute attr=\"caseSumNew.stateCde\" note=\"stateCde\" description=\"\" unit=\"null\" enumKey=\"stateCodeList\" />\r\n\t\t\t<attribute attr=\"caseSumNew.cityCde\" note=\"cityName\" description=\"\" unit=\"null\" enumKey=\"cityInfoList\" />\r\n\t\t\t<attribute attr=\"caseSumNew.regionCde\" note=\"cityRegionCode\" description=\"\" unit=\"null\" enumKey=\"cityRegionList\" />\r\n\t\t\t<!-- <attribute attr=\"caseSumNew.lastHand\" note=\"lastHand\" description=\"\" unit=\"null\" enumKey=\"\" /> -->\r\n\t\t\t<attribute attr=\"caseSumNew.overdueDD\" note=\"overdueDD\" description=\"\" unit=\"null\" enumKey=\"\" />\r\n            <attribute attr=\"caseSumNew.loanProduct\" note=\"CaseSumNew.loanProduct\" description=\"\" unit=\"null\" enumKey=\"productType\" />\r\n            <attribute attr=\"caseSumNew.paymentDD\" note=\"CaseSumNew.paymentDD\" description=\"\" unit=\"null\" />\r\n\r\n\t\t</entity>\r\n\t</entitys>\r\n\t<resultDefs>\r\n\t\t<resultDef key=\"1\" seq=\"1\" note=\"taskType\" description=\"\" unit=\"null\" enumKey=\"ruleTaskType\">\r\n\t\t\t<script><![CDATA[caseSumNew.setTaskType(\"@param\");]]></script>\r\n\t\t</resultDef>\r\n\t</resultDefs>\r\n</rule>\r\n",
//             "cmsremark": null,
//             "updatetime": null,
//             "userid": null,
//             "cmsPackagePrincipal": null,
//             "cmsPackageInterest": null,
//             "cmsPackageCharge": null,
//             "packagePrincipal": null,
//             "packageInterest": null,
//             "packageCharge": null,
//             "wcsInterest": null,
//             "wcsCharge": null,
//             "status": "4",
//             "applyDate": "2021-06-28T08:48:03.000+00:00",
//             "checkTime": null,
//             "checkMan": null,
//             "applyPricipal": null,
//             "applyInterest": null,
//             "applyPenalty": null,
//             "applyCharge": null,
//             "approvedDate": null,
//             "parkingFee": null,
//             "rejectReason": null,
//             "ncaWriteoffDate": "2021-09-01T07:10:12.000+00:00"
//         },
//         "repayList": []
//     }
// }