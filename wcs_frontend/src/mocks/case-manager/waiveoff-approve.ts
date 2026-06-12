import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getWaiveOffApprove = http.get(`${localUrl}/waiveoff/waiveOffApprove`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "overMaxWaiveAmt": "N",
      "caseSum": "案件金额总计",

      // 案件详情数组 (通常只有一条记录)
      "waiveOff": [
        {
          "procInstId": "pi-uuid-12345",
          "id": "wo-id-67890",
          "fileId": "file-uuid-abcde",
          "caseId": "CASE-2024-007",
          "waive_type": "1",
          "waive_percent": "50",
          "totalWaive": "7350.00"
        }
      ],

      // 费用详情数组
      "chargeFee": [
        {
          "account_id": "ACC0012345",
          "principle_overdue_amt": "10000.00",
          "interest_overdue_amt": "500.00",
          "column19": "150.00", 
          "overdue_total_amt": "10650.00",
          "total_remaining_amount": "25000.00",
          "waive_pricipal_amt": "5000.00",
          "waive_interest_amt": "100.00",
          "waive_charge_amt": "50.00"
        },
        {
          "account_id": "ACC0067890",
          "principle_overdue_amt": "10000.00",
          "interest_overdue_amt": "800.00",
          "column19": "200.00",
          "overdue_total_amt": "11000.00",
          "total_remaining_amount": "18000.00",
          "waive_pricipal_amt": "2000.00",
          "waive_interest_amt": "150.00",
          "waive_charge_amt": "50.00"
        }
      ],
      
      // 审批历史记录
      "traceList": [
        {
          "nodeDefName": "提交申请",
          "userNameCn": "张三",
          "handleTime": "2024-05-10 09:30:00",
          "comments": "提交减免申请，请主管审批。"
        },
        {
          "nodeDefName": "主管审批",
          "userNameCn": "李四",
          "handleTime": "2024-05-10 14:00:00",
          "comments": "同意，情况属实。客户历史还款记录良好，转交经理审批。"
        },
        {
          "nodeDefName": "经理审批",
          "userNameCn": null, // 当前待处理节点，处理人为空
          "handleTime": null, // 处理时间为空
          "comments": null // 意见为空
        }
      ],

      // 下一审批人列表 (用于表单下拉框)
      "userList": [
        {
          "userId": "wangwu",
          "userNameI18N": "王五 (Wang Wu)"
        },
        {
          "userId": "zhaoliu",
          "userNameI18N": "赵六 (Zhao Liu)"
        }
      ],
      "procInst": {
        "institute": "上海分公司催收部",
        "applyMan": "张三 (Zhang San)",
        "memo": "客户因疫情影响，收入锐减，表达了强烈的还款意愿但能力有限，申请部分本金减免以尽快结清。",
        "status": "0"
      }
    }
    });
});


export const getWaiveOffApproveRequest = [getWaiveOffApprove];