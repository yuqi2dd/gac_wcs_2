package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.model.ds.FieldMeta;

/*
 * 模版的各种table和
 */
public class MetaForXMLContent {

	public List searchTableList; //查询模板tableName列表
	public List exportTableList; //导出模版的tableName列表
	public List orderByTableList; //排序模版的tableName列表
	
	public Map searchTableMap;  //元素为[key=tableName, value=tableShowName]
	public Map exportTableMap;  //元素为[key=tableName, value=tableShowName]
	public Map orderByTableMap; //元素为[key=tableName, value=tableShowName]
	
//	查询模版每个table所包括的Field,元素[key=tableName, value=fieldsList]
	//fieldList 列表中的元素也是Map["name",fieldName],["showName" fieldShowName],["type",type]
	public Map searchFieldList; 
	
	public Map searchFieldMap;
//	查询模版每个table所包括的Field,元素[key=tableName, value=fieldsList]	
	public Map exportFieldList;  
	
	public Map exortFieldMap;
//	查询模版每个table所包括的Field,元素[key=tableName, value=fieldsList]
	public Map orderByFieldList;
	
	public Map orderByFieldMap;
	
	public Map FieldMetaMap=null;
	
	static MetaForXMLContentLoader loader = new MetaForXMLContentLoader();
	public static MetaForXMLContent loadMeta()
	{
		return loader.loadMeta();
	}
    
	public void addSearchTableList(String tableName)
	{
		if(searchTableList == null)
			searchTableList = new ArrayList();
		searchTableList.add(tableName);
	}
	
	public void addExportTableList(String tableName)
	{
		if(exportTableList == null)
			exportTableList = new ArrayList();
		exportTableList.add(tableName);
	}
	
	public void addOrderByTableList(String tableName)
	{
		if(orderByTableList == null)
			orderByTableList = new ArrayList();
		orderByTableList.add(tableName);
	}
	
	
	
	
	public List getExportTableList() {
		return exportTableList;
	}
	public void setExportTableList(List exportTableList) {
		this.exportTableList = exportTableList;
	}

	public List getOrderByTableList() {
		return orderByTableList;
	}
	public void setOrderByTableList(List orderByTableList) {
		this.orderByTableList = orderByTableList;
	}

	public List getSearchTableList() {
		return searchTableList;
	}
	public void setSearchTableList(List searchTableList) {
		this.searchTableList = searchTableList;
	}
	public Map getExportFieldList() {
		return exportFieldList;
	}
	public void setExportFieldList(Map exportFieldList) {
		this.exportFieldList = exportFieldList;
	}
	public Map getOrderByFieldList() {
		return orderByFieldList;
	}
	public void setOrderByFieldList(Map orderByFieldList) {
		this.orderByFieldList = orderByFieldList;
	}
	public Map getSearchFieldList() {
		return searchFieldList;
	}
	public void setSearchFieldList(Map searchFieldList) {
		this.searchFieldList = searchFieldList;
	}

	public Map getExportTableMap() {
		return exportTableMap;
	}

	public void setExportTableMap(Map exportTableMap) {
		this.exportTableMap = exportTableMap;
	}

	public Map getOrderByTableMap() {
		return orderByTableMap;
	}

	public void setOrderByTableMap(Map orderByTableMap) {
		this.orderByTableMap = orderByTableMap;
	}

	public Map getSearchTableMap() {
		return searchTableMap;
	}

	public void setSearchTableMap(Map searchTableMap) {
		this.searchTableMap = searchTableMap;
	}

	public static MetaForXMLContentLoader getLoader() {
		return loader;
	}

	public static void setLoader(MetaForXMLContentLoader loader) {
		MetaForXMLContent.loader = loader;
	}

	public Map getExortFieldMap() {
		return exortFieldMap;
	}

	public void setExortFieldMap(Map exortFieldMap) {
		this.exortFieldMap = exortFieldMap;
	}

	public Map getOrderByFieldMap() {
		return orderByFieldMap;
	}

	public void setOrderByFieldMap(Map orderByFieldMap) {
		this.orderByFieldMap = orderByFieldMap;
	}

	public Map getSearchFieldMap() {
		return searchFieldMap;
	}

	public void setSearchFieldMap(Map searchFieldMap) {
		this.searchFieldMap = searchFieldMap;
	}

	public Map getFieldMetaMap() {
		if(FieldMetaMap==null){
			FieldMetaMap=new HashMap();
			initFieldMetaMap();
		}
		return FieldMetaMap;
	}
	public Map formFieldMetaMap(Map fieldsMap){
		Map fieldMetaMap=new HashMap(fieldsMap.size());
		if(fieldsMap!=null&&!fieldsMap.isEmpty()){
			  Iterator it=fieldsMap.keySet().iterator();
			  while(it.hasNext()){
				  String fieldName=(String)it.next();
				  Map fieldMap=(Map)fieldsMap.get(fieldName);
				
				  FieldMeta fm=new FieldMeta();
				  fm.setName(fieldName);
				  fm.setShowName((String)fieldMap.get("showName"));
				  fm.setDataType((String)fieldMap.get("type"));
				  fieldMetaMap.put(fieldName,fm);
			  }
		  }
		return fieldMetaMap;
	}
	public void initFieldMetaMap() {
	  if(this.searchFieldMap!=null&&!searchFieldMap.isEmpty()){
		  Iterator it=searchFieldMap.keySet().iterator();
          //fieldsMap组成：[fieldsName, fieldMap], fieldMap{[key=name],[key=showName],[key=type]
		  while(it.hasNext()){
			  String tableName=(String)it.next();
			  Map fieldsMap=(Map)searchFieldMap.get(tableName);
			  FieldMetaMap.put(tableName,formFieldMetaMap(fieldsMap));
		  }
	  }
	}

	public void setFieldMetaMap(Map fieldMetaMap) {
		FieldMetaMap = fieldMetaMap;
	}
	

	
}
