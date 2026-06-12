package workbench.core.web;

public interface WebConstants {
	String OBJECT_NAME_NAME = "objectName";
	String OBJECT_EVENT_NAME= "objectEvent";
	String TPL_NAME = "tpl";
	
	String VAR_THIS_OBJ = "thisObj";
	String VAR_CONTEXT = "$context";
	String VAR_ENGINE_URL = "$engineURL";
	String VAR_RELATED_FIELD = "$relatedField";
	String VAR_RELATED_FIELD_VALUE = "$relatedFieldValue";
	String VAR_RELATED_NAME_FIELD = "$relatedNameField";
	String VAR_SHOULD_INVOKE_EVENT = "$shouldInvokeEvent";
	String VAR_OPS = "$ops";
	String VAR_ENTITY_CLASS_NAME ="EntityClassName";
	String VAR_EVENT_RESULT = "eventResult";
	
	String VAR_GOBACK_URL = "gobackURL";
	
	String VAR_PULL_RULE = "pullRule";
	
	String VAR_ACTION_AUTH = "actionAuth";
	
	String PK_VALUE_NAME = "pkValue";
	String VAR_TASK_ID = "taskId";
	String VAR_TASK_TYPE_ID ="taskTypeId";
	String VAR_CASE_ID = "caseID";
	
	String VAR_TOAPPROVAL_USERID = "userId";
	String VAR_TOAPPROVAL_ACTIONTYPE = "actionType";
	String VAR_TOAPPROVAL_INFO = "toApproveInfo";
	
	String ACT_PREFIX = "act";
	String WEB_ACTION_POSTFIX = "WebAction";
	
	String WEB_ENGINE_PATH = "/web_engine";
	
	String WEB_ENGINE_URL = "/base/web_engine.jsp";
	
	String PAGER_NAME = "pager";
	String PAGER_NAMEPhone="pagerPhone";
	String PAGER_NAMEAdress="pagerAdress";
	String PAGE_SIZE_NAME = "pageSize";
	String MOVE_TO_PAGE_NAME = "moveToPage";
	String MOVE_TO_ITEM_NAME = "moveToItem";
	String DS_META_NAME = "dsMeta";
	String ITEM_DATA_NAME = "itemData";
	String RECORD_NAME = "record";
	String RELATION_NAME = "relation";
	String CARD_LAYOUT = "layout";
	
	String QUERY_FIELD_NAME = "queryField";
	String QUERY_VALUE_NAME = "queryValue";
	
	String FILTER_FIELD_NAME = "filterField";
	String FILTER_VALUE_NAME = "filterValue";
	
	String ORDER_FIELD_NAME = "orderField";
	String ORDER_VALUE_NAME = "orderValue";
	
	String HTTP_REFERER_HEADER = "Referer";
	
	String ACTION_QUERY = "Query";
	String ACTION_VIEW_DETAIL = "ViewDetail";
	String ACTION_PRE_ADD = "PreAdd";
	String ACTION_ADD = "Add";
	String ACTION_PRE_UPDATE = "PreUpdate";
	String ACTION_UPDATE = "Update";
	String ACTION_REMOVE = "Remove";
	String EMPTY_ENTITY = "Empty";
	
	String REJECT_LETTER_IMPORT ="rejectLtr_Import";
	String REJECT_LTR_HISTORY ="RejectLtr_History";
}