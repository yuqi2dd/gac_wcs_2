OPERATE_CODE	OPERATE_NAME	OPERATE_NAME_EN	OPERATE_SCRIPT	BUTTON_ICON	DISPLAY_FLAG	OPENWIN_TARGET	OBJECT_NAME	OBJECT_EVENT	NOTES
TRANS	转发	Transfer	[NULL]	trans.png	0	base/task/casetransfer.jsp	TaskManager	PreTransfer	已对齐 transferCase（关旧建新）；日志 docs/operate_migration_logs/TRANS_转发_transfer.md
SMS	短信	SMS	[NULL]	Letter.png	0	collection/cases/actions/SMS.jsp	CCSMS	PreSendSMS	已迁；日志 docs/operate_migration_logs/SMS_短信_sms.md
LETTER	信函	Letter	[NULL]	cust_info.png	0	collection/cases/actions/Letter.jsp	CCLetter	PreSendLetter	已迁；日志 docs/operate_migration_logs/LETTER_信函_letter.md
ATTACH	附件	Attached	[NULL]	attach.png	0	collection/cases/actions/AttachmentInfo.jsp	Attachment	PreUpload	已迁；日志 docs/operate_migration_logs/ATTACH_附件_attach.md
STAG_TRANS	转阶段申请	Stage Transfer	[NULL]	cust_info.png	0	base/task/stagetransfer.jsp	StageTransfer	PreStageTransfer	已迁申请侧（Approve/Reject 延期）；日志 docs/operate_migration_logs/STAG_TRANS_转阶段申请_stage-transfer.md
CUST_INFO	客户信息维护	Custmer Info.	[NULL]	cust_info.png	0	base/customerInfo/customerInfoAlter.jsp	CustomerInfo	CustomerInfoView	
STRAW	代购信息	Straw Buyer	[NULL]	cust_info.png	0	collection/cases/actions/StrawBuyerInfoMaintain.jsp	StrawBuyerInfo	PreUpdate	
FLAG	标识维护	Flag	[NULL]	cust_info.png	0	base/task/flagmaintain.jsp	FlagMaintain	PreSetFlag	已迁；日志 docs/operate_migration_logs/FLAG_标识维护_flag.md
EXPORT	实地文书导出	File Export	[NULL]	disk.png	0	collection/field/FieldDocList.jsp	FieldExport	DocList	
SKIP	转信息修复	Skip Trace	[NULL]	skip.png	0	[confirm+submit]	TaskManager	TransferToSkip	无弹窗，确认后 form submit
ASSIST	并行催收	Parallel	[NULL]	user_go.png	0	base/task/newparallel.jsp	TaskManager	PreParallel	已迁；日志 docs/operate_migration_logs/ASSIST_parallel.md
REPOSS	收车登记	Repossession Entry	[NULL]	cust_info.png	0	base/repossession/repossEntry.jsp	Reposs	PreAdd	
SAVELITIGA	保存诉讼信息	Save	aveLawCase()	cust_info.png	0	[OPERATE_SCRIPT]			宿主页脚本，非 openWin
CLSLITIGA	诉讼关闭申请	Close Case	[NULL]	skip.png	0	collection/litiga/litiCloseApply.jsp	LitigaCaseQuit	PreApplyCloseLiti	
EXPLITIGA	诉讼文书导出	Export Doc	[NULL]	disk.png	0	base/lawsuitDocList.jsp	LawsuitExport	DocList	
CLSOUT	关闭	Close Task	closeClosingTask()	cust_info.png	0	[OPERATE_SCRIPT]			宿主页关闭关闭队列；新系统有 close-closing API
OUTREPAIR	转外包信息修复	outsoc repair	[NULL]	trans.png	0	[confirm+submit]	TaskManager	TransOutsocInfo	确认后 form submit
SMECSTINFO	客户信息维护	Custmer Info.	[NULL]	cust_info.png	1	base/customerInfo/SMEcustomerInfoAlter.jsp	SMECustomerInfo	CustomerInfoView	SME
SMEASSIST	并行催收	Parallel	[NULL]	user_go.png	1	base/task/SMEnewparallel.jsp	TaskManager	PreParallel	SME 延期；见 ASSIST_parallel.md
SMEREPOSS	收车登记	Repossession Entry	[NULL]	cust_info.png	1	base/repossession/SMErepossEntry.jsp	SMEReposs	PreAdd	SME
MEMO	催收备忘	Memo	[NULL]		0	base/caseinfo/casememo.jsp	CaseMemo	PreAdd	在 taskview.js openWin 中有分支；以 CT_CASE_OPERATE 是否配置为准
ATTACHVIEW	附件查看	Attachment View	[NULL]		0	collection/cases/actions/AttachmentView.jsp	Attachment	Attachment	已迁（与 ATTACH 同批只读）；见 ATTACH_附件_attach.md

# Source
# - Catalog: CT_CASE_OPERATE (DISPLAY_FLAG 1 = SME variant naming in legacy data)
# - Dispatch: WCS/war/ui/scripts/taskview.js function openWin(id,name,params)
# - Host toolbar: WCS/war/base/task/taskview.jsp operateList → invokeBar(operateCode, ...)
