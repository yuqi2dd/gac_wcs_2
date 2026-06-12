import { http, HttpResponse } from 'msw';

const getWaiveOffAttachment= http.get(
    /\/waiveoff\/attachment(\?.*)?$/,
    () => {
  return HttpResponse.json({
    "code": 200,
    "message": "附件列表获取成功",
    "data": [
        {
        "atmtType": "减免申请表",
        "annexRemarks": "客户张三提交的费用减免申请，请尽快审核。",
        "uploadUserId": "zhangsan_cs",
        "uploadingUserGroup": "客服一组",
        "uploadTime": "2024-05-21T09:15:30Z",
        "fileName": "FeeWaiveOff_Application_ZhangSan.pdf"
        },
        {
        "atmtType": "相关合同",
        "annexRemarks": "合同编号 C2023-A88, 补充条款见第5页。",
        "uploadUserId": "wang_legal",
        "uploadingUserGroup": "法务部",
        "uploadTime": "2024-05-20T16:45:10Z",
        "fileName": "Contract_C2023-A88_Scanned.pdf"
        },
        {
        "atmtType": "身份证明文件",
        "annexRemarks": "申请人身份证正反面扫描件。",
        "uploadUserId": "zhangsan_cs",
        "uploadingUserGroup": "客服一组",
        "uploadTime": "2024-05-21T09:16:05Z",
        "fileName": "ID_Scan_Front_Back.jpg"
        }
    ]
    });
});


export const getWaiveOffAttachmentRequest = [getWaiveOffAttachment];