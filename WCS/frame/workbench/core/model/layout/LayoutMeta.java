package workbench.core.model.layout;

import workbench.core.model.ds.DataSourceMeta;

/**
 * @author Canonical
 */
public class LayoutMeta implements LayoutConstants{
	DataSourceMeta dsMeta;
	
	public boolean containsField(String fieldName){
		return dsMeta.getField(fieldName) != null;
	}
	
	public String transformName(String name){
		//@info do not use showName to avoid ambiguity
		return name; // dsMeta.getNameByShowName(name);
	}
	
	public boolean isNullable(String fieldName){
		return false;
	}
	
	public boolean isUpdatable(String fieldName){
		return false;	
	}

	public boolean isAddable(String fieldName){
		return false;		
	}
	
	public String getShowName(String fieldName){
		return dsMeta.getShowName(fieldName);
	}
}
