package workbench.entities.constants;

/**
 * 
 * @author CN01350 案件状态，任务队列，任务category，任务状态，行动代码
 */
public interface CaseConstants {

	String VAR_RULE = "RuleManager";
	//Action finsh flag
	String ACTION_FINISH_FLAG_TRUE = "Y";

	String ACTION_FINISH_FLAG_FALSE = "N";

	String ACTION_FINISH_FLAG_CANCEL = "C";
	
	String ACTION_RESULT_SATISFY = "SATISFY";

	String ACTION_RESULT_BROKEN = "BROKEN";

	String ACTION_RESULT_OVERRIDED = "OVERRIDED";

	String ACTION_RESULT_SYSFORWARD = "SYSFORWARD";

	String ACTION_RESULT_MANFORWARD = "MANFORWARD";
	
	String ACTION_CODE_MODE_IS_CONTACT="IC";   //行动代码为有联
	
	String ACTION_CODE_MODE_UN_CONTACT="UC";    //行动代码为无联
	
	String ACTION_CODE_MODE_DIFFICT_CONTACT="DC";  //行动代码为难联系
	
	String VIRTUAL_MODE="VIRTUAL";    			//虚拟队列模式
	
	String TASK_TYPE_CATEGORY_TELEPHONE="GENC";    			//任务大类：电催
	
	String POSITION_PHASE_TELEPHONE="TE";    			//岗位阶段：电催

	// 系统参数应用

	String CUST_UPDATE_FLAG_NEW = "A";

	String CUST_UPDATE_FLAG_UPDATE = "U";

	String CASE_UPDATE_FLAG_NEW = "A";

	String CASE_UPDATE_FLAG_UPDATE = "U";
    
	String TASK_LOCK_TRUE="Y";
	
	String TASK_LOCK_FALSE="N";
	
	String AUTO_FLAG_Y="Y";
	
	String AUTO_FLAG_N="N";
	/**
	 * 系统日志表log使用
	 */
	public static final String OPERATION_MODIFY_FIELD = "mdfField";

	public static final String OPERATION_CREATE_FIELD = "crtField";

	public static final String OPERATION_REMOVE_FIELD = "rmvField";

	public static final String OPERATION_REMOVE_ENTITY = "rmvEntity";

	public static final String OPERATION_ADD_ENTITY = "addEntity";
	
	public static final String SENDER_SYSTEM = "system";
	
	
	public static final String TYPE_TO_USER = "user";

	public static final String TYPE_TO_POSITION = "position";
	

	public static final String READ_YES = "Y";

	public static final String READ_NO = "N";

}
