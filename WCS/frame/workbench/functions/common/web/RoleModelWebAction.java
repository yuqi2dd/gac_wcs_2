package workbench.functions.common.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.ResourceBundleUtil;

public class RoleModelWebAction extends DaoWebAction{
	public Object actPreUpdate(){
		String pkValue = requestPkValue();
		Object entity = getEntityDao().getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);	
	    setTransientVar("authList",getAuthList());
		syncItemPos();
		return success();
	}
	public Object actUpdate(){
		super.actUpdate();
		CheckEditWebAction.clearUserEditMap();
		return success();
	}
	public Object actRemove(){
		super.actRemove();
		CheckEditWebAction.clearUserEditMap();
		return success();
	}
	public Object actAdd(){
		super.actAdd();
		CheckEditWebAction.clearUserEditMap();
		return success();
	}
   private List getAuthList(){
	List data=EnumLoader.getInstance().loadByName("methodTonumber").getData();
	String[]authArr=null;
	String result="";
	List resultList=new ArrayList(data.size());
	for(int j=0;j<data.size();j++){
		Map item = (Map)data.get(j);
		Object itemId = item.get("id");
		String itemValue = item.get("value").toString();
	    authArr=itemValue.split(",");
	    result="";
	   	for(int i=0;i<authArr.length;i++){
	   		result=result+","+ResourceBundleUtil.getString(authArr[i]);
	   	}
	   	Map map=new HashMap(authArr.length+1);
	   	map.put("id",itemId);
	   	map.put("value",new String(result));
	   	resultList.add(map);
	}
	return resultList;
   }
   
	
}