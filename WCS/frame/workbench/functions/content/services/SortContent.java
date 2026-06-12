package workbench.functions.content.services;

import java.util.List;
import java.util.Map;

public class SortContent implements ITemplateContent{

	
	public List tableList; 
	
	
	//table和fieldListMap对应关系，[key=tableName, vlaue=fieldListMap]
	//fieldListMap {[key="name",value=name]["showName",showName][key="sequence",value=sequence][key="asc",value=asc]}
	public Map sortMap;

	public List exclueTableList; //[name,showName] 编辑叶面用 
	
	public Map tablesMap;
	
	public ITemplateContent loadContent(String content) {
		// TODO Auto-generated method stub
		SortContentParser parser = new SortContentParser();
		
		return parser.parseDoc(content);
	}

	public Map getSortMap() {
		return sortMap;
	}

	public void setSortMap(Map sortMap) {
		this.sortMap = sortMap;
	}


	public List getTableList() {
		return tableList;
	}

	public void setTableList(List tableList) {
		this.tableList = tableList;
	}


	public List getExclueTableList() {
		return exclueTableList;
	}

	public void setExclueTableList(List exclueTableList) {
		this.exclueTableList = exclueTableList;
	}

	public Map getTablesMap() {
		return tablesMap;
	}

	public void setTablesMap(Map tablesMap) {
		this.tablesMap = tablesMap;
	}


	
}
