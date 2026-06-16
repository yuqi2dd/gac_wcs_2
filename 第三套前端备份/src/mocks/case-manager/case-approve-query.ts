import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getCaseApproveList = http.get(`${localUrl}/process/query`, ({ request }) => {
      return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "taskList": {
            "procDefMap": {
                "WAIVEOFF_OVDUE": {
                    "procDefKey": "WAIVEOFF_OVDUE",
                    "procDefNameCn": "Overdue Interest Waive Off",
                    "procDefNameEn": "Overdue Interest Waive Off",
                    "procDefDesc": "逾期利息减免审批流程",
                    "approveUrl": "base/waiveOff/rentalOverInstApprove.jsp?objectName=FeeWaiveoff&objectEvent=PreOvdueApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-WAIVE-OVDUE",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "发起申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010102",
                            "apprUserId": "zx"
                        },
                        {
                            "nodeDefKey": "APPROVAL-WAIVE-OVDUE",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": null,
                            "apprUserId": null
                        }
                    ]
                },
                "AGENT_RATE": {
                    "procDefKey": "AGENT_RATE",
                    "procDefNameCn": "Agent Rate",
                    "procDefNameEn": "Agent Rate",
                    "procDefDesc": "费率修改审批流程",
                    "approveUrl": "base/agentrate/agentRateApprove.jsp?objectName=AgentRate&objectEvent=PreAgentRateApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-AGENT-RATE",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "发起申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT9000999",
                            "apprUserId": "fj"
                        },
                        {
                            "nodeDefKey": "APPROVA1-AGENT-RATE",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010101",
                            "apprUserId": "zhangbb"
                        }
                    ]
                },
                "TRANSMIT_CASE": {
                    "procDefKey": "TRANSMIT_CASE",
                    "procDefNameCn": "Transmit Case",
                    "procDefNameEn": "Transmit Case",
                    "procDefDesc": "转派审批流程",
                    "approveUrl": "base/task/reassign/transmitCaseApprove.jsp?objectName=ReassignTask&objectEvent=PreTransmitCaseApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-TRANS-CASE",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "发起申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010102",
                            "apprUserId": "zx"
                        },
                        {
                            "nodeDefKey": "APPROVA1-TRANS-CASE",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": null,
                            "apprUserId": null
                        }
                    ]
                },
                "DELAY_CASE": {
                    "procDefKey": "DELAY_CASE",
                    "procDefNameCn": "Delay Case",
                    "procDefNameEn": "Delay Case",
                    "procDefDesc": "延案审批流程",
                    "approveUrl": "collection/outsorc/delayCaseApprove.jsp?objectName=OutCaseDefer&objectEvent=PreDelayCaseApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLYDELAY-CASE",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "发起申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010102",
                            "apprUserId": "zx"
                        },
                        {
                            "nodeDefKey": "APPROVA1-DELAY-CASE",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": null,
                            "apprUserId": null
                        }
                    ]
                },
                "STAGE_TRAN": {
                    "procDefKey": "STAGE_TRAN",
                    "procDefNameCn": "Stage Transfer",
                    "procDefNameEn": "Stage Transfer",
                    "procDefDesc": "转阶段审批流程",
                    "approveUrl": "base/task/stagetransferAppr.jsp?objectName=StageTransfer&objectEvent=PreApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-STAGE",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "转阶段申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010102",
                            "apprUserId": "zx"
                        },
                        {
                            "nodeDefKey": "APPROVAL-STAGE",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": null,
                            "apprUserId": null
                        }
                    ]
                },
                "WAIVEOFF_RENT": {
                    "procDefKey": "WAIVEOFF_RENT",
                    "procDefNameCn": "Rental Interest Waive Off",
                    "procDefNameEn": "Rental Interest Waive Off",
                    "procDefDesc": "月供利息减免审批流程",
                    "approveUrl": "base/waiveOff/rentalInstApprove.jsp?objectName=FeeWaiveoff&objectEvent=PreRentApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-WAIVE-RENT",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "发起申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010102",
                            "apprUserId": "zx"
                        },
                        {
                            "nodeDefKey": "APPROVAL-WAIVE-RENT",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": null,
                            "apprUserId": null
                        }
                    ]
                },
                "WAIVE_BATCH": {
                    "procDefKey": "WAIVE_BATCH",
                    "procDefNameCn": "Batch Waiver",
                    "procDefNameEn": "Batch Waiver",
                    "procDefDesc": "批量减免审批流程",
                    "approveUrl": "base/waiveOff/batchWaiverApprove.jsp?objectName=FeeWaiveoff&objectEvent=PreBatchWaiverApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-WAIVE-BATCH",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "批量减免申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010102",
                            "apprUserId": "zx"
                        },
                        {
                            "nodeDefKey": "APPROVA1-WAIVE-BATCH",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": null,
                            "apprUserId": null
                        }
                    ]
                },
                "LITIGA_CLOSE": {
                    "procDefKey": "LITIGA_CLOSE",
                    "procDefNameCn": "Litigation Case Close",
                    "procDefNameEn": "Litigation Case Close",
                    "procDefDesc": "诉讼关闭审批流程",
                    "approveUrl": "collection/litiga/litiCloseAppr.jsp?objectName=LitigaCaseQuit&objectEvent=PreApprLitiClose",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-LITI-CLOSE",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "诉讼关闭申请",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT1010102",
                            "apprUserId": "zx"
                        },
                        {
                            "nodeDefKey": "APPROVAL-LITI-CLOSE",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": null,
                            "apprUserId": null
                        }
                    ]
                },
                "WAIVEOFF_FEE": {
                    "procDefKey": "WAIVEOFF_FEE",
                    "procDefNameCn": "Fees Waive Off",
                    "procDefNameEn": "Fees Waive Off",
                    "procDefDesc": "费用减免审批流程",
                    "approveUrl": "base/waiveOff/waiveOffApprove.jsp?objectName=FeeWaiveoff&objectEvent=PreFeeApprove",
                    "nodeList": [
                        {
                            "nodeDefKey": "APPLY-WAIVE-FEE",
                            "nodeDefNameCn": "Apply",
                            "nodeDefNameEn": "Apply",
                            "nodeSort": 1,
                            "nodeDefDesc": "发起申请",
                            "nodePrivilege": null,
                            "apprPositionId": "VIVOCONALL",
                            "apprUserId": ""
                        },
                        {
                            "nodeDefKey": "APPROVA1-WAIVE-FEE",
                            "nodeDefNameCn": "Approve1",
                            "nodeDefNameEn": "Approve1",
                            "nodeSort": 2,
                            "nodeDefDesc": "Approve1",
                            "nodePrivilege": null,
                            "apprPositionId": "OUT0000000",
                            "apprUserId": "CharlesSantiago"
                        }
                    ]
                }
            },    
            "items": [
                {
                    "proc_inst_id": "837b72215deb45eab462ad8fafb7edc7",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "waiveoff-approve",
                    "title": "费用减免审批流程",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-14T09:10:11.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-14T09:10:19.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                },
                {
                    "proc_inst_id": "9e54edcb4acb4f98be6ad26cf7445f09",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "agentRate-approve",
                    "title": "外包费率调整申请",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-12T08:49:23.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-12T08:49:38.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "memo test",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                },
                {
                    "proc_inst_id": "0edd6cad20274e1ba7370602739e14fb",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "stageTransfer-approve",
                    "title": "转阶段申请",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-11T08:42:38.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-11T08:44:52.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                },
                {
                    "proc_inst_id": "561eaf7698ac40fd9379361aca9bdb25",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "delayCase-approve",
                    "title": "延案审批",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-11T08:29:01.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-11T08:41:26.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                },
                {
                    "proc_inst_id": "561eaf7698ac40fd9379361aca9bdb25",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "transmitCase-approve",
                    "title": "转派审批",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-11T08:29:01.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-11T08:41:26.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                },
                {
                    "proc_inst_id": "561eaf7698ac40fd9379361aca9bdb25",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "rentalOverInst-approve",
                    "title": "逾期利息减免审批",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-11T08:29:01.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-11T08:41:26.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                },
                {
                    "proc_inst_id": "561eaf7698ac40fd9379361aca9bdb25",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "rentalInst-approve",
                    "title": "月供利息减免审批",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-11T08:29:01.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-11T08:41:26.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                },
                {
                    "proc_inst_id": "561eaf7698ac40fd9379361aca9bdb25",
                    "proc_def_key": "TRANSMIT_CASE",
                    "curr_node_def_key": "APPROVA1-TRANS-CASE",
                    "approve_url": "batchwaive-approve",
                    "title": "批量减免审批",
                    "case_id": "111",
                    "account_id": "abc123",
                    "current_user_id": "zhangaa",
                    "status": "0",
                    "create_date": "2031-03-11T08:29:01.000+00:00",
                    "apply_man": "zhangaa",
                    "last_approve_date": "2031-03-11T08:41:26.000+00:00",
                    "current_position": "VIVO000000",
                    "memo": "",
                    "institute": null,
                    "user_name_cn": "zhangaa"
                }
            ],
            "total": 4,
            "page": 1,
            "size": 10,
            "pages": 1,
            "first": true,
            "last": true
        }
    }
});
});


export const caseApproveQuery = [getCaseApproveList];
