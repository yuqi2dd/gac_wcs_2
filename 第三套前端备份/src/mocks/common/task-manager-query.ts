import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// /task/manager/query（用于任务详情页权限：operateList / tabPageList）
const queryTaskManager = http.post(`${localUrl}/task/manager/query`, async ({ request }) => {
  const body: any = await request.json().catch(() => ({}));

  return HttpResponse.json({
    code: 200,
    msg: 'OK',
    message: 'OK',
    data: {
      collectionCodes: [
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '30003000',
          COLLECTIONCOMMENT: '',
          APPOINTDAY: '1',
          NAME: 'test',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000010',
          COLLECTIONCOMMENT: 'AR',
          APPOINTDAY: '1',
          NAME: 'Repaid',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000011',
          COLLECTIONCOMMENT: 'BH',
          APPOINTDAY: '1',
          NAME: 'Bad Behavior',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000009',
          COLLECTIONCOMMENT: 'EM',
          APPOINTDAY: '1',
          NAME: 'Emergency',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000017',
          COLLECTIONCOMMENT: 'IFW',
          APPOINTDAY: '1',
          NAME: 'Invalid Phone',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000018',
          COLLECTIONCOMMENT: 'NA',
          APPOINTDAY: '1',
          NAME: 'No Answer',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000022',
          COLLECTIONCOMMENT: 'NAC',
          APPOINTDAY: '1',
          NAME: 'Phone Busy',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000019',
          COLLECTIONCOMMENT: 'NAD',
          APPOINTDAY: '1',
          NAME: 'No Dial Tone',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000023',
          COLLECTIONCOMMENT: 'NAR',
          APPOINTDAY: '1',
          NAME: 'Refused Call',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'N',
          TIMEUNIT: 'd',
          ID: '20000020',
          COLLECTIONCOMMENT: 'NASD',
          APPOINTDAY: '1',
          NAME: 'Not in Service',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'Y',
          TIMEUNIT: 'd',
          ID: '20000007',
          COLLECTIONCOMMENT: 'PTP',
          APPOINTDAY: '1',
          NAME: 'PTP Borrower',
          id: '',
          value: ''
        },
        {
          PTPAMOUNT: 'Y',
          TIMEUNIT: 'd',
          ID: '20000014',
          COLLECTIONCOMMENT: 'PTP1',
          APPOINTDAY: '1',
          NAME: 'PTP OTHER',
          id: '',
          value: ''
        }
      ],
      bdate: '2021-09-01T02:29:31.000+00:00',
      custidnbr: '510211197112202216',
      linkMan: [
        { id: 'CUST', desc_en: 'Co-Borrower', value: 'Co-Borrower', desc_local: '共同借款人' },
        { id: 'CUSTGLO', desc_en: 'Repay Person', value: 'Repay Person', desc_local: '实际还款人' },
        { id: 'CUSTREF', desc_en: 'Garentee', value: 'Garentee', desc_local: '担保人' },
        { id: 'UN', desc_en: 'Borrower', value: 'Borrower', desc_local: '借款人' }
      ],
      linkMethod: [
        { id: 'Company_Phone', desc_en: 'Company Phone', value: 'Company Phone', desc_local: '单位电话' },
        { id: 'Home_Phone', desc_en: 'Home Phone', value: 'Home Phone', desc_local: '家庭电话' },
        { id: 'Cell_Phone', desc_en: 'Cell Phone', value: 'Cell Phone', desc_local: '手机' },
        { id: 'Fax', desc_en: 'Fax', value: 'Fax', desc_local: '传真' },
        { id: 'Other', desc_en: 'Other', value: 'Other', desc_local: '其他联系电话' }
      ],
      queryType: 'taskManagerQuery',
      operateList: [
        { operateCode: 'SMS', operateName: '发送短信处理', operateNameEn: 'SMS Sending', operateScript: '', buttonIcon: 'Letter.png' },
        { operateCode: 'OUTBOUND', operateName: '外访记录添加', operateNameEn: 'Field Visit Log', operateScript: '', buttonIcon: 'user_go.png' },
        { operateCode: 'FLAG', operateName: '案件标识更新', operateNameEn: 'Customer Marker', operateScript: '', buttonIcon: 'cust_info.png' },
        { operateCode: 'ATTACH', operateName: '案件附件管理', operateNameEn: 'Attached Files', operateScript: '', buttonIcon: 'attach.png' },
        { operateCode: 'EXPLITIGA', operateName: '诉讼文书导出', operateNameEn: 'Lawsuit Document', operateScript: '', buttonIcon: 'disk.png' },
        { operateCode: 'DEDUCTION', operateName: '实时划扣申请', operateNameEn: 'D.D. Apply', operateScript: '', buttonIcon: 'user_go.png' },
        { operateCode: 'DELAY_CASE', operateName: '外包延案申请', operateNameEn: 'Agency Extend', operateScript: '', buttonIcon: 'user_go.png' },
        { operateCode: 'STAG_TRANS', operateName: '催收阶段转移', operateNameEn: 'Collection Transfer', operateScript: '', buttonIcon: 'trans.png' },
        { operateCode: 'CLSLITIGA', operateName: '诉讼关闭申请', operateNameEn: 'Lawsuit Quit Apply', operateScript: '', buttonIcon: 'skip.png' },
        { operateCode: 'LETTER', operateName: '信函发送处理', operateNameEn: 'Collection Letter', operateScript: '', buttonIcon: 'Letter.png' },
        { operateCode: 'CUST_INFO', operateName: '客户信息补充', operateNameEn: 'Contact Info Update', operateScript: '', buttonIcon: 'cust_info.png' },
        { operateCode: 'SETTLE', operateName: '提前结清试算', operateNameEn: 'E.T. Apply', operateScript: '', buttonIcon: 'user_go.png' },
        { operateCode: 'TRANS', operateName: '催收任务转发', operateNameEn: 'Task Transfer', operateScript: '', buttonIcon: 'trans.png' },
        { operateCode: 'ASSIST', operateName: '并行催收申请', operateNameEn: 'Paralell Collection', operateScript: '', buttonIcon: 'user_go.png' }
      ],
      rownum: 1,
      accountId: '117092',
      businessDate: '2021-09-01',
      task: {
        taskId: body?.taskId || '0a5f6280e0e3430ca4b62f1bd992ecac',
        taskCategoryId: 'RAMG_01-30',
        taskCategoryName: 'RAMG OD 1-30 Bucket',
        caseId: body?.caseId || '15821905939113346994',
        createTime: '2021-09-01T02:47:33.000+00:00',
        dueTime: null,
        handler: null,
        lastUpdateTime: '2021-09-01T02:47:33.000+00:00',
        closedTime: null,
        taskCategoryIdFrom: null,
        taskCategoryNameFrom: null,
        createType: 'S',
        positionId: 'DIS0000000',
        userId: 'zhangaa',
        isentrustment: 'N',
        status: '0300',
        appointDate: null,
        followUpPs: null,
        closeBy: null,
        startOverdueAmt: 28168.0,
        endOverdueAmt: null,
        startOdPricipalAmt: 560000.0,
        endOdPricipalAmt: null,
        startOverdueDD: 0,
        endOverdueDD: null,
        noFollowupDays: null,
        assignUrl: 'calcPhoneTask',
        caseDeadEndDate: '2026-01-15T16:00:00.000+00:00'
      },
      portfolioType: '0',
      manualTaskFlag: 'S',
      categoryCount: null,
      caseId: body?.caseId || '15821905939113346994',
      collectionCodes2: [
        { actioncode2: 'Bad Behavior', appointday: '1', name: 'Bad Behavior', ptpamount: 'N', id: '20000011', collectioncomment: 'BH', timeunit: 'd', value: 'Bad Behavior' },
        { actioncode2: 'Emergency', appointday: '1', name: 'Emergency', ptpamount: 'N', id: '20000009', collectioncomment: 'EM', timeunit: 'd', value: 'Emergency' },
        { actioncode2: 'Invalid phone', appointday: '1', name: 'Invalid Phone', ptpamount: 'N', id: '20000017', collectioncomment: 'IFW', timeunit: 'd', value: 'Invalid Phone' },
        { actioncode2: 'No Answer', appointday: '1', name: 'No Answer', ptpamount: 'N', id: '20000018', collectioncomment: 'NA', timeunit: 'd', value: 'No Answer' },
        { actioncode2: 'No Dial Tone', appointday: '1', name: 'No Dial Tone', ptpamount: 'N', id: '20000019', collectioncomment: 'NAD', timeunit: 'd', value: 'No Dial Tone' },
        { actioncode2: 'Not in Service', appointday: '1', name: 'Not in Service', ptpamount: 'N', id: '20000020', collectioncomment: 'NASD', timeunit: 'd', value: 'Not in Service' },
        { actioncode2: 'Phone Busy', appointday: '1', name: 'Phone Busy', ptpamount: 'N', id: '20000022', collectioncomment: 'NAC', timeunit: 'd', value: 'Phone Busy' },
        { actioncode2: 'PTP by Borrower', appointday: '1', name: 'PTP Borrower', ptpamount: 'Y', id: '20000007', collectioncomment: 'PTP', timeunit: 'd', value: 'PTP Borrower' },
        { actioncode2: 'PTP by Other', appointday: '1', name: 'PTP OTHER', ptpamount: 'Y', id: '20000014', collectioncomment: 'PTP1', timeunit: 'd', value: 'PTP OTHER' },
        { actioncode2: 'Refused Call', appointday: '1', name: 'Refused Call', ptpamount: 'N', id: '20000023', collectioncomment: 'NAR', timeunit: 'd', value: 'Refused Call' },
        { actioncode2: 'Repaid', appointday: '1', name: 'Repaid', ptpamount: 'N', id: '20000010', collectioncomment: 'AR', timeunit: 'd', value: 'Repaid' },
        { actioncode2: 'test result', appointday: '1', name: 'test', ptpamount: 'N', id: '30003000', collectioncomment: '', timeunit: 'd', value: 'test' }
      ],
      collectionCodes1: [
        { id: 'Field_Visit_Home', value: 'Field_Visit_Home' },
        { id: 'Inbound_Call', value: 'Inbound_Call' },
        { id: 'Manual_SMS', value: 'Manual_SMS' },
        { id: 'Phone_Call', value: 'Phone_Call' }
      ],
      tabPageList: [
        { tabPageCode: 'tab_collectionHistory', tabPageName: '催收记录', tabPageNameEn: 'Collection History', tabPageScript: '催收历史TAB页', tabPageUrl: 'base/caseinfo/viewcollectHS.jsp?objectName=Case&objectEvent=ViewCollectHS', tabPageOrder: 1 },
        { tabPageCode: 'tab_caseInfo', tabPageName: '案件联系信息', tabPageNameEn: 'Case Information', tabPageScript: '案件信息TAB页', tabPageUrl: 'base/caseinfo/ViewCollectionInfo.jsp?objectName=Case&objectEvent=ViewCaseInfo', tabPageOrder: 1 },
        { tabPageCode: 'tab_taskTracing', tabPageName: '催收轨迹', tabPageNameEn: 'Collection Tracing', tabPageScript: '任务轨迹TAB页', tabPageUrl: 'base/caseinfo/taskTracing.jsp?objectName=Supplement&objectEvent=TaskTrajectoryQuery', tabPageOrder: 2 },
        { tabPageCode: 'tab_loanContractInfo', tabPageName: '贷款账户信息', tabPageNameEn: 'Loan Accounts', tabPageScript: '贷款账户信息TAB页', tabPageUrl: 'base/caseinfo/accountFrame.jsp?objectName=ContractDetail&objectEvent=ViewAccountFrame&accountType=loan', tabPageOrder: 3 },
        { tabPageCode: 'tab_customerInfo', tabPageName: '客户信息', tabPageNameEn: 'Customer Info', tabPageScript: '客户信息TAB页', tabPageUrl: 'collection/customer/viewcustomer.jsp?objectName=CustomerView&objectEvent=Query', tabPageOrder: 3 },
        { tabPageCode: 'tab_Transaction', tabPageName: '交易流水', tabPageNameEn: 'Transaction Log', tabPageScript: '交易流水TAB页', tabPageUrl: 'base/caseinfo/transaction.jsp?objectName=Case&objectEvent=ViewTransaction', tabPageOrder: 5 },
        { tabPageCode: 'tab_CustomerCard', tabPageName: '账户卡片信息', tabPageNameEn: 'Credit Card Info', tabPageScript: '客户卡片TAB页', tabPageUrl: 'base/caseinfo/accountCard.jsp?objectName=ContractDetail&objectEvent=ViewAccountFrame', tabPageOrder: 6 },
        { tabPageCode: 'tab_approveInquery', tabPageName: '审批进度', tabPageNameEn: 'Approval Tracking', tabPageScript: '审批进度TAB页', tabPageUrl: 'collection/approveInquery/viewApproveInfo.jsp?objectName=ApproveInfoWebAction&objectEvent=ViewApproveInfo', tabPageOrder: 8 },
        { tabPageCode: 'tab_repaymentPlan', tabPageName: '还款计划', tabPageNameEn: 'Repay Plan', tabPageScript: '还款计划TAB页', tabPageUrl: 'base/caseinfo/repaymentplan.jsp?objectName=RepaymentPlan&objectEvent=ViewPlan', tabPageOrder: 9 },
        { tabPageCode: 'tab_Ddpayment', tabPageName: '扣款流水', tabPageNameEn: 'DD payment History', tabPageScript: '扣款流水TAB页', tabPageUrl: 'base/caseinfo/viewDDpayment.jsp?objectName=Case&objectEvent=ViewDDpayment', tabPageOrder: 10 },
        { tabPageCode: 'tab_litigaInfo', tabPageName: '诉讼信息', tabPageNameEn: 'Litigation Info', tabPageScript: '诉讼信息TAB页', tabPageUrl: 'collection/lawsuit/viewcase.jsp?objectName=LitigaDetail&objectEvent=ViewCase', tabPageOrder: 11 },
        { tabPageCode: 'tab_feeWaiveoff', tabPageName: '费用减免', tabPageNameEn: 'Waive off', tabPageScript: '费用减免TAB页', tabPageUrl: 'base/waiveOff/feeList.jsp?objectName=FeeWaiveoff&objectEvent=WaiveOffList', tabPageOrder: 12 },
        { tabPageCode: 'tab_WriteOffRepmentInfo', tabPageName: '核销后还款', tabPageNameEn: 'Write-Off Process', tabPageScript: '核销后还款TAB页', tabPageUrl: 'base/writeoff/viewWriteoffInfoWithRepay.jsp?objectName=Case&objectEvent=ViewWriteoffinfo', tabPageOrder: 13 },
        { tabPageCode: 'tab_caseFieldReport', tabPageName: '实地报告', tabPageNameEn: 'Field Visit Report', tabPageScript: '实地报告TAB页', tabPageUrl: 'base/caseinfo/fieldTripList.jsp?objectName=Case&objectEvent=FieldTripList', tabPageOrder: 14 },
        { tabPageCode: 'tab_outsourcingInfo', tabPageName: '外包信息', tabPageNameEn: 'Outsourcing', tabPageScript: '外包信息TAB页', tabPageUrl: 'collection/outsorc/outsourcingInfo.jsp?objectName=OutsourcingInfo&objectEvent=ViewInfo', tabPageOrder: 15 },
        { tabPageCode: 'tab_CaseFlag', tabPageName: '案件标识', tabPageNameEn: 'Case Marks', tabPageScript: '案件标识TAB页', tabPageUrl: 'base/caseinfo/viewCaseFlag.jsp?objectName=FlagMaintain&objectEvent=ViewFlag', tabPageOrder: 19 },
        { tabPageCode: 'tab_CustomerAssociation', tabPageName: '关联客户信息', tabPageNameEn: 'Related Customers', tabPageScript: '客户关联设置TAB页', tabPageUrl: 'base/caseinfo/customerAssociatio.jsp?objectName=Supplement&objectEvent=CustomerRelationQuery&accountType=card', tabPageOrder: 20 },
        { tabPageCode: 'tab_paymentLog', tabPageName: '还款流水', tabPageNameEn: 'Payment Log', tabPageScript: '还款流水TAB页', tabPageUrl: '', tabPageOrder: 10 },
        { tabPageCode: 'tab_callRecords', tabPageName: '通话记录', tabPageNameEn: 'Call Records', tabPageScript: '通话记录TAB页', tabPageUrl: '', tabPageOrder: 21 }
      ],
      taskCategoryId: body?.taskCategoryId || '510211197112202216',
      taskId: body?.taskId || '0a5f6280e0e3430ca4b62f1bd992ecac',
      taskCategory: {
        taskCategoryId: 'RAMG_01-30',
        caseTypeId: 'OTHER-BOWL',
        taskCategoryNameCn: 'RAMG OD 1-30 Bucket',
        taskCategoryNameEn: 'RAMG OD 1-30 Bucket',
        hangupFlag: 'N',
        assignMethod: 'USER',
        assignStrategy: 'COUNTAMOUNTBALANCE',
        hand: '',
        isSysCategory: 'N',
        assignUrl: null,
        contentTemplates: [],
        caseDeadEndDate: null
      }
    }
  });
});

export const taskManagerQuery = [queryTaskManager];
