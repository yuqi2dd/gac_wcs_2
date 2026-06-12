package workbench.functions.content.services;

import java.util.List;
import java.util.Map;
public class SearchContent implements ITemplateContent{

	
	public String entityClass ="";
	public String showName="";
	
	/*fieldMap集合 fieldMap{[key="name" value=name]
	 *                      [key="isSelect" value=isSelect]
	 *                      [key="isReturn" value=isReturn]
	 *                      [key="returnId" value=returnId]
	 *                      [key="type",value=type]}
	 */                     
	public List selectList;
	/*
	 * 
	 */
	public Map whereMap;
	
	public String whereString;
	/* 
	 * orderByFieldMap集合 orderByFieldMap{[key="seqId" value=seqId]
	 *                                    [key="fieldName" value=fieldName]
	 *                                    [key="type" value=type]}
	 */
	public List orderByList;
	
	/*
	 * extraMap集合： extraMap{[key="name"][key="operation"][key="value"][key="type"]}
	 */
	public List extraList;
	//public MetaForXMLContent dsMeta;
	
	
	
	
	
	public ITemplateContent loadContent(String content) {
		// TODO Auto-generated method stub
		return null;
	}


	


	public String getEntityClass() {
		return entityClass;
	}


	public void setEntityClass(String entityClass) {
		this.entityClass = entityClass;
	}


	public List getExtraList() {
		return extraList;
	}


	public void setExtraList(List extraList) {
		this.extraList = extraList;
	}


	public List getOrderByList() {
		return orderByList;
	}


	public void setOrderByList(List orderByList) {
		this.orderByList = orderByList;
	}


	public List getSelectList() {
		return selectList;
	}


	public void setSelectList(List selectList) {
		this.selectList = selectList;
	}



	public String getShowName() {
		return showName;
	}



	public void setShowName(String showName) {
		this.showName = showName;
	}





	public Map getWhereMap() {
		return whereMap;
	}


	public String getWhereString(){
		return whereString;
	}



	public void setWhereMap(Map whereMap) {
		this.whereMap = whereMap;
	}
	
	public void setWhereString(String whereString){
		this.whereString = whereString;
	}
	
	
	
	

}
