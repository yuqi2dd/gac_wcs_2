package workbench.functions.content.services;

import java.util.List;
import java.util.Map;

import workbench.core.model.ds.DataSourceMeta;

public class EntitySearchContent implements ITemplateContent{

	public String contentType ;
	public String entityClass ="";
	public String showName="";
	public List selectList;
	public Map whereMap;
	public List orderByList;
	public List extraList;
	public DataSourceMeta dsMeta;
	
	
	
	
	
	public ITemplateContent loadContent(String content) {
		// TODO Auto-generated method stub
		return null;
	}





	public DataSourceMeta getDsMeta() {
		return dsMeta;
	}





	public void setDsMeta(DataSourceMeta dsMeta) {
		this.dsMeta = dsMeta;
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





	public void setWhereMap(Map whereMap) {
		this.whereMap = whereMap;
	}
	
	
	
	

}
