package workbench.apps.cc.functions.cases.legal;

public interface ILegalCaseConstants {

	public String LEGAL_PRE_TASK_TYPE = "LM_PRE_ASQ"; //法催待分配队列

	public String LEGAL_CASE_INITIAL  = "I1"; // 新建记录状态
	public String LEGAL_CASE_SELECT   = "C1"; // 已经选择状态
	public String LEGAL_CASE_EXPORT   = "C2"; // 已经导出状态
	public String LEGAL_CASE_APPROVE  = "A1"; // 审批通过状态
	public String LEGAL_CASE_WITHDRAW = "W1"; // 审批拒绝状态
	public String LEGAL_CASE_APPROVE2  = "A2"; // 审批通过状态
	public String LEGAL_CASE_WITHDRAW2 = "W2"; // 审批拒绝状态
	public String LEGAL_CASE_SUCCEED   = "S1"; // 分配完成状态
	public String LEGAL_CASE_ASSIGN_STATUS_FAILURE 	= "F1"; // 分配失败状态
	
	public String LEGAL_LIMIT1_START     = "1"; // 初始流程限制
	public String LEGAL_LIMIT2_PREASSIGN = "2"; // 预分案限制
	public String LEGAL_LIMIT3_IMPORT    = "3"; // 导入文件限制
	public String LEGAL_LIMIT4_ASSIGN    = "4"; // 进行分案限制
	public String LEGAL_LIMIT5_PENDING   = "5"; // 等待分案限制
	public String LEGAL_LIMIT6_FINISH    = "6"; // 分案完成限制
	
	public String LEGAL_ASSIGN_RULESET_TYPE = "LegalPreAssignRule";
	public String LEGAL_ASSIGN_TASK_TYPE_ID = "LM_OTHER";

}
