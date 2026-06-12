import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRuleEditHistory = http.post(`${localUrl}/ruleset/edit/historied-rules`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "ruleType": "CREDIT_SCORING_RULES",
        "rules": [
        {
            "seq": "RiskAssessment_v3.1",
            "ruleSetName": "RiskAssessment",
            "deployMethod": "CI/CD Pipeline",
            "deployTime": "2024-05-20T10:30:00Z",
            "modifyUser": "lisa.chen",
            "approveUser": "michael.j",
            "curRuleSetSeq": "3a888b018b46cd24018b4e7a8f9c00aa"
        },
        {
            "seq": "RiskAssessment_v3.0",
            "ruleSetName": "RiskAssessment",
            "deployMethod": "Manual",
            "deployTime": "2024-03-15T15:00:00Z",
            "modifyUser": "lisa.chen",
            "approveUser": "admin",
            "curRuleSetSeq": "3a888b018b46cd24018b4e7a8f9c0099"
        },
        {
            "seq": "FraudDetection_v1.2",
            "ruleSetName": "FraudDetection",
            "deployTime": "2024-04-01T09:00:00Z",
            "modifyUser": "system.bot",
            "curRuleSetSeq": "4b777c029c55de31029c6f8b9e0d11bb"
        },
        {
            "seq": "LoanOrigination_v1",
            "ruleSetName": "LoanOrigination",
            "deployMethod": "Manual",
            "deployTime": "2023-11-10T18:45:00Z",
            "modifyUser": "admin",
            "approveUser": "admin",
            "curRuleSetSeq": "5c666d03ac44ef4203ac5g7c8d1e22cc"
        },
        {
            "seq": "EligibilityCheck_v1",
            "ruleSetName": "EligibilityCheck",
            "curRuleSetSeq": "6d555e04bd33fg5104bd4h8d9f2f33dd"
        }
        ]
  }
    });
});


export const getRuleEditHistoryRequest = [
  getRuleEditHistory
];
