import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';
const getAgentRateApprove = http.get(`${localUrl}/agentrate/agentRateApproveList`, ({ request }) => {
  const url = new URL(request.url);
  const procInstId = url.searchParams.get('procInstId');
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "procInst": {
        "procInstId": "AR20240521001",
        "institute": "华南大区销售部",
        "applyMan": "张三 (Zhang San)",
        "memo": "根据2024年第一季度业绩，申请为以下优秀代理商调整费率，以提高其积极性。详情请见附件。",
        "status": "0"
      },
      "lastApprove": [
        {
          "userId": "manager_wang",
          "userNameI18N": "王经理 (Manager Wang)"
        },
        {
          "userId": "director_li",
          "userNameI18N": "李总监 (Director Li)"
        },
        {
          "userId": "vp_chen",
          "userNameI18N": "陈副总裁 (VP Chen)"
        }
      ],
      "agent_rate": [
        {
          "agent_id": "AG001",
          "agent_name": "金牌代理有限公司",
          "rate_first": "8.00",
          "rate_second": "7.50",
          "rate_third": "7.00",
          "rate_four": "6.50",
          "rate_five": "6.00",
          "rate_six": null,
          "rate_seven": null,
          "rate_eight": null
        },
        {
          "agent_id": "AG007",
          "agent_name": "卓越合作伙伴",
          "rate_first": "8.20",
          "rate_second": "7.80",
          "rate_third": "7.20",
          "rate_four": "6.80",
          "rate_five": "6.20",
          "rate_six": "6.00",
          "rate_seven": "5.50",
          "rate_eight": "5.00"
        }
      ],
      "agent_rate_app": [
        {
          "agent_id": "AG001",
          "agent_name": "金牌代理有限公司",
          "rate_first": "8.50",
          "rate_second": "8.00",
          "rate_third": "7.50",
          "rate_four": "7.00",
          "rate_five": "6.50",
          "rate_six": null,
          "rate_seven": null,
          "rate_eight": null
        },
        {
          "agent_id": "AG007",
          "agent_name": "卓越合作伙伴",
          "rate_first": "8.50",
          "rate_second": "8.20",
          "rate_third": "7.50",
          "rate_four": "7.00",
          "rate_five": "6.50",
          "rate_six": "6.20",
          "rate_seven": "5.80",
          "rate_eight": "5.20"
        }
      ],
      "traceList": [
        {
          "nodeDefName": "申请提交",
          "userNameCn": "张三 (Zhang San)",
          "handleTime": "2024-05-20 10:30:15",
          "comments": "年度优秀代理费率调整申请。"
        },
        {
          "nodeDefName": "部门主管审批",
          "userNameCn": "赵四 (Zhao Si)",
          "handleTime": "2024-05-21 09:15:40",
          "comments": "情况属实，同意调整，已转交上级审批。"
        }
      ]
    }
    });
});

const submitApproval = http.post(`${localUrl}/AgentRate/AgentRateApprove`, async ({ request }) => {
  const receivedPayload = await request.json();
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);

const submitReject = http.post(`${localUrl}/AgentRate/AgetRateReject`, async ({ request }) => {
  const receivedPayload = await request.json();
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);


export const getAgentRateApproveRequest = [
  getAgentRateApprove,
  submitApproval,
  submitReject
];
