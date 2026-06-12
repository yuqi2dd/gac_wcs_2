package workbench.functions.reui;

public interface REUIConstant {
		
//	set globalkey = "RS_CONTENT" - table OS_PROPERTYENTRY
	public static final String OS_GLOBALKEY = "globalKey";
	public static final String OS_JDBC = "jdbc";
	public static final String RS_GLOBALKEY = "RS_CONTENT";
	
	public static final String ELEMENT_TYPE_INPUT = "input";
	public static final String ELEMENT_TYPE_CHECKBOX = "checkbox";
	
	public static final String PARAM_VALUE = "value";
	public static final String PARAM_CHECKED = "checked";
	public static final String PARAM_NAME = "name";

	public final static String RULE_ACTION_MODIFY = "rule.modify";
	public final static String RULE_ACTION_DEPLOY_APPLY = "rule.applyDeployment";
	public final static String RULE_ACTION_APPROVE = "rule.approve";
	public final static String RULE_ACTION_REJECT = "rule.reject";
	public final static String RULE_ACTION_CANCEL_DEPLOY_APPLY = "rule.applyCancelDeployment";
	public final static String RULE_ACTION_DEPLOY = "rule.deploy";
	
	public final static String RULE_STATUS_UNMODIFIED = "rule.unmodified";
	public final static String RULE_STATUS_MODIFIED = "rule.modified";
	public final static String RULE_STATUS_DEPLOY_APPLIED = "rule.appliedDeployment";
	public final static String RULE_STATUS_DEPLOY = "rule.toDeploy";
	public final static String RULE_STATUS_CANCEL_DEPLOY_APPLIED = "rule.appliedCancelDeployment";

	public final static String TABLE_STATUS_UNMODIFIED = "rule.unmodified";
	public final static String TABLE_STATUS_MODIFIED = "rule.modified";
	public final static String TABLE_STATUS_ADDED = "rule.added";
	public final static String TABLE_STATUS_REMOVED = "rule.deleted";
	
	public final static String TABLE_ACTION_MODIFY = "rule.modify";
	public final static String TABLE_ACTION_ADD = "rule.add";
	public final static String TABLE_ACTION_REMOVE = "rule.delete";

	public final static String PREFIX_TABLE = "Table_";
	public final static String PREFIX_ROW = "Row_";
	public final static String PREFIX_CONDITION_DEF = "ConditionDef_";

	public final static String XML_RESULT_DEF = "resultDef";
	public final static String XML_RESULT_DEFS = "resultDefs";
	public final static String XML_CONDITION_DEF = "conditionDef";
	public final static String XML_CONDITION_DEFS = "conditionDefs";
	public final static String XML_RESULT_CELL = "resultCell";
	public final static String XML_RESULT_SCRIPT = "script";
	public final static String XML_CONDITION_CELL = "conditionCell";
	public final static String XML_KEY = "key";
	public final static String XML_ATTR = "attr";// Ù–‘√˚
	public final static String XML_OPERATOR = "operator";
	public final static String XML_ROW = "row";
	public final static String XML_ROWS = "rows";
	public final static String XML_ENTITYS = "entitys";
	public final static String XML_RESULTS = "results";
	public final static String XML_ENTITY = "entity";
	public final static String XML_ATTRIBUTE = "attribute";
	public final static String XML_PACKAGE = "package";
	
	public final static String DEPLOY_METHOD_IMMEDIATELY = "0";
	public final static String DEPLOY_METHOD_DELAY = "1";

	public final static String TRUE = "TRUE";
	public final static String FALSE = "FALSE";
	public final static String WAIT = "WAIT";
	
	public final static String DATE_TIME_FORMAT = "yy-MM-dd HH:mm:ss";
	
	public final static Integer START_SEQ = new Integer(1);
	
	public final static String NULL = "None";
	public final static String DEPLOYTIME = "1000-01-00 00:00:00";
	public final static String DEPLOYUSER = "SET DEPLOYUSER";
	public final static String APPROVETIME = "2000-01-00 00:00:00";
	public final static String APPROVEUSER = "SET APPROVEUSER";
	public final static String DETAIL = "DETAIL";
	public final static String NOTE = "NOTE";
	
}
