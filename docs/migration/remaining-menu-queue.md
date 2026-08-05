# 剩余菜单迁移队列

> 未进入 `SM_MODEL_NEW` 的旧叶菜单，按 **业务价值 ×（低平台依赖优先）× 复杂度分级** 排序。  
> 生成脚本：`scripts/migration/generate-progress-ledger.mjs`  
> 分级标准见 [../standards/menu-complexity-tiers.md](../standards/menu-complexity-tiers.md)。

## 推荐推进策略

1. 先吃 **L1/L2 + 高业务价值 + 低平台依赖**（配置/查询类）。
2. **L4 / 高平台依赖** 菜单挂起，直到 [platform-debt-backlog.md](./platform-debt-backlog.md) 对应能力就绪。
3. 每完成一批后重跑本脚本刷新排序。

## 队列（101）

| 优先级 | MODEL_ID | 名称 | 建议分级 | 业务价值 | 平台依赖 | 得分 | 旧 URL |
|--------|----------|------|----------|----------|----------|------|--------|
| 1 | 0000000830 | ET查询 | L2 | high | low | 297 | `base/etQuery/etQuery.jsp?objectName=ETQuery&objectEvent=Query` |
| 2 | 4000000241 | DD扣款账户查询 | L2 | high | low | 297 | `base/DDAccountQuery/DDAccountQuery.jsp?objectName=DDAccountQuery&objectEvent=Query` |
| 3 | 0000000903 | 登录控制 | L2 | high | low | 297 | `base/quartz/loginControl.jsp?objectName=LoginControl&objectEvent=SetLoginControlState` |
| 4 | 3000000107 | 外包查询 | L2 | high | low | 297 | `base/agentCaseQuery/agentCaseQuery.jsp?objectName=AgentCaseQuery&objectEvent=View&queryType=AgentCase` |
| 5 | 0000000831 | FES接口查询 | L2 | high | low | 297 | `base/fes/fesQuery.jsp` |
| 6 | 2000070003 | NDCL-案件查询 | L2 | high | low | 297 | `base/SMECaseQuery/SMECaseQuery.jsp?objectName=SMECaseQuery&objectEvent=View&queryType=SMECase` |
| 7 | 2000070005 | NDCL-外包查询 | L2 | high | low | 297 | `base/SMEAgentCaseQuery/SMEAgentCaseQuery.jsp?objectName=SMEAgentCaseQuery&objectEvent=View&queryType=SMEAgentCase` |
| 8 | 2000070004 | NDCL-任务查询 | L2 | high | low | 297 | `base/SMETaskQuery/SMETaskQuery.jsp?objectName=SMETaskQuery&objectEvent=View&queryType=SMETask` |
| 9 | 2000070001 | NDCL-合同查询 | L2 | high | low | 297 | `base/SMEContractQuery/SMEContractQuery.jsp?objectName=SMEContractQuery&objectEvent=View&queryType=SMEContract` |
| 10 | 7000000001 | 归档日志记录查询 | L2 | high | low | 297 | `base/archive/archiveList.jsp?objectName=ArchiveLog&objectEvent=Query` |
| 11 | 4000000003 | 诉讼手动退案 | L3 | high | medium | 288 | `collection/litiga/litigaCaseQuitQuery.jsp?objectName=LitigaCaseQuit&objectEvent=View&queryType=LitigaCase` |
| 12 | 0000000501 | 报表数据查看 | L3 | high | medium | 288 | `base/reportdata/report_entity_manage.jsp?objectName=Report&objectEvent=GetReportTypeList` |
| 13 | 0000000502 | 报表实体维护 | L3 | high | medium | 288 | `base/report/reportlists.jsp?objectName=Report&objectEvent=Query` |
| 14 | 0000000503 | 报表类型查看 | L3 | high | medium | 288 | `base/reporttype/reporttypelist.jsp?objectName=ReportType&objectEvent=Query` |
| 15 | 0000000504 | 报表大类查看 | L3 | high | medium | 288 | `base/reportcategory/reportcategorylist.jsp?objectName=ReportCategory&objectEvent=Query` |
| 16 | 0000000505 | 报表权限查看 | L3 | high | medium | 288 | `base/rolereport/rolereportlist.jsp?objectName=RoleReport&objectEvent=Query` |
| 17 | 3000000118 | 诉讼案件查询 | L3 | high | medium | 288 | `base/litigationquery/litigationquery.jsp?objectName=LitigationQuery&objectEvent=View&queryType=LitigationCase` |
| 18 | 4000000005 | 诉讼外包延案 | L3 | high | medium | 288 | `collection/litiga/litigaDeferQuery.jsp?objectName=LitigaCaseDefer&objectEvent=View&queryType=LitigaCaseDefer` |
| 19 | 2000070006 | NDCL-诉讼案件查询 | L3 | high | medium | 288 | `base/SMELitigationQuery/SLitigationQuery.jsp?objectName=SMELitigationQuery&objectEvent=View&queryType=SMELitigationCase` |
| 20 | 2025090511 | 库存诉讼管理 | L3 | high | medium | 288 | `base/kcss/kcssDealerList.jsp?objectName=KcssDealer&objectEvent=Query` |
| 21 | 1000001106 | 诉讼外包案件手工退案 | L3 | high | medium | 288 | `collection/litigaout/litOutsourceQuitQuery.jsp?objectName=LitOutCaseDefer&objectEvent=View&queryType=LitOutCase ` |
| 22 | 1000000114 | 外包诉讼同时派案 | L3 | high | high | 281 | `collection/outsorc/outsorclitiga/preassignlist.jsp?objectName=OutsourceAssign&objectEvent=QueryOutLit` |
| 23 | 2011122216 | 外包派案 | L3 | high | high | 281 | `collection/outsorc/preassignlist.jsp?objectName=OutsourceAssign&objectEvent=Query` |
| 24 | 4000000000 | 诉讼派案 | L3 | high | high | 281 | `collection/litiga/preassignlist.jsp?objectName=LitigaCaseAssign&objectEvent=Query` |
| 25 | 2000004027 | 重分配外包/诉讼案件处理 | L3 | high | high | 281 | `base/reassignTask/reassignTaskLCQ.jsp?objectName=ReassignTask&objectEvent=View&queryType=reAssignTaskAndLawsuitCaseQuery` |
| 26 | 4000000001 | 信息修复派案 | L3 | high | high | 281 | `base/infoRepair/outInfRepairQuery.jsp?objectName=OutInfoRepair&objectEvent=View&queryType=OutInfCase` |
| 27 | 5000000301 | NDCL外包派案 | L3 | high | high | 281 | `collection/outsorc/sme/smePreassignList.jsp?objectName=SMEOutsourceAssign&objectEvent=Query` |
| 28 | 2000004055 | 诉讼延案审批 | L3 | high | high | 281 | `base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=LitiDeferQuery` |
| 29 | 2000060001 | NDCL-待核销案件处理 | L4 | high | high | 279 | `base/writeoff/SMEwriteoffList.jsp?objectName=SMEWriteOff&objectEvent=Query` |
| 30 | 2000060004 | NDCL-核销复核列表 | L4 | high | high | 279 | `base/writeoff/SMEwriteoffcheck.jsp?objectName=SMEWriteOff&objectEvent=GetCheckList` |
| 31 | 2000060003 | NDCL-CMS核销后处理 | L4 | high | high | 279 | `base/writeoff/SMEaccountexportlist.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccount` |
| 32 | 2000060002 | NDCL-核销入账复核 | L4 | high | high | 279 | `base/writeoff/SMEwriteoffRecorded.jsp?objectName=SMERepayEntryWriteOff&objectEvent=QueryReview` |
| 33 | 2000060005 | NDCL-核销减免/入账撤销处理 | L4 | high | high | 279 | `base/writeoff/SMEaccountexportlistForgoback.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccountForgoback` |
| 34 | 2000060006 | NDCL-批量核销申请 | L4 | high | high | 279 | `base/writeoff/SMEbatchWriteoff.jsp?objectName=SMEBatchWriteoff&objectEvent=PreImport` |
| 35 | 2000060007 | NDCL-核销资料准备 | L4 | high | high | 279 | `base/writeoff/SMEwriteoffPre.jsp?objectName=SMEWriteoffExport&objectEvent=DataPre` |
| 36 | 2000040002 | 核销入账复核 | L4 | high | high | 279 | `base/writeoff/writeoffRecorded.jsp?objectName=RepayEntryWriteOff&objectEvent=QueryReview` |
| 37 | 2000040003 | CMS核销后处理 | L4 | high | high | 279 | `base/writeoff/accountexportlist.jsp?objectName=WriteOff&objectEvent=PreExportAccount` |
| 38 | 2000040001 | 待核销案件处理 | L4 | high | high | 279 | `base/writeoff/writeoffList.jsp?objectName=WriteOff&objectEvent=Query` |
| 39 | 0000000829 | PBOC查询 | L4 | high | high | 279 | `base/pbocQuery/pbocInfoQuery.jsp?objectName=PbocQuery&objectEvent=Query` |
| 40 | 2000040004 | 核销复核列表 | L4 | high | high | 279 | `base/writeoff/writeoffcheck.jsp?objectName=WriteOff&objectEvent=GetCheckList` |
| 41 | 2000040005 | 核销减免/入账撤销处理 | L4 | high | high | 279 | `base/writeoff/accountexportlistForgoback.jsp?objectName=WriteOff&objectEvent=PreExportAccountForgoback` |
| 42 | 2000040006 | 批量核销申请 | L4 | high | high | 279 | `base/writeoff/batchWriteoff.jsp?objectName=BatchWriteoff&objectEvent=PreImport` |
| 43 | 2000040007 | 核销资料准备 | L4 | high | high | 279 | `base/writeoff/writeoffPre.jsp?objectName=WriteoffExport&objectEvent=DataPre` |
| 44 | 0100000001 | 外包城市映射管理 | L2 | medium | low | 197 | `collection/outsrccity/citylist.jsp?objectName=OutsourceCity&objectEvent=QueryCity` |
| 45 | 5000000307 | NDCL外包金额类型修改 | L2 | medium | low | 197 | `collection/outsorc/sme/smeOutsourceTypeEdit.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=SmeOutCaseModify` |
| 46 | 5000000308 | NDCL专员外包案件处理 | L2 | medium | low | 197 | `collection/agent/cs/smeCaselist.jsp?objectName=AgentCaseManager&objectEvent=SmeQuery` |
| 47 | 0000000123 | 外包信息修复导入 | L3 | medium | medium | 188 | `base/infoRepair/importOutRepair.jsp?objectName=ImportOutRepair&objectEvent=PreImportRepair` |
| 48 | 5000000302 | NDCL外包延案 | L3 | medium | medium | 188 | `collection/outsorc/sme/smeOutsourceDeferQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=SmeOutCase` |
| 49 | 5000000303 | NDCL外包手工退案 | L3 | medium | medium | 188 | `collection/outsorc/sme/smeOutsourceQuitQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=SmeOutCase` |
| 50 | 5000000304 | NDCL外包催收行动导入 | L3 | medium | medium | 188 | `collection/outsorc/import/preImportCustCollection.jsp?objectName=OutImportExport&objectEvent=PreImport` |
| 51 | 5000000305 | NDCL外包案件导出 | L3 | medium | medium | 188 | `collection/outsorc/sme/smeExportQuery.jsp?objectName=OutImportExport&objectEvent=View&queryType=SmeOutCase` |
| 52 | 5000000306 | NDCL外包案件转派 | L3 | medium | medium | 188 | `collection/outsorc/sme/smeOutsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=SmeOutCaseTrans` |
| 53 | 0000000212 | 审批件处理 | L2 | medium | high | 183 | `base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query` |
| 54 | 5000000205 | 服务费调整审批 | L2 | medium | high | 183 | `collection/agentcommission/adjustapprlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjustCommission` |
| 55 | 2000004053 | 批量数据修正审批 | L2 | medium | high | 183 | `base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=ImportQuery` |
| 56 | 2000007220 | 规则DMN文件管理 | L2 | medium | high | 183 | `base/dmn/dmnRuleList.jsp?objectName=DmnRuleManage&objectEvent=Query` |
| 57 | 2000007221 | 规则DMN字段清单 | L2 | medium | high | 183 | `base/dmn/dmnFieldList.jsp?objectName=DmnFieldCatalog&objectEvent=Query` |
| 58 | 2000004054 | 外包延案审批 | L3 | medium | high | 181 | `base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=OutDeferQuery` |
| 59 | 4000000204 | 行程计划监控 | L4 | medium | high | 179 | `base/taskPlan/taskPlanList.jsp?objectName=Track&objectEvent=QueryPlan` |
| 60 | 4000000200 | 主管任务监控 | L4 | medium | high | 179 | `base/task/stat/taskmonitor.jsp?objectName=TaskMonitor&objectEvent=PreTaskMonitor` |
| 61 | 0000000601 | 批处理任务监控 | L4 | medium | high | 179 | `base/quartz/jobList.jsp?objectName=JobManage&objectEvent=GetJobInfos` |
| 62 | 0000000602 | 批处理任务状态修改 | L4 | medium | high | 179 | `base/quartz/taskStatus.jsp?objectName=JobManage&objectEvent=InitTaskList` |
| 63 | 4000000202 | 任务实时监控 | L4 | medium | high | 179 | `base/task/stat/userTaskMonitor.jsp?objectName=TaskMonitor&objectEvent=UserQuery` |
| 64 | 4000000100 | 任务分布监控 | L4 | medium | high | 179 | `base/task/stat/statlist.jsp?objectName=TaskMonitor&objectEvent=Query` |
| 65 | 4000000201 | 主管监控 | L4 | medium | high | 179 | `base/task/stat/stagemonitor.jsp?objectName=TaskMonitor&objectEvent=StageMonitor` |
| 66 | 4000000203 | 行程监控 | L4 | medium | high | 179 | `base/trackMonitor/track.jsp?objectName=Track&objectEvent=GetConfig` |
| 67 | 2000050003 | 任务提醒渠道配置 | L2 | low | low | 97 | `collection/remind/roleChannelList.jsp?objectName=PositionChannel&objectEvent=Query` |
| 68 | 4000000009 | 评估公司管理 | L2 | low | low | 97 | `base/assesscompany/list.jsp?objectName=AssessCompany&objectEvent=Query` |
| 69 | 0000000116 | 敏感数据表管理 | L2 | low | low | 97 | `base/tablelog/tableloglist.jsp?objectName=TableLog&objectEvent=Query ` |
| 70 | 4000000008 | 收车处理 | L2 | low | low | 97 | `base/repossession/repossList.jsp?objectName=Reposs&objectEvent=QueryList` |
| 71 | 2000004007 | Portfolio 提醒清单 | L2 | low | low | 97 | `base/portfolioReview/portfolioList.jsp?objectName=portfolioList&objectEvent=GetPortfolioList` |
| 72 | 2000000109 | 经销商信息维护 | L2 | low | low | 97 | `base/dealer/dealerlist.jsp?objectName=Dealer&objectEvent=Query` |
| 73 | 0000000120 | 信息修复数据库维护 | L2 | low | low | 97 | `base/infoRepair/infoRepairList.jsp?objectName=InfoRepair&objectEvent=Query` |
| 74 | 2000011104 | 车辆赎回登记 | L2 | low | low | 97 | `base/repossession/repossRegList.jsp?objectName=Reposs&objectEvent=QueryRegistList` |
| 75 | 5000000001 | 个人费用管理 | L2 | low | low | 97 | `base/cfvfee/cfvfeelist.jsp?objectName=CfvFeeManager&objectEvent=Query` |
| 76 | 5000000202 | 我的服务费结算申请 | L2 | low | low | 97 | `collection/agentcommission/commissionapplylist.jsp?objectName=AgentCommissionFee&objectEvent=QueryApply` |
| 77 | 5000000203 | 服务费结算管理 | L2 | low | low | 97 | `collection/agentcommission/adjustlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjust` |
| 78 | 5000000201 | 我的服务费 | L2 | low | low | 97 | `collection/agentcommission/commissionfeelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryCommission` |
| 79 | 5000000204 | 我的服务费调整申请 | L2 | low | low | 97 | `collection/agentcommission/adjustappllist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjustApply` |
| 80 | 5000000206 | 服务费管理台账 | L2 | low | low | 97 | `collection/agentcommission/commissionapprovelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryApplyCommission` |
| 81 | 2000004050 | NDCL新增强制入催 | L2 | low | low | 97 | `base/mandatoryColl/SMEcontractquery.jsp?objectName=SMEContractQueryMC&objectEvent=View&queryType=SMEMcContract` |
| 82 | 2000004051 | NDCL强制入催管理 | L2 | low | low | 97 | `base/mandatoryColl/SMEmandatoryContractList.jsp?objectName=SMEMandatoryCollMana&objectEvent=Query` |
| 83 | 2000011100 | NDCL收车处理 | L2 | low | low | 97 | `base/repossession/SMERepossList.jsp?objectName=SMEReposs&objectEvent=QueryList` |
| 84 | 2025080520 | 文件管理 | L2 | low | low | 97 | `base/study/studyInfoList.jsp?objectName=StudyInfo&objectEvent=Query` |
| 85 | 2025080521 | 文件查看及学习 | L2 | low | low | 97 | `base/study/studyPersonList.jsp?objectName=StudyPerson&objectEvent=Query` |
| 86 | 5000000207 | 服务费数据分析功能 | L2 | low | low | 97 | `collection/agentcommission/feeanalysis.jsp?objectName=AgentCommissionFee&objectEvent=QueryFeeAnalysis` |
| 87 | 0000000839 | 数据迁移 | L3 | low | medium | 88 | `base/dataMigration/dataMigration.jsp?objectName=DataMigration&objectEvent=View` |
| 88 | 0000000122 | 业务日期修改 | L3 | low | medium | 88 | `base/cutover/cutoverswitch.jsp?objectName=CutOverSwitch&objectEvent=CutOverSwitch` |
| 89 | 1000000902 | 系统日志下载 | L3 | low | medium | 88 | `base/general/logExport/logFileExport.jsp?objectName=GetLog&objectEvent=View` |
| 90 | 2000006011 | 案件信息导出 | L3 | low | medium | 88 | `base/caseexport/exportQuery.jsp?objectName=TaskQuery&objectEvent=View&queryType=ExportQuery` |
| 91 | 4000000228 | 车辆信息导出 | L3 | low | medium | 88 | `base/carInfo/export/carExportList.jsp?objectName=CarInfo&objectEvent=QueryExportList` |
| 92 | 2000070002 | NDCL-案件信息导出 | L3 | low | medium | 88 | `base/SMECaseExport/SMEExportQuery.jsp?objectName=SMETaskQuery&objectEvent=View&queryType=SMEExportQuery` |
| 93 | 2000004052 | 批量数据修正申请 | L3 | low | medium | 88 | `base/waiveOff/import/preImportWaiveOff.jsp?objectName=FeeWaiveoff&objectEvent=PreImport` |
| 94 | 7000000002 | 手工归档与恢复操作 | L3 | low | medium | 88 | `base/archive/manualRestorePage.jsp` |
| 95 | 7000000003 | 手工BP数据同步 | L3 | low | medium | 88 | `base/archive/manualBpSync.jsp` |
| 96 | 2025080522 | 学习记录导出 | L3 | low | medium | 88 | `base/study/studyPersonAllList.jsp?objectName=StudyPerson&objectEvent=All` |
| 97 | 0100000008 | 任务重分配 | L3 | low | high | 81 | `base/task/reassign/reassignquery.jsp?objectName=ReassignTask&objectEvent=View&queryType=reAssignTaskQuery` |
| 98 | 2000070007 | NDCL-任务重分配 | L3 | low | high | 81 | `base/SMEReassign/SMEReassignQuery.jsp?objectName=SMEReassignTask&objectEvent=View&queryType=SMEReassignTaskQuery` |
| 99 | 0100000007 | 批量转队列 | L4 | low | high | 79 | `base/batchtrans/categorylist.jsp?objectName=BatchTransfer&objectEvent=QueryTaskCategory` |
| 100 | 5000000002 | 主管费用管理 | L4 | low | high | 79 | `base/cfvfee/cfvFeeMonitorList.jsp?objectName=CfvFeeManager&objectEvent=MonitorCfvFee` |
| 101 | 2000004056 | 批量入账 | L4 | low | high | 79 | `base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreImport` |

## 建议批次

### Batch A — 快赢（L1/L2，平台依赖 low）

1. `0000000830` ET查询
2. `4000000241` DD扣款账户查询
3. `0000000903` 登录控制
4. `3000000107` 外包查询
5. `0000000831` FES接口查询
6. `2000070003` NDCL-案件查询
7. `2000070005` NDCL-外包查询
8. `2000070004` NDCL-任务查询
9. `2000070001` NDCL-合同查询
10. `7000000001` 归档日志记录查询
11. `0100000001` 外包城市映射管理
12. `5000000307` NDCL外包金额类型修改
13. `5000000308` NDCL专员外包案件处理
14. `2000050003` 任务提醒渠道配置
15. `4000000009` 评估公司管理

### Batch B — 中等（L2/L3，平台依赖 medium）

1. `4000000003` 诉讼手动退案 (L3)
2. `0000000501` 报表数据查看 (L3)
3. `0000000502` 报表实体维护 (L3)
4. `0000000503` 报表类型查看 (L3)
5. `0000000504` 报表大类查看 (L3)
6. `0000000505` 报表权限查看 (L3)
7. `3000000118` 诉讼案件查询 (L3)
8. `4000000005` 诉讼外包延案 (L3)
9. `2000070006` NDCL-诉讼案件查询 (L3)
10. `2025090511` 库存诉讼管理 (L3)
11. `1000001106` 诉讼外包案件手工退案 (L3)
12. `0000000123` 外包信息修复导入 (L3)
13. `5000000302` NDCL外包延案 (L3)
14. `5000000303` NDCL外包手工退案 (L3)
15. `5000000304` NDCL外包催收行动导入 (L3)

### Batch C — 阻塞（L4 或平台依赖 high，先补平台）

1. `1000000114` 外包诉讼同时派案 (L3/high)
2. `2011122216` 外包派案 (L3/high)
3. `4000000000` 诉讼派案 (L3/high)
4. `2000004027` 重分配外包/诉讼案件处理 (L3/high)
5. `4000000001` 信息修复派案 (L3/high)
6. `5000000301` NDCL外包派案 (L3/high)
7. `2000004055` 诉讼延案审批 (L3/high)
8. `2000060001` NDCL-待核销案件处理 (L4/high)
9. `2000060004` NDCL-核销复核列表 (L4/high)
10. `2000060003` NDCL-CMS核销后处理 (L4/high)
11. `2000060002` NDCL-核销入账复核 (L4/high)
12. `2000060005` NDCL-核销减免/入账撤销处理 (L4/high)
13. `2000060006` NDCL-批量核销申请 (L4/high)
14. `2000060007` NDCL-核销资料准备 (L4/high)
15. `2000040002` 核销入账复核 (L4/high)
16. `2000040003` CMS核销后处理 (L4/high)
17. `2000040001` 待核销案件处理 (L4/high)
18. `0000000829` PBOC查询 (L4/high)
19. `2000040004` 核销复核列表 (L4/high)
20. `2000040005` 核销减免/入账撤销处理 (L4/high)
