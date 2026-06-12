package workbench.functions.content.services;

import java.util.List;
import java.util.Map;

public class ExportContent implements ITemplateContent {

	public 	List tableList ;
	/*
	 * @ exportMap : table和fieldList对应关系[key=tableName, value=fieldList]
	 * fieldList 为fieldName的集合
	 */
	public Map exportMap;
    
	public Map tablesMap;  //[name, showName]
	public Map tableFieldsMap ; //[tableName, fieldsMap]; fieldsMap[name, fieldMap]
	

	public List excludeTableList;  //编辑界面中用


	public Map getExportMap() {
		return exportMap;
	}




	public void setExportMap(Map exportMap) {
		this.exportMap = exportMap;
	}



	public List getTableList() {
		return tableList;
	}




	public void setTableList(List tableList) {
		this.tableList = tableList;
	}




	public Map getTableFieldsMap() {
		return tableFieldsMap;
	}


	public void setTableFieldsMap(Map tableFieldsMap) {
		this.tableFieldsMap = tableFieldsMap;
	}


	public Map getTablesMap() {
		return tablesMap;
	}


	public void setTablesMap(Map tablesMap) {
		this.tablesMap = tablesMap;
	}
	
	
	
	
	public List getExcludeTableList() {
		return excludeTableList;
	}




	public void setExcludeTableList(List excludeTableList) {
		this.excludeTableList = excludeTableList;
	}




	public ITemplateContent loadContent(String content) {
		// TODO Auto-generated method stub
		ExportContentParser parser = new ExportContentParser();
		
		return parser.parseDoc(content);
	}

	
}
