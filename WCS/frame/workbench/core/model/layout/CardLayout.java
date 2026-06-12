package workbench.core.model.layout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.java.util.GenericBean;
import workbench.entities.generated.MyCase;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical
 */
public class CardLayout {
	List tables;
	String style;
	String width;
	String height;
	
	/**
	 * @return Returns the height.
	 */
	public String getHeight() {
		return height;
	}
	
	/**
	 * @param height The height to set.
	 */
	public void setHeight(String height) {
		this.height = height;
	}
	
	/**
	 * @return Returns the width.
	 */
	public String getWidth() {
		return width;
	}
	/**
	 * @param width The width to set.
	 */
	public void setWidth(String width) {
		this.width = width;
	}
	public List getTables(){
		return tables;
	}
	
	public String getStyle(){
		return style;
	}
	
	public void setStyle(String style){
		this.style = style;
	}
	
	public boolean containsField(String fieldName){
		if(tables == null)
			return false;
		int i,n=tables.size();
		for(i=0;i<n;i++){
			TableLayout table = (TableLayout)tables.get(i);
			if(table.containsField(fieldName))
				return true;
		}
		return false;
	}
	
	public void setTables(List tables){
		//Debug.check(tables);
		this.tables = tables;
	}
	public List getUnNullableFields()
	{
		List  fdList=new ArrayList();
		if(tables == null)
			return fdList;
		int i,n=tables.size();
		for(i=0;i<n;i++){
			TableLayout table = (TableLayout)tables.get(i);
			List rows=table.getRows();
			for(int j=0;j<rows.size();j++)
			{
				RowLayout rowLayout=(RowLayout)rows.get(j);
				List cols=rowLayout.getColumns();
				for(int k=0;k<cols.size();k++)
				{
					
					ColumnLayout colLayout=(ColumnLayout)cols.get(k);
					if(colLayout.getNullable()||!colLayout.isNameCell())
						continue;
					String fieldname=colLayout.getFieldName();
					    fdList.add(fieldname);
				}
			}
		}
		return fdList;
	}
	public List getFieldList()
	{
		
		List  fdList=new ArrayList();
		if(tables == null)
			return fdList;
		int i,n=tables.size();
		for(i=0;i<n;i++){
			TableLayout table = (TableLayout)tables.get(i);
			List rows=table.getRows();
			for(int j=0;j<rows.size();j++)
			{
				RowLayout rowLayout=(RowLayout)rows.get(j);
				List cols=rowLayout.getColumns();
				for(int k=0;k<cols.size();k++)
				{
					ColumnLayout colLayout=(ColumnLayout)cols.get(k);
					if(!colLayout.isNameCell())
					    continue;
						String fieldname=colLayout.getFieldName();
					fdList.add(fieldname);
				}
			}
		}
		return fdList;
	}
	/*public static boolean containCA(List fdList)
	{
		Iterator it=fdList.iterator();
		while(it.hasNext())
		{
			String key=(String)it.next();
			if(key.startsWith(ApsConstants.APS_ACCESSARY))
				return true;;
		}
		return false;
	}*/
	public Map getFieldNameAndValue_Map(MyCase c)
	{
		
		Map  map=new HashMap();
        if(c==null)
        	return null;
		if(tables == null)
			throw Exceptions.code("ds.tables_in_the_CardLayout_is_nullable");
		GenericBean bean=new GenericBean(c);
		
		int i,n=tables.size();
		for(i=0;i<n;i++){
			TableLayout table = (TableLayout)tables.get(i);
			List rows=table.getRows();
			for(int j=0;j<rows.size();j++)
			{
				RowLayout rowLayout=(RowLayout)rows.get(j);
				List cols=rowLayout.getColumns();
				for(int k=0;k<cols.size();k++)
				{
					ColumnLayout colLayout=(ColumnLayout)cols.get(k);
					String fieldname=colLayout.getFieldName();
					//bean.getPropertyValue(fieldname);
					map.put(fieldname,bean.getPropertyValue(fieldname));
				}
			}
		}
		return map;
	}
	/*public List getFirstInputFields()
	{
		List tables=firstInputLayout.getTables();
		List  fdList=new ArrayList();
		if(tables == null)
			return fdList;
		int i,n=tables.size();
		for(i=0;i<n;i++){
			TableLayout table = (TableLayout)tables.get(i);
			List rows=table.getRows();
			for(int j=0;j<rows.size();j++)
			{
				RowLayout rowLayout=(RowLayout)rows.get(j);
				List cols=rowLayout.getColumns();
				for(int k=0;k<cols.size();k++)
				{
					ColumnLayout colLayout=(ColumnLayout)cols.get(k);
					String fieldname=colLayout.getFieldName();
					fdList.add(fieldname);
				}
			}
		}
		return fdList;
	}*/

}
