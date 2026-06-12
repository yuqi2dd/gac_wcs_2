package workbench.functions.workflow;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;


import workbench.entities.constants.WfConstantsImpl;



/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-3
 */
public class DispatchStrategy implements Serializable{
	
	
	
	private Log logger = LogFactory.getLog(DispatchStrategy.class);

	private static final long serialVersionUID = -7554724439653844461L;
	// determine taskType from taskCategory
	String dispatchType;
	String dispatchMethod;
	String caseType;
	String caseId;
	String taskCategoryId;
	String taskTypeId;
	
	// determine positionId and roleId,userId.
	String assignType;
	String assignMethod;
	String roleId;//
	String positionId;
	String userId;
	//this property will be true when batch assign task
	//because the cases for batch reassign are belong to position , not to user
	boolean noNeedUser = false;
	Map params;
	
	
	public Object getParam(Object key){
		if (params==null)
			return null;
		return params.get(key);
	}
	
	public void addParam(Object key, Object value){
		if(params==null)
			params=new HashMap();
		params.put(key,value);
	}
	
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getCaseType() {
		return caseType;
	}
	public void setCaseType(String caseType) {
		this.caseType = caseType;
	}
	
	public String getTaskCategoryId(){
		return taskCategoryId;
	}
	
	public void setTaskCategoryId(String taskCategoryId){
		this.taskCategoryId = taskCategoryId;
	}
	
	public String getTaskTypeId(){
		return taskTypeId;
	}
	
	public void setTaskTypeId(String taskTypeId){
		this.taskTypeId = taskTypeId;
	}
	
	public String getDispatchType(){
		return dispatchType;
	}
	
	public void setDispatchType(String dispatchType){
		this.dispatchType = dispatchType;
	}
		
	public String getAssignType() {
		return assignType;
	}
	
	public void setAssignType(String assignType) {
		this.assignType = assignType;
	}
	
	public String getPositionId() {
		return positionId;
	}
	
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	
	public String getRoleId() {
		return roleId;
	}
	
	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}
	
	public String getUserId() {
		return userId;
	}
	
	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	public String getAssignMethod() {
		return assignMethod;
	}
	
	public void setAssignMethod(String assignMethod) {
		this.assignMethod = assignMethod;
	}
	
//	public String getDispatchMethod() {
//		return dispatchMethod;
//	}
//	
//	public void setDispatchMethod(String dispatchMethod) {
//		this.dispatchMethod = dispatchMethod;
//	}
//	
	public boolean isSystemDispatch(){
		logger.debug(dispatchType);
		return dispatchType == null || WfConstantsImpl.DISPATCH_TYPE_SYSTEM.equals(dispatchType);
	}
	
	public boolean isSpecialDispatch(){
		logger.debug(dispatchType);
		return WfConstantsImpl.DISPATCH_TYPE_SPECIAL.equals(dispatchType);
	}
	
	public boolean isAssignToGroup(){
		logger.debug(assignMethod);
		return WfConstantsImpl.ASSIGN_METHOD_GROUP.equals(assignMethod);
	}
	public boolean isAssignToUser(){
		logger.debug(assignMethod);
		return WfConstantsImpl.ASSIGN_METHOD_USER.equals(assignMethod);
	}
	
	public boolean isAssignDetermined(){
		logger.debug(assignMethod);
		return WfConstantsImpl.ASSIGN_METHOD_DETERMINED.equals(assignMethod);
	}

	public boolean isNoNeedUser() {
		return noNeedUser;
	}

	public void setNoNeedUser(boolean noNeedUser) {
		this.noNeedUser = noNeedUser;
	}
	
}
