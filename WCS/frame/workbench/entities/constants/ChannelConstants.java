package workbench.entities.constants;

public interface ChannelConstants {
	String VAR_TASK_TYPE_ID="taskTypeId";
	String VAR_AUTO_CHL_STATUS="status";
	String VAR_CONTENT_TEMPLATE_ID="contentTemplateId";
	String VAR_CHANNEL_TYPE="channelType";
	String VAR_FREQUENCY="frequency";
	String VAR_IS_NEED_FILTER="isNeedFilter";
	String VAR_CASE_ID="caseId";
	String VAR_TEMPLATE_ID="contentTemplateId";
	String VAR_TASK_ID="taskId";
	String VAR_ALIAS_ID="o1";
	int VAR_CHANNELLOG_TYPE_SMS=1;       //短信渠道
	int VAR_CHANNELLOG_TYPE_MAIL=2;      //邮件渠道
	int VAR_CHANNELLOG_TYPE_LETTER=3;    //信函渠道
	int VAR_CHANNELLOG_TYPE_CHANGEQUEUE=4; //转队列
	int VAR_CHANNELLOG_TYPE_CHARGEOFF=5; //核销
	int VAR_CHANNELLOG_TYPE_LAWSUIT=6; //诉讼
	int VAR_CHANNELLOG_TYPE_LAWCLOSE=8; //诉讼关闭
	int VAR_CHANNELLOG_TYPE_FIELDASSIST=7; //实地协办申请
	int VAR_CHANNELLOG_TYPE_AGENTINGAPPLY=9;//内催转外包
	int VAR_CHANNELLOG_TYPE_TERMINATE_OUTSOURCING=10;//终止外包申请
	int VAR_CHANNELLOG_PST_M1=1;         //逾期时段M1       
	int VAR_CHANNELLOG_PST_M2=2;         //逾期时段M2 
	int VAR_CHANNELLOG_PST_M3=3;         //逾期时段M3
	int VAR_CHANNELLOG_PST_CENTER=4;     //逾期时段分中心
	int VAR_CHANNELLOG_ADDR_MAIL=0;      //邮件地址      
	int VAR_CHANNELLOG_ADDR_HOME=1;      //家庭地址
	int VAR_CHANNELLOG_ADDR_COMP=2;      //公司地址
	int VAR_CHANNELLOG_ADDR_BILL=3;      //账单地址
	int VAR_CHANNELLOG_ADDR_RESIDE=4;    //户籍地址
	int VAR_CHANNELLOG_ADDR_HAND=5;      //手工地址

	int VAR_CHANNELAPPROVAL_MAKEUP=1;  //审批上转
	int VAR_CHANNELAPPROVAL_PASS=2;    //通过
	int VAR_CHANNELAPPROVAL_REFUSE=3;  //拒绝
	int VAR_CHANNELAPPROVAL_APPLY=4;   //在审
	int VAR_CHANNELAPPROVAL_CLOSE=5;	//关闭
	int VAR_CHANNELAPPROVAL_CHARGEAPPLY=5; //转队列主管审批
	
	String defaultReason = "0102";
	

}
