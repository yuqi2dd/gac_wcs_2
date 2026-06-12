package workbench.apps.cc.functions.conversion.one;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

public class CPMCodeCfgWebAction extends DaoWebAction {
	
	protected Log logger = LogFactory.getLog(this.getClass());
	
	static List<String> configcodes = new ArrayList<String>();
	
	public Object actPreAdd(){
		setTransientVar("CPMActionType", EnumLoader.getInstance().loadByName("List","CPMActionType").getData()); // 行动代码
		setTransientVar("CPMActioncode", EnumLoader.getInstance().loadByName("sql","CPMActioncode").getData());
		
		return success();
	}
	
	@SuppressWarnings("unchecked")
	public Object  actList(){

		String sql = SQLMapService.getSQLByName("SELECT_CPM_CODE_CFG").toString();
		List list = new ArrayList(), queryList = JdbcTemplateEx.getInstance().queryForList(sql);
		
		configcodes.clear();

		for (Iterator iter = queryList.iterator(); iter.hasNext();) {
			Map array = (Map) iter.next();
			String aacActCde = array.get("AACACTCDE").toString();
			String actTypeId = array.get("ACTION_TYPE_ID").toString();
			String actCodeId = array.get("ACTION_CODE_ID").toString();
			String actCodeName = array.get("ACTION_CODE_NAME").toString();
			String[] values = new String[]{aacActCde, actTypeId, actCodeId, actCodeName};
			list.add(ConversionHandler.strArray2List(values));
			configcodes.add(aacActCde.trim());
		}

		setTransientVar("listField",getListField());
		setTransientVar("list",list);

		return success();

	}
	
	public Object actSave(){
		
		String cpmActCode = request("AACACTCDE").stringValue();
		String actionTypeId = request("CPMActionType").stringValue();
		String actionCodeId = request("actionCodeId").stringValue("");
		
		if (cpmActCode.trim().length() == 0)
			throw Exceptions.code("CPM代码无效!");
		if (configcodes.contains(cpmActCode))
			throw Exceptions.code("CPM代码已配置,请直接编辑!");
		
		List params = ConversionHandler.strArray2List(new String[]{cpmActCode, actionCodeId, actionTypeId });
		String sql = SQLMapService.getSQL("INSERT_CPM_CODE_CFG", params).toString();
		JdbcTemplateEx.getInstance().execute(sql);
		
		return success();
	}
	
	public Object actDelete(){
		String aacActCde = request("id").stringValue();
		List params = ConversionHandler.strArray2List(new String[] { aacActCde });
		String sql = SQLMapService.getSQL("DELETE_CPM_CODE_CFG", params).toString();
		JdbcTemplateEx.getInstance().execute(sql);
		return success();
		
	}
	
	public Object actPreUpdate(){
		String id = request("id").stringValue();
		
		setTransientVar("id",id);
		setTransientVar("CPMActionType", EnumLoader.getInstance().loadByName("List","CPMActionType").getData()); // 行动代码
		setTransientVar("CPMActioncode", EnumLoader.getInstance().loadByName("sql","CPMActioncode").getData());
		
		return success();
	}
	
	
	public Object actUpdate(){
		final String cpmActCode = request("id").stringValue();
		final String actionTypeId = request("CPMActionType").stringValue();
		final String actionCodeId = request("actionCodeId").stringValue("");
		
		HibernateRunnable callback = new HibernateRunnable(){

			public Object doInHibernate(Session session)
					throws HibernateException {
				
				List params = ConversionHandler.strArray2List(new String[] { cpmActCode });
				String sql = SQLMapService.getSQL("DELETE_CPM_CODE_CFG", params).toString();
				JdbcTemplateEx.getInstance().execute(sql);
				
				params = ConversionHandler.strArray2List(new String[]{cpmActCode, actionCodeId, actionTypeId});
				sql = SQLMapService.getSQL("INSERT_CPM_CODE_CFG", params).toString();
				JdbcTemplateEx.getInstance().execute(sql);
				
				return null;
			}};
		
		HibernateTemplateEx.getInstance().runInTransaction(callback);
		
		return success();
		
	}
	
	
	
	public List getListField(){
		
		List listField=new ArrayList();
		listField.add("AACACTCDE");
		listField.add("ACTION_TYPE_ID");
		listField.add("ACTION_CODE_ID");
		listField.add("ACTION_CODE_NAME");		

		return listField;
	}

}
