import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';
import { getMockDefaultSmsPhone } from '../common/sms-default-set';
import { getMockDefaultMailingAddress } from '../common/mailing-default-set';

const getCaseInfo = http.get(`${localUrl}/case/query/info/:caseId`, ({ request }) => {
    const url = new URL(request.url);
    const accountId = url.searchParams.get('accountId') || 'ACTFEE866DE7F85B';
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "distributingCaseMap": {
            "collectionName": "",
            "groupName": "CBSG collection manager-1",
            "userId": null,
            "accountId": "ACTFEE866DE7F85B",
            "userName": null,
            "accountIds": "ACTFEE866DE7F85B",
            "contractNum": 1,
            "dueContractNum": 1,
            "custName": "AUTO_TEST_AB2",
            "custPhone": "",
            "handler": "",
            "customerId": "CUST001",
            "cif": "CIF001"
        },
        "dueBasicMap": {
            "inputDate": "2020-02-11 00:00:00.0",
            "overdueDd": 120,
            "termDueDays": null,
            "lastPaidDate": "2021-06-28 00:00:00.0",
            "lastPaidAmt": 1090.75000,
            "totalOdAmt": 189110.10000,
            "odPricipalAmt": 185327.90000,
            "odInterestAmt": 3782.20000,
            "odPenaltyAmt": null,
            "preSettleAmt": null,
            "resideDuePrincipalAmt": null,
            "monthPayPrincipal": 0.00,
            "monthPay": 0.00,
            "repaymentDate": null,
            "inDue": "Y",
            "hisMaxOverdueNums": null,
            "firstPayDate": null,
            "displayFlag": "Y",
            "column6": "M"
        },
        "phoneTemplateList": [],
        "phoneList": [
            {
                "phoneType": null,
                "phone": "8d87123e",
                "creator": "核心",
                "customer_name": "AUTO_TEST_AB2",
                "source": "核心",
                "create_date": null,
                "relation": null
            },
            {
                "create_date": "2021-08-19",
                "phone": "45673",
                "creator": "fj",
                "phoneType": "\r\n\t\t\t\t\t\t\t\t\t\t\t\t家庭电话 Family Phone\r\n\t\t\t\t\t\t\t\t\t\t\t",
                "relation": "Guarantor",
                "source": "催收",
                "customer_name": "yy"
            },
            {
                "phone": "15210966540",
                "creator": "fj",
                "customer_name": "Card customer 9",
                "relation": "Borrower",
                "source": "催收",
                "create_date": "2021-08-23",
                "phoneType": "\r\n\t\t\t\t\t\t\t\t\t\t\t\t手机 Mobile Phone\r\n\t\t\t\t\t\t\t\t\t\t\t"
            }
        ],
        "addressList": [
            {
                "address_detail": "Borrower Address Road 7 room 207",
                "creator": "核心",
                "customer_name": "AUTO_TEST_AB2",
                "id_zone_state": null,
                "create_date": "2021-08-23",
                "source": "核心",
                "relation": "B",
                "id_zone_city": "Manila PH"
            }
        ],
        "wcsEmailList": [
            {
                "id": "1",
                "accountId": "ACTFEE866DE7F85B",
                "bpId": null,
                "bpName": "Card customer 9",
                "bpRole": "Borrower",
                "bpRoleCde": "00003",
                "emailDetail": "邮箱地址",
                "emailTypeCde": "00001",
                "emailSeq": null,
                "msgSource": "WCS",
                "validateInfo": "Y",
                "status": "0",
                "comment": null
            },
            {
                "id": "2",
                "accountId": "ACTFEE866DE7F85B",
                "bpId": null,
                "bpName": "Card customer 9",
                "bpRole": "Borrower",
                "bpRoleCde": "00003",
                "emailDetail": "邮箱地址2",
                "emailTypeCde": "00001",
                "emailSeq": null,
                "msgSource": "WCS",
                "validateInfo": "Y",
                "status": "0",
                "comment": null
            },
            {
                "id": "3",
                "accountId": "ACTFEE866DE7F85B",
                "bpId": null,
                "bpName": "AA",
                "bpRole": "Co.Borrower",
                "bpRoleCde": "00004",
                "emailDetail": "234",
                "emailTypeCde": "00001",
                "emailSeq": null,
                "msgSource": "WCS",
                "validateInfo": "Y",
                "status": "0",
                "comment": null
            }
        ],
        "defaultSms": {
            "contractId": accountId,
            "bpName": "Card customer 9",
            "bpRole": "borrower",
            "bpRoleCde": "00003",
            "isDefault": "Y",
            "defaultPhoneNo": getMockDefaultSmsPhone(accountId),
            "defaultTypeCde": "00003",
            "msgSource": null
        },
        "defaultMailingAddress": {
            "contractId": "ACTFEE866DE7F85B",
            "bpName": "Card customer 9",
            "bpRole": "borrower",
            "bpRoleCde": "00003",
            "isMailingDefault": "Y",
            "defaultAddressDetail": getMockDefaultMailingAddress(accountId),
            "defaultTypeCde": "00003",
            "msgSource": null
        }
    }
});
});

export const caseInfo = [getCaseInfo];
