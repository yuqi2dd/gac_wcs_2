package workbench.core.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.util.StringUtils;

import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.ResourceBundleUtil;

public class CodeTableWebAction extends DaoWebAction{
	String enumName;
	boolean isNeedRefreshTaskStat = false;
	

	public boolean getIsNeedRefreshTaskStat() {
		return isNeedRefreshTaskStat;
	}

	public void setIsNeedRefreshTaskStat(boolean isNeedRefreshTaskStat) {
		this.isNeedRefreshTaskStat = isNeedRefreshTaskStat;
	}

	public void setEnumName(String enumName){
		this.enumName = enumName;
	}
	
	public boolean isInited(){
		return super.isInited() && enumName != null;
	}
	
	public Object actUpdate(){
		EnumLoader.getInstance().removeCache(enumName);
		Object obj = super.actUpdate();
		return obj;
	}
	
	public Object actRemove(){
		EnumLoader.getInstance().removeCache(enumName);
		Object obj = super.actRemove();
		return obj;
	}
	
	public Object actAdd(){
		EnumLoader.getInstance().removeCache(enumName);
		Object obj = super.actAdd();
		return obj;
	}
	
	public  Object actQueryCodeTable()
	{
	    String enuName=request("enumName").stringValue();
	    String value=request("enumValue").stringValue();
	    if(enuName==null)
	    	throw Exceptions.code("ds.enumName_is_null");
	    EnumMeta em=EnumLoader.getInstance().loadByName("list",enuName);
	    String sql=null;
	    if("sql".equals(em.getType()))
	    		sql=em.getSql();
	    else if("manual".equals(em.getType()))
	    {
	    	List result=new ArrayList(1);
	    	Map map=new HashMap(1);
	    	map.put("value",em.getItemValue(value));
	    	map.put("id",value);
	    	result.add(map);
	    	setTransientVar("codeTableList",result);
	    	return success();
	    }else{
	    	List result=new ArrayList(1);
	    	Map map=new HashMap(1);
	    	map.put("value",ResourceBundleUtil.getString(em.getItemValue(value)));
	    	map.put("id",value);
	    	result.add(map);
	    	setTransientVar("codeTableList",result);
	    	return success();
	    }
	    String where=getWhere(sql);
	    sql=sql.replaceAll("\n"," ");
	    sql=sql.replaceAll("  "," ");
	    if(sql.indexOf(" where ")!=-1)
	    	sql=sql+" and "+where+"=?";
	    else
	    	sql=sql+" where "+where+"=?";
	    List paras=new ArrayList(1);
	    paras.add(value);
	    List list=getEntityDao().getJdbcTemplateEx().queryForList(sql,paras.toArray());
	    setTransientVar("codeTableList",list);
		return success();
	}
	public static String getWhere(String sql)
	{
	    sql=StringUtils.trimTrailingWhitespace(sql);
	    sql=StringUtils.trimLeadingWhitespace(sql);
		sql=sql.replaceAll("\n"," ");
		sql=sql.replaceAll("  "," ");
		String[]wheres=sql.split(" ",3);
		if(wheres.length<2)
		{
			return null;
		}
		return wheres[1];
		
	}
}
