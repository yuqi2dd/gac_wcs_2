package workbench.apps.cc.functions.hx.service;

public abstract class HXConstants {
	//核销申请单状态
	public static String hxApprove_Pass="Y";
	public static String hxApprove_Reject="N";
	public static String hxApprove_pending="P";
	//计算利息常量
	public static String Transaction_Interest="CALT";
	public static String CalcInterestEntityName="CM_HX_ACCOUNT";
	public static String HxAdjustApprove="";
	
	//调账单常量
	public static String Transaction_Adjustment="DAJT";
	
	//冲账常量
	public static String Transaction_Payment="DPAT";
	
	//核销账户
	public static String ID_NUMBER="ID_NUMBER";					//<--> idNumber
	public static String CARD_NUMBER="CARD_NUMBER" ;			//<--> cardNumber
	public static String ACCOUNT_NUMBER="ACCOUNT_NUMBER" ;		//<--> accountNumber
	public static String BRANCH_NUMBER="BRANCH_NUMBER";			//<--> branchNumber
	
	public static String CARD_TYPE="CARD_TYPE";					//<-->cardType
	public static String CURRENCY="CURRENCY";					//<-->currency
	public static String HX_PRINCIPAL="HX_PRINCIPAL";			//<-->hxPrincipal
	public static String HX_BEGIN_INTEREST="HX_BEGIN_INTEREST";	//<-->hxBeginInterest
	public static String HX_BEGIN_FEE="HX_BEGIN_FEE";			//<-->hxBeginFee
	public static String HX_AFTER_INTEREST="HX_AFTER_INTEREST";	//<-->hxAfterInterest
	public static String HX_AFTER_FEE="HX_AFTER_FEE";			//<-->hxAfterFee
	public static String LAYER_FEE="LAYER_FEE";					//<-->hxLayerFee
	
	//核销冲账优先级
	public static String PAY_PRINCIPAL="_P";		//核销本金
	public static String PAY_BEGIN_INTEREST="_I";	//核销时利息
	public static String PAY_BEGIN_FEE="_F";		//核销时其他费用
	public static String PAY_AFTER_INTEREST="_N";	//核销后利息
	public static String PAY_AFTER_FEE="_E";		//核销后其他费用
	
	//核销校验
	public static String PASS="PASS";
	public static String ERROR_CASE_ID="ERROR_CASEID";			//催收索引号错误
	public static String ERROR_ACCT_ID="ERROR_ACCTID";			//账户号错误
	public static String ERROR_BANK_ID="ERROR_BANKID";          //分行号错误
	public static String ERROR_CUST_ID="ERROR_CUSTID";			//客户号错误
	public static String ERROR_CARD_ID="ERROR_CARDID";			//卡号错误
	public static String ERROR_HX_DATA="ERROR_HX_DATA";         //没有对应的核销数据
	
	//待核销资料导出常量
	public static String DISPLAY_PAGE="/collection/hx/search/pdf.jsp";
	public static String EXPORT_PATH="/Dx/dxExport.jasper";
	
	//待核销分配队列
	public static String DX_TASKTYPE_ID="H_AG_O_TBH";
	
	//利息参数
	public static String SYSTEM_INTEREST="SYSTEM_INTEREST";
	
	//催收caseId
	public static String CASETYPEID="0001";
	

	

}
