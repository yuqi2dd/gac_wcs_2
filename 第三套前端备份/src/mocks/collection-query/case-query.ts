import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getCaseQueryList = http.post(`${localUrl}/telecasequery/doquery`, () => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "items": [
            {
                "caseId": "16052512261426130260",
                "customerName": "Card customer 8",
                "accountId": "ACTFEFD123C47E6F",
                "overdueDD": 1,
                "totalOdAmt": 31329.57,
                "clientGroupCode": null,
                "riskScore": "M",
                "riskLevel": "M",
                "caseDuePhase": "M1"
            },
            {
                "caseId": "16052512261421779498",
                "customerName": "Card customer 12",
                "accountId": "ACTFD59D0726A837",
                "overdueDD": 1,
                "totalOdAmt": 42743.00,
                "clientGroupCode": "00001",
                "riskScore": "M",
                "riskLevel": "M",
                "caseDuePhase": "M1"
            },
            {
                "caseId": "16052512261428337214",
                "customerName": "Card customer 14",
                "accountId": "ACTF9F1031736B29",
                "overdueDD": 1,
                "totalOdAmt": 25901.95,
                "clientGroupCode": "00071",
                "riskScore": "M",
                "riskLevel": "M",
                "caseDuePhase": "M1"
            },
            {
                "caseId": "16052512261423198043",
                "customerName": "Card customer 15",
                "accountId": "ACTF9CA0DB040889",
                "overdueDD": 1,
                "totalOdAmt": 7136.45,
                "clientGroupCode": null,
                "riskScore": "90",
                "riskLevel": "M",
                "caseDuePhase": "M1"
            },
            {
                "caseId": "15821905938814653632",
                "customerName": "Customer HSL2",
                "accountId": "100354",
                "overdueDD": 1,
                "totalOdAmt": 64325.18,
                "clientGroupCode": null,
                "riskScore": "90",
                "riskLevel": "M",
                "caseDuePhase": "M1"
            },
            {
                "caseId": "15821905938793626810",
                "customerName": "Customer HSL1",
                "accountId": "100250",
                "overdueDD": 1,
                "totalOdAmt": 20272.31,
                "clientGroupCode": null,
                "riskScore": "M",
                "riskLevel": "M",
                "caseDuePhase": "M1"
            }
        ],
        "total": 6,
        "page": 1,
        "size": 10,
        "pages": 1,
        "first": true,
        "last": true
    }
  });
});


export const caseQuery = [getCaseQueryList];
