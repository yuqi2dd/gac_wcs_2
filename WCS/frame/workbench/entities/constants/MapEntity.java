package workbench.entities.constants;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
/**
 * 
 * @author CN01350
 *  渠道通用实体定义
 */
public class MapEntity implements Serializable{
private static final long serialVersionUID = -4075291930058251832L;
public String entityId=null;
public String operator =null;
public String caseID=null;
public String taskId=null;
public String contentTypeId = null;   //模板ID
public String contentTemplateId =null;//模板ID(content_template_id in tm_content_tempalte
public Map props=null;

public String getCaseID(){
	return this.caseID;
}
public void setCaseID(String caseid){
	this.caseID=caseid;
}
public String getEntityId(){
	return this.entityId;
}
public void setEntityId(String entityid){
	this.entityId=entityid;
}
public String getOperator(){
	return this.operator;
}
public void setOperator(String op){
	this.operator=op;
}
public String getContentTypeId(){
	return this.contentTypeId;
}
public void setContentTypeId(String contenttypeId){
	this.contentTypeId=contenttypeId;
}
public String getContentTemplateId(){
	return this.contentTemplateId;
}
public void setContentTemplateId(String contenttemplateId){
	this.contentTemplateId=contenttemplateId;
}
public Object get(Object key){
	if(props!=null)
	   return props.get(key);
	else
		return null;
}
public void put(Object key,Object value){
	if(props==null)
		props=new HashMap();
		props.put(key,value);
}
public String getTaskId() {
	return taskId;
}
public void setTaskId(String taskId) {
	this.taskId = taskId;
}
public void  initParams(String operator,String taskId,String caseId,Map paras){
	this.setOperator(operator);
	this.setTaskId(taskId);
	this.setCaseID(caseId);
	if(paras!=null)
		props=paras;
}
}
