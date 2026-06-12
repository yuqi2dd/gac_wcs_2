import { http, passthrough } from 'msw';

import { department } from './business/department';
import { login, ExternalLogin, ExternalLogout} from './business/login';
import { menu } from './business/menu';
import { other } from './business/other';
import { role } from './business/role';
import { user } from './business/user';
import { home } from './business/home';
import { caseQuery } from './collection-query/case-query';
import { accountQuery } from './collection-query/account-query';
import { caseInfo } from './collection-query/case-info';
import { MockReportDataView } from './reports/report-data-view';
import { customerInfo } from './collection-query/customer-info';
import { loanAccount } from './collection-query/loan-account';
import { collectionHistory } from './collection-query/collection-history';
import { taskQuery } from './collection-query/task-query';
import { taskDispatching } from './collection-monitor/task-dispatching';
import { progressTrendMock } from './collection-monitor/progress-trend';
import { userTaskMonitorMock } from './collection-monitor/user-task-monitor';
import { taskStatistics } from './collection-monitor/task-statistics';
import { claimNewTaskRequest } from './case-manager/claim-new-task';
import { caseApproveQuery } from './case-manager/case-approve-query';
import { myCollectionTaskQuery } from './case-manager/my-collection-task-query';
import { getFeeWaiveOffListRequest } from './case-manager/waive-off/waiveoff-feelist';
import { getPreFeeWaiveOffRequest } from './case-manager/waive-off/re-waiveoff-apply';
import { getWaiveOffAttachmentRequest } from './case-manager/waive-off/waiveoff-attachment';
import { getOutsoureInfoRequest } from './case-manager/report-outsource';
import { ddPayment } from './case-manager/dd-payment';
import { litigationInfo } from './case-manager/litigation-info';
import { transactionLog } from './case-manager/transaction-log-mock';
import { approveTracking } from './case-manager/approve-tracking';
import { accountCard } from './case-manager/account-card';
import { getWriteoffInfoRequest } from './case-manager/writeoff-info';
import { getRelatedCustomersLListRequest } from './case-manager/related-customers-list';
import { getRepaymentPlanRequest } from './case-manager/repayment-plan';
import { caseTag } from './case-manager/case-tag';
import { caseEntrustmentHandling } from './case-manager/case-entrustment-handling';
import { sms } from './common/sms';
import { fieldVisitLog } from './common/field-visit-log';
import { actionCollection } from './common/action-collection';
import { taskManagerQuery } from './common/task-manager-query';
import { stageTransfer } from './common/stage-transfer';
import { taskParallelApply } from './common/task-parallel-apply';
import { taskQueueTransfer } from './common/task-queue-transfer';
import { operationLink } from './common/operation-link';
import { tabPageLink } from './common/tab-page-link';
import { getWaiveOffApproveRequest } from './case-manager/waiveoff-approve';
import { getWaiveOffApproveFinishRequest } from './case-manager/waiveoff-approve-finish';
import { customerInfo as customerInfoCommon } from './common/customer-info';
import { etApply } from './common/et-apply';
import { smsDefaultSet } from './common/sms-default-set';
import { mailingDefaultSet } from './common/mailing-default-set';
import { getAgentRateApproveRequest } from './case-manager/agent-rate-approve';
import { getStageTransferApproveRequest } from './case-manager/stageTransfer-approve';
import { getdelaycaseApproveRequest } from './case-manager/delayCase-approve';
import { gettransmitcaseApproveRequest } from './case-manager/transmitCase-approve';
import { getrentalOverInstApproveRequest } from './case-manager/rentalOverInst-approve';
import { getrentalInstApproveListRequest } from './case-manager/rentalInst-approve';
import { getbatchwaiveApproveListRequest } from './case-manager/batchwaive-approve';
import { taskCategory } from './base/task-category';
// import { collectionQueryApi } from './collection-query/collection-query-api'; // CTBCLH-84: 已连接真实后端，禁用 mock
// import { dashboardApi } from './dashboard/dashboard-api'; // CTBCLH-85: 已连接真实后端，禁用 mock
import { getRuleQueryListRequest } from './rule-manager/rule-query';
import { getRuleDetailViewRequest } from './rule-manager/rule-detail-view';
import { getRuleTableViewRequest } from './rule-manager/rule-table-view';
import { getSmsRuleListRequest } from './rule-manager/sms-rule';
import { getLetterRuleListRequest } from './rule-manager/letter-rule';
import { modelAdmin } from './system-admin/model-admin';
import { roleModel } from './system/role-model';
import { categoryPosition } from './system/category-position';
import { MockReportEntity } from './reports/report-entity';
import { MockReportType } from './reports/report-type';
import { MockReportCategory } from './reports/report-category';
import { MockReportAcessControl } from './reports/report-access-control';
import { getRuleEditDetailRequest } from './rule-manager/rule-edit-detail';
import { getRuleTestScriptListRequest } from './rule-manager/rule-test-script';
import { getRuleEditHistoryRequest } from './rule-manager/rule-edit-history';
import { getRuleEditConditionRequest } from './rule-manager/rule-edit-condition';
import { getViewTableRequest } from './rule-manager/rule-edit-table';
import { getRuleImportFileRequest } from './rule-manager/rule-import-file';
import { getRuleApproveListRequest } from './rule-manager/rule-approve';
import { getRuleApproveDetailListRequest } from './rule-manager/rule-approve-detail';
import { MockReportDefine } from './reports/report-define';
import { systemParam } from './system-admin/system-param';
import { processDefinition } from './system-admin/process-definition';
import { batchJobMonitor } from './batch/batch-job-monitor';

export const handlers = [
  //login, // 登陆
  //...menu, // 菜单
  //...role, // 角色列表
  //...user, // 用户列表
  // ...department, // 部门
  // ...other, // 其他
  //...home,
  //...batchJobMonitor,
  //...accountQuery, // 账户查询
  // ...caseQuery, // 案件查询
  ...caseInfo, // 案件信息（E2E 测试需要：CaseView 初始化依赖此 mock 获取 customerId）
  // ...customerInfo, // 客户信息
  //...loanAccount, // 贷款账户信息
  // ...collectionHistory, // 催收历史
  //...taskQuery, // 催收任务查询
  // ...taskDispatching, // 催收任务分布
  // ...taskStatistics, // 催收任务统计
  ...progressTrendMock, // 实时催收趋势
  ...userTaskMonitorMock, // 实时催款查看
  // ...claimNewTaskRequest, // 认领新任务请求
  // ...caseApproveQuery, // 流程审批查询
  // ...myCollectionTaskQuery, // 任务查询
  //...caseEntrustmentHandling, // 代管案件处理
  // ...getFeeWaiveOffListRequest, // 减免费用列表
  // ...getPreFeeWaiveOffRequest, // 减免预申请
  // ...getWaiveOffAttachmentRequest, // 减免附件信息
  // ...getWriteoffInfoRequest, //核销后信息查看
  // ...getOutsoureInfoRequest, // 外包信息
  // ...getWaiveOffApproveFinishRequest, // 核销审批完成
  // ...getRelatedCustomersLListRequest, // 关联客户列表
  // ...getWaiveOffApproveRequest, // 核销审批信息
  // ...getAgentRateApproveRequest, // 代理费率审批
  // ...getStageTransferApproveRequest, // 转阶段审批
  // ...getdelaycaseApproveRequest, // 延期案件审批
  // ...gettransmitcaseApproveRequest, // 移交案件审批
  // ...getrentalOverInstApproveRequest, // 逾期利息减免审批
  // ...getrentalInstApproveListRequest, // 月供利息减免审批
  // ...getbatchwaiveApproveListRequest, // 批量减免审批
  // ...ddPayment, // 扣款流水
  // ...getRepaymentPlanRequest, //还款计划
  // ...litigationInfo, // 诉讼信息
  // ...transactionLog, // 交易流水
  // ...approveTracking, // 审批进度
  // ...accountCard, // 账户卡片
  // ...caseTag, // 案件标识
  // ...sms, // 短信发送
  // ...smsDefaultSet, // 默认短信号码设置（查询/保存）
  // ...mailingDefaultSet, // 默认邮寄地址设置（查询/保存）
  // ...fieldVisitLog, // 外访记录
  // ...taskManagerQuery, // 任务处理权限（operateList/tabPageList）
  // ...actionCollection, // 行动记录保存
  // ...stageTransfer, // 转阶段
  // ...taskParallelApply, // 并行催收申请
  // ...taskQueueTransfer, // 转队列
  // ...operationLink, // 功能按钮配置列表
  // ...tabPageLink, // 案件Tab页配置列表
  //...categoryPosition, // 队列岗位权重
  // ...customerInfoCommon, // 客户信息弹窗
  // ...etApply, // 提前结清试算
  // ...taskCategory, // 任务队列下拉选项
  // ...getRuleQueryListRequest, // 规则查询列表
  // ...getRuleDetailViewRequest, // 规则查询详情
  // ...getRuleTableViewRequest, // 规则查询表格数据
  // ...getRuleEditDetailRequest, // 规则编辑详情
  // ...getRuleTestScriptListRequest, //规则测试脚本
  // ...getRuleEditHistoryRequest,//规则编辑历史
  // ...getRuleEditConditionRequest, //规则编辑条件列
  // ...getViewTableRequest, // 规则编辑表格数据
  ...getRuleImportFileRequest, // 规则文件导入（上传/预览/删除/导入）
  // ...getRuleApproveListRequest, //规则审批
  // ...getRuleApproveDetailListRequest, //规则审批详情
  // ...getSmsRuleListRequest, // 短信规则表+信函规则表
  // ...getSmsRuleListRequest, // 短信规则表
  // ...getLetterRuleListRequest, // 信函规则表
//  ...roleModel, // 角色模块配置
//  ...modelAdmin, // 系统管理-模块配置
  // ...MockReportEntity,//报表实体维护
  // ...MockReportType,//报表类型查看
  // ...MockReportCategory,//报表大类查看
  //...MockReportAcessControl,//报表权限查看
  //...MockReportDefine,//报表实体定义(新)
  //...MockReportDataView,//报表数据查看（新）
  //...processDefinition, // 审批流程定义
  //...systemParam, // 系统参数管理
  // ExternalLogin,//外部登錄
  // ExternalLogout,//外部登出
  // ...clickToCall, // Click-to-Call 拨号 / 通话记录（已禁用 mock，走真实后端）
  // ...collectionQueryApi, // CTBCLH-84: 催收查询扩展 API — 已连接真实后端，不再使用 mock
  // ...dashboardApi, // CTBCLH-85: 首页仪表盘 API — 已连接真实后端，不再使用 mock

  http.get(/.*\.(js|svg|css|jpg|gif|png|woff2)$/, () => passthrough()),
  http.get('https://vdata.amap.com/tiles', () => passthrough()),
  http.get('https://restapi.amap.com/v3/log/init', () => passthrough()),
  http.get('http://api.map.baidu.com/*', () => passthrough()),
  http.get('http://maponline2.bdimg.com/tile/', () => passthrough()),
  http.get('https://miao.baidu.com/abdr', () => passthrough()),
  http.get('http://maponline0.bdimg.com/tile/', () => passthrough()),
  http.get('http://maponline3.bdimg.com/tile/', () => passthrough()),
  http.get('http://maponline1.bdimg.com/tile/', () => passthrough()),
  http.get('http://webapi.amap.com/count', () => passthrough()),
  http.get('https://webapi.amap.com/count', () => passthrough()),
  http.get('https://webapi.amap.com/theme/v1.3/openhand.cur', () => passthrough()),
  http.get('https://webapi.amap.com/style2', () => passthrough()),
  http.get('https://sp.tinymce.com/i', () => passthrough()),
  http.post('https://cdn.tiny.cloud/1/95b1w09g3ruzin5ylg5inr4afxzm3oxotroc0ofkh8pwcefz/tinymce/6.8.2-45/cdn-init', () => passthrough()),
  http.post('https://miao.baidu.com/abdr', () => passthrough()),
  http.post('http://maponline2.bdimg.com/tile/', () => passthrough()),
  http.get('https://webapi.amap.com/maps', () => passthrough())
];
