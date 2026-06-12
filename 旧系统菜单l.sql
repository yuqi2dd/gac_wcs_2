CREATE TABLE GAC_WCS.SM_MODEL (
	MODEL_ID CHAR(10),
	MODEL_TYPE_ID CHAR(8),
	MODEL_NAME VARCHAR2(40),
	MODEL_URL VARCHAR2(120),
	MODEL_NAME_ENG VARCHAR2(40),
	MODEL_KEY VARCHAR2(60),
	CONSTRAINT PK_SM_MODEL PRIMARY KEY (MODEL_ID),
	CONSTRAINT SYS_C0011079 CHECK ("MODEL_ID" IS NOT NULL),
	CONSTRAINT SYS_C0011080 CHECK ("MODEL_TYPE_ID" IS NOT NULL),
	CONSTRAINT SYS_C0011081 CHECK ("MODEL_NAME" IS NOT NULL),
	CONSTRAINT SYS_C0011082 CHECK ("MODEL_URL" IS NOT NULL),
	CONSTRAINT FK_CT_MODEL_TYPE01 FOREIGN KEY (MODEL_TYPE_ID) REFERENCES GAC_WCS.CT_MODEL_TYPE(MODEL_TYPE_ID)
);
CREATE INDEX IX_SMMTI_ID ON GAC_WCS.SM_MODEL (MODEL_TYPE_ID);
CREATE UNIQUE INDEX PK_SM_MODEL ON GAC_WCS.SM_MODEL (MODEL_ID);

INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000060001', '20000600', 'NDCL-待核销案件处理', 'base/writeoff/SMEwriteoffList.jsp?objectName=SMEWriteOff&objectEvent=Query', 'Pend SME writeOff Handle', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000060004', '20000600', 'NDCL-核销复核列表', 'base/writeoff/SMEwriteoffcheck.jsp?objectName=SMEWriteOff&objectEvent=GetCheckList', 'SME WriteOff Check', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000060003', '20000600', 'NDCL-CMS核销后处理', 'base/writeoff/SMEaccountexportlist.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccount', 'SME WriteOff Case Export', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000060002', '20000600', 'NDCL-核销入账复核', 'base/writeoff/SMEwriteoffRecorded.jsp?objectName=SMERepayEntryWriteOff&objectEvent=QueryReview', 'Review SME WriteOff', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000060005', '20000600', 'NDCL-核销减免/入账撤销处理', 'base/writeoff/SMEaccountexportlistForgoback.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccountForgoback', 'SME Writeoff goback', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000060006', '20000600', 'NDCL-批量核销申请', 'base/writeoff/SMEbatchWriteoff.jsp?objectName=SMEBatchWriteoff&objectEvent=PreImport', 'batch SME Writeoff', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000060007', '20000600', 'NDCL-核销资料准备', 'base/writeoff/SMEwriteoffPre.jsp?objectName=SMEWriteoffExport&objectEvent=DataPre', 'SME writeOff Prepare', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000204', '20000055', '行程计划监控', 'base/taskPlan/taskPlanList.jsp?objectName=Track&objectEvent=QueryPlan', 'Track monitor', 'Track monitor');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000839', '20000099', '数据迁移', 'base/dataMigration/dataMigration.jsp?objectName=DataMigration&objectEvent=View', 'Data Migration', 'DataMigration');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000009', '20000040', '任务提醒', 'collection/remind/remindInfoList.jsp?objectName=RemindInfo&objectEvent=QueryRemind', 'Task Reminder', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000107', '20000005', '短信日志记录', 'base/sms/SmsRecordList.jsp?objectName=SMSRecord&objectEvent=Query', 'SMS LOG', 'DBChannelRecord');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000104', '20000007', '岗位用户分配', 'base/general/position/positionuser_mgr.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=TFS01CD000', 'Position&\User', 'Org');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('3000000110', '20000072', '外包案件转派', 'collection/outsorc/outsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=OutCase', 'Transfer Out. Cases', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000050003', '20000500', '任务提醒渠道配置', 'collection/remind/roleChannelList.jsp?objectName=PositionChannel&objectEvent=Query', 'Task reminder', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000040002', '20000400', '核销入账复核', 'base/writeoff/writeoffRecorded.jsp?objectName=RepayEntryWriteOff&objectEvent=QueryReview', 'Review WriteOff', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000000120', '20000072', '外包公司信息管理', 'base/agent/agentList.jsp?objectName=AgentInfomation&objectEvent=Query', 'Agent Info', 'AgentInfomation');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000009', '20000111', '评估公司管理', 'base/assesscompany/list.jsp?objectName=AssessCompany&objectEvent=Query', 'Assessing Agent', 'AssessCompany');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000704', '20000096', '短信规则', 'base/dataselector/ListCondition.jsp?objectName=DataSelector&objectEvent=QueryTable&tableId=TAB_001', 'SMS Rule', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000705', '20000096', '信函规则', 'base/dataselector/ListCondition.jsp?objectName=DataSelector&objectEvent=QueryTable&tableId=TAB_002', 'Letter Rule', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000003', '30000000', '诉讼手动退案', 'collection/litiga/litigaCaseQuitQuery.jsp?objectName=LitigaCaseQuit&objectEvent=View&queryType=LitigaCase', 'Re-back Litiga. Case', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000040003', '20000400', 'CMS核销后处理', 'base/writeoff/accountexportlist.jsp?objectName=WriteOff&objectEvent=PreExportAccount', 'WriteOff Case Export', 'WriteOffs');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000830', '20000060', 'ET查询', 'base/etQuery/etQuery.jsp?objectName=ETQuery&objectEvent=Query', 'ET Query', 'ETQuery');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000002', '20000030', '城市区域映射管理', 'base/cityinfo/cityinfolist.jsp?objectName=CityInfo&objectEvent=Query', 'City-Region Mapping', 'CityInfo');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000007', '20000040', '批量转队列', 'base/batchtrans/categorylist.jsp?objectName=BatchTransfer&objectEvent=QueryTaskCategory', 'Batch Transmist', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000008', '20000040', '任务重分配', 'base/task/reassign/reassignquery.jsp?objectName=ReassignTask&objectEvent=View&queryType=reAssignTaskQuery', 'Batch Reassign', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000040001', '20000400', '待核销案件处理', 'base/writeoff/writeoffList.jsp?objectName=WriteOff&objectEvent=Query', 'Pend writeOff Handle', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000001', '20000030', '外包城市映射管理', 'collection/outsrccity/citylist.jsp?objectName=OutsourceCity&objectEvent=QueryCity', 'Agent-City Mapping', 'OutsourceCity');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000003', '20000030', '催收员坐席映射管理', 'base/useragent/useragentlist.jsp?objectName=UserAgent&objectEvent=Query', 'CS-Seat Mapping', 'UserAgent');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000829', '20000060', 'PBOC查询', 'base/pbocQuery/pbocInfoQuery.jsp?objectName=PbocQuery&objectEvent=Query', 'PBOC Query', 'PBOC');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000000106', '20000072', '外包案件手工退案', 'collection/outsorc/outsourceQuitQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=OutCase ', 'Re-back Out. Case', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000000109', '20000072', '外部催收行动导入', 'collection/outsorc/import/preImportCustCollection.jsp?objectName=OutImportExport&objectEvent=PreImport', 'Import Coll. Action', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000000114', '30000000', '外包诉讼同时派案', 'collection/outsorc/outsorclitiga/preassignlist.jsp?objectName=OutsourceAssign&objectEvent=QueryOutLit', 'Out.Litiga.Allocate', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000208', '20000045', '渠道模板权限管理', 'base/channel/tmptasktypeauthlist.jsp?objectName=TmpTaskTypeAuth&objectEvent=Query', 'Channel-Templates', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000102', '20000007', '岗位管理', 'base/general/position/uptreebeanfromlist.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=TFS01CD000', 'Position Maintain', 'Org');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000103', '20000007', '用户管理', 'base/general/user/userlists.jsp?objectName=User&objectEvent=ViewList&orgId=TFS01CD000', 'User Maintain', 'User');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000105', '20000005', '模块类型管理', 'base/model/modeltypelist.jsp?objectName=ModelType&objectEvent=Query', 'Modules Type', 'ModelType');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000106', '20000005', '模块管理', 'base/model/modellist.jsp?objectName=Model&objectEvent=Query', 'Modules Maintain', 'Model');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000108', '20000007', '角色管理', 'base/role/rolelist.jsp?objectName=Role&objectEvent=Query', 'Role Maintain', 'Role');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000109', '20000005', '系统参数管理', 'base/systemparam/systemparamlist.jsp?objectName=SystemParam&objectEvent=Query', 'System Parameters', 'SystemParam');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000111', '20000030', '代码表管理', 'base/systemcode/syatem_entity_manage.jsp ', 'Code Table Maintain', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000115', '20000030', '实地工作区域管理', 'base/fieldcity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity', 'Field-Region Mapping', 'FieldCity');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1220000003', '20000030', '费用减免审批配置', 'base/waiveOff/waiveOffCTlist.jsp?objectName=CtWaiveOff&objectEvent=ListCtInfo', 'Waive-off approval configuration', 'Waive-off');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000200', '20000055', '主管任务监控', 'base/task/stat/taskmonitor.jsp?objectName=TaskMonitor&objectEvent=PreTaskMonitor', 'Task Monitor', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000000108', '20000072', '外包佣金', 'collection/agentcommissioninfo/agentcommissioninfolist.jsp?objectName=AgentCommissionInfo&objectEvent=Query', 'Agent commission', 'PmAgentCommission');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000241', '20000060', 'DD扣款账户查询', 'base/DDAccountQuery/DDAccountQuery.jsp?objectName=DDAccountQuery&objectEvent=Query', 'DD account query', 'DDAccountQuery');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000122', '20000094', '业务日期修改', 'base/cutover/cutoverswitch.jsp?objectName=CutOverSwitch&objectEvent=CutOverSwitch', 'Business Date Modify', 'JobManage');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000117', '20000030', '征信员工作区域管理', 'base/controllercity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity', 'Controller-Region Mapping', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000819', '20000040', '专员外包案件处理', 'collection/agent/cs/caselist.jsp?objectName=AgentCaseManager&objectEvent=Query', 'Outsource CS Tasks', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004013', '20000040', '代管案件处理', 'base/entrustment/entrustmentUserList.jsp?objectName=TaskEntrustment&objectEvent=UserEntrustment', 'Entrustment Handle', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000116', '20000005', '敏感数据表管理', 'base/tablelog/tableloglist.jsp?objectName=TableLog&objectEvent=Query ', 'Sensitive Data', 'TableLog');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000201', '20000040', '任务处理', 'base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList', 'Tasks management', 'TaskManager');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000205', '20000007', '队列岗位权重维护', 'base/categoryposition/categorylist.jsp?objectName=CategoryPosition&objectEvent=QueryCategory', 'Queues&\Position', 'CategoryPosition');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000501', '20000092', '报表数据查看', 'base/reportdata/report_entity_manage.jsp?objectName=Report&objectEvent=GetReportTypeList', 'Reports', 'Report');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000502', '20000092', '报表实体维护', 'base/report/reportlists.jsp?objectName=Report&objectEvent=Query', 'Report Entity', 'Report');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000503', '20000092', '报表类型查看', 'base/reporttype/reporttypelist.jsp?objectName=ReportType&objectEvent=Query', 'Report Type', 'ReportType');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000504', '20000092', '报表大类查看', 'base/reportcategory/reportcategorylist.jsp?objectName=ReportCategory&objectEvent=Query', 'Report Category', 'ReportCategory');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000505', '20000092', '报表权限查看', 'base/rolereport/rolereportlist.jsp?objectName=RoleReport&objectEvent=Query', 'Report privilege', 'RoleReport');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000601', '20000094', '批处理任务监控', 'base/quartz/jobList.jsp?objectName=JobManage&objectEvent=GetJobInfos', 'Batch Task Monitor', 'JobManage');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000602', '20000094', '批处理任务状态修改', 'base/quartz/taskStatus.jsp?objectName=JobManage&objectEvent=InitTaskList', 'Batch Tasks Status', 'JobManage');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000701', '20000096', '规则查询', 'base/reui/viewRules.jsp?objectName=RuleEngine&objectEvent=ViewRules', 'Rule Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000702', '20000096', '规则维护', 'base/reui/editRules.jsp?objectName=RuleEngine&objectEvent=ViewRules', 'Rule Maintain', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000703', '20000096', '规则审批与发布', 'base/reui/approveRules.jsp?objectName=RuleSetApprove&objectEvent=ViewRules', 'Rule Approve Release', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000901', '20000098', '短信模板', 'base/templatemg/templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=1003', 'SMS Maintain', 'TemplateMG');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000001102', '20000105', '消息管理', 'base/message/receivemessage/receivemessagelist.jsp?objectName=Message&objectEvent=QueryReceive', 'Messages', 'Message');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000001104', '20000105', '公告管理', 'base/notice/noticelist.jsp?objectName=Notice&objectEvent=Query', 'Billboard', 'Notice');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000000902', '20000005', '系统日志下载', 'base/general/logExport/logFileExport.jsp?objectName=GetLog&objectEvent=View', 'System LOG Download', 'GetLog');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000903', '20000094', '登录控制', 'base/quartz/loginControl.jsp?objectName=LoginControl&objectEvent=SetLoginControlState', 'Login Control', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2011122216', '20000072', '外包派案', 'collection/outsorc/preassignlist.jsp?objectName=OutsourceAssign&objectEvent=Query', 'PreassignBatchAjust', 'OutSourceCase');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000004', '20000060', '催收任务查询', 'base/taskquery/taskquery.jsp?objectName=TaskQuery&objectEvent=View&queryType=TeleTask', 'Coll. Task Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0100000005', '20000060', '催收案件查询', 'base/collectionCaseQuery/caseQuery.jsp?objectName=TeleCaseQuery&objectEvent=View&queryType=CollectionCase', 'Coll. Case Query', 'TeleCaseQuery');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2012010617', '20000030', '外包公司费率管理', 'base/agentrate/agentratelist.jsp?objectName=AgentRate&objectEvent=Query', 'Agent Rate', 'AgentRate');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000000', '30000000', '诉讼派案', 'collection/litiga/preassignlist.jsp?objectName=LitigaCaseAssign&objectEvent=Query', 'Litiga. Allocation', 'LitigaCase');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('3000000111', '20000072', '外包金额类型修改', 'collection/outsorc/outsourceTypeEditQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=OutCaseModify', 'Amount Type Modify', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('3000000107', '20000060', '外包查询', 'base/agentCaseQuery/agentCaseQuery.jsp?objectName=AgentCaseQuery&objectEvent=View&queryType=AgentCase', 'Outsource Query', 'AgentCase');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000202', '20000055', '任务实时监控', 'base/task/stat/userTaskMonitor.jsp?objectName=TaskMonitor&objectEvent=UserQuery', 'User Task Monitor', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000208', '20000005', '参数维护日志', 'base/log/maintainHistory.jsp?objectName=MaintainHistory&objectEvent=ViewList', 'Maintain History', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000820', '20000060', '合同查询', 'base/contractquery/contractquery.jsp?objectName=ContractQuery&objectEvent=View&queryType=Contract', 'Contract Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000008', '20000111', '收车处理', 'base/repossession/repossList.jsp?objectName=Reposs&objectEvent=QueryList', 'Repossession', 'Reposs');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('3000000108', '20000072', '外包延案', 'collection/outsorc/outsourceDeferQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=OutCase', 'Agent prolong', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('3000000109', '20000072', '外包案件导出', 'collection/outsorc/export/exportQuery.jsp?objectName=OutImportExport&objectEvent=View&queryType=OutCase', 'Agent Case Export', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000100', '20000055', '任务分布监控', 'base/task/stat/statlist.jsp?objectName=TaskMonitor&objectEvent=Query', 'Task Distribut monit', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000000502', '20000005', '审批流程管理', 'base/proc/proclist.jsp?objectName=Process&objectEvent=Query', 'Approval Procedure', 'ProcessDef');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004012', '20000040', '案件代管', 'base/entrustment/entrustmentQuery.jsp?objectName=TaskEntrustment&objectEvent=PreQuery', 'Coll. Entrustment', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000118', '20000030', '催收代码管理', 'base/collectioncode/collectioncodelist.jsp?objectName=CollectionCode&objectEvent=Query', 'Collection Code', 'CollectionCode');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000101', '20000098', '话术管理', 'base/templatemg/templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=1004', 'Coll. Scripts', 'Scripts');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('3000000118', '20000060', '诉讼案件查询', 'base/litigationquery/litigationquery.jsp?objectName=LitigationQuery&objectEvent=View&queryType=LitigationCase', 'Litigation Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000100', '20000030', '专员区域管理', 'base/csuserarea/csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser', 'CS-Region', 'CsUserArea');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000050001', '20000500', '案件类型配置', 'base/casetype/casetypelist.jsp?objectName=TaskCaseType&objectEvent=Query', 'Case Type', 'TaskCaseType');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000050002', '20000500', '任务类型配置', 'base/taskcategory/taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query', 'Task Type', 'TaskCategory');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000212', '20000040', '审批件处理', 'base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query', 'Case Approving', 'ProcessInst');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000121', '20000007', '岗位角色分配', 'base/general/position/positionrole_mgr.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=TFS01CD000 ', 'Position&\Role', 'Org');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000000107', '20000072', '外包佣金发票管理', 'collection/agentcommission/agentcommissionlist.jsp?objectName=AgentCommission&objectEvent=Query', 'Invoice Management', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000831', '20000060', 'FES接口查询', 'base/fes/fesQuery.jsp', 'FES Interface Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004007', '20000040', 'Portfolio 提醒清单', 'base/portfolioReview/portfolioList.jsp?objectName=portfolioList&objectEvent=GetPortfolioList', 'Portfolio List', 'Portfolio');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000030002', '20000030', 'Portfolio频率设置', 'base/portfolioReview/portfolioRate.jsp?objectName=portfolio&objectEvent=UpdatePortfolioRate', 'PortfolioRate', 'PortfolioRate');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000006011', '20000060', '案件信息导出', 'base/caseexport/exportQuery.jsp?objectName=TaskQuery&objectEvent=View&queryType=ExportQuery', 'Case Info Export', 'Export');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000040004', '20000400', '核销复核列表', 'base/writeoff/writeoffcheck.jsp?objectName=WriteOff&objectEvent=GetCheckList', 'WriteOff Check', 'WriteOffs');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000201', '20000055', '主管监控', 'base/task/stat/stagemonitor.jsp?objectName=TaskMonitor&objectEvent=StageMonitor', 'Stage Monitor', 'Monitor');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000302', '20000030', '会计事件配置', 'base/acoountEventCode/accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList', 'AccountEventCode', 'AccountEventCode');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000301', '20000030', '外呼号码配置', 'base/agentPhone/agentPhonelists.jsp?objectName=AgentPhone&objectEvent=ViewList', 'Agent Phone', 'AgentPhone');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000005', '30000000', '诉讼外包延案', 'collection/litiga/litigaDeferQuery.jsp?objectName=LitigaCaseDefer&objectEvent=View&queryType=LitigaCaseDefer', 'Re-back   Case', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004020', '20000040', '新增强制入催', 'base/mandatoryColl/contractquery.jsp?objectName=ContractQueryMC&objectEvent=View&queryType=McContract', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004021', '20000040', '强制入催管理', 'base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004022', '20000040', '并行操作记录', 'base/task/parallelRecords.jsp?objectName=TaskManager&objectEvent=ParallelRecords', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004026', '20000040', '任务跟进人重分配', 'base/task/reassign/psList.jsp?objectName=ReassignTask&objectEvent=QueryPSTasks', 'PS List', 'PSReassign');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004027', '20000040', '重分配外包/诉讼案件处理', 'base/reassignTask/reassignTaskLCQ.jsp?objectName=ReassignTask&objectEvent=View&queryType=reAssignTaskAndLawsuitCaseQuery', 'Reassign Task', 'Reassign Task');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000000109', '20000040', '经销商信息维护', 'base/dealer/dealerlist.jsp?objectName=Dealer&objectEvent=Query', 'Dealer Mgmt', 'Dealer Mgmt');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000228', '20000111', '车辆信息导出', 'base/carInfo/export/carExportList.jsp?objectName=CarInfo&objectEvent=QueryExportList', 'CarExport', 'CarExport');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000040005', '20000400', '核销减免/入账撤销处理', 'base/writeoff/accountexportlistForgoback.jsp?objectName=WriteOff&objectEvent=PreExportAccountForgoback', 'Writeoff goback', 'Writeoff goback');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000120', '40000000', '信息修复数据库维护', 'base/infoRepair/infoRepairList.jsp?objectName=InfoRepair&objectEvent=Query', 'Information Repair', 'Repair');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('0000000123', '40000000', '外包信息修复导入', 'base/infoRepair/importOutRepair.jsp?objectName=ImportOutRepair&objectEvent=PreImportRepair', 'Import Repair', 'Repair');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000011104', '20000111', '车辆赎回登记', 'base/repossession/repossRegList.jsp?objectName=Reposs&objectEvent=QueryRegistList', 'Car Buyback register', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000001', '40000000', '信息修复派案', 'base/infoRepair/outInfRepairQuery.jsp?objectName=OutInfoRepair&objectEvent=View&queryType=OutInfCase', 'Infomation Repair', 'InfomationRepair');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000040006', '20000400', '批量核销申请', 'base/writeoff/batchWriteoff.jsp?objectName=BatchWriteoff&objectEvent=PreImport', 'batch Writeoff', 'Writeoffs');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000040007', '20000400', '核销资料准备', 'base/writeoff/writeoffPre.jsp?objectName=WriteoffExport&objectEvent=DataPre', 'writeOff Prepare', 'Writeoffs');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000001', '50000000', '个人费用管理', 'base/cfvfee/cfvfeelist.jsp?objectName=CfvFeeManager&objectEvent=Query', 'cfv fee Query', 'CfvFee');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000000503', '20000005', '终端用户管理', 'base/terminalUser/terminaluserlist.jsp?objectName=TerminalUserManager&objectEvent=QueryList', 'Terminal User', 'Terminal User');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000000504', '20000005', '敏感操作管理', 'base/sensitiveHis/sensitiveHis.jsp?objectName=AppSensitiveHis&objectEvent=ViewList', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('4000000203', '20000055', '行程监控', 'base/trackMonitor/track.jsp?objectName=Track&objectEvent=GetConfig', 'Track', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000002', '50000000', '主管费用管理', 'base/cfvfee/cfvFeeMonitorList.jsp?objectName=CfvFeeManager&objectEvent=MonitorCfvFee', 'cfv fee monitor', 'cfv fee monitor');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000000517', '20000005', '功能按钮配置', 'base/operateTab/operatelinklist.jsp?objectName=OperateLink&objectEvent=Query', 'Operate Link', 'OperateLink');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000000518', '20000005', '案件Tab页配置', 'base/operateTab/tabPageLinkList.jsp?objectName=TabPageLink&objectEvent=Query', 'Tab Page Link', 'TabPageLink');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000200', '20000072', '佣金计算基数设定', 'collection/agentcommission/commissionRateList.jsp?objectName=CommissionRate&objectEvent=Query', 'Commission Rate', 'Commission Rate');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000202', '60000000', '我的服务费结算申请', 'collection/agentcommission/commissionapplylist.jsp?objectName=AgentCommissionFee&objectEvent=QueryApply', 'Commission Apply', 'Commission Apply');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000203', '60000000', '服务费结算管理', 'collection/agentcommission/adjustlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjust', 'Commission List', 'Commission List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000201', '60000000', '我的服务费', 'collection/agentcommission/commissionfeelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryCommission', 'Commission Fee', 'Commission Fee');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000204', '60000000', '我的服务费调整申请', 'collection/agentcommission/adjustappllist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjustApply', 'Commission List', 'Commission List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000205', '60000000', '服务费调整审批', 'collection/agentcommission/adjustapprlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjustCommission', 'Adjust List', 'Adjust List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000206', '60000000', '服务费管理台账', 'collection/agentcommission/commissionapprovelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryApplyCommission', 'Commission Apply List', 'Commission Apply List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000301', '21000072', 'NDCL外包派案', 'collection/outsorc/sme/smePreassignList.jsp?objectName=SMEOutsourceAssign&objectEvent=Query', 'PreassignBatch', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000302', '21000072', 'NDCL外包延案', 'collection/outsorc/sme/smeOutsourceDeferQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=SmeOutCase', 'Agent prolong', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000303', '21000072', 'NDCL外包手工退案', 'collection/outsorc/sme/smeOutsourceQuitQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=SmeOutCase', 'Re-back Out. Case', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000304', '21000072', 'NDCL外包催收行动导入', 'collection/outsorc/import/preImportCustCollection.jsp?objectName=OutImportExport&objectEvent=PreImport', 'Import Coll. Action', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000305', '21000072', 'NDCL外包案件导出', 'collection/outsorc/sme/smeExportQuery.jsp?objectName=OutImportExport&objectEvent=View&queryType=SmeOutCase', 'Agent Case Export', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000306', '21000072', 'NDCL外包案件转派', 'collection/outsorc/sme/smeOutsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=SmeOutCaseTrans', 'Transfer Out. Cases', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000307', '21000072', 'NDCL外包金额类型修改', 'collection/outsorc/sme/smeOutsourceTypeEdit.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=SmeOutCaseModify', 'Amount Type Modify', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000070003', '20000060', 'NDCL-案件查询', 'base/SMECaseQuery/SMECaseQuery.jsp?objectName=SMECaseQuery&objectEvent=View&queryType=SMECase', 'SME Task Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000070007', '20000040', 'NDCL-任务重分配', 'base/SMEReassign/SMEReassignQuery.jsp?objectName=SMEReassignTask&objectEvent=View&queryType=SMEReassignTaskQuery', 'SME Reassign Task Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000070006', '20000060', 'NDCL-诉讼案件查询', 'base/SMELitigationQuery/SLitigationQuery.jsp?objectName=SMELitigationQuery&objectEvent=View&queryType=SMELitigationCase', 'SME Litigation Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000070002', '20000060', 'NDCL-案件信息导出', 'base/SMECaseExport/SMEExportQuery.jsp?objectName=SMETaskQuery&objectEvent=View&queryType=SMEExportQuery', 'SME Task Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000070005', '20000060', 'NDCL-外包查询', 'base/SMEAgentCaseQuery/SMEAgentCaseQuery.jsp?objectName=SMEAgentCaseQuery&objectEvent=View&queryType=SMEAgentCase', 'SME Agent Case Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000070004', '20000060', 'NDCL-任务查询', 'base/SMETaskQuery/SMETaskQuery.jsp?objectName=SMETaskQuery&objectEvent=View&queryType=SMETask', 'SME Task Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000070001', '20000060', 'NDCL-合同查询', 'base/SMEContractQuery/SMEContractQuery.jsp?objectName=SMEContractQuery&objectEvent=View&queryType=SMEContract', 'SME Cantract Query', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004050', '20000040', 'NDCL新增强制入催', 'base/mandatoryColl/SMEcontractquery.jsp?objectName=SMEContractQueryMC&objectEvent=View&queryType=SMEMcContract', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004051', '20000040', 'NDCL强制入催管理', 'base/mandatoryColl/SMEmandatoryContractList.jsp?objectName=SMEMandatoryCollMana&objectEvent=Query', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000308', '20000040', 'NDCL专员外包案件处理', 'collection/agent/cs/smeCaselist.jsp?objectName=AgentCaseManager&objectEvent=SmeQuery', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000011100', '20000111', 'NDCL收车处理', 'base/repossession/SMERepossList.jsp?objectName=SMEReposs&objectEvent=QueryList', 'SME Repossession', NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000000505', '20000005', '用户登录日志', 'base/logonHis/logonHis.jsp?objectName=Login&objectEvent=ViewList', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004052', '20000040', '批量数据修正申请', 'base/waiveOff/import/preImportWaiveOff.jsp?objectName=FeeWaiveoff&objectEvent=PreImport', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004053', '20000040', '批量数据修正审批', 'base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=ImportQuery', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2022022601', '20000030', '提前还款补偿金规则配置', 'base/etconfig/etconfiglist.jsp?objectName=EtConfig&objectEvent=Query', 'ET-Config', 'EtConfig');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004055', '20000040', '诉讼延案审批', 'base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=LitiDeferQuery', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004054', '20000040', '外包延案审批', 'base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=OutDeferQuery', NULL, NULL);
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2011122217', '20000072', '批量外包派案', 'collection/outsorc/preassignlistBatch.jsp?objectName=OutsourceAssign&objectEvent=Query', 'PreassignBatchAjust', 'OutSourceCase');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('7000000002', '70000000', '手工归档与恢复操作', 'base/archive/manualRestorePage.jsp', 'Manual Restore Operation', 'Manual Restore Operation');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('7000000003', '70000000', '手工BP数据同步', 'base/archive/manualBpSync.jsp', 'Manual BP Data Sync', 'Manual BP Data Sync');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004056', '20000040', '批量入账', 'base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreImport', 'BatchImport', 'BatchImport');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('7000000001', '70000000', '归档日志记录查询', 'base/archive/archiveList.jsp?objectName=ArchiveLog&objectEvent=Query', 'Archive Log Query', 'Archive Log Query');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2025080520', '20250805', '文件管理', 'base/study/studyInfoList.jsp?objectName=StudyInfo&objectEvent=Query', 'File Manager', 'STUDYFILEMANAGER');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2025080521', '20250805', '文件查看及学习', 'base/study/studyPersonList.jsp?objectName=StudyPerson&objectEvent=Query', 'File Study', 'STUDYFILESTUDY');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2025080522', '20250805', '学习记录导出', 'base/study/studyPersonAllList.jsp?objectName=StudyPerson&objectEvent=All', 'Study Export', 'STUDYSTUDYEXPORT');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000007218', '20000072', '外包自动派案规则', 'collection/outautoassign/list.jsp?objectName=OutAutoAssignConf&objectEvent=Query', 'Out Auto Assign Conf List', 'Out Auto Assign Conf List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000007219', '20000072', '外包自动派案记录', 'collection/outautoassign/loglist.jsp?objectName=OutAutoAssignConf&objectEvent=Query', 'Out Auto Assign Conf List', 'Out Auto Assign Conf List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2025090511', '20250905', '库存诉讼管理', 'base/kcss/kcssDealerList.jsp?objectName=KcssDealer&objectEvent=Query', 'KCSS Manager', 'KCSSManager');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000007220', '20000072', '规则DMN文件管理', 'base/dmn/dmnRuleList.jsp?objectName=DmnRuleManage&objectEvent=Query', 'DMN Rule Management', 'DMN Rule Management');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000004057', '20000040', '敏感信息审批', 'base/desensitization/approval_list.jsp?objectName=DesensitizationApproval&objectEvent=Query', 'Desensitization Approval List', 'Desensitization Approval List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('5000000207', '60000000', '服务费数据分析功能', 'collection/agentcommission/feeanalysis.jsp?objectName=AgentCommissionFee&objectEvent=QueryFeeAnalysis', 'Fee Analysis List', 'Fee Analysis List');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('2000007221', '20000072', '规则DMN字段清单', 'base/dmn/dmnFieldList.jsp?objectName=DmnFieldCatalog&objectEvent=Query', 'DMN Field Catalog', 'DMN Field Catalog');
INSERT INTO SM_MODEL
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY)
VALUES('1000001106', '20000073', '诉讼外包案件手工退案', 'collection/litigaout/litOutsourceQuitQuery.jsp?objectName=LitOutCaseDefer&objectEvent=View&queryType=LitOutCase ', 'Re-back Out. Case', NULL);